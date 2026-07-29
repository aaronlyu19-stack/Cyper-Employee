package cn.sunline.cls.base.service.file.bo;

/**
 * <pre>
 * 从oss文件读取数据业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/13
 */
public class OssFileReadBO {

    /**
     * 文件桶名
     */
    private String bucketName;
    /**
     * 文件地址
     */
    private String filePath;
    /**
     * oss账户
     */
    private String ossAccount;
    /**
     * 列
     */
    private String fieldList;
    /**
     * 列分隔符
     */
    private String ossFileDelimiter;
    /**
     * 核心线程数据
     */
    private Integer nThread;
    /**
     * 最大并发线程数
     */
    private Integer maxWaitTaskCount;

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getOssAccount() {
        return ossAccount;
    }

    public void setOssAccount(String ossAccount) {
        this.ossAccount = ossAccount;
    }

    public String getFieldList() {
        return fieldList;
    }

    public void setFieldList(String fieldList) {
        this.fieldList = fieldList;
    }

    public String getOssFileDelimiter() {
        return ossFileDelimiter;
    }

    public void setOssFileDelimiter(String ossFileDelimiter) {
        this.ossFileDelimiter = ossFileDelimiter;
    }

    /**
     * 获取核心线程数据
     * @return 核心线程数据
     */
    public Integer getnThread() {
        return nThread;
    }

    /**
     * 设置核心线程数据
     * @param nThread 核心线程数据
     */
    public void setnThread(Integer nThread) {
        this.nThread = nThread;
    }

    public Integer getMaxWaitTaskCount() {
        return maxWaitTaskCount;
    }

    public void setMaxWaitTaskCount(Integer maxWaitTaskCount) {
        this.maxWaitTaskCount = maxWaitTaskCount;
    }

    @Override
    public String toString() {
        return "OssFileReadBO{" +
                "bucketName='" + bucketName + '\'' +
                ", filePath='" + filePath + '\'' +
                ", ossAccount='" + ossAccount + '\'' +
                ", fieldList='" + fieldList + '\'' +
                ", ossFileDelimiter='" + ossFileDelimiter + '\'' +
                ", nThread=" + nThread +
                ", maxWaitTaskCount=" + maxWaitTaskCount +
                '}';
    }
}
