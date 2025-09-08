from fastapi import FastAPI, UploadFile, File, Form
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer
import faiss, os, io, pickle
from pypdf import PdfReader
import pandas as pd

app = FastAPI()
model = SentenceTransformer('sentence-transformers/all-MiniLM-L6-v2')
STORAGE_DIR = os.environ.get('STORAGE_DIR','storage')
os.makedirs(STORAGE_DIR, exist_ok=True)

class SearchReq(BaseModel):
    namespace: str
    query: str
    top_k: int = 5

@app.get('/health')
async def health():
    return {'status':'ok'}

def chunk_text(text, chunk_size=800, overlap=150):
    tokens = text.split()
    chunks = []
    i = 0
    while i < len(tokens):
        window = tokens[i:i+chunk_size]
        chunks.append(' '.join(window))
        i += max(1, chunk_size - overlap)
    return chunks

@app.post('/parse-and-store')
async def parse_and_store(namespace: str = Form(...), file: UploadFile = File(...)):
    content = await file.read()
    name = (file.filename or '').lower()
    text = ''
    if name.endswith('.pdf'):
        reader = PdfReader(io.BytesIO(content))
        for p in reader.pages:
            text += p.extract_text() or ''
    elif name.endswith('.csv'):
        df = pd.read_csv(io.BytesIO(content))
        text = df.to_string(index=False)
    else:
        try:
            text = content.decode('utf-8', errors='ignore')
        except:
            text = ''

    if not text.strip():
        return {'ok': False, 'msg': 'No text extracted'}

    chunks = chunk_text(text)
    embeddings = model.encode(chunks, convert_to_numpy=True, normalize_embeddings=True)

    ns_dir = os.path.join(STORAGE_DIR, namespace)
    os.makedirs(ns_dir, exist_ok=True)
    index_path = os.path.join(ns_dir, 'index.faiss')
    meta_path = os.path.join(ns_dir, 'meta.pkl')

    if os.path.exists(index_path) and os.path.exists(meta_path):
        index = faiss.read_index(index_path)
        with open(meta_path,'rb') as f:
            meta = pickle.load(f)
    else:
        index = faiss.IndexFlatIP(embeddings.shape[1])
        meta = []

    start_id = len(meta)
    index.add(embeddings)
    for i, chunk in enumerate(chunks):
        meta.append({'id': start_id + i, 'text': chunk, 'source_name': file.filename})

    faiss.write_index(index, index_path)
    with open(meta_path,'wb') as f:
        pickle.dump(meta, f)

    return {'ok': True, 'chunks': len(chunks)}

@app.post('/search')
async def search(req: SearchReq):
    ns_dir = os.path.join(STORAGE_DIR, req.namespace)
    index_path = os.path.join(ns_dir, 'index.faiss')
    meta_path = os.path.join(ns_dir, 'meta.pkl')
    if not (os.path.exists(index_path) and os.path.exists(meta_path)):
        return {'ok': False, 'msg': 'not found', 'hits': []}
    index = faiss.read_index(index_path)
    with open(meta_path,'rb') as f:
        meta = pickle.load(f)
    q_emb = model.encode([req.query], convert_to_numpy=True, normalize_embeddings=True)
    D, I = index.search(q_emb, req.top_k)
    hits = []
    for score, idx in zip(D[0].tolist(), I[0].tolist()):
        if idx == -1: continue
        m = meta[idx]
        hits.append({'score': float(score), 'text': m['text'], 'source_name': m.get('source_name',''), 'id': m['id']})
    return {'ok': True, 'hits': hits}