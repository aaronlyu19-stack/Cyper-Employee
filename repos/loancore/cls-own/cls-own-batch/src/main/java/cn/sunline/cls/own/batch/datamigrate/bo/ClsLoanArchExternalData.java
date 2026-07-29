package cn.sunline.cls.own.batch.datamigrate.bo;

import java.util.List;

/**
 * <pre>
 * 订单归档job入参
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/18
 */
public class ClsLoanArchExternalData {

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
     * 归档类型
     */
    private String archType;
    /**
     * 订单号
     */
    private List<String> billNos;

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

    public String getArchType() {
        return archType;
    }

    public void setArchType(String archType) {
        this.archType = archType;
    }

    public List<String> getBillNos() {
        return billNos;
    }

    public void setBillNos(List<String> billNos) {
        this.billNos = billNos;
    }
}
