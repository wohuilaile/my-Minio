package com.example.myminio.controller;

import com.example.myminio.model.VideoInfo;
import com.example.myminio.service.IVideoService;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author wuan
 * @date 2025/8/11  15:37
 **/
@RestController
@RequestMapping("/videos")
@RequiredArgsConstructor
public class VideoController {

    private final IVideoService videoService;

    private static final long CHUNK_SIZE = 1024 * 1024 * 30;
    /**
     * 分页查询视频列表
     */
    @GetMapping("/list")
    public ResponseEntity<List<String>> list(@RequestParam(defaultValue = "1") int page) {
        List<File> files = videoService.listFiles(page);
        List<String> fileNames = files.stream()
                .map(File::getName)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(fileNames);
    }
    /**
     * 预览视频（浏览器直接播放）
     */
    @GetMapping("/preview/{fileName:.+}")
    public ResponseEntity<?> preview(@PathVariable String fileName,
                                     @RequestHeader(value = "Range", required = false) String rangeHeader) {
        System.out.println("fileName: " + fileName);
        try {
            if (!videoService.exists(fileName)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("文件不存在");
            }

            long fileLength = getFileLength(fileName);
            long start = 0;
            long end = fileLength - 1;

            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                Pattern pattern = Pattern.compile("bytes=(\\d*)-(\\d*)");
                Matcher matcher = pattern.matcher(rangeHeader);
                if (matcher.find()) {
                    String startGroup = matcher.group(1);
                    String endGroup = matcher.group(2);

                    if (!startGroup.isEmpty()) {
                        start = Long.parseLong(startGroup);
                    }
                    if (!endGroup.isEmpty()) {
                        end = Long.parseLong(endGroup);
                    }
                    // 限制最大读取长度，防止内存过大
                    if (end - start + 1 > CHUNK_SIZE) {
                        end = start + CHUNK_SIZE - 1;
                    }
                }
            }

            long contentLength = end - start + 1;
            InputStreamResource resource = videoService.getVideoStream(fileName, start, contentLength);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaTypeFactory.getMediaType(fileName).orElse(MediaType.APPLICATION_OCTET_STREAM));
            headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength));
            headers.add(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileLength);
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + "\"");

            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                    .headers(headers)
                    .body(resource);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("读取视频失败：" + e.getMessage());
        }
    }
    @GetMapping("/test")
    public String test() {
        return "Hello VideoController!";
    }

    private long getFileLength(String fileName) throws Exception {
        // 这里利用 minioClient.statObject 获取文件大小
        return videoService.getClass().getDeclaredField("minioClient").get(videoService) instanceof MinioClient
                ? ((MinioClient)videoService.getClass().getDeclaredField("minioClient").get(videoService))
                .statObject(io.minio.StatObjectArgs.builder()
                        .bucket("videos")
                        .object(fileName)
                        .build()).size()
                : 0L;
    }
}
