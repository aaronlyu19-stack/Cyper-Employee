package cn.caijiajia.loancore.loancorebatch.datamigrate.enums;

import lombok.Getter;

/**
 * <pre>
 * 数据迁移上下文对象中保存的key
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/13
 */
@Getter
public enum DataMigrateContextKey {

    /**
     * 数据迁移任务key
     */
    DATA_MIGRATE_TASK("dataMigrateTask"),
    /**
     * s3文件key
     */
    FILES("files"),
    /**
     * 并发线程数key
     */
    THREAD_NUM("nThread"),
    /**
     * 本次执行批次号
     */
    BATCH_NO("batchNo")

    ;

    private String code;

    DataMigrateContextKey(String code) {
        this.code = code;
    }

}
