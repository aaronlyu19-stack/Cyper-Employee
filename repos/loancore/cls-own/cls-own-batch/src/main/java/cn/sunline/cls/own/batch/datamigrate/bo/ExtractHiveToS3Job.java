package cn.sunline.cls.own.batch.datamigrate.bo;

import java.util.Date;

/**
 * <pre>
 * hive2S3 任务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/4
 */
public class ExtractHiveToS3Job {

    private String id;
    private String jobName;
    private String hiveInstance;
    private String hiveDatabaseName;
    private String hiveFullName;
    private String regionName;
    private String bucketName;
    private String pathName;
    private Integer executeStatus;
    private Integer disabled;
    private String comment;
    private Date createdAt;
    private Date updatedAt;
    private String updatedBy;
    private String createdBy;
    private String delimiter = "\\t";
    private Long lineCount;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getHiveInstance() {
        return hiveInstance;
    }

    public void setHiveInstance(String hiveInstance) {
        this.hiveInstance = hiveInstance;
    }

    public String getHiveDatabaseName() {
        return hiveDatabaseName;
    }

    public void setHiveDatabaseName(String hiveDatabaseName) {
        this.hiveDatabaseName = hiveDatabaseName;
    }

    public String getHiveFullName() {
        return hiveFullName;
    }

    public void setHiveFullName(String hiveFullName) {
        this.hiveFullName = hiveFullName;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getPathName() {
        return pathName;
    }

    public void setPathName(String pathName) {
        this.pathName = pathName;
    }

    public Integer getExecuteStatus() {
        return executeStatus;
    }

    public void setExecuteStatus(Integer executeStatus) {
        this.executeStatus = executeStatus;
    }

    public Integer getDisabled() {
        return disabled;
    }

    public void setDisabled(Integer disabled) {
        this.disabled = disabled;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getDelimiter() {
        return delimiter;
    }

    public void setDelimiter(String delimiter) {
        this.delimiter = delimiter;
    }

    public Long getLineCount() {
        return lineCount;
    }

    public void setLineCount(Long lineCount) {
        this.lineCount = lineCount;
    }
}
