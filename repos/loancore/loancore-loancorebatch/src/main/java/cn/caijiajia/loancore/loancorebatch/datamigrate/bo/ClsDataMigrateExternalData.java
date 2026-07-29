package cn.caijiajia.loancore.loancorebatch.datamigrate.bo;


import lombok.*;

/**
 * <pre>
 * 数据迁移任务入参
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/6
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClsDataMigrateExternalData {
    /**
     * 数据源
     */
    private String dataSource;
    /**
     * 数据库名
     */
    private String databaseName;
    /**
     * 数据表名
     */
    private String tableName;
    /**
     * 数据表字段
     */
    private String fields;
    /**
     * 并发线程数
     */
    private Integer nThread;
    /**
     * 任务类型
     */
    private String taskType;
    /**
     * 本次oss数据分隔符，默认`,`
     */
    private String delimiter;
    /**
     * 本次执行批次号
     */
    private String batchNo;
}
