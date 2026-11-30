package com.arenakampus.util;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Interface kontrak ekspor data laporan ke file eksternal (Pertemuan 06: Interface).
 */
public interface Exportable<T> {

    void exportToCsv(List<T> data, File targetFile) throws IOException;

    void exportToTxt(List<T> data, String ringkasanHeader, File targetFile) throws IOException;
}
