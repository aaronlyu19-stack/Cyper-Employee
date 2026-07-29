package cn.sunline.cls.base.facility.constants;

/**
 * 通知平台场景代码
 * 
 * 
 * 
 * @author yuyang
 */
public class MppSceneCodeConstants {
	
	/**
	 * 开户成功通知
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${limitAmt}
	 */
	public static final String SETUP_SUCCESS = "setupSuccess";
	
	/**
	 * 借款成功通知
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${exBizOrderId}
	 * ${withdrawAmt}
	 * ${lendingAmt}
	 * ${cardNo_E4}
	 */
	public static final String WITHDRAW_SUCCESS = "withdrawSuccess";
	/**
	 * 借款失败通知
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${exBizOrderId}
	 */
	public static final String WITHDRAW_FAILED = "withdrawFailed";
	
	/**
	 * 取款成功通知
	 */
//	public static final String DEPOSIT_SUCCESS = "depositSuccess";
	
	/**
	 * 还款成功通知
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${postDate}
	 * ${dealAmt}
	 */
	public static final String REPAY_SUCCESS = "repaySuccess";
	/**
	 * 还款失败通知
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${orderAmt}
	 * ${cardNo_E4}
	 * ${respMemo}
	 */
	public static final String REPAY_FAILED = "repayFailed";
	/**
	 * 还款提醒
	 */
	public static final String DD_REPAY_NOTICE = "ddRepayNotice";
	/**
	 * 还款失败（余额不足）
	 *
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${orderAmt}
	 * ${cardNo_E4}
	 */
	public static final String REPAY_FAILED_NO_BALANCE = "repayFailedNoBalance";
	/**
	 * 逾期后余额不足通知
	 *
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${orderAmt}
	 * ${cardNo_E4}
	 */
	public static final String REPAY_FAILED_OVER_DUE_NOTICE = "repayFailedOverDueNotice";

	/**
	 * 退货成功通知
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${returnDate}
	 * ${returnAmt}
	 */
//	public static final String RETURN_SUCCESS = "returnSuccess";

	/**
	 * 提前结清成功通知
	 *
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${advSettleDate}
	 * ${advSettleAmt}
	 */
	public static final String ADV_SETTLE_SUCCESS = "advSettleSuccess";

	/**
	 * 提前结清失败通知
	 *
	 * ${bankName}
	 * ${cardNo_E4}
	 */
	public static final String ADV_SETTLE_FAILED = "advSettleFailed";


	/**
	 * 展期成功通知
	 */
//	public static final String LOAN_EXTEND_SUCCESS = "loanExtendSuccess";
	/**
	 * 还款日变更成功通知
	 */
//	public static final String CYCLE_DAY_ADJ_SUCCESS = "cycleDayAdjSuccess";
	/**
	 * 额度调整成功通知
	 */
//	public static final String LIMIT_ADJ_SUCCESS = "limitAdjSuccess";
	/**
	 * 修改手机号成功通知
	 */
//	public static final String MOBILE_ADJ_SUCCESS = "mobileAdjSuccess";
	/**
	 * 到期还款提醒
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${pmtDueDate}
	 * ${orderAmt}
	 * ${cardNo_E4}
	 */
	public static final String REPAY_NOTICE = "repayNotice";
	/**
	 * 逾期1-3天还款提醒
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${bizDate}
	 * ${overDueDate}
	 * ${overDueDays}
	 * ${overDueAmt}
	 * ${cardNo_E4}
	 */
	public static final String OVER_DUE_NOTICE_1_3 = "overDueNotice_1_3";
	/**
	 * 逾期4-30天还款提醒
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${bizDate}
	 * ${overDueDate}
	 * ${overDueDays}
	 * ${overDueAmt}
	 * ${cardNo_E4}
	 */
	public static final String OVER_DUE_NOTICE_4_30 = "overDueNotice_4_30";
	/**
	 * 逾期31+天还款提醒
	 * 
	 * ${custName}
	 * ${appellation}
	 * ${contrNo}
	 * ${exBizOrderId}
	 * ${bizDate}
	 * ${overDueDate}
	 * ${overDueDays}
	 * ${overDueAmt}
	 * ${cardNo_E4}
	 */
	public static final String OVER_DUE_NOTICE_31 = "overDueNotice_31";
	
}
