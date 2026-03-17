package com.myblog.common.handler;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.BinaryWebSocketHandler;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class FileUploadWebSocketHandler extends BinaryWebSocketHandler {

    // 记录上传状态，Key=文件hash, value=分片索引
    private static final Map<String, Set<Integer>> UPLOAD_STATUS = new ConcurrentHashMap<>();
    // Key=文件hash, value=文件信息
    private static final Map<String, FileUploadInfo> FILE_INFO_MAP = new ConcurrentHashMap<>();
    @Value("${blog.file.chunk-size}")
    private long chunk_size =  5 * 1024 * 1024;
    // 分片存储目录
    @Value("${blog.file.temp-path}")
    private String temp_dir;
    @Value("${blog.file.root-path}")
    private String final_dir;

    @PostConstruct
    public void init() {
        File tempDir = new File(temp_dir);
        File finalDir = new File(final_dir);
        if (!tempDir.exists()) tempDir.mkdirs();
        if (!finalDir.exists()) finalDir.mkdirs();
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();
        JSONObject jsonObject = JSON.parseObject(payload);
        System.out.println(jsonObject);
        if (jsonObject != null) {
            if (jsonObject.containsKey("preCheck")) {
                try {
                    handlePreCheck(session, payload);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else if (jsonObject.containsKey("cancelUpload")) {
                try {
                    handleCancelUpload(session, payload);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

    }

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) throws IOException {
        byte[] data = message.getPayload().array();
        if (data.length < 36) {
            log.error("收到无效的二进制数据");
            return;
        }
        
        // 解析文件hash（前32字节）
        String hash = new String(Arrays.copyOfRange(data, 0, 32), StandardCharsets.UTF_8);
        // 分片索引（第32到36字节）
        int chunkIndex = ByteBuffer.wrap(Arrays.copyOfRange(data, 32, 36)).getInt();
        // 分片数据（第36字节到末尾）
        byte[] chunkData = Arrays.copyOfRange(data, 36, data.length);

        FileUploadInfo info = FILE_INFO_MAP.get(hash);
        if (info == null) {
            log.error("未找到文件 {} 的预检信息", hash);
            session.sendMessage(new TextMessage("{\"code\":500,\"msg\":\"未找到文件预检信息\"}"));
            return;
        }

        Path tempChunkPath = Paths.get(temp_dir, info.hash + "_" + chunkIndex);
        try (FileOutputStream fos = new FileOutputStream(tempChunkPath.toFile())) {
            fos.write(chunkData);
            fos.flush();

            log.info("{} : {} 写入成功", chunkIndex, info.hash);
            UPLOAD_STATUS.get(info.hash).add(chunkIndex);
            session.sendMessage(new TextMessage(String.format(
                    "{\"code\":200,\"msg\":\"分片%d上传成功\",\"chunkIndex\":%d,\"progress\":%.2f}",
                    chunkIndex,
                    chunkIndex,
                    (double) UPLOAD_STATUS.get(info.hash).size() / info.totalChunks * 100
            )));
        } catch (Exception e) {
            info.retryCount++;
            if (info.retryCount <= info.maxRetry) {
                session.sendMessage(new TextMessage(String.format(
                        "{\"code\":500,\"msg\":\"分片%d上传失败，准备重传（第%d次）\",\"chunkIndex\":%d}",
                        chunkIndex,
                        info.retryCount,
                        chunkIndex
                )));
            } else {
                session.sendMessage(new TextMessage(String.format(
                        "{\"code\":500,\"msg\":\"分片%d上传失败，超过最大重试次数\",\"chunkIndex\":%d}",
                        chunkIndex,
                        info.retryCount,
                        chunkIndex
                )));
                FILE_INFO_MAP.remove(hash);
            }
            return;
        }

        // 检查是否上传完毕（移出try块，确保当前分片文件流已关闭）
        try {
            if (UPLOAD_STATUS.get(info.hash).size() == info.totalChunks) {
                mergeChunks(info);
                UPLOAD_STATUS.remove(info.hash);
                FILE_INFO_MAP.remove(hash);
                session.sendMessage(new TextMessage(String.format(
                        "{\"code\":200,\"msg\":\"文件上传完成\",\"filePath\":\"%s\",\"fileHash\":\"%s\"}",
                        Paths.get(final_dir, info.hash + "." + info.fileExt).toString().replace("\\", "/"),
                        info.hash
                )));
            }
        } catch (Exception e) {
            log.error("文件合并失败", e);
            session.sendMessage(new TextMessage(String.format(
                    "{\"code\":500,\"msg\":\"文件合并失败：%s\"}",
                    e.getMessage()
            )));
        }
    }

    // 断点续传
    protected void handlePreCheck(WebSocketSession session, String payload) throws Exception {
        JSONObject jsonObject = JSON.parseObject(payload);
        String hash = jsonObject.getString("fileHash");
        String name = jsonObject.getString("fileName");
        long size = jsonObject.getLong("fileSize");
        String fileExt = jsonObject.getString("fileExt");

        int totalChunks = (int) Math.ceil((double) size / chunk_size);
        // 初始化上传状态
        UPLOAD_STATUS.putIfAbsent(hash, ConcurrentHashMap.newKeySet());
        // 记录信息
        FileUploadInfo info = new FileUploadInfo();
        info.hash = hash;
        info.name = name;
        info.size = size;
        info.totalChunks = totalChunks;
        info.fileExt = fileExt;
        FILE_INFO_MAP.put(hash, info);

        Set<Integer> uploadedChunks = UPLOAD_STATUS.get(hash);
        session.sendMessage(new TextMessage(String.format(
                "{\"code\":200,\"msg\":\"预检成功\",\"fileHash\":\"%s\",\"totalChunks\":%d,\"uploadedChunks\":%s}",
                hash,
                totalChunks,
                uploadedChunks.toString().replace(" ", "")
        )));
    }

    // 文件合并
    private synchronized void mergeChunks(FileUploadInfo info) throws Exception {
        File finalFile = Paths.get(final_dir, info.hash + "." + info.fileExt).toFile();
        try (FileOutputStream fos = new FileOutputStream(finalFile)) {
            for (int i = 0; i < info.totalChunks; i++) {
                File chunkFile = Paths.get(temp_dir, info.hash + "_" + i).toFile();
                // 确保文件存在
                if (chunkFile.exists()) {
                    fos.write(FileUtils.readFileToByteArray(chunkFile));
                    fos.flush();
                    log.info("文件: {} 合并完成", chunkFile.getName());

                    // 尝试删除临时文件
                    boolean rs = chunkFile.delete();
                    if (!rs) {
                        // 如果删除失败，尝试进行垃圾回收后再次删除（有时文件句柄释放有延迟）
                        System.gc();
                        Thread.sleep(100);
                        rs = chunkFile.delete();
                        if (!rs) {
                            log.error("临时文件:{} 删除失败，可能被占用", chunkFile.getName());
                            // 可以在这里加入一个待删除队列，或者忽略
                        }
                    }
                } else {
                    log.warn("分片文件不存在: {}", chunkFile.getAbsolutePath());
                }
            }
        }
        String actualHash = DigestUtils.md5Hex(new FileInputStream(finalFile));
        if (!actualHash.equals(info.hash)) {
            // 如果校验失败，删除合并后的错误文件
            boolean rs = finalFile.delete();
            if (!rs) {
                log.info("{} 删除失败", finalFile.getName());
            }
            try {
                throw new RuntimeException("文件合并后Hash不匹配");
            } catch (RuntimeException e) {
                log.error("{}", e.getMessage());
            }
        }
    }

    private void handleCancelUpload(WebSocketSession session, String payload) throws Exception {
        JSONObject jsonObject = JSON.parseObject(payload);
        String hash = jsonObject.getString("fileHash");
        File tempDir = new File(temp_dir);
        if (tempDir.exists()) {
            for (File file : Objects.requireNonNull(tempDir.listFiles())) {
                if (file.getName().startsWith(hash + "_")) {
                    boolean rs =  file.delete();
                    if(!rs) {
                        log.error("文件: {} 删除失败",  file.getName());
                    }
                }
            }
        }
        UPLOAD_STATUS.remove(hash);
        FILE_INFO_MAP.remove(hash);
        session.sendMessage(new TextMessage("{\"code\":200,\"msg\":\"上传已取消，临时文件已清理\"}"));
    }

    static class FileUploadInfo {
        String hash;
        String name;
        long size; // 文件大小
        int totalChunks; // 总分片
        String fileExt; // 文件扩展名
        int retryCount = 0; // 当前分片重试次数
        int maxRetry = 3; // 最大重试次数
    }

}
