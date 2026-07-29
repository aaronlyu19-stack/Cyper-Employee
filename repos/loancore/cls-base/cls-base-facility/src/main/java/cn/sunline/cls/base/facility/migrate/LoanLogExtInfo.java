package cn.sunline.cls.base.facility.migrate;

import java.io.Serializable;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/02/24 16:43
 */
public class LoanLogExtInfo implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 1L;

    private Integer instantDiscountUse;


    private String refundType;

    private Integer marketingRefundAmt;

    /**
     * 是否支持双担保
     * true表示支持，false表示不支持
     */
    private Boolean useDoubleGuarantee;

    /**
     * 入账场景下，还款维度订单最终状态
     */
    private String finalOrderRepaymentStatus;
    /**
     * 合作主体
     */
    private String collaborativeEntity;
    /**
     * 反担保主体
     */
    private String reverseGuaranteeEntity;
    /**
     * 联合反担保主体
     */
    private String unionMasterReverseGuaranteeEntity;
    /**
     * 联合担保联合反担保主体
     */
    private String unionUnionReverseGuaranteeEntity;

    public String getFinalOrderRepaymentStatus() {
        return finalOrderRepaymentStatus;
    }

    public void setFinalOrderRepaymentStatus(String finalOrderRepaymentStatus) {
        this.finalOrderRepaymentStatus = finalOrderRepaymentStatus;
    }


    public Integer getInstantDiscountUse() {
        return instantDiscountUse;
    }

    public void setInstantDiscountUse(Integer instantDiscountUse) {
        this.instantDiscountUse = instantDiscountUse;
    }

    public String getRefundType() {
        return refundType;
    }

    public void setRefundType(String refundType) {
        this.refundType = refundType;
    }

    public Integer getMarketingRefundAmt() {
        return marketingRefundAmt;
    }

    public void setMarketingRefundAmt(Integer marketingRefundAmt) {
        this.marketingRefundAmt = marketingRefundAmt;
    }

    public Boolean isUseDoubleGuarantee() {
        return useDoubleGuarantee;
    }

    public void setUseDoubleGuarantee(Boolean useDoubleGuarantee) {
        this.useDoubleGuarantee = useDoubleGuarantee;
    }

    public String getCollaborativeEntity() {
        return collaborativeEntity;
    }

    public void setCollaborativeEntity(String collaborativeEntity) {
        this.collaborativeEntity = collaborativeEntity;
    }

    public String getReverseGuaranteeEntity() {
        return reverseGuaranteeEntity;
    }

    public void setReverseGuaranteeEntity(String reverseGuaranteeEntity) {
        this.reverseGuaranteeEntity = reverseGuaranteeEntity;
    }

    public String getUnionMasterReverseGuaranteeEntity() {
        return unionMasterReverseGuaranteeEntity;
    }

    public void setUnionMasterReverseGuaranteeEntity(String unionMasterReverseGuaranteeEntity) {
        this.unionMasterReverseGuaranteeEntity = unionMasterReverseGuaranteeEntity;
    }

    public String getUnionUnionReverseGuaranteeEntity() {
        return unionUnionReverseGuaranteeEntity;
    }

    public void setUnionUnionReverseGuaranteeEntity(String unionUnionReverseGuaranteeEntity) {
        this.unionUnionReverseGuaranteeEntity = unionUnionReverseGuaranteeEntity;
    }
}
