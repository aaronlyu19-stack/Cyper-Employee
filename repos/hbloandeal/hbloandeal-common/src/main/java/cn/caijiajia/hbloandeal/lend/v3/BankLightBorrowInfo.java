package cn.caijiajia.hbloandeal.lend.v3;

import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.h5.H5StageInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.LendTipInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.RecommendAmountInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.StageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author guoyongkang
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankLightBorrowInfo {

    @ApiModelProperty("APP上是否展示多轻资产卡片位")
    private boolean appLayout;


    @ApiModelProperty("卡片列表上方标题")
    private String title;

    @ApiModelProperty("资金方卡片列表")
    private List<BankInfo> banksInfo;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BankInfo {

        @ApiModelProperty("标题")
        private String title;

        @ApiModelProperty("资金方code和资产方code组合")
        private String lightOfBankAndAssetId;

        @ApiModelProperty("可用额度:取整百")
        private Integer availableAmount;

        @ApiModelProperty("卡片上展示额度:取整元")
        private Integer showCardAmount;

        @ApiModelProperty("还款方式，轻资产只有分期还款")
        private String repayType;

        @ApiModelProperty("角标")
        private String cornerMark;

        @ApiModelProperty("是否默认选中")
        private boolean defaultBank = false;

        @ApiModelProperty("是否审核中")
        private boolean isApplying = false;

        @ApiModelProperty("是否置灰")
        private boolean enable = false;

        @ApiModelProperty("分期信息")
        private StageInfo stageInfo;

        @ApiModelProperty("还款计划")
        private RepayPlanLightInfo repayPlanLightInfo;

        @ApiModelProperty("置灰确认框信息")
        private ConfirmInfo confirmInfo;

        @ApiModelProperty("借款金额下方的提示话术,支持富文本,可能包含换行")
        private Map<String, LendTipInfo> lendTipMarkdownMap;

        @ApiModelProperty("本次借款由XXX提供")
        private String fixedTipMarkdown;

        @ApiModelProperty("借款金额单位")
        private Integer minUnit;

        @ApiModelProperty("最大可借金额")
        private Integer maxAmount;

        @ApiModelProperty("最小可借金额")
        private Integer minAmount;

        @ApiModelProperty("借款键盘上方的猜您会借")
        private RecommendAmountInfo recommendAmountInfo;

        @ApiModelProperty("资方code")
        private String bank;

        @ApiModelProperty("资方名称")
        private String bankName;

        @ApiModelProperty("H5借款分期信息")
        private H5StageInfo h5LightStageInfo;

        @ApiModelProperty("H5还款方式信息")
        private H5RepaymentMethodInfo h5LightRepaymentMethodInfo;

        @ApiModelProperty(value = "试算途径,SELF：还呗试算;BANK: 资方试算")
        private String repayPlanWay;

        @ApiModelProperty(value = "用户年化费率,格式：0.2399")
        private BigDecimal annualFeeRate;

    }
}
