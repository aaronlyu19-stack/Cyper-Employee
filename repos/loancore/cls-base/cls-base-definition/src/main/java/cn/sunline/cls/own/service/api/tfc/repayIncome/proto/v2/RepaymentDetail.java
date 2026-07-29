package cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2;

import cn.caijiajia.feecalculator.common.constant.TrialDeductTypeEnum;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * <pre>
 * 还款入账试算明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/11
 */
public class RepaymentDetail {

    @ApiModelProperty("流水号，响应原样返回")
    private String bizSerial;
    @ApiModelProperty("银行卡单、溢缴款单")
    private TrialDeductTypeEnum type;
    @ApiModelProperty("本次还款优惠券抵用金额")
    private Integer couponUseAmount;
    @ApiModelProperty("入账试算结果列表")
    private List<IncomeOrderTrial> repaymentOrderInfos;
    private Integer incomeOrder;

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

    public TrialDeductTypeEnum getType() {
        return type;
    }

    public void setType(TrialDeductTypeEnum type) {
        this.type = type;
    }

    public Integer getCouponUseAmount() {
        return couponUseAmount;
    }

    public void setCouponUseAmount(Integer couponUseAmount) {
        this.couponUseAmount = couponUseAmount;
    }

    public List<IncomeOrderTrial> getRepaymentOrderInfos() {
        return repaymentOrderInfos;
    }

    public void setRepaymentOrderInfos(List<IncomeOrderTrial> repaymentOrderInfos) {
        this.repaymentOrderInfos = repaymentOrderInfos;
    }

    public Integer getIncomeOrder() {
        return incomeOrder;
    }

    public void setIncomeOrder(Integer incomeOrder) {
        this.incomeOrder = incomeOrder;
    }
}
