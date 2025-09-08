# Full chatBoat stack (LLaMA2 default in Ollama)

Quickstart:
  docker compose up --build
  docker exec -it ollama ollama pull llama2

Notes:
- Ollama service is included but you must pull the model once inside the container.
- If building vector-python fails due to heavy dependencies, consider building on a machine with more RAM or pre-building wheels.