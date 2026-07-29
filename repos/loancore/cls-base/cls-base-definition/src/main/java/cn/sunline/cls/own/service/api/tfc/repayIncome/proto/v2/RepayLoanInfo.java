package cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2;

import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;
import java.util.Map;

/**
 * 还款订单明细
 * @author wangtaotao
 */
@ApiModel(value = "还款订单明细")
public class RepayLoanInfo {

    /**
     * 借据号
     */
    @ApiModelProperty(value = "借据号")
    @JsonProperty
    private String billNo;
    /**
     * 还款期供详情
     */
    @ApiModelProperty(value = "还款期供详情")
    @JsonProperty
    private List<RepayTermInfo> repayTermInfos;
    /**
     * 后续废弃，改用字段：repaySceneExtInfoMap
     * 资方订单信息
     * 入账时才需传
     */
    @ApiModelProperty("资方订单信息")
    @JsonProperty
    @Deprecated
    private List<BankStagePlan> bankRepayPlans;
    /**
     * 后续废弃，改用字段：repaySceneExtInfoMap
     * 资金标签
     */
    @ApiModelProperty("资金标签")
    @JsonProperty
    @Deprecated
    private String fundTag;

    /**
     * 还款场景下订单扩展信息
     */
    @ApiModelProperty("订单扩展信息")
    @JsonProperty
    private Map<String, OrderExtInfoByScene> repaySceneExtInfoMap;

    @ApiModel(value = "还款分期信息")
    public static class RepayTermInfo {

        /**
         * 当前分期数
         */
        @ApiModelProperty(value = "当前分期数")
        @JsonProperty
        private Integer termNo;
        /**
         * 分期号
         */
        @ApiModelProperty(value = "分期号")
        @JsonProperty
        private String termId;

        public Integer getTermNo() {
            return termNo;
        }

        public void setTermNo(Integer termNo) {
            this.termNo = termNo;
        }

        public String getTermId() {
            return termId;
        }

        public void setTermId(String termId) {
            this.termId = termId;
        }

    }

    /**
     * 具体还款场景维度订单扩展信息
     */
    public static class OrderExtInfoByScene {
        /**
         * HOLD：资方hold账标识，只要订单曾经hold过账，标记就会一直记成存在
         */
        @ApiModelProperty("hold账标识")
        private String fundTag;

        @ApiModelProperty("资方明细，入账试算时需传入")
        private List<BankStagePlan> bankRepayPlans;

        /**
         * 入账类型，空默认非回灌
         * @see cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum
         */
        @ApiModelProperty("本场景入账回灌类型")
        private String rechargeTypeEnum;

        public String getFundTag() {
            return fundTag;
        }

        public void setFundTag(String fundTag) {
            this.fundTag = fundTag;
        }

        public List<BankStagePlan> getBankRepayPlans() {
            return bankRepayPlans;
        }

        public void setBankRepayPlans(List<BankStagePlan> bankRepayPlans) {
            this.bankRepayPlans = bankRepayPlans;
        }

        public String getRechargeTypeEnum() {
            return rechargeTypeEnum;
        }

        public void setRechargeTypeEnum(String rechargeTypeEnum) {
            this.rechargeTypeEnum = rechargeTypeEnum;
        }
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public List<RepayTermInfo> getRepayTermInfos() {
        return repayTermInfos;
    }

    public void setRepayTermInfos(List<RepayTermInfo> repayTermInfos) {
        this.repayTermInfos = repayTermInfos;
    }

    public List<BankStagePlan> getBankRepayPlans() {
        return bankRepayPlans;
    }

    public void setBankRepayPlans(List<BankStagePlan> bankRepayPlans) {
        this.bankRepayPlans = bankRepayPlans;
    }

    public String getFundTag() {
        return fundTag;
    }

    public void setFundTag(String fundTag) {
        this.fundTag = fundTag;
    }

    public Map<String, OrderExtInfoByScene> getRepaySceneExtInfoMap() {
        return repaySceneExtInfoMap;
    }

    public void setRepaySceneExtInfoMap(Map<String, OrderExtInfoByScene> repaySceneExtInfoMap) {
        this.repaySceneExtInfoMap = repaySceneExtInfoMap;
    }
}