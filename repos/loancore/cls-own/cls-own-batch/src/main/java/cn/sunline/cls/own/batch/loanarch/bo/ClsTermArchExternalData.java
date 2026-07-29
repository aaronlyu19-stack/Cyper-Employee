package cn.sunline.cls.own.batch.loanarch.bo;

/**
 * <pre>
 * 分期计划归档job入参
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
public class ClsTermArchExternalData {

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

    public Integer getnThread() {
        return nThread;
    }

    public void setnThread(Integer nThread) {
        this.nThread = nThread;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }
}
