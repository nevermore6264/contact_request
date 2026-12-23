package com.contracttool.service;

import java.nio.file.Path;

public class RowKeepCheck {
    public static void main(String[] args) throws Exception {
        WordExportService.keepRowsOnDisk(Path.of(args[0]));
        System.out.println("ROWS_KEPT");
    }
}
