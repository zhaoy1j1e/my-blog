package com.myblog.service;

import com.myblog.bo.MediaBO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.util.UUID;

public interface FileDownloadService {

    void handleFileDownload(UUID mediaId, HttpServletRequest request, HttpServletResponse response);

    // 权限校验
    void checkDownloadPermission(UUID mediaId);

    MediaBO getAndValidateFileInfo(UUID mediaId);

    long[] parseAndValidateRange(HttpServletRequest request, long fileTotalSize);

    byte[] getFileChunk(MediaBO bo, File file, long start, long end);

    // 设置响应头
    void setDownloadResponseHeader(MediaBO bo, HttpServletResponse response, long start, long end, long fileTotalSize, int chunkSize);
}
