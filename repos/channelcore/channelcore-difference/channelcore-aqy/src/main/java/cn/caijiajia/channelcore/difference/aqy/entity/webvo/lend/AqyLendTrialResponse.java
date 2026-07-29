package cn.caijiajia.channelcore.difference.aqy.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AqyLendTrialResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 6460845510308561442L;
    /**
     * 合作方用户ID
     **/
    private String userId;
    /**
     * 请求流水号
     **/
    private String requestNo;
    /**
     * 实际到账金额（分）
     **/
    private Integer actualAmount;
    /**
     * 总还款金额（分）
     **/
    private Integer repayAmount;
    /**
     * 还款组成描述
     **/
    private String remark;
    /**
     * 利率说明
     **/
    private String rateDesc;
    /**
     * 可用额度
     **/
    private Integer availableAmount;
    /**
     * 年化利率 35.99
     **/
    private Float annulFeeRate;
    /**
     * 还款计划
     **/
    private List<AqyLendTrialPlanSubClass> repayPlans;
    /**
     * 资方所在区域
     **/
    private List<String> bankAreas;

    @Builder(builderMethodName = "aqyLendTrialResponseBuilder")
    public AqyLendTrialResponse(String userId, String requestNo, Integer actualAmount, Integer repayAmount,
                                String remark, String rateDesc, Integer availableAmount, Float annulFeeRate,
                                List<AqyLendTrialPlanSubClass> repayPlans, List<String> bankAreas, String result, String reasonCode, String reasonMsg) {
        super(result, reasonCode, reasonMsg);
        this.userId = userId;
        this.requestNo = requestNo;
        this.actualAmount = actualAmount;
        this.repayAmount = repayAmount;
        this.remark = remark;
        this.rateDesc = rateDesc;
        this.availableAmount = availableAmount;
        this.annulFeeRate = annulFeeRate;
        this.repayPlans = repayPlans;
        this.bankAreas = bankAreas;
    }

    @Getter
    @Setter
    @Builder(builderMethodName = "aqyLendTrialPlanSubClassBuilder")
    public static class AqyLendTrialPlanSubClass {
        /**
         * 期数
         **/
        private Integer periodNo;
        /**
         * 还款日
         **/
        private Long dueTime;
        /**
         * 当前还款总金额
         **/
        private Integer amount;
        /**
         * 本金
         **/
        private Integer principal;
        /**
         * 利息
         **/
        private Integer fee;
        /**
         * 担保费
         **/
        @Builder.Default
        private Integer warrantyFee = 0;

        @Builder.Default
        private Integer interest = 0;

        @Builder.Default
        private Integer lateFee = 0;

        @Builder.Default
        private Integer prepaymentFee = 0;

    }

}
