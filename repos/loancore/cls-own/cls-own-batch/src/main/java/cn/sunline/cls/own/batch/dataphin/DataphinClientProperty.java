package cn.sunline.cls.own.batch.dataphin;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 属性配置
 * @author moruihai
 */
@Data
@ConfigurationProperties(prefix= DataphinClientProperty.PREFIX)
public class DataphinClientProperty {

    public static final String PREFIX = "caijiajia.loancore.dataphin.client";

    private String regionId;

    private String endpoint;

    private String accessKey;

    private String secretKey;

    private boolean autoRetry;

    private Integer maxRetryCounts;

    public String getRegionId() {
        return regionId;
    }

    public void setRegionId(String regionId) {
        this.regionId = regionId;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public boolean isAutoRetry() {
        return autoRetry;
    }

    public void setAutoRetry(boolean autoRetry) {
        this.autoRetry = autoRetry;
    }

    public Integer getMaxRetryCounts() {
        return maxRetryCounts;
    }

    public void setMaxRetryCounts(Integer maxRetryCounts) {
        this.maxRetryCounts = maxRetryCounts;
    }
}
