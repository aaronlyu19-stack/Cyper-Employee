package cn.caijiajia.channelcore.dal.mybatis.model;

import java.util.Date;

public class ReconFileConfig {
    private Long id;

    private String channel;

    private String fileType;

    private String fileName;

    private String filePreFix;

    private String uploadType;

    private String userName;

    private String userPws;

    private String url;

    private Integer port;

    private String fileDirectory;

    private String innerFileAdress;

    private String innerOssBucketName;

    private Date createdAt;

    private String createBy;

    private Date updatedAt;

    private String updateBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePreFix() {
        return filePreFix;
    }

    public void setFilePreFix(String filePreFix) {
        this.filePreFix = filePreFix;
    }

    public String getUploadType() {
        return uploadType;
    }

    public void setUploadType(String uploadType) {
        this.uploadType = uploadType;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPws() {
        return userPws;
    }

    public void setUserPws(String userPws) {
        this.userPws = userPws;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getFileDirectory() {
        return fileDirectory;
    }

    public void setFileDirectory(String fileDirectory) {
        this.fileDirectory = fileDirectory;
    }

    public String getInnerFileAdress() {
        return innerFileAdress;
    }

    public void setInnerFileAdress(String innerFileAdress) {
        this.innerFileAdress = innerFileAdress;
    }

    public String getInnerOssBucketName() {
        return innerOssBucketName;
    }

    public void setInnerOssBucketName(String innerOssBucketName) {
        this.innerOssBucketName = innerOssBucketName;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }
}