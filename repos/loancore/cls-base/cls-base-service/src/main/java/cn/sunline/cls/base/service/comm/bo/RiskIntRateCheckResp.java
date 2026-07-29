package cn.sunline.cls.base.service.comm.bo;

import java.math.BigDecimal;

/**
 * 〈一句话功能简述〉<br>
 * 放款定价校验结果
 * @author wangtaotao
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
public class RiskIntRateCheckResp {

    /**
     * 校验结果
     */
    private boolean overLimit = false;
    /**
     * 产品
     */
    private String productCd;
    /**
     * 子产品
     */
    private String productSubCd;
    /**
     * 风险定价
     */
    private BigDecimal riskIntRate;
    /**
     * 子产品综合费率上限
     */
    private BigDecimal interestRate;

    public boolean isOverLimit() {
        return overLimit;
    }

    public void setOverLimit(boolean overLimit) {
        this.overLimit = overLimit;
    }

    public String getProductCd() {
        return productCd;
    }

    public void setProductCd(String productCd) {
        this.productCd = productCd;
    }

    public String getProductSubCd() {
        return productSubCd;
    }

    public void setProductSubCd(String productSubCd) {
        this.productSubCd = productSubCd;
    }

    public BigDecimal getRiskIntRate() {
        return riskIntRate;
    }

    public void setRiskIntRate(BigDecimal riskIntRate) {
        this.riskIntRate = riskIntRate;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }
}
