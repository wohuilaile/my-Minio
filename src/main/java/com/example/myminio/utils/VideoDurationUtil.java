package com.example.myminio.utils;

import org.mp4parser.IsoFile;

import java.io.IOException;

/**
 * @author huiting.sun
 * @date 2025/8/11  15:09
 **/
public class VideoDurationUtil {
    public static double getMp4DurationSeconds(String filePath) throws IOException {
        try (IsoFile isoFile = new IsoFile(filePath)) {
            long duration = isoFile.getMovieBox().getMovieHeaderBox().getDuration();
            long timescale = isoFile.getMovieBox().getMovieHeaderBox().getTimescale();
            return (double) duration / timescale;
        }
    }
}
