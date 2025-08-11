package com.example.myminio.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author wuan
 * @date 2025/8/11  15:36
 **/
@Data
public class VideoInfo {
    private String fileName; // 文件名
    private String fileUrl;  // 访问路径
    private long size;       // 文件大小（字节）
    private LocalDateTime uploadTime; // 上传时间

    public VideoInfo(String fileName, String fileUrl, long size, LocalDateTime uploadTime) {
        this.fileName = fileName;
        this.fileUrl = fileUrl;
        this.size = size;
        this.uploadTime = uploadTime;
    }
}
