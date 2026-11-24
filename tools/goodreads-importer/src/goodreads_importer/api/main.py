from fastapi import FastAPI

from goodreads_importer.api.routers.imports import router as imports_router

app = FastAPI()

app.include_router(imports_router)
