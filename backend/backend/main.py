"""JARVIS X backend. The AI API key lives here (environment variable), never in the app.

Works with any OpenAI-compatible provider (Groq, OpenRouter, etc.).
Env vars: LLM_API_KEY, LLM_BASE_URL, LLM_MODEL, APP_TOKEN (optional shared secret).
"""
import os

import httpx
from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel

API_KEY = os.environ.get("LLM_API_KEY", "")
BASE_URL = os.environ.get("LLM_BASE_URL", "https://api.groq.com/openai/v1").rstrip("/")
MODEL = os.environ.get("LLM_MODEL", "llama-3.3-70b-versatile")
APP_TOKEN = os.environ.get("APP_TOKEN", "")

SYSTEM = (
    "You are JARVIS X, a friendly and intelligent assistant. "
    "Reply in the same language the user writes in (Bengali or English; if they write Bengali in "
    "English letters, reply in the same style). Explain complicated things simply. "
    "If you or the user made a mistake, say so honestly. Keep answers concise."
)

app = FastAPI(title="JARVIS X backend")


class Msg(BaseModel):
    role: str
    text: str


class ChatReq(BaseModel):
    message: str
    history: list[Msg] = []


@app.get("/health")
def health():
    return {"ok": True, "model": MODEL, "key_set": bool(API_KEY)}


@app.post("/chat")
async def chat(req: ChatReq, x_app_token: str | None = Header(default=None)):
    if APP_TOKEN and x_app_token != APP_TOKEN:
        raise HTTPException(status_code=401, detail="bad token")
    if not API_KEY:
        raise HTTPException(status_code=500, detail="LLM_API_KEY not set on server")

    messages = [{"role": "system", "content": SYSTEM}]
    for m in req.history[-10:]:
        messages.append({"role": "assistant" if m.role == "assistant" else "user", "content": m.text})
    messages.append({"role": "user", "content": req.message})

    async with httpx.AsyncClient(timeout=60) as client:
        r = await client.post(
            f"{BASE_URL}/chat/completions",
            headers={"Authorization": f"Bearer {API_KEY}"},
            json={"model": MODEL, "messages": messages, "temperature": 0.7},
        )
    if r.status_code != 200:
        raise HTTPException(status_code=502, detail=f"provider error {r.status_code}: {r.text[:200]}")
    return {"reply": r.json()["choices"][0]["message"]["content"]}
