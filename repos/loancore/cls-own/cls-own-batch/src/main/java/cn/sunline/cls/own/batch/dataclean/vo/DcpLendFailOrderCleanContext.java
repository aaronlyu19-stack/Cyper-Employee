package cn.sunline.cls.own.batch.dataclean.vo;

/**
 * <pre>
 * 还享花放款失败订单历史任务上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/5/29
 */
public class DcpLendFailOrderCleanContext {

    /**
     * 订单号
     */
    private String billNo;
    /**
     * 贷款登记编号
     */
    private String loanRegId;
    /**
     * 外部业务订单号
     */
    private String exBizOrderId;
    /**
     * 产品组代码
     */
    private String productGroupCd;

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getLoanRegId() {
        return loanRegId;
    }

    public void setLoanRegId(String loanRegId) {
        this.loanRegId = loanRegId;
    }

    public String getExBizOrderId() {
        return exBizOrderId;
    }

    public void setExBizOrderId(String exBizOrderId) {
        this.exBizOrderId = exBizOrderId;
    }

    public String getProductGroupCd() {
        return productGroupCd;
    }

    public void setProductGroupCd(String productGroupCd) {
        this.productGroupCd = productGroupCd;
    }
}
