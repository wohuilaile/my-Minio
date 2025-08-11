package com.example.myminio.service.impl;

import com.example.myminio.config.FileProperties;
import com.example.myminio.config.MinioConfig;
import com.example.myminio.model.VideoInfo;
import com.example.myminio.service.IVideoService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


import okhttp3.Credentials;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;

/**
 * @author wuan
 * @date 2025/8/11  15:40
 **/
@RequiredArgsConstructor
@Service
public class videoServiceImpl implements IVideoService {

    public final FileProperties fileProperties;

    public final MinioConfig minioConfig;

    public final MinioClient minioClient;


    @Override
    public List<File> listFiles(int page) {
        File dir = new File(fileProperties.getUploadDir());
        if (!dir.exists() || !dir.isDirectory()) {
            throw new RuntimeException("上传目录不存在: " + dir.getAbsolutePath());
        }

        File[] files = dir.listFiles((f, name) -> name.endsWith(".mp4") || name.endsWith(".avi") || name.endsWith(".mov"));
        if (files == null) {
            return List.of();
        }

        // 排序
        Comparator<File> comparator = Comparator.comparingLong(File::lastModified);
        if ("desc".equalsIgnoreCase(fileProperties.getSortOrder())) {
            comparator = comparator.reversed();
        }

        List<File> sorted = Arrays.stream(files)
                .sorted(comparator)
                .collect(Collectors.toList());

        // 分页
        int start = (page - 1) * fileProperties.getPageSize();
        int end = Math.min(start + fileProperties.getPageSize(), sorted.size());
        if (start >= sorted.size()) {
            return List.of();
        }
        return sorted.subList(start, end);
    }

    @Override
    public InputStreamResource getVideoStream(String objectName, long offset, Long length) throws Exception {
        GetObjectArgs.Builder builder = GetObjectArgs.builder()
                .bucket(minioConfig.getBucketName())
                .object(objectName)
                .offset(offset);
        if (length != null) {
            builder.length(length);
        }
        InputStream stream = minioClient.getObject(builder.build());
        return new InputStreamResource(stream);
    }

    @Override
    public Boolean exists(String objectName) {
        try {
            minioClient.statObject(io.minio.StatObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
