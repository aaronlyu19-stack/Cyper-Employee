package cn.sunline.cls.own.batch.loanarch.bo;

import java.util.List;

/**
 * <pre>
 * 分期计划归档回归job入参
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/20
 */
public class ClsTermArchRevertExternalData {

    /**
     * 订单号列表
     * 多个订单逗号隔开
     */
    private List<String> billNos;
    /**
     * 批次号
     */
    private String batNo;
    /**
     * 每次异步处理线程数
     */
    private Integer nThread = 5;
    /**
     * 每次执行数据量
     */
    private Integer limit = 500;

    public List<String> getBillNos() {
        return billNos;
    }

    public void setBillNos(List<String> billNos) {
        this.billNos = billNos;
    }

    public String getBatNo() {
        return batNo;
    }

    public void setBatNo(String batNo) {
        this.batNo = batNo;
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
