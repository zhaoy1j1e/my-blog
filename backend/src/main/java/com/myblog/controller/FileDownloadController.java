package com.myblog.controller;

import com.myblog.common.constant.HttpStatusConstants;
import com.myblog.exception.FileDownloadException;
import com.myblog.service.FileDownloadService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@RestController
@RequestMapping("/blog/media")
public class FileDownloadController {

    @Resource
    @Qualifier("downloadExecutor")
    private Executor downloaderExecutor;

    @Resource
    private FileDownloadService downloadService;

    @GetMapping("/download/{mediaId}")
    public CompletableFuture<Void> downloadFile(@PathVariable UUID mediaId,
                                                HttpServletRequest request,
                                                HttpServletResponse response
    ) {
        return CompletableFuture.runAsync(() -> {
            try {
                downloadService.handleFileDownload(mediaId, request, response);
            } catch (FileDownloadException e) {
                try {
                    response.sendError(e.getStatusCode(), e.getMessage());
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            } catch (RuntimeException e) {
                try {
                    response.sendError(HttpStatusConstants.STATUS_SERVICE_UNAVAILABLE, e.getMessage());
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            } catch (Exception e) {
                try {
                    response.sendError(HttpStatusConstants.STATUS_INTERNAL_SERVER_ERROR, "文件下载失败: " + e.getMessage());
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });
    }
}
