package cn.caijiajia.channelcoreapi.common.datamigrate.bo;


/**
 * <pre>
 * 数据迁移任务入参
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/6
 */
public class ClsDataMigrateExternalData {
    /**
     * 数据源
     */
    private String dataSource;

    public String getPartition() {
        return partition;
    }

    public void setPartition(String partition) {
        this.partition = partition;
    }

    /**
     * 数据库名
     */
    private String databaseName;
    /**
     * 数据表名
     */
    private String tableName;

    /**
     * 数据表分区
     */
    private String partition;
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
     * 渠道
     */
    private String channel;
    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getFields() {
        return fields;
    }

    public void setFields(String fields) {
        this.fields = fields;
    }

    /**
     * 获取并发线程数
     * @return Integer
     */
    public Integer getnThread() {
        return nThread;
    }

    /**
     * 设置并发线程数
     * @param nThread nThread
     */
    public void setnThread(Integer nThread) {
        this.nThread = nThread;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }
}
