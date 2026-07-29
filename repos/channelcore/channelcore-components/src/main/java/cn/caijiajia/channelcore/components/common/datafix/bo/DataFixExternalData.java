package cn.caijiajia.channelcore.components.common.datafix.bo;

/**
 * <pre>
 * 数据修复通用bo
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/30
 */
public class DataFixExternalData {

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
     * 数据修复类型
     */
    private String fixType;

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
     * 异步处理线程数
     *
     * @return Integer
     */
    public Integer getnThread() {
        return nThread;
    }

    /**
     * 异步处理线程数
     *
     * @param nThread 线程数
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

    public String getFixType() {
        return fixType;
    }

    public void setFixType(String fixType) {
        this.fixType = fixType;
    }
}
