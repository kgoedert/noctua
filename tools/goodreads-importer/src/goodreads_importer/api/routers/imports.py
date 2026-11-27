import io
from typing import Annotated, TextIO

from fastapi import APIRouter, Depends, File, HTTPException, UploadFile

from goodreads_importer.api.dependencies import get_http_bearer_token
from goodreads_importer.exceptions import InvalidGoodreadsFileError
from goodreads_importer.models.import_result import GoodreadsImportResult
from goodreads_importer.parsers.parser import import_goodreads_file

router = APIRouter(dependencies=[Depends(get_http_bearer_token)])


@router.post("/import-goodreads-data", response_model=GoodreadsImportResult)
def import_goodreads_data(
    goodreads_file: Annotated[UploadFile, File()],
) -> GoodreadsImportResult:

    text: TextIO = io.TextIOWrapper(goodreads_file.file, encoding="utf-8", newline="")
    try:
        result: GoodreadsImportResult = import_goodreads_file(text)
    except UnicodeDecodeError:
        raise HTTPException(
            status_code=400, detail="The uploaded file must be encoded in UTF-8."
        )
    except InvalidGoodreadsFileError:
        raise HTTPException(
            status_code=400,
            detail="The uploaded file is not a valid Goodreads CSV export. Required headers: 'Book Id' and 'Title'.",
        )
    finally:
        text.detach()

    return result
