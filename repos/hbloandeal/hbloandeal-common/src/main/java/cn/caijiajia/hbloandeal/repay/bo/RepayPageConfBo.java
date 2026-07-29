package cn.caijiajia.hbloandeal.repay.bo;

import cn.caijiajia.hbloandeal.common.bo.SettingEventBo;
import cn.caijiajia.hbloandeal.repay.resp.LendOrderDetailsResp;
import cn.caijiajia.hbloandeal.repay.resp.RepayLogListResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.repay.bo
 * @BelongsProject: hbloandeal-parent
 * @Description：还款6.1相关页面配置信息
 * @date 2024-01-24 17:11
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayPageConfBo {

    /**
     * 借款记录页api订单说明
     */
    private String apiOrderExplain;

    /**
     * 预借款tag
     */
    private String preloanTag;

    /**
     * 灵活还款tag
     */
    private String anyRepayTag;

    /**
     * 还款记录页一页展示数据大小
     */
    private Integer repayLogPageSize;

    /**
     * 还款详情页item栏位配置
     */
    private List<LendOrderDetailsResp.DescribeItem> lendOrderDetailsItem;

    /**
     * 还款提醒添加提示
     */
    private String repayRemindAddTips;

    /**
     * 还款提醒添加icon
     */
    private String repayRemindIconUrl;

    /**
     * 还款详情页有卡时还款返现描述
     */
    private String repayDetailsPageHaveCardRepayRebateDesc;

    /**
     * 借款详情页无卡时还款返现描述
     */
    private String lendDetailsPageNoCardRepayRebateDesc;

    /**
     * 还款详情页无卡时还款返现描述
     */
    private String repayDetailsPageNoCardRepayRebateDesc;

    /**
     * 返现说明
     */
    private String rebateTipExplain;

    /**
     * dcp交易记录页查询数据大小
     */
    private Integer dcpTransLogPageSize;

    /**
     * dcp交易记录页底部文案
     */
    private String dcpTransLogBottomTips;

    /**
     * 还享花交易记录页面使用优惠券tag
     */
    private String dcpTransLogPageUseCouponTag;

    /**
     * 还享花交易记录页面商户logo
     */
    private String dcpTransLogPageMerchantLogo;

    /**
     * 优惠券使用规则说明
     */
    private List<String> couponRules;

    /**
     * 逾期订单弹窗标题
     */
    private String overDueOrderPopupTitle;

    /**
     * 还款说明
     */
    private String repayExplain;

    /**
     * 已还金额字符串
     */
    private String overDueOrderHadRepayAmtStr;

    /**
     * 逾期天数
     */
    private String overDueDaysDesc;

    /**
     * 返现金额描述
     */
    private String rebateAmountDesc;

    /**
     * 还款期数str
     */
    private String overDueOrderRepayStageStr;

    /**
     * 顶部借款信息展示字符串
     */
    private String lendDetailsTopLendInfoStr;

    /**
     * 已使用优惠券描述
     */
    private String usedCouponDesc;

    /**
     * 已使用优惠券，但是优惠金额为0描述
     */
    private String usedCouponDiscountZeroDesc;

    /**
     * 逾期影响说明页面跳转链接
     */
    private String overdueInfluenceUrl;

    /**
     * 订单逾期提示信息
     */
    private String overdueOrderTips;

    /**
     * 未逾期还款提醒提示
     */
    private String notExceedRepayRemindMainTips;


    /**
     * 逾期出让中还款提醒提示
     */
    private String exceedSellingRepayRemindMainTips;

    /**
     * 逾期已出让还款提醒提示
     */
    private String exceedSelledRepayRemindMainTips;

    /**
     * 未逾期出让中还款提醒提示
     */
    private String notExceedSellingRepayRemindMainTips;

    /**
     * 未逾期已出让还款提醒提示
     */
    private String notExceedSelledRepayRemindMainTips;

    /**
     * 中部还款按钮还款中描述信息
     */
    private String middleRepayButtonPayingDesc;

    /**
     * 中部还款按钮最近一期还款日当天
     */
    private String middleRepayButtonCurrentStageTodayDesc;

    /**
     * 中部还款按钮最近一期还款日当天
     */
    private String middleRepayButtonCurrentStageTodayButtonName;


    /**
     * 中部还款按钮最近一期支持提前还
     */
    private String middleRepayButtonCurrentStageCanRepayDesc;

    /**
     * 中部还款按钮最近一期支持提前还 按钮名称
     */
    private String middleRepayButtonCurrentStageCanRepayButtonName;

    /**
     * 中部还款按钮还款中 按钮名称
     */
    private String middleRepayButtonPayingButtonName;

    /**
     * 中部还款按钮还款icon
     */
    private String middleRepayButtonIconUrl;

    /**
     * 中部还款按钮 逾期一期描述
     */
    private String middleRepayButtonOverDueOneDesc;

    /**
     * 中部还款按钮 逾期一期按钮名称
     */
    private String middleRepayButtonOverDueOneButtonName;

    /**
     * 中部还款按钮 逾期多期描述
     */
    private String middleRepayButtonOverDueDesc;

    /**
     * 中部还款按钮 逾期多期按钮名称
     */
    private String middleRepayButtonOverDueButtonName;

    /**
     * 费项展示类型
     */
    private String feeDetailsType;

    /**
     * 还款状态说明-处理中
     */
    private String repayStatusProcessExplain;

    /**
     * 还款状态说明-失败
     */
    private String repayStatusFailExplain;

    /**
     * 还款提醒设置信息bo
     */
    private SettingEventBo settingEventBo;

    /**
     * 不存在待还订单引导按钮名称
     */
    private String notHaveBillGuideButtonName;

    /**
     * 不存在待还订单引导按钮跳转链接
     */
    private String notHaveBillGuideButtonUrl;

    /**
     * 不存在待还订单引导提示话术
     */
    private String notHaveBillGuideTips;

    /**
     * 全部待还标题
     */
    private String totalRepayTitle;

    /**
     * 还款详情页面扣款明细提示说明
     */
    private String repayDetailsPageDeductTips;

    /**
     * 不存在还款记录跳转信息
     */
    private RepayLogListResp.NotExistLogJumpInfo notExistRepayLogJumpInfo;

    /**
     * 不存在借款记录跳转信息
     */
    private RepayLogListResp.NotExistLogJumpInfo notExistLendLogJumpInfo;

    /**
     * 借款详情页-还款记录分页查询大小
     */
    private Integer lendDetailsRepayLogPageSize = 20;

    /**
     * ao预约还款成功描述
     */
    private String aoSuccessDesc = "预约成功，去转账";

    /**
     * ao预约还款失败描述
     */
    private String aoFailDesc = "还款失败";

    /**
     * ao失败-他人代还失败描述
     */
    private String aoOtherRepayFailReason = "非本人账户转账还款，根据《反洗钱法》及相关规定，请您使用本人银行账号操作转账还款，切勿使用他人账号或由他人代为操作转账。建议您尽快本人重新还款，如有疑问请联系客服，感谢您的理解";

    /**
     * ao预约超时失败原因描述
     */
    private String aoRepayInvalidReason = "预约超时";

    /**
     * ao交易异常原因描述
     */
    private String aoFailReason = "交易异常";

    /**
     * 轻资产还款提醒提示
     */
    private RepayRemind lightRepayRemind;

    /**
     * 重资产还款提醒提示
     */
    private RepayRemind heavyRepayRemind;

    /**
     * 其他服务费说明
     */
    private String feeExplanation;
}
