from fastapi import FastAPI
from pydantic import BaseModel

from app.rag import PolicyRagService

app = FastAPI(title="高考志愿政策 RAG 问答")
rag_service = PolicyRagService()


class AskRequest(BaseModel):
    question: str


@app.post("/api/v1/policy-qa")
def ask(req: AskRequest):
    return rag_service.ask(req.question)


@app.get("/health")
def health():
    return {"status": "ok", "documents": len(rag_service.documents)}
