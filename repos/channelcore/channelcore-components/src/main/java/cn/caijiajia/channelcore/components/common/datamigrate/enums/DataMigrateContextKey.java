package cn.caijiajia.channelcore.components.common.datamigrate.enums;

/**
 * <pre>
 * 数据迁移上下文对象中保存的key
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/13
 */
public enum DataMigrateContextKey {

    /**
     * 数据迁移任务key
     */
    DATA_MIGRATE_TASK("dataMigrateTask"),
    /**
     * s3文件key
     */
    S3_FILES("s3Files"),
    /**
     * 并发线程数key
     */
    THREAD_NUM("nThread")

    ;

    private String code;

    DataMigrateContextKey(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
