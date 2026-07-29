package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.bo.PoundageInfo;
import cn.caijiajia.hbloandeal.common.bo.RepayAmountComponent;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleTip;
import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @author shehong
 * @date 2019/7/12
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "打包还款校验返回参数")
public class PackRepayCheckResp {

    @ApiModelProperty("产品类型")
    private String productType;

    @ApiModelProperty("卡片详情信息列表")
    private List<CardBriefResp> cards;

    @ApiModelProperty("手续费信息")
    private PoundageInfo poundageInfo;

    @ApiModelProperty("实际还款金额描述")
    private String actualRepayAmountStr;

    @ApiModelProperty("还款金额描述")
    private String repayAmountStr;

    @ApiModelProperty("实际还款金额")
    private Integer actualRepayAmount;

    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    @ApiModelProperty("提前还款提示")
    private String earlyRepayPrompt;

    @ApiModelProperty("微信支付是否可用；单独可用 WECHAT, COMBINED, INVALID")
    private String status;

    @ApiModelProperty("分期计划分组")
    private Map<String, List<String>> stagePlanGroup;

    @ApiModelProperty("分期计划分组token")
    private String stagePlanGroupToken;

    @ApiModelProperty("各组金额")
    private Map<String, Integer> amountGroup;

    @ApiModelProperty("微信支付下边的话术")
    private String weChatRemark;

    @ApiModelProperty("更换储蓄卡是否需要弹窗，如有轻资产 则需要 true")
    private Boolean needPop;

    @ApiModelProperty("弹层信息")
    private String popMsg;

    @ApiModelProperty("开关信息")
    private String switchMsg;

    @ApiModelProperty("添加新储蓄卡话术")
    private String addDebitCardTip;

    @ApiModelProperty("轻资产放款银行")
    private String bank;

    @ApiModelProperty("放款机构")
    private String assetId;

    @ApiModelProperty("还款金额组成")
    private RepayAmountComponent repayAmountComponent;

    @ApiModelProperty("溢缴款")
    private Overpayment overpayment;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Overpayment{

        @ApiModelProperty("溢缴款金额")
        private Integer overpaymentAmount;

        @ApiModelProperty("溢缴款话术")
        private String overpaymentTips;

        @ApiModelProperty("是否选中")
        private boolean defaultSelected;

    }

    private EarlySettleTip earlySettleTip;

    //是否是提前结清
    private boolean earlySettle = false;

    @ApiModelProperty("放款资金方")
    private String assetBanks;

    @ApiModelProperty("弹框信息")
    private PopInfo popInfo;

    @ApiModelProperty("需要客服审核的订单号/帐期号集合")
    private List<String> earlySettleOrderNoList;

    @ApiModelProperty("是否展示弹框")
    private boolean showDialog = false;

    @ApiModelProperty("采集行为ID")
    private String behaviorId;

    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;
}
