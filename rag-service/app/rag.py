"""招生政策 RAG 问答服务：TF-IDF 检索 + 可选 DeepSeek 增强"""
import os
from pathlib import Path
from typing import Dict, List

import httpx
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

DOCS_DIR = Path(__file__).parent.parent / "documents"


class PolicyRagService:
    def __init__(self) -> None:
        self.documents = self._load_documents()
        self.vectorizer = TfidfVectorizer(analyzer="char", ngram_range=(2, 4))
        self.vectors = self.vectorizer.fit_transform(
            [doc["content"] for doc in self.documents]
        )

    def _load_documents(self) -> List[Dict]:
        docs = []
        for f in sorted(DOCS_DIR.glob("*.md")):
            docs.append({
                "source": f.stem,
                "content": f.read_text(encoding="utf-8"),
            })
        return docs

    def ask(self, question: str) -> Dict:
        sources = self._retrieve(question, top_k=3)
        if not os.getenv("DEEPSEEK_API_KEY"):
            return {
                "answer": self._retrieval_only_answer(sources),
                "sources": [s["source"] for s in sources],
                "model": "retrieval-only",
                "degraded": True,
            }

        context = "\n\n".join(
            f"[来源: {s['source']}]\n{s['content'][:800]}" for s in sources
        )
        answer = self._call_llm(question, context)
        return {
            "answer": answer,
            "sources": [s["source"] for s in sources],
            "model": "deepseek",
            "degraded": False,
        }

    def _retrieve(self, question: str, top_k: int = 3) -> List[Dict]:
        if not self.documents:
            return []
        q_vec = self.vectorizer.transform([question])
        scores = cosine_similarity(q_vec, self.vectors).flatten()
        top_idx = scores.argsort()[-top_k:][::-1]
        return [
            {**self.documents[i], "score": float(scores[i])}
            for i in top_idx if scores[i] > 0
        ]

    def _retrieval_only_answer(self, sources: List[Dict]) -> str:
        if not sources:
            return "知识库中未找到相关问题，请尝试其他表述。"
        parts = [s["content"][:200] for s in sources]
        return "（检索模式）根据知识库找到以下相关内容：\n\n" + "\n\n".join(parts)

    def _call_llm(self, question: str, context: str) -> str:
        prompt = (
            "你是四川高考志愿填报政策助手。请仅根据以下知识库内容回答用户问题，"
            "不要编造知识库之外的信息。\n\n"
            f"知识库：\n{context}\n\n"
            f"问题：{question}"
        )
        try:
            resp = httpx.post(
                os.getenv("DEEPSEEK_BASE_URL", "https://api.deepseek.com/v1") + "/chat/completions",
                headers={"Authorization": f"Bearer {os.getenv('DEEPSEEK_API_KEY')}"},
                json={
                    "model": os.getenv("DEEPSEEK_MODEL", "deepseek-chat"),
                    "messages": [{"role": "user", "content": prompt}],
                    "temperature": 0,
                },
                timeout=30,
            )
            resp.raise_for_status()
            return resp.json()["choices"][0]["message"]["content"]
        except Exception:
            return self._retrieval_only_answer(self._retrieve(question))
