package com.example.myminio.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;



/**
 * @author wuan
 * @date 2025/8/11  15:44
 **/
@Component
@ConfigurationProperties(prefix = "file")
public class FileProperties {
    /** 上传目录 */
    private String uploadDir;

    /** 每页大小 */
    private int pageSize;

    /** 排序方式 */
    private String sortOrder;

    // Getter 和 Setter
    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }
}
