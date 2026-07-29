package cn.sunline.cls.own.batch.dataclean.vo;


/**
 * <pre>
 * 数据清理任务扩展参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/5/29
 */
public class DataCleanExternalData {

    /**
     * 总分区数
     */
    private Integer shardingTotal = 1;
    /**
     * 当前分区
     */
    private Integer shardingItem = 0;
    /**
     * 每次异步处理线程数
     */
    private Integer nThread = 5;
    /**
     * 每次执行数据量
     */
    private Integer limit = 500;
    /**
     * 查询开始id下标
     */
    private Long idStart = 0L;
    /**
     * 查询id下标最大值
     */
    private Long idMax;
    /**
     * 查询范围偏移量
     */
    private Long offset = 100000L;
    /**
     * 数据保留时长(天数)
     */
    private Integer retentionDuration = 60;

    public Integer getShardingTotal() {
        return shardingTotal;
    }

    public void setShardingTotal(Integer shardingTotal) {
        this.shardingTotal = shardingTotal;
    }

    public Integer getShardingItem() {
        return shardingItem;
    }

    public void setShardingItem(Integer shardingItem) {
        this.shardingItem = shardingItem;
    }

    /**
     * 获取线程数量。
     * @return 当前设置的线程数，类型为Integer。如果未设置，则可能返回null。
     */
    public Integer getnThread() {
        return nThread;
    }

    /**
     * 设置线程数量。
     * @param nThread 要设置的新线程数。可以为null以表示未设置。
     */
    public void setnThread(Integer nThread) {
        this.nThread = nThread;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    public Long getIdStart() {
        return idStart;
    }

    public void setIdStart(Long idStart) {
        this.idStart = idStart;
    }

    public Long getIdMax() {
        return idMax;
    }

    public void setIdMax(Long idMax) {
        this.idMax = idMax;
    }

    public Long getOffset() {
        return offset;
    }

    public void setOffset(Long offset) {
        this.offset = offset;
    }

    public Integer getRetentionDuration() {
        return retentionDuration;
    }

    public void setRetentionDuration(Integer retentionDuration) {
        this.retentionDuration = retentionDuration;
    }
}
