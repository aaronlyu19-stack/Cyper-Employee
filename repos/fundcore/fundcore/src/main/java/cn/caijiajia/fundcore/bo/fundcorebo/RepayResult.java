package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 还款结果
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 17:23
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayResult implements IBaseResult {

    /**
     * 还款状态
     */
    private StatusEnum status;

    /**
     * 返回状态码
     */
    private String retCode;

    /**
     * 返回状态描述
     */
    private String retMsg;

    /**
     * 还款渠道
     */
    private String repayChannel;

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 还款申请号
     */
    private String repayNo;

    /**
     * 还款日期
     */
    private Date repayTime;

    /**
     * 成功期号列表
     */
    private List<Integer> planNos;

    /**
     * 资方还款流水号
     *
     * @return
     */
    private String repaymentNo;

    /**
     * 实际还款金额
     */
    private Long repayAmount;

    /**
     * 还款类型
     */
    private String repayType;
    /**
     *还款起期
     */
    private String repayStartStage;
    /**
     *还款止期
     */
    private String repayEndStage;
    /**
     * 还款分期明细
     */
    private List<RepayStagePlan> repayStagePlanList;
    /**
     * 还款拓展字段
     */
    private Map<String, String> repayExts;

    /**
     * 资方借据号
     */
    private String loanNo;

    /**
     * 借款流水号
     */
    private String transSerial;

    /**
     * 滞纳金
     *
     * @return
     */
    private Integer fee;

    /**
     * 部分还款标志
     */
    private Boolean repayPart;

    /***
     * 订单维度
     * 包含该还款余额成份
     */
    private List<PreRepayResp.AmountDetail> amountDetails;

    /**
     * 还款成分
     */
    private List<BankStagePlanBo.BalanceItem> components;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * 还款资方扣款卡号
     */
    private String repayCardNo;

    /**
     * 资方状态码
     */
    private String fundStatusCode;
    /**
     * 协议支付信息
     */
    private JSONObject paySignInfos;


    /**
     * 第三方扣款流水号
     */
    private String thidPartSerial;

    /**
     * 清算交易编号
     */
    private String settlementSerial;
    /**
     * 扣款交易编号
     */
    private String merchTransSerial;

    private String syncContractNoApplyNo;

    /**
     * 资方扣款支付流水号
     */
    private String channelDeductSerial;

    /**
     * 扣款渠道
     */
    private String deductionChannel;

    /**
     * 是否需要校验payment扣款结果
     */
    private YesNoEnum needCheckPaymentRepayResult;

    /**
     * 资方联合贷分账信息
     */
    private List<SplitInfo> fundJointLoanSplitInfos;

    /**
     * 是否需要校验动码
     */
    private Boolean needVerifyVcode;

    /**
     * 动码手机号
     */
    private String vcodeMobile;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayStagePlan {

        /**
         * 分期号
         */
        private Integer stageNo;

        /**
         * 还款日
         */
        private Date repaidTime;

        /**
         * 还款本金（分）
         */
        private BigDecimal repaidPrinciple;

        /**
         * 还款利息（分）
         */
        private BigDecimal repaidInterest;

        /**
         * 已还罚息（分）
         */
        private BigDecimal repaidPenalty;

        /**
         * 还款总金额（分）
         */
        private BigDecimal repaidTotalAmt;

        /**
         * 还款违约金（分）
         */
        private BigDecimal repaidFee;

        /**
         * 复利
         */
        private BigDecimal comInterest;


        /**
         * 保费
         */
        private BigDecimal premium;

        /**
         * 当前期次状态
         */
        private String stageStatus;

        /**
         * 当前期次还款金额
         */
        private Integer stageRepayAmount;

        /**
         * 当前期次还款本金
         */
        private Integer stageRepayPrinciple;

        /**
         * 当前期次还款利息
         */
        private Integer stageRepayInterest;

        /**
         * 当前期次还款罚息
         */
        private Integer stageRepayPenalty;

        /**
         * 当前期次还款违约金
         */
        private Integer stageRepayFee;

        /**
         * 当前期次还款保费
         */
        private Integer stagePremium;

    }

    /**
     * 拆分信息
     *
     * @author huchen
     * @date 2025/09/11
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SplitInfo {

        private String subFund;

        private String subAssetId;

        private String subLoanNo;

        private Integer splitAmount;
    }

}
