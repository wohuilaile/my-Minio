package com.example.myminio.service;

import com.example.myminio.model.VideoInfo;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * @author huiting.sun
 * @date 2025/8/11  15:39
 **/
@Service
public interface IVideoService {
    List<File> listFiles(int page);

    InputStreamResource getVideoStream(String objectName, long offset, Long length) throws Exception;
    Boolean exists(String objectName) throws Exception;

}
