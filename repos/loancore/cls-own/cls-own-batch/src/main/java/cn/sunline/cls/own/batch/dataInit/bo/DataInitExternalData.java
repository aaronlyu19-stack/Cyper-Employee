package cn.sunline.cls.own.batch.dataInit.bo;


/**
 * <pre>
 * 数据迁移任务入参
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/6
 */
public class DataInitExternalData {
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
     * 处理service
     */
    private String dealWithImpl;

    /**
     * 任务类型
     */
    private String taskType;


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

    public Integer getnThread() {
        return nThread;
    }

    public void setnThread(Integer nThread) {
        this.nThread = nThread;
    }

    public String getDealWithImpl() {
        return dealWithImpl;
    }

    public void setDealWithImpl(String dealWithImpl) {
        this.dealWithImpl = dealWithImpl;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }
}
