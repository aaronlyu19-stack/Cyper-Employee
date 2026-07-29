package cn.sunline.cls.base.facility.bo;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/3/4 6:04 PM
 */
public class SystemCacheGrayConfig {

    private SystemStatusGrayType grayType;

    /**
     * redis超时时间，单位：分钟
     */
    private Integer timeout = 23 * 60;
    /**
     * 查询缓存时间范围，单位：小时
     */
    private String hourRange = "2,23";

    public Integer getTimeout() {
        return timeout;
    }

    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }

    public SystemStatusGrayType getGrayType() {
        return grayType;
    }

    public void setGrayType(SystemStatusGrayType grayType) {
        this.grayType = grayType;
    }

    public String getHourRange() {
        return hourRange;
    }

    public void setHourRange(String hourRange) {
        this.hourRange = hourRange;
    }

    /**
     * 读取灰度控制
     * SINGLE：单读redis，为空时读取db
     * DOUBLE：同时读取redis和db，以db为准，redis不为空且与bd不一致时日志告警
     */
    public enum SystemStatusGrayType{
        SINGLE,
        DOUBLE
    }

}
