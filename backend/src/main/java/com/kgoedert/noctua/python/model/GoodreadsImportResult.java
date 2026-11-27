package com.kgoedert.noctua.python.model;

import java.util.List;

public record GoodreadsImportResult(List<GoodreadsBook> books, Integer totalRecords, Integer importedRecords,
                Integer rejectedRecords, List<ImportRecordError> errors) {

}