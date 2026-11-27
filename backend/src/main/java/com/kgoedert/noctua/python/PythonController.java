package com.kgoedert.noctua.python;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kgoedert.noctua.imports.GoodreadsImportService;

@RestController
public class PythonController {

    private GoodreadsImportService goodreadsImportService;

    public PythonController(GoodreadsImportService goodreadsImportService) {
        this.goodreadsImportService = goodreadsImportService;
    }

    @PostMapping("/import-goodreads-data")
    public void importGoodreadsData(@RequestPart("file") MultipartFile data) {
        this.goodreadsImportService.importGoodreadsData(data);
    }

}
