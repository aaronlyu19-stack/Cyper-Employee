package cn.caijiajia.hbloandeal.common.resp;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @ClassName LendOperationRecordResp
 * @Description 借款操作日志流水信息
 * @Author 郭永康
 * @Date 2023/03/31 1:56 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "借款操作日志返回参数")
public class LendOperationRecordResp {

    @ApiModelProperty(value = "用户编码")
    private String uid;

    @ApiModelProperty(value = "借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty(value = "设备号")
    private String cjjId;

    @ApiModelProperty(value = "手机操作系统")
    private String osType;

    @ApiModelProperty(value = "内部版本号")
    private String innerVersion;

    @ApiModelProperty(value = "借款离线包版本号")
    private String borrowVersion;

    @ApiModelProperty(value = "借款渠道")
    private String channel;

    @ApiModelProperty(value = "业务类型")
    private String bizType;

    @ApiModelProperty(value = "轻重类型：light/heavy")
    private String accountType;

    @ApiModelProperty(value = "借款类型：LOAN/PRELOAN")
    private String lendType;

    @ApiModelProperty(value = "借款场景：主营借款/极速借款")
    private String lendScene;

    @ApiModelProperty(value = "试算金额")
    private Integer amount;

    @ApiModelProperty(value = "试算分期")
    private Integer stage;

    @ApiModelProperty(value = "试算还款方式")
    private String repayWay;

    @ApiModelProperty(value = "试算出的资方")
    private String bank;

    @ApiModelProperty(value = "试算出的资产")
    private String assetId;

    @ApiModelProperty(value = "拦截码")
    private String reasonCode;

    @ApiModelProperty(value = "拦截原因")
    private String reasonDesc;

    @ApiModelProperty(value = "借款第一步耗时")
    private Integer tryStepTime;

    @ApiModelProperty(value = "借款第二步耗时")
    private Integer schemeStepTime;

    @ApiModelProperty(value = "借款第一步进入次数")
    private Integer tryStepFrequency;

    @ApiModelProperty(value = "借款第二步试算进入次数")
    private Integer schemeStepFrequency;

    @ApiModelProperty(value = "借款第三步提交进入次数")
    private Integer submitStepFrequency;

    @ApiModelProperty(value = "借款第三步发动码进入次数")
    private Integer vcodeStepFrequency;

    @ApiModelProperty(value = "借款第三步反欺诈进入次数")
    private Integer securityStepFrequency;

    @ApiModelProperty(value = "借款第四步确认进入次数")
    private Integer sureStepFrequency;

    @ApiModelProperty(value = "创建时间")
    private String createdAtStr;

    @ApiModelProperty(value = "修改时间")
    private String updatedAtStr;

    @ApiModelProperty(value = "订单信息")
    private OrderNoInfo orderNoInfo;

    @ApiModelProperty(value = "借款第一步当前时间")
    private String tryStepCurrentDateStr;

    @ApiModelProperty(value = "借款第二步试算当前时间")
    private String schemeStepCurrentDateStr;

    @ApiModelProperty(value = "借款第三步提交当前时间")
    private String submitStepCurrentDateStr;

    @ApiModelProperty(value = "借款发送吗当前时间")
    private String vcodeStepCurrentDateStr;

    @ApiModelProperty(value = "借款反欺诈当前时间")
    private String securityStepCurrentDateStr;

    @ApiModelProperty(value = "借款第四步确认当前时间")
    private String sureStepCurrentDateStr;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderNoInfo{

        @ApiModelProperty(value = "实际放款资方")
        private String loanAssetBank;

        @ApiModelProperty(value = "实际放款资金包")
        private String LoanAssetProductId;

        @ApiModelProperty(value = "轮询放款资金包")
        private List<LendOperationRecordBank> operationRecordBankList;

        @ApiModelProperty(value = "放款状态描述")
        private String statusDesc;

        @ApiModelProperty(value = "订单号")
        private String orderNo;

        /**
         * 真实放款状态
         * init("初始"),
         * confirmed("已确认"),
         * canceled("已取消"),
         * audited("审核通过"),
         * rejected("审核拒绝"),
         * signing("签约中"),
         * auditing("审核中"),
         * lent("已放款"),
         * lending("放款中"),
         * lendFailed("放款失败"),
         * pushHold("推单hold帐"),
         * lendHold("借款hold帐"),
         * payoff("结清"),
         */
        @ApiModelProperty(value = "业务流水号，真实放款状态,特别说明:payoff会返回lent如果有特殊需求，请咨询lendengine开发\n" +
                "init(\"初始\"),\n" +
                "confirmed(\"已确认\"),\n" +
                "canceled(\"已取消\"),\n" +
                "audited(\"审核通过\"),\n" +
                "rejected(\"审核拒绝\"),\n" +
                "signing(\"签约中\"),\n" +
                "auditing(\"审核中\"),\n" +
                "lent(\"已放款\"),\n" +
                "lending(\"放款中\"),\n" +
                "lendFailed(\"放款失败\"),\n" +
                "pushHold(\"推单hold帐\"),\n" +
                "lendHold(\"借款hold帐\"),\n" +
                "payoff(\"结清\")")
        private String realLendStatus;

        /**
         * 申请借款金额
         * 借款使用交易满减券时，该字段必有值
         */
        @ApiModelProperty(value = "申请借款金额，借款使用交易满减券时，该字段必有值")
        private Integer applyLendAmount;
    }
}
