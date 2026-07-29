package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.common.bo.LoanTyingSwitchBo;
import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.h5.H5StageInfo;
import cn.caijiajia.hbloandeal.lend.v3.BankLightBorrowInfo;
import cn.caijiajia.hbloandeal.lend.v3.CouponMarket;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Created by Terry on 2019/9/30.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TryLendV2Info {
    //借款生命周期(由服务端生成的唯一标识，标记本次借款
    @ApiModelProperty("档次借款流水号")
    private String loanLifeToken;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("页面顶部标题")
    private String title;

    @ApiModelProperty("默认借款金额")
    private Integer defaultLendAmount;

    @ApiModelProperty("借款标题（借多少）")
    private String lendAmountPlaceholder;

    @ApiModelProperty("轻资产时j借款金额展示的固定话术")
    private String fixedTipMarkdown;

    @ApiModelProperty("借款金额下方的提示话术,支持富文本,可能包含换行")
    private Map<String, LendTipInfo> lendTipMarkdownMap;

    @ApiModelProperty("借款金额下下方的提示话术,支持富文本,可能包含换行")
    private Map<String, String> lendSubTipMarkdown;

    @ApiModelProperty("顶部跑马灯提示信息")
    private String lendNotice;

    @ApiModelProperty("提示信息跳转链接")
    private String lendNoticeUrl;

    @ApiModelProperty("借款单位")
    private Integer minUnit;

    @ApiModelProperty("最大借款金额")
    private Integer maxAmount;

    @ApiModelProperty("最小借款金额")
    private Integer minAmount;

    @ApiModelProperty("可用最大借款金额")
    private Integer availableMaxLend;

    @ApiModelProperty("是否需要重新路由")
    private boolean needReroute;

    @ApiModelProperty("还款方式信息")
    private RepaymentMethodInfo repaymentMethodInfo;

    @ApiModelProperty("分期信息")
    private StageInfo stageInfo;

    @ApiModelProperty("猜你会借,推荐信息")
    private RecommendAmountInfo recommendAmountInfo;

    @ApiModelProperty("客户端埋点")
    private String trackName;

    @ApiModelProperty("是否使用储蓄卡借款")
    private Boolean useDebitCardLend;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("轻资产资方卡片信息")
    private BankLightBorrowInfo bankBorrowInfo;

    @ApiModelProperty("借款营销优惠券")
    private CouponMarket couponMarket;

    @ApiModelProperty("产品productCd")
    private String productCd;

    @ApiModelProperty("资金方")
    private String bank;

    @ApiModelProperty("资产方")
    private String assetId;

    @ApiModelProperty("H5借款分期信息-重资产")
    private H5StageInfo h5StageInfo;

    @ApiModelProperty("H5还款方式信息-重资产")
    private H5RepaymentMethodInfo h5RepaymentMethodInfo;

    @ApiModelProperty("H5借款第一步页面:金额焦点灰度")
    private boolean lendAmountFocus = false;

    @ApiModelProperty("优惠券列表")
    private List<CouponInfoVo> couponInfoVos;

    @ApiModelProperty("重转轻标识")
    private String lendConvertProcess;

    @ApiModelProperty("借款流程转换唯一标识")
    private String lendConvertToken;

    @ApiModelProperty("借款流程转换toast提示信息")
    private String lendConvertToastMessage;

    @ApiModelProperty("是否走竞品对齐计划")
    private boolean lendCompetingGray = false;

    @ApiModelProperty("借款路由失败标识")
    private boolean lendRouteErrorFlag = false;

    @ApiModelProperty("金额超出范围二次路由标识")
    private boolean amountOverSecondReRouteFlag = false;

    @ApiModelProperty("确认框信息")
    protected ConfirmInfo confirmInfo;

    @ApiModelProperty("提示信息")
    protected AlertInfo alertInfo;

    @ApiModelProperty("发生分期或者还款方式降级标识")
    private boolean lendDowngradingFlag = false;

    @ApiModelProperty("流程是否支持权益")
    private Boolean supportEquity;

    /**
     * 若开关关闭，或开关返回为空，则在首次试算时同步获取会员方案后，在一次借款流程中，获取会员方案后不再变更；
     * 若开关开启，则判断借款金额&期数是否与上次请求一致，若不一致，再次获取会员方案
     */
    @ApiModelProperty("试算时候是否重新获取会员方案")
    private Boolean vipMemberCallOnTrialSwitch;

    @ApiModelProperty("首次试算时使用权益试算")
    private Boolean firstTrialSchemeLowInterest;

    @ApiModelProperty("首次试算时使用VIP自动用券")
    private Boolean firstTrialSchemeVipAutoCoupon;

    @ApiModelProperty("借款流程搭售开关配置")
    private LoanTyingSwitchBo loanTyingSwitch;

    @ApiModelProperty("勾选权益的对客利率（可以使用权益时返回）")
    private BigDecimal equityCustomerRate;

}
