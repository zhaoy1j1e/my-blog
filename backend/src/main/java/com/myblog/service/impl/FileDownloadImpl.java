package com.myblog.service.impl;

import com.myblog.bo.MediaBO;
import com.myblog.common.constant.HttpHeaderConstants;
import com.myblog.common.constant.HttpStatusConstants;
import com.myblog.common.utils.RedisChunkCacheUtil;
import com.myblog.exception.FileDownloadException;
import com.myblog.mapper.ArticleMediaMapper;
import com.myblog.service.FileDownloadService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
@Service
public class FileDownloadImpl implements FileDownloadService {

    @Value("${blog.file.root-path}")
    private String fileRootPath;
    @Value("${blog.file.chunk-size}")
    private long chunkSize;

    @Resource
    private RedisChunkCacheUtil redisChunkCacheUtil;
    @Resource
    private ArticleMediaMapper mediaMapper;

    @Override
    public void handleFileDownload(UUID mediaId, HttpServletRequest request, HttpServletResponse response) {
        checkDownloadPermission(mediaId);
        MediaBO bo = getAndValidateFileInfo(mediaId);
        File file = null;
        try {
            file = getAndValidateFile(bo);
        } catch (Exception e) {
            log.error("磁盘读取文件信息失败: {}", e.getMessage());
        }
        long fileTotalSize = 0;
        if (file != null) {
            fileTotalSize = file.length();
        }
        long[] range = parseAndValidateRange(request, fileTotalSize);
        long start = range[0];
        long end = range[1];
        byte[] chunkBytes = getFileChunk(bo, file, start, end);
        setDownloadResponseHeader(bo, response, start, end, fileTotalSize, chunkBytes.length);
        try {
            response.getOutputStream().write(chunkBytes);
            response.getOutputStream().flush();
        } catch (IOException e) {
            log.error("Stream错误: {}", e.getMessage());
        }
    }

    @Override
    public void checkDownloadPermission(UUID mediaId) {
        boolean hasPermission = true;
    }

    @Override
    public MediaBO getAndValidateFileInfo(UUID mediaId) {
        MediaBO bo = mediaMapper.getMediaBO(mediaId.toString());
        if (bo == null) {
            throw new FileDownloadException("文件不存在", HttpStatusConstants.STATUS_NOT_FOUND);
        }
        return bo;
    }

    private File getAndValidateFile(MediaBO bo) throws Exception {
        String filePath = bo.getPath();
        File file = new File(fileRootPath + filePath);
        String canonicalRootPath = new File(fileRootPath).getCanonicalPath() + File.separator;
        String canonicalFilePath = file.getCanonicalPath();
        if (!canonicalFilePath.startsWith(canonicalRootPath) || !file.exists() || !file.isFile()) {
            throw new FileDownloadException("文件路径不合法或文件不存在", HttpStatusConstants.STATUS_NOT_FOUND);
        }
        return file;
    }

    @Override
    public long[] parseAndValidateRange(HttpServletRequest request, long fileTotalSize) {
        long start = 0;
        long end = fileTotalSize - 1;
        String rangeHeader = request.getHeader("Range");

        if (StringUtils.isNotBlank(rangeHeader) && rangeHeader.startsWith("bytes=")) {
            String[] rangeParts = rangeHeader.substring(6).split("-");
            try {
                start = Long.parseLong(rangeParts[0]);
                end = Math.min(start + chunkSize - 1, fileTotalSize - 1);
            } catch (NumberFormatException e) {
                throw new FileDownloadException("分片范围格式错误", HttpStatusConstants.STATUS_BAD_REQUEST);
            }
            if (start < 0 || start >= fileTotalSize || end >= fileTotalSize) {
                throw new FileDownloadException("分片范围超出文件大小", HttpStatusConstants.STATUS_REQUESTED_RANGE_NOT_SATISFIABLE);
            }
        }
        return new long[]{start, end};
    }

    @Override
    public byte[] getFileChunk(MediaBO bo, File file, long start, long end) {
        String fileHash = bo.getHash();
        String cacheKey = redisChunkCacheUtil.generateCacheKey(fileHash, start, end);
        byte[] chunkBytes;

        if (redisChunkCacheUtil.isChunkCached(cacheKey)) {
            chunkBytes = redisChunkCacheUtil.getChunkFromCache(cacheKey);
        } else {
            try {
                chunkBytes = readFileChunkFromDisk(file, start, end);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            redisChunkCacheUtil.setChunkToCache(cacheKey, chunkBytes);
        }
        return chunkBytes;
    }

    // 从磁盘读取
    private byte[] readFileChunkFromDisk(File file, long start, long end) throws Exception {
        long chunkSize = end - start + 1;
        byte[] chunkBytes = new byte[(int) chunkSize];
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            raf.seek(start);
            raf.readFully(chunkBytes);
        }
        return chunkBytes;
    }

    @Override
    public void setDownloadResponseHeader(MediaBO bo, HttpServletResponse response, long start, long end, long fileTotalSize, int chunkSize) {
        // 断点续传
        response.setStatus(HttpStatusConstants.STATUS_PARTIAL_CONTENT);
        response.setContentType(bo.getType());
        String encodedFileName = URLEncoder.encode(bo.getName(), StandardCharsets.UTF_8);
        response.setHeader(HttpHeaderConstants.HEADER_CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFileName + "\"");
        response.setHeader("Content-Length", String.valueOf(chunkSize));
        response.setHeader(HttpHeaderConstants.HEADER_CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileTotalSize);
        response.setHeader(HttpHeaderConstants.HEADER_ACCEPT_RANGES, HttpHeaderConstants.VALUE_ACCEPT_RANGES);
        response.setHeader(HttpHeaderConstants.HEADER_CACHE_CONTROL, HttpHeaderConstants.VALUE_CACHE_CONTROL);
    }
}
