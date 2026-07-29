package cn.sunline.cls.own.batch.datamigrate.delegator.req;

/**
 * <pre>
 * hive2oss请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/4
 */
public class HiveToOssReq {

    /**
     * hive数据库名
     */
    private String hiveDatabaseName;
    /**
     * hive表名
     */
    private String hiveFullName;
    private String bucketName;
    private String regionName;
    private String hiveInstance;

    public String getHiveDatabaseName() {
        return hiveDatabaseName;
    }

    public void setHiveDatabaseName(String hiveDatabaseName) {
        this.hiveDatabaseName = hiveDatabaseName;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public String getHiveInstance() {
        return hiveInstance;
    }

    public void setHiveInstance(String hiveInstance) {
        this.hiveInstance = hiveInstance;
    }

    public String getHiveFullName() {
        return hiveFullName;
    }

    public void setHiveFullName(String hiveFullName) {
        this.hiveFullName = hiveFullName;
    }
}
