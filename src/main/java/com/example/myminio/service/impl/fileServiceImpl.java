package com.example.myminio.service.impl;

import com.example.myminio.config.MinioConfig;
import com.example.myminio.service.IFileService;
import com.example.myminio.utils.VideoDurationUtil;
import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import io.minio.messages.Item;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wuan
 * @date 2025/8/11  14:27
 **/
@Service
@RequiredArgsConstructor
public class fileServiceImpl implements IFileService {

    @Autowired
    private MinioClient minioClient;
    @Value("${minio.bucketName}")
    private String bucketName;

    @Override
    public Map<String, Object> uploadFile(MultipartFile file) throws IOException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        // 创建临时文件
        File tempFile = File.createTempFile("upload-", "." + FilenameUtils.getExtension(file.getOriginalFilename()));
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(file.getBytes());
        }

        // 上传文件到MinIO
        String objectName = file.getOriginalFilename();
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType())
                .build());

        // 文件大小 KB
        long sizeKB = file.getSize() / 1024;

        // 视频时长 秒，默认0
        double durationSeconds = 0;
        if (file.getContentType() != null && file.getContentType().startsWith("video")) {
            // 只处理 mp4 格式，如果需要其他格式，需要用其他库
            durationSeconds = VideoDurationUtil.getMp4DurationSeconds(tempFile.getAbsolutePath());
        }

        // 生成带签名的下载链接，有效期1小时
        String signedUrl = minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucketName)
                        .object(objectName)
                        .expiry((int) Duration.ofHours(1).toSeconds())
                        .build()
        );

        // 删除临时文件
        tempFile.delete();

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("fileName", objectName);
        result.put("sizeKB", sizeKB);
        result.put("durationSeconds", durationSeconds);
        result.put("signedUrl", signedUrl);
        return result;
    }

    @Override
    public List<Map<String, Object>> listFiles() throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        Iterable<Result<Item>> results = minioClient.listObjects(
                ListObjectsArgs.builder().bucket(bucketName).build()
        );

        List<Map<String, Object>> files = new ArrayList<>();
        for (Result<Item> result : results) {
            Item item = result.get();
            Map<String, Object> fileInfo = new HashMap<>();
            fileInfo.put("fileName", item.objectName());
            fileInfo.put("size", item.size());
            fileInfo.put("lastModified", item.lastModified());

            String previewUrl = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucketName)
                            .object(item.objectName())
                            .method(Method.GET)
                            .expiry(60 * 30)
                            .build()
            );
            fileInfo.put("previewUrl", previewUrl);

            files.add(fileInfo);
        }
        return files;
    }
}
