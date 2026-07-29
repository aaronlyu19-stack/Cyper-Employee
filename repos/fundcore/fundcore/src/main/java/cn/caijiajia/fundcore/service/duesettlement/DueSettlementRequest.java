package cn.caijiajia.fundcore.service.duesettlement;

import java.util.Date;

/**
 * @author zengxiaojie
 */
public class DueSettlementRequest {

    /**
     * 资方列表
     */
    private String bank;

    /**
     * 上传路径
     */
    private String ossPath;

    /**
     * 桶名
     */
    private String bucketName;

    /**
     * 执行日期，默认当前日
     */
    private String execDate;

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getOssPath() {
        return ossPath;
    }

    public void setOssPath(String ossPath) {
        this.ossPath = ossPath;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getExecDate() {
        return execDate;
    }

    public void setExecDate(String execDate) {
        this.execDate = execDate;
    }
}
