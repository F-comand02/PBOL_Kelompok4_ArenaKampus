package com.arenakampus.util;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface Exportable<T> {

    void exportToCsv(List<T> data, File targetFile) throws IOException;

    void exportToTxt(List<T> data, String ringkasanHeader, File targetFile) throws IOException;
}
