package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import cn.sunline.cls.param.def.*;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 产品定义
 *
 * @author chenyy
 */
public class ProductItem implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 4033188282367069969L;

	/******************** 基础信息 ********************/

	/**
	 * 产品代码
	 */
	@PropertyInfo(name="产品代码", length=8)
	private String productCd;

	/**
	 * 产品名称
	 */
	@PropertyInfo(name="产品名称", length=40)
	private String productName;

	/**
	 * 产品类型
	 */
	@PropertyInfo(name="产品类型", length=1)
	public String productType;

	/**
	 * 描述
	 */
	@PropertyInfo(name="描述", length=40)
	private String description;

	/**
	 * 产品组代码
	 * {@link ProductGroup #productGroupCd}
	 */
	@PropertyInfo(name="产品组代码", length=8)
	private String productGroupCd;

	/**
	 * 周期类型
	 */
	private String cycleTypeDeclare;

	/**
	 * 周期间隔类型
	 */
	private String cycleIntervalTypeDeclare;

	/**
	 * 周期间隔
	 */
	private String cycleIntervalDeclare;

	/**
	 * 按实际天数计算利息
	 */
	private String isActualDaysInterestMapDeclare;

	/**
	 * 结息日月末调整类型
	 */
	private String cycleAdjTypeDeclare;

	/**
	 * 结息日月末调整值
	 */
	private String cycleAdjValueDeclare;

	/**
	 * 是否计逾期利息
	 */
	@PropertyInfo(name="是否计逾期利息", length=1)
	private String isAcruDelayInt;

	/**
	 * 罚息计息方式
	 */
	@PropertyInfo(name="罚息基数", length=25)
	public String penaltyRadix;

	/**
	 * 罚息利率单位
	 */
	@PropertyInfo(name="罚息利率单位", length=1)
	private String penaltyRatePeriod;


	@PropertyInfo(name="罚息利率升档类型", length=1)
	private String penaltyUpType;


	@PropertyInfo(name="罚息利率升档值", length=1)
	private Integer penaltyUpVal;

	/**
	 * 复利利率单位
	 */
	@PropertyInfo(name="复利利率单位", length=1)
	private String compoundRatePeriod;

	/******************** 使用门槛 ********************/

	/**
	 * 是否启用
	 */
	@PropertyInfo(name="是否启用", length=1)
	private String productStatus;

	/**
	 * 产品默认有效期限(月)
	 */
	@PropertyInfo(name="产品默认有效期限(月)", length=2)
	private Integer expireMonth;

	/**
	 * 支持最长期限
	 */
	@PropertyInfo(name="支持最长期限", length=2)
	private Integer maxTermCnt;

	/**
	 * 支持最短期限
	 */
	@PropertyInfo(name="支持最短期限", length=2)
	private Integer minTermCnt;

	/**
	 * 核算方式 2019-6月新增
	 */
	public String acctingMode;

	/**
	 * 是否联合贷款(是否支持下游资方) 2019-6月新增
	 */
	public String isJointLoan;


	/******************** 额度控制 ********************/

	/**
	 * 额度账户
	 */
	private String  quotaAccount;

	/**
	 * 额度用途种类
	 */
	@PropertyInfo(name="额度用途种类", length=1)
	private String limitCategory;

	/**
	 * 是否控制商户/分支机构/合作机构 的额度/规模
	 */

	/**
	 * 额度恢复类型
	 */
	@PropertyInfo(name="额度恢复类型", length=1)
	private String limitRecover;

	/**
	 * 用信类型
	 */
	@PropertyInfo(name="用信类型", length=1)
	private String withdrawType;

	/**
	 * 额度层级结构
	 */
	@PropertyInfo(name="额度层级结构", length=1)
	private String limitLevelList;

	/**
	 * 息费是否占用额度
	 */

	/******************** 放款相关 ********************/

	/**
	 * 开户模式
	 */
	@PropertyInfo(name="开户模式", length=1)
	private String setupMode;

	/**
	 * 放款模式
	 */
	@PropertyInfo(name="放款模式", length=1)
	private String withdrawMode;

	/**
	 *  放款银行卡类型
	 */
    @PropertyInfo(name="银行卡类型", length=1)
	private BankCardAttributes bankCardType;

	/**
	 * 估算报警阈值
	 */
	@PropertyInfo(name="估算报警阈值", length=1)
	private String estiWarnAmt;


	/**
	 * 提款款审核方式
	 */
	@PropertyInfo(name="提款审核方式", length=1)
	private String withdrawAuditType;

	/**
	 * 自动审核阈值上限
	 */
	@PropertyInfo(name="自动审核阈值上限", length=15)
	private String autoAuditMaxAmt;

	/**
	 * 自动放款日限额
	 */
	@PropertyInfo(name="自动放款日限额", length=15)
	private String autoWithdrawDayLimit;

	/**
	 * 提款有效天数
	 */
	@PropertyInfo(name="提款有效天数", length=3)
	private Integer withdrawingAllowDays;

	/**
	 * 提款最小金额
	 */
	@PropertyInfo(name="提款最小金额", length=15)
	private String withdrawingMinAmt;



	/**
	 * 分群控制表代码
	 * {@link GroupCtrl #groupCtrlCd}
	 */
	@PropertyInfo(name="分群控制表代码", length=4)
	private String groupCtrlCd;



	/******************** 还款相关 ********************/

	/**
	 * 银行卡存放位置
	 */
	@PropertyInfo(name="银行卡存放位置", length=1)
	public String cardPlace;

	/**
	 * 还款方式
	 */
	@PropertyInfo(name="还款方式", length=2)
	private List<RepayMethod> repayMethod;

	/**
	 * 等额本息调整规则
	 */
	@PropertyInfo(name = "等额本息调整规则", length = 4)
	private AdjustmentRules adjustmentRules;

	/**
	 * 随借随还本金结转比例
	 */
	@PropertyInfo(name="随借随还本金结转比例", length=7, precision=4)
	private String xfrPrincipalRate;

	/**
	 * 还款冲销表代码
	 * key - ageCd
	 * value - hierarchyTableCd
	 */
	@PropertyInfo(name="还款冲销表代码", length=12)
	private String hierarchySelect_0C;

	private String hierarchySelect_00;

	private String hierarchySelect_01;

	private String hierarchySelect_02;

	private String hierarchySelect_03;

	private String hierarchySelect_04;

	private String hierarchySelect_05;

	private String hierarchySelect_06;

	private String hierarchySelect_07;

	private String hierarchySelect_08;

	private String hierarchySelect_09;

	private String proflag;

	/**
	 * 主动还款最小金额
	 */
	@PropertyInfo(name="主动还款最小金额", length=15)
	private String pmtMinAmt;

	/**
	 * 到期还款日类型
	 * <p>eg.
	 * <table border>
	 * <tr><th>{@link #pmtDueDayType}</th><th>{@link #pmtDueDayValue}</th><th>cycleDate</th><th>pmtDueDate</th>
	 * <tr align=right><td>C</td><td>null</td><td>20160828</td><td>20160828</td>
	 * <tr align=right><td>D</td><td>5</td><td>20160805</td><td>20160810</td>
	 * <tr align=right><td>D</td><td>5</td><td>20160810</td><td>20160815</td>
	 */
	@PropertyInfo(name="到期还款日类型", length=1)
	private String pmtDueDayType;

	/**
	 * 到期还款日合并规则
	 */
	@PropertyInfo(name="到期还款日合并规则", length=1)
	private String stmtDayType;

	/**
	 * 产品固定还款日期
	 */
	@PropertyInfo(name="产品固定还款日期", length=1)
	private String fixDate;

	/**
	 * 到期还款日合并结息日月末调整类型
	 * <p>eg.
	 * <table border>
	 * <tr><th>{@link #cycleAdjType}</th><th>{@link #cycleAdjValue}</th><th>withdrawDate</th><th>cycleDate</th>
	 * <tr align=right><td>T|保持不变</td><td>null</td><td>20160830</td><td>20160830</td>
	 * <tr align=right><td>T|保持不变</td><td>null</td><td>20160831</td><td>20160831</td>
	 * <tr align=right><td>A|提前天数</td><td>3</td><td>20160830</td><td>20160827</td>
	 * <tr align=right><td>A|提前天数</td><td>3</td><td>20160831</td><td>20160828</td>
	 * <tr align=right><td>D|推迟天数</td><td>3</td><td>20160830</td><td>20160902</td>
	 * <tr align=right><td>D|推迟天数</td><td>3</td><td>20160831</td><td>20160903</td>
	 * <tr align=right><td>S|调整到本月日期</td><td>28</td><td>20160830</td><td>20160828</td>
	 * <tr align=right><td>S|调整到本月日期</td><td>28</td><td>20160831</td><td>20160828</td>
	 * <tr align=right><td>N|调整到次月日期</td><td>1</td><td>20160830</td><td>20160901</td>
	 * <tr align=right><td>N|调整到次月日期</td><td>1</td><td>20160831</td><td>20160901</td>
	 */
	@PropertyInfo(name="结息日月末调整类型", length=1)
	private String cycleAdjType;

	/**
	 * 到期还款日合并结息日月末调整值
	 * </br>默认以28号为月末
	 * </br>有效值1-28
	 * <p>eg.
	 * <table border>
	 * <tr><th>{@link #cycleAdjType}</th><th>{@link #cycleAdjValue}</th><th>withdrawDate</th><th>cycleDate</th>
	 * <tr align=right><td>T|保持不变</td><td>null</td><td>20160830</td><td>20160830</td>
	 * <tr align=right><td>T|保持不变</td><td>null</td><td>20160831</td><td>20160831</td>
	 * <tr align=right><td>A|提前天数</td><td>3</td><td>20160830</td><td>20160827</td>
	 * <tr align=right><td>A|提前天数</td><td>3</td><td>20160831</td><td>20160828</td>
	 * <tr align=right><td>D|推迟天数</td><td>3</td><td>20160830</td><td>20160902</td>
	 * <tr align=right><td>D|推迟天数</td><td>3</td><td>20160831</td><td>20160903</td>
	 * <tr align=right><td>S|调整到本月日期</td><td>28</td><td>20160830</td><td>20160828</td>
	 * <tr align=right><td>S|调整到本月日期</td><td>28</td><td>20160831</td><td>20160828</td>
	 * <tr align=right><td>N|调整到次月日期</td><td>1</td><td>20160830</td><td>20160901</td>
	 * <tr align=right><td>N|调整到次月日期</td><td>1</td><td>20160831</td><td>20160901</td>
	 */
	@PropertyInfo(name="结息日月末调整值", length=2)
	public Integer cycleAdjValue;

	/**
	 * 到期还款宽限天数
	 */
	@PropertyInfo(name="到期还款宽限天数", length=2)
	private Integer graceDays;

	/**
	 * 等额本息周期类型
	 */
	@PropertyInfo(name="等额本息周期类型", length=2)
	private String AI_cycleTypeDeclare;

	/**
	 * 等额本息周期间隔
	 */
	@PropertyInfo(name="等额本息周期间隔", length=2)
	private Integer AI_cycleInterval;

	/**
	 * 等额本息结息日月末调整
	 */
	@PropertyInfo(name="等额本息结息日月末调整", length=2)
	private String AI_cycleAdjType;

	/**
	 * 等额本息结息日月末调整值
	 */
	@PropertyInfo(name="等额本息结息日月末调整值", length=2)
	private Integer AI_cycleAdjValue;

	/**
	 * 还本付息周期类型
	 */
	@PropertyInfo(name="还本付息周期类型", length=2)
	private String OT_cycleType;

	/**
	 * 还本付息周期周期间隔类型
	 */
	@PropertyInfo(name="还本付息周期间隔类型", length=2)
	private String OT_cycleIntervalType;

	/**
	 * 还本付息周期周期间隔
	 */
	@PropertyInfo(name="还本付息周期间隔", length=2)
	private Integer OT_cycleInterval;

	/**
	 * 还本付息实际天数计算利息
	 */
	@PropertyInfo(name="还本付息实际天数计算利息", length=2)
	private Indicator OT_isMonCountDay;

	/**
	 * 还本付息结息日月末调整
	 */
	@PropertyInfo(name="还本付息结息日月末调整", length=2)
	private String OT_cycleAdjType;

	/**
	 * 还本付息结息日月末调整值
	 */
	@PropertyInfo(name="还本付息结息日月末调整值", length=2)
	private Integer OT_cycleAdjValue;

	public String getAI_cycleTypeDeclare() {
		return AI_cycleTypeDeclare;
	}

	public void setAI_cycleTypeDeclare(String AI_cycleTypeDeclare) {
		this.AI_cycleTypeDeclare = AI_cycleTypeDeclare;
	}

	public Integer getAI_cycleInterval() {
		return AI_cycleInterval;
	}

	public void setAI_cycleInterval(Integer AI_cycleInterval) {
		this.AI_cycleInterval = AI_cycleInterval;
	}

	public String getAI_cycleAdjType() {
		return AI_cycleAdjType;
	}

	public void setAI_cycleAdjType(String AI_cycleAdjType) {
		this.AI_cycleAdjType = AI_cycleAdjType;
	}

	public Integer getAI_cycleAdjValue() {
		return AI_cycleAdjValue;
	}

	public void setAI_cycleAdjValue(Integer AI_cycleAdjValue) {
		this.AI_cycleAdjValue = AI_cycleAdjValue;
	}

	public String getOT_cycleType() {
		return OT_cycleType;
	}

	public void setOT_cycleType(String OT_cycleType) {
		this.OT_cycleType = OT_cycleType;
	}

	public String getOT_cycleIntervalType() {
		return OT_cycleIntervalType;
	}

	public void setOT_cycleIntervalType(String OT_cycleIntervalType) {
		this.OT_cycleIntervalType = OT_cycleIntervalType;
	}

	public Integer getOT_cycleInterval() {
		return OT_cycleInterval;
	}

	public void setOT_cycleInterval(Integer OT_cycleInterval) {
		this.OT_cycleInterval = OT_cycleInterval;
	}

	public Indicator getOT_isMonCountDay() {
		return OT_isMonCountDay;
	}

	public void setOT_isMonCountDay(Indicator OT_isMonCountDay) {
		this.OT_isMonCountDay = OT_isMonCountDay;
	}

	public String getOT_cycleAdjType() {
		return OT_cycleAdjType;
	}

	public void setOT_cycleAdjType(String OT_cycleAdjType) {
		this.OT_cycleAdjType = OT_cycleAdjType;
	}

	public Integer getOT_cycleAdjValue() {
		return OT_cycleAdjValue;
	}

	public void setOT_cycleAdjValue(Integer OT_cycleAdjValue) {
		this.OT_cycleAdjValue = OT_cycleAdjValue;
	}

    /**
	 * 约定还款提前天数
	 */
	@PropertyInfo(name="约定还款提前天数", length=2)
	private Integer ddDays;

	/**
	 * 持续约定扣款天数
	 */
	@PropertyInfo(name="持续约定扣款天数", length=2)
	private Integer keepingDdDays;

	/**
	 * 到期还款提醒提前天数
	 * </br>支持","分隔
	 */
	@PropertyInfo(name="到期还款提醒提前天数", length=1)
	private String pmtDueNoticeAdvDays;

	/**
	 * 是否享受免息期
	 */
//	@PropertyInfo(name="是否享受免息期", length=1)
//	private Indicator isInterestWaive;

	/**
	 * 新增字段， 存放还款冲销详情
	 */
	private List<HierarchyTable> repaymentReversalCode;

	public List<HierarchyTable> getRepaymentReversalCode() {
		return repaymentReversalCode;
	}

	public void setRepaymentReversalCode(List<HierarchyTable> repaymentReversalCode) {
		this.repaymentReversalCode = repaymentReversalCode;
	}
/******************** 贷后相关 ********************/

	/**
	 * 入账延迟是否回溯
	 */
//	@PropertyInfo(name="入账延迟是否回溯", length=1)
//	private Indicator isBackDate;

	/**
	 * 账龄提升日类型
	 */
	@PropertyInfo(name="账龄提升日类型", length=1)
	private String agingType;

	/**
	 * 拖欠容差比例
	 */
	@PropertyInfo(name="拖欠容差比例", length=7, precision=4)
	private String overDueTolerRate;

	/**
	 * 拖欠容差金额
	 */
	@PropertyInfo(name="拖欠容差金额", length=15, precision=2)
	private String overDueTolerAmt;

	/**
	 * CPD容差金额
	 */
	@PropertyInfo(name="CPD容差金额", length=15, precision=2)
	private String cpdTolerAmt;

	/**
	 * DPD容差金额
	 */
	@PropertyInfo(name="DPD容差金额", length=15, precision=2)
	private String dpdTolerAmt;

	/**
	 * 免催最大金额
	 */
	@PropertyInfo(name="免催最大金额", length=2)
	private String collectInMaxAmt;

	/**
	 * 是否自动豁免
	 */
	@PropertyInfo(name="是否自动豁免", length=1)
	private String isAutoWaive;

	/**
	 * 允许自动豁免最小CPD天数
	 */
	@PropertyInfo(name="允许自动豁免最小CPD天数", length=3)
	private Integer autoWaiveCpdDays;

	/**
	 * 允许自动豁免最大欠款
	 */
	@PropertyInfo(name="允许自动豁免最大欠款金额", length=15, precision=2)
	private String autoWaiveAmt;


	/**
	 * 贷款停息费标识
	 */
	@PropertyInfo(name="贷款停息费标识", length=1)
	private String terminateInd;

	/**
	 * 停息费值
	 */
	@PropertyInfo(name="停息费值", length=1)
	private Integer terminateValue;



	/******************** 费项定义 ********************/

	private Indicator overdueLiquidatedDamages;

	private Indicator guaranteeFee;

	private List<Fees> fees ;

	public Indicator getGuaranteeFee() {
		return guaranteeFee;
	}

	public void setGuaranteeFee(Indicator guaranteeFee) {
		this.guaranteeFee = guaranteeFee;
	}

	public Indicator getOverdueLiquidatedDamages() {
		return overdueLiquidatedDamages;
	}

	public void setOverdueLiquidatedDamages(Indicator overdueLiquidatedDamages) {
		this.overdueLiquidatedDamages = overdueLiquidatedDamages;
	}

	/**
	 * 是否收取提款提货手续费
	 */
	@PropertyInfo(name="是否收取提款提货手续费", length=1)
	private String isWithdrawFee;

	/**
	 * 是否收取罚金
	 */
	@PropertyInfo(name="是否收取罚金", length=1)
	private String isMulctFee;

	/**
	 * 是否收取滞纳金
	 */
	@PropertyInfo(name="是否收取滞纳金", length=1)
	private String isLateFee;

	/**
	 * 是否收取贷款服务费
	 */
	@PropertyInfo(name="是否收取贷款服务费", length=1)
	private String isLoanServFee;

	/**
	 * 是否收取分期服务费
	 */
	@PropertyInfo(name="是否收取分期服务费", length=1)
	private String isTermServFee;

	/**
	 * 是否收取印花税
	 */
	@PropertyInfo(name="是否收取印花税", length=1)
	private String isStampTax;

	/**
	 * 是否收取增值税
	 */
	@PropertyInfo(name="是否收取增值税", length=1)
	private String isValueAddTax;

	/**
	 * 是否支持灵活包
	 */
	@PropertyInfo(name="是否支持灵活包", length=1)
	private String isGuaranteeFee;

	/**
	 * 自定义费项
	 * key - serviceFeeCd
	 * value - ServiceFeeTxnCode
	 */
	@PropertyInfo(name="自定义费项", length=1)
	private String serviceFeeDeclare;

	/**
	 * 灵活包包含服务列表
	 */
	@PropertyInfo(name="灵活包包含服务列表", length=1)
	private String GuaranteeFeeList;



	/******************** 贷后服务 ********************/

	/******************** 延期还款 ********************/

	/**
	 * 是否支持延期
	 */
	@PropertyInfo(name="是否支持延期", length=1)
	private String isBroaden;

	/**
	 * 延期申请提前天数
	 */
	@PropertyInfo(name="延期申请提前天数", length=2)
	private Integer broadenApplyAdvDays;

	/**
	 * 延期申请足额还款期数
	 */
	@PropertyInfo(name="延期申请足额还款期数", length=2)
	private Integer broadenApplyMinPaidTerm;

	/**
	 * 延期再次申请距离上次足额还款期数
	 */
	@PropertyInfo(name="延期再次申请距离上次足额还款期数", length=2)
	private Integer broadenApplyIntervalTerm;

	/**
	 * 延期最大次数
	 */
	@PropertyInfo(name="延期最大次数", length=2)
	private Integer broadenMaxCnt;

	/**
	 * 延期最大期数
	 */
	@PropertyInfo(name="延期最大期数", length=2)
	private Integer broadenMaxTerm;

	/**
	 * 延期最大累计期数
	 */
	@PropertyInfo(name="延期最大累计期数", length=2)
	private Integer broadenMaxTermSum;




	/******************** 还款日变更 ********************/

	/**
	 * 是否支持还款日变更
	 */
	@PropertyInfo(name="是否支持还款日变更", length=1)
	private String isCycleDayChange;

	/**
	 * 还款日变更申请提前天数
	 */
	@PropertyInfo(name="还款日变更申请提前天数", length=2)
	private Integer cycleDayChangeApplyAdvDays;

	/**
	 * 还款日变更申请足额还款期数
	 */
	@PropertyInfo(name="还款日变更申请足额还款期数", length=2)
	private Integer cycleDayChangeApplyMinPaidTerm;

	/**
	 * 还款日变更再次申请距离上次足额还款期数
	 */
	@PropertyInfo(name="还款日变更再次申请距离上次足额还款期数", length=2)
	private Integer cycleDayChangeApplyIntervalTerm;

	/**
	 * 还款日变更最大次数
	 */
	@PropertyInfo(name="还款日变更最大次数", length=2)
	private Integer cycleDayChangeMaxCnt;

	/**
	 * 是否支持还款日变更审核
	 */
	@PropertyInfo(name="是否支持还款日变更审核", length=1)
	private String isCycleDayChangeAudit;


	/******************** 展期相关 ********************/

	/**
	 * 是否支持展期
	 */
	@PropertyInfo(name="是否支持展期", length=1)
	private String isExtend;

	/**
	 * 是否支持展期审核
	 */
	@PropertyInfo(name="是否支持展期审核", length=1)
	private String isExtendAudit;

	/**
	 * 展期最小本金
	 */
	@PropertyInfo(name="展期最小本金", length=15, precision=2)
	private String extendMinPrincipal;

	/**
	 * 展期最小期数
	 */
	@PropertyInfo(name="展期最小期数", length=15, precision=2)
	private Integer extendMinTerm;

	/**
	 * 退款方向
	 */
	private RefundDirectionType refundDirectionType ;


	/******************** 缩期相关 ********************/

	/**
	 * 是否支持缩期
	 */
	@PropertyInfo(name="是否支持缩期", length=1)
	private String isShorten;

	/**
	 * 缩期最小本金
	 */
	@PropertyInfo(name="缩期最小本金", length=15, precision=2)
	private String shortenMinPrincipal;

	/**
	 * 缩期最小还款额
	 */
	@PropertyInfo(name="缩期最小还款额", length=15, precision=2)
	private String shortenPmtMinAmt;


	/******************** 降额相关 ********************/

	/**
	 * 是否支持降额
	 */
	@PropertyInfo(name="是否支持降额", length=1)
	private String isShrink;

	/**
	 * 降额最小本金
	 */
	@PropertyInfo(name="降额最小本金", length=15, precision=2)
	private String shrinkMinPrincipal;

	/**
	 * 降额最小还款额
	 */
	@PropertyInfo(name="降额最小还款额", length=15, precision=2)
	private String shrinkPmtMinAmt;


	/******************** 提前结清 ********************/

	/**
	 * 提前结清标识
	 */
	@PropertyInfo(name="提前结清标识审核", length=1)
	private String isAdvSettleAudit;

	/**
	 * 提前结清当期服务费标准
	 */
	@PropertyInfo(name="提前结清当期服务费标准", length=1)
	public AdvSettleCurrServFeeInd advSettleCurrServFeeInd;


	/**
	 * 提前结清标识
	 */
	@PropertyInfo(name="提前结清标识", length=1)
	private String advSettleInd;

	/**
	 * 提前结清申请提前天数
	 */
	@PropertyInfo(name="提前结清申请提前天数", length=3)
	private Integer advSettleApplyAdvDays;

	/**
	 * 提前还款扣款提前天数
	 */
	@PropertyInfo(name="提前还款申请扣款提前天数",length=2)
	private Integer advSettleDeductAdvDays;


	/******************** 退货相关 ********************/

	/**
	 * 退货支持标志
	 */
	@PropertyInfo(name="退货支持标志", length=1)
	private String returnInd;

	/**
	 * 免费退货最大天数
	 */
	@PropertyInfo(name="免费退货最长天数", length=2)
	private Integer returnForFreeDays;



	/******************** 合作管理 ********************/

	/**
	 * 合作机构编码
	 */
	@PropertyInfo(name="合作机构编码", length=16)
	private String coOperationNo;

	/**
	 * 合作机构名称
	 */
	@PropertyInfo(name="合作机构名称", length=40)
	private String coOperationName;

	/**
	 * 资金计划代码
	 * {@link FundPlan #fundPlanCd}
	 */

	@PropertyInfo(name="资金计划代码", length=16)
	private String fundPlanCd;

	/**
	 * 商户计划代码
	 * {@link MerchantPlan #merchantPlanCd}
	 */
	@PropertyInfo(name="商户计划代码", length=40)
	private String merchantPlanCd;

	/**
	 * 保障服务方代码
	 */
	@PropertyInfo(name="保障服务方代码", length=40)
	private String guaranteePartnerCd;

	/**
	 * 渠道协作方代码
	 */
	@PropertyInfo(name="渠道协作方代码", length=40)
	private String agentPartnerCd;

	/**
	 * 渠道协作方代收费方式
	 */
	@PropertyInfo(name="渠道协作方代收费方式", length=1)
	private AgentFeeType agentFeeType;

	/**
	 * 渠道协作方代收费率/比例
	 */
	@PropertyInfo(name="渠道协作方代收费率/比例", length=12, precision=8)
	private BigDecimal agentFeeRate;

	/**
	 * 支付机构代码
	 *  暂时直接指定支付机构代码
	 */
	@PropertyInfo(name="支付机构代码", length=40)
	private String payOrgCd;

	/**
	 * 核算产品代码
	 */
	@PropertyInfo(name="核算产品代码", length=40)
	public String glProductCd;

	/**
	 * 短信组代码
	 */
	@PropertyInfo(name="短信组代码", length=40)
	public String smsProductCd;

	/**
	 * 新增产品中的还款冲销数据
	 */
	private String listHierData;

	/*************************代偿***********************/
	/**
	 * 是否代偿
	 */
	private Indicator isCompen;
	/**
	 * 合作方类型
	 */
	private PartnerType compenPartnerType;
	/**
	 * 代偿是否审核
	 */
	private Indicator isNeedAuditCompen;

	/**
	 * 自动核销标识
	 */
	@PropertyInfo(name="自动核销标识", length=1)
	public Indicator isWriteOff;

	/**
	 * 自动核销逾期天数
	 */
	@PropertyInfo(name="自动核销逾期天数", length=3)
	public Integer writeOffOverDueDays;

	public Indicator getIsWriteOff() {
		return isWriteOff;
	}

	public void setIsWriteOff(Indicator isWriteOff) {
		this.isWriteOff = isWriteOff;
	}

	public Integer getWriteOffOverDueDays() {
		return writeOffOverDueDays;
	}

	public void setWriteOffOverDueDays(Integer writeOffOverDueDays) {
		this.writeOffOverDueDays = writeOffOverDueDays;
	}

	public String getSmsProductCd() {
		return smsProductCd;
	}

	public void setSmsProductCd(String smsProductCd) {
		this.smsProductCd = smsProductCd;
	}

	/**
	 * 代偿触发器
	 */
	private String compenTigger;
	/**
	 * 代偿手续费
	 */
	private String compenFeeDef;

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getProductGroupCd() {
		return productGroupCd;
	}

	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}

	public String getCycleTypeDeclare() {
		return cycleTypeDeclare;
	}

	public void setCycleTypeDeclare(String cycleTypeDeclare) {
		this.cycleTypeDeclare = cycleTypeDeclare;
	}

	public String getCycleIntervalDeclare() {
		return cycleIntervalDeclare;
	}

	public void setCycleIntervalDeclare(String cycleIntervalDeclare) {
		this.cycleIntervalDeclare = cycleIntervalDeclare;
	}

	public String getCycleAdjTypeDeclare() {
		return cycleAdjTypeDeclare;
	}

	public void setCycleAdjTypeDeclare(String cycleAdjTypeDeclare) {
		this.cycleAdjTypeDeclare = cycleAdjTypeDeclare;
	}

	public String getCycleAdjValueDeclare() {
		return cycleAdjValueDeclare;
	}

	public void setCycleAdjValueDeclare(String cycleAdjValueDeclare) {
		this.cycleAdjValueDeclare = cycleAdjValueDeclare;
	}

	public String getIsAcruDelayInt() {
		return isAcruDelayInt;
	}

	public void setIsAcruDelayInt(String isAcruDelayInt) {
		this.isAcruDelayInt = isAcruDelayInt;
	}

	public String getPenaltyRadix() {
		return penaltyRadix;
	}

	public void setPenaltyRadix(String penaltyRadix) {
		this.penaltyRadix = penaltyRadix;
	}

	public String getPenaltyRatePeriod() {
		return penaltyRatePeriod;
	}

	public void setPenaltyRatePeriod(String penaltyRatePeriod) {
		this.penaltyRatePeriod = penaltyRatePeriod;
	}

	public String getPenaltyUpType() {
		return penaltyUpType;
	}

	public void setPenaltyUpType(String penaltyUpType) {
		this.penaltyUpType = penaltyUpType;
	}

	public Integer getPenaltyUpVal() {
		return penaltyUpVal;
	}

	public void setPenaltyUpVal(Integer penaltyUpVal) {
		this.penaltyUpVal = penaltyUpVal;
	}

	public String getCompoundRatePeriod() {
		return compoundRatePeriod;
	}

	public void setCompoundRatePeriod(String compoundRatePeriod) {
		this.compoundRatePeriod = compoundRatePeriod;
	}

	public String getProductStatus() {
		return productStatus;
	}

	public void setProductStatus(String productStatus) {
		this.productStatus = productStatus;
	}

	public Integer getExpireMonth() {
		return expireMonth;
	}

	public void setExpireMonth(Integer expireMonth) {
		this.expireMonth = expireMonth;
	}

	public Integer getMaxTermCnt() {
		return maxTermCnt;
	}

	public void setMaxTermCnt(Integer maxTermCnt) {
		this.maxTermCnt = maxTermCnt;
	}

	public Integer getMinTermCnt() {
		return minTermCnt;
	}

	public void setMinTermCnt(Integer minTermCnt) {
		this.minTermCnt = minTermCnt;
	}

	public String getLimitCategory() {
		return limitCategory;
	}

	public void setLimitCategory(String limitCategory) {
		this.limitCategory = limitCategory;
	}

	public String getLimitRecover() {
		return limitRecover;
	}

	public void setLimitRecover(String limitRecover) {
		this.limitRecover = limitRecover;
	}

	public String getWithdrawType() {
		return withdrawType;
	}

	public void setWithdrawType(String withdrawType) {
		this.withdrawType = withdrawType;
	}

	public String getLimitLevelList() {
		return limitLevelList;
	}

	public void setLimitLevelList(String limitLevelList) {
		this.limitLevelList = limitLevelList;
	}

	public String getWithdrawMode() {
		return withdrawMode;
	}


	public String getEstiWarnAmt() {
		return estiWarnAmt;
	}

	public void setEstiWarnAmt(String estiWarnAmt) {
		this.estiWarnAmt = estiWarnAmt;
	}

	public void setWithdrawMode(String withdrawMode) {
		this.withdrawMode = withdrawMode;
	}

	public String getWithdrawAuditType() {
		return withdrawAuditType;
	}

	public void setWithdrawAuditType(String withdrawAuditType) {
		this.withdrawAuditType = withdrawAuditType;
	}

	public String getAutoAuditMaxAmt() {
		return autoAuditMaxAmt;
	}

	public void setAutoAuditMaxAmt(String autoAuditMaxAmt) {
		this.autoAuditMaxAmt = autoAuditMaxAmt;
	}

	public Integer getWithdrawingAllowDays() {
		return withdrawingAllowDays;
	}

	public void setWithdrawingAllowDays(Integer withdrawingAllowDays) {
		this.withdrawingAllowDays = withdrawingAllowDays;
	}

	public String getWithdrawingMinAmt() {
		return withdrawingMinAmt;
	}

	public void setWithdrawingMinAmt(String withdrawingMinAmt) {
		this.withdrawingMinAmt = withdrawingMinAmt;
	}

	public String getGroupCtrlCd() {
		return groupCtrlCd;
	}

	public void setGroupCtrlCd(String groupCtrlCd) {
		this.groupCtrlCd = groupCtrlCd;
	}

	public String getCardPlace() {
		return cardPlace;
	}

	public void setCardPlace(String cardPlace) {
		this.cardPlace = cardPlace;
	}

	public String getQuotaAccount() {
		return quotaAccount;
	}

	public void setQuotaAccount(String quotaAccount) {
		this.quotaAccount = quotaAccount;
	}

	public BankCardAttributes getBankCardType() {
		return bankCardType;
	}

	public void setBankCardType(BankCardAttributes bankCardType) {
		this.bankCardType = bankCardType;
	}

	public List<RepayMethod> getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(List<RepayMethod> repayMethod) {
		this.repayMethod = repayMethod;
	}

	public AdjustmentRules getAdjustmentRules() {
		return adjustmentRules;
	}

	public void setAdjustmentRules(AdjustmentRules adjustmentRules) {
		this.adjustmentRules = adjustmentRules;
	}

	public List<Fees> getFees() {
		return fees;
	}

	public void setFees(List<Fees> fees) {
		this.fees = fees;
	}

	public RefundDirectionType getRefundDirectionType() {
		return refundDirectionType;
	}

	public void setRefundDirectionType(RefundDirectionType refundDirectionType) {
		this.refundDirectionType = refundDirectionType;
	}

	public String getXfrPrincipalRate() {
		return xfrPrincipalRate;
	}

	public void setXfrPrincipalRate(String xfrPrincipalRate) {
		this.xfrPrincipalRate = xfrPrincipalRate;
	}


	public String getHierarchySelect_01() {
		return hierarchySelect_01;
	}

	public void setHierarchySelect_01(String hierarchySelect_01) {
		this.hierarchySelect_01 = hierarchySelect_01;
	}

	public String getHierarchySelect_02() {
		return hierarchySelect_02;
	}

	public void setHierarchySelect_02(String hierarchySelect_02) {
		this.hierarchySelect_02 = hierarchySelect_02;
	}

	public String getHierarchySelect_03() {
		return hierarchySelect_03;
	}

	public void setHierarchySelect_03(String hierarchySelect_03) {
		this.hierarchySelect_03 = hierarchySelect_03;
	}

	public String getHierarchySelect_04() {
		return hierarchySelect_04;
	}

	public void setHierarchySelect_04(String hierarchySelect_04) {
		this.hierarchySelect_04 = hierarchySelect_04;
	}

	public String getHierarchySelect_05() {
		return hierarchySelect_05;
	}

	public void setHierarchySelect_05(String hierarchySelect_05) {
		this.hierarchySelect_05 = hierarchySelect_05;
	}

	public String getHierarchySelect_06() {
		return hierarchySelect_06;
	}

	public void setHierarchySelect_06(String hierarchySelect_06) {
		this.hierarchySelect_06 = hierarchySelect_06;
	}

	public String getHierarchySelect_07() {
		return hierarchySelect_07;
	}

	public void setHierarchySelect_07(String hierarchySelect_07) {
		this.hierarchySelect_07 = hierarchySelect_07;
	}

	public String getHierarchySelect_08() {
		return hierarchySelect_08;
	}

	public void setHierarchySelect_08(String hierarchySelect_08) {
		this.hierarchySelect_08 = hierarchySelect_08;
	}

	public String getHierarchySelect_09() {
		return hierarchySelect_09;
	}

	public void setHierarchySelect_09(String hierarchySelect_09) {
		this.hierarchySelect_09 = hierarchySelect_09;
	}

	public String getPmtMinAmt() {
		return pmtMinAmt;
	}

	public void setPmtMinAmt(String pmtMinAmt) {
		this.pmtMinAmt = pmtMinAmt;
	}

	public String getPmtDueDayType() {
		return pmtDueDayType;
	}

	public void setPmtDueDayType(String pmtDueDayType) {
		this.pmtDueDayType = pmtDueDayType;
	}

	public Integer getGraceDays() {
		return graceDays;
	}

	public void setGraceDays(Integer graceDays) {
		this.graceDays = graceDays;
	}

	public Integer getDdDays() {
		return ddDays;
	}

	public void setDdDays(Integer ddDays) {
		this.ddDays = ddDays;
	}

	public Integer getKeepingDdDays() {
		return keepingDdDays;
	}

	public void setKeepingDdDays(Integer keepingDdDays) {
		this.keepingDdDays = keepingDdDays;
	}

	public String getPmtDueNoticeAdvDays() {
		return pmtDueNoticeAdvDays;
	}

	public void setPmtDueNoticeAdvDays(String pmtDueNoticeAdvDays) {
		this.pmtDueNoticeAdvDays = pmtDueNoticeAdvDays;
	}

	public String getAgingType() {
		return agingType;
	}

	public void setAgingType(String agingType) {
		this.agingType = agingType;
	}


	public String getOverDueTolerRate() {
		return overDueTolerRate;
	}

	public void setOverDueTolerRate(String overDueTolerRate) {
		this.overDueTolerRate = overDueTolerRate;
	}

	public String getOverDueTolerAmt() {
		return overDueTolerAmt;
	}

	public void setOverDueTolerAmt(String overDueTolerAmt) {
		this.overDueTolerAmt = overDueTolerAmt;
	}

	public String getCpdTolerAmt() {
		return cpdTolerAmt;
	}

	public void setCpdTolerAmt(String cpdTolerAmt) {
		this.cpdTolerAmt = cpdTolerAmt;
	}

	public String getDpdTolerAmt() {
		return dpdTolerAmt;
	}

	public void setDpdTolerAmt(String dpdTolerAmt) {
		this.dpdTolerAmt = dpdTolerAmt;
	}

	public String getCollectInMaxAmt() {
		return collectInMaxAmt;
	}

	public void setCollectInMaxAmt(String collectInMaxAmt) {
		this.collectInMaxAmt = collectInMaxAmt;
	}

	public String getIsAutoWaive() {
		return isAutoWaive;
	}

	public void setIsAutoWaive(String isAutoWaive) {
		this.isAutoWaive = isAutoWaive;
	}

	public Integer getAutoWaiveCpdDays() {
		return autoWaiveCpdDays;
	}

	public void setAutoWaiveCpdDays(Integer autoWaiveCpdDays) {
		this.autoWaiveCpdDays = autoWaiveCpdDays;
	}

	public String getAutoWaiveAmt() {
		return autoWaiveAmt;
	}

	public void setAutoWaiveAmt(String autoWaiveAmt) {
		this.autoWaiveAmt = autoWaiveAmt;
	}

	public String getTerminateInd() {
		return terminateInd;
	}

	public void setTerminateInd(String terminateInd) {
		this.terminateInd = terminateInd;
	}

	public Integer getTerminateValue() {
		return terminateValue;
	}

	public void setTerminateValue(Integer terminateValue) {
		this.terminateValue = terminateValue;
	}

	public String getIsWithdrawFee() {
		return isWithdrawFee;
	}

	public void setIsWithdrawFee(String isWithdrawFee) {
		this.isWithdrawFee = isWithdrawFee;
	}

	public String getIsMulctFee() {
		return isMulctFee;
	}

	public void setIsMulctFee(String isMulctFee) {
		this.isMulctFee = isMulctFee;
	}

	public String getIsLateFee() {
		return isLateFee;
	}

	public void setIsLateFee(String isLateFee) {
		this.isLateFee = isLateFee;
	}

	public String getIsLoanServFee() {
		return isLoanServFee;
	}

	public void setIsLoanServFee(String isLoanServFee) {
		this.isLoanServFee = isLoanServFee;
	}

	public String getIsTermServFee() {
		return isTermServFee;
	}

	public void setIsTermServFee(String isTermServFee) {
		this.isTermServFee = isTermServFee;
	}

	public String getIsStampTax() {
		return isStampTax;
	}

	public void setIsStampTax(String isStampTax) {
		this.isStampTax = isStampTax;
	}

	public String getIsValueAddTax() {
		return isValueAddTax;
	}

	public void setIsValueAddTax(String isValueAddTax) {
		this.isValueAddTax = isValueAddTax;
	}

	public String getIsGuaranteeFee() {
		return isGuaranteeFee;
	}

	public void setIsGuaranteeFee(String isGuaranteeFee) {
		this.isGuaranteeFee = isGuaranteeFee;
	}

	public String getServiceFeeDeclare() {
		return serviceFeeDeclare;
	}

	public void setServiceFeeDeclare(String serviceFeeDeclare) {
		this.serviceFeeDeclare = serviceFeeDeclare;
	}

	public String getGuaranteeFeeList() {
		return GuaranteeFeeList;
	}

	public void setGuaranteeFeeList(String GuaranteeFeeList) {
		this.GuaranteeFeeList = GuaranteeFeeList;
	}

	public String getIsBroaden() {
		return isBroaden;
	}

	public void setIsBroaden(String isBroaden) {
		this.isBroaden = isBroaden;
	}

	public Integer getBroadenApplyAdvDays() {
		return broadenApplyAdvDays;
	}

	public void setBroadenApplyAdvDays(Integer broadenApplyAdvDays) {
		this.broadenApplyAdvDays = broadenApplyAdvDays;
	}

	public Integer getBroadenApplyMinPaidTerm() {
		return broadenApplyMinPaidTerm;
	}

	public void setBroadenApplyMinPaidTerm(Integer broadenApplyMinPaidTerm) {
		this.broadenApplyMinPaidTerm = broadenApplyMinPaidTerm;
	}

	public Integer getBroadenApplyIntervalTerm() {
		return broadenApplyIntervalTerm;
	}

	public void setBroadenApplyIntervalTerm(Integer broadenApplyIntervalTerm) {
		this.broadenApplyIntervalTerm = broadenApplyIntervalTerm;
	}

	public Integer getBroadenMaxCnt() {
		return broadenMaxCnt;
	}

	public void setBroadenMaxCnt(Integer broadenMaxCnt) {
		this.broadenMaxCnt = broadenMaxCnt;
	}

	public Integer getBroadenMaxTerm() {
		return broadenMaxTerm;
	}

	public void setBroadenMaxTerm(Integer broadenMaxTerm) {
		this.broadenMaxTerm = broadenMaxTerm;
	}

	public Integer getBroadenMaxTermSum() {
		return broadenMaxTermSum;
	}

	public void setBroadenMaxTermSum(Integer broadenMaxTermSum) {
		this.broadenMaxTermSum = broadenMaxTermSum;
	}

	public String getIsCycleDayChange() {
		return isCycleDayChange;
	}

	public void setIsCycleDayChange(String isCycleDayChange) {
		this.isCycleDayChange = isCycleDayChange;
	}

	public Integer getCycleDayChangeApplyAdvDays() {
		return cycleDayChangeApplyAdvDays;
	}

	public void setCycleDayChangeApplyAdvDays(Integer cycleDayChangeApplyAdvDays) {
		this.cycleDayChangeApplyAdvDays = cycleDayChangeApplyAdvDays;
	}

	public Integer getCycleDayChangeApplyMinPaidTerm() {
		return cycleDayChangeApplyMinPaidTerm;
	}

	public void setCycleDayChangeApplyMinPaidTerm(Integer cycleDayChangeApplyMinPaidTerm) {
		this.cycleDayChangeApplyMinPaidTerm = cycleDayChangeApplyMinPaidTerm;
	}

	public Integer getCycleDayChangeApplyIntervalTerm() {
		return cycleDayChangeApplyIntervalTerm;
	}

	public void setCycleDayChangeApplyIntervalTerm(Integer cycleDayChangeApplyIntervalTerm) {
		this.cycleDayChangeApplyIntervalTerm = cycleDayChangeApplyIntervalTerm;
	}

	public Integer getCycleDayChangeMaxCnt() {
		return cycleDayChangeMaxCnt;
	}

	public void setCycleDayChangeMaxCnt(Integer cycleDayChangeMaxCnt) {
		this.cycleDayChangeMaxCnt = cycleDayChangeMaxCnt;
	}

	public String getIsExtend() {
		return isExtend;
	}

	public void setIsExtend(String isExtend) {
		this.isExtend = isExtend;
	}

	public String getIsExtendAudit() {
		return isExtendAudit;
	}

	public void setIsExtendAudit(String isExtendAudit) {
		this.isExtendAudit = isExtendAudit;
	}

	public String getExtendMinPrincipal() {
		return extendMinPrincipal;
	}

	public void setExtendMinPrincipal(String extendMinPrincipal) {
		this.extendMinPrincipal = extendMinPrincipal;
	}

	public Integer getExtendMinTerm() {
		return extendMinTerm;
	}

	public void setExtendMinTerm(Integer extendMinTerm) {
		this.extendMinTerm = extendMinTerm;
	}

	public String getIsShorten() {
		return isShorten;
	}

	public void setIsShorten(String isShorten) {
		this.isShorten = isShorten;
	}

	public String getShortenMinPrincipal() {
		return shortenMinPrincipal;
	}

	public void setShortenMinPrincipal(String shortenMinPrincipal) {
		this.shortenMinPrincipal = shortenMinPrincipal;
	}

	public String getShortenPmtMinAmt() {
		return shortenPmtMinAmt;
	}

	public void setShortenPmtMinAmt(String shortenPmtMinAmt) {
		this.shortenPmtMinAmt = shortenPmtMinAmt;
	}

	public String getIsShrink() {
		return isShrink;
	}

	public void setIsShrink(String isShrink) {
		this.isShrink = isShrink;
	}

	public String getShrinkMinPrincipal() {
		return shrinkMinPrincipal;
	}

	public void setShrinkMinPrincipal(String shrinkMinPrincipal) {
		this.shrinkMinPrincipal = shrinkMinPrincipal;
	}

	public String getShrinkPmtMinAmt() {
		return shrinkPmtMinAmt;
	}

	public void setShrinkPmtMinAmt(String shrinkPmtMinAmt) {
		this.shrinkPmtMinAmt = shrinkPmtMinAmt;
	}

	public String getAdvSettleInd() {
		return advSettleInd;
	}

	public void setAdvSettleInd(String advSettleInd) {
		this.advSettleInd = advSettleInd;
	}

	public Integer getAdvSettleApplyAdvDays() {
		return advSettleApplyAdvDays;
	}

	public void setAdvSettleApplyAdvDays(Integer advSettleApplyAdvDays) {
		this.advSettleApplyAdvDays = advSettleApplyAdvDays;
	}

	public Integer getAdvSettleDeductAdvDays() {
		return advSettleDeductAdvDays;
	}

	public void setAdvSettleDeductAdvDays(Integer advSettleDeductAdvDays) {
		this.advSettleDeductAdvDays = advSettleDeductAdvDays;
	}

	public String getReturnInd() {
		return returnInd;
	}

	public void setReturnInd(String returnInd) {
		this.returnInd = returnInd;
	}

	public Integer getReturnForFreeDays() {
		return returnForFreeDays;
	}

	public void setReturnForFreeDays(Integer returnForFreeDays) {
		this.returnForFreeDays = returnForFreeDays;
	}

	public String getCoOperationNo() {
		return coOperationNo;
	}

	public void setCoOperationNo(String coOperationNo) {
		this.coOperationNo = coOperationNo;
	}

	public String getCoOperationName() {
		return coOperationName;
	}

	public void setCoOperationName(String coOperationName) {
		this.coOperationName = coOperationName;
	}

	public String getProductType() {
		return productType;
	}

	public void setProductType(String productType) {
		this.productType = productType;
	}

	public String getFundPlanCd() {
		return fundPlanCd;
	}

	public void setFundPlanCd(String fundPlanCd) {
		this.fundPlanCd = fundPlanCd;
	}

	public String getMerchantPlanCd() {
		return merchantPlanCd;
	}

	public void setMerchantPlanCd(String merchantPlanCd) {
		this.merchantPlanCd = merchantPlanCd;
	}

	public String getSetupMode() {
		return setupMode;
	}

	public void setSetupMode(String setupMode) {
		this.setupMode = setupMode;
	}

	public String getPayOrgCd() {
		return payOrgCd;
	}

	public void setPayOrgCd(String payOrgCd) {
		this.payOrgCd = payOrgCd;
	}

	public String getHierarchySelect_0C() {
		return hierarchySelect_0C;
	}

	public void setHierarchySelect_0C(String hierarchySelect_0C) {
		this.hierarchySelect_0C = hierarchySelect_0C;
	}

	public String getHierarchySelect_00() {
		return hierarchySelect_00;
	}

	public void setHierarchySelect_00(String hierarchySelect_00) {
		this.hierarchySelect_00 = hierarchySelect_00;
	}

	public String getAutoWithdrawDayLimit() {
		return autoWithdrawDayLimit;
	}

	public void setAutoWithdrawDayLimit(String autoWithdrawDayLimit) {
		this.autoWithdrawDayLimit = autoWithdrawDayLimit;
	}

	public String getListHierData() {
		return listHierData;
	}

	public void setListHierData(String listHierData) {
		this.listHierData = listHierData;
	}

	public String getIsAdvSettleAudit() {
		return isAdvSettleAudit;
	}

	public void setIsAdvSettleAudit(String isAdvSettleAudit) {
		this.isAdvSettleAudit = isAdvSettleAudit;
	}

	public String getGuaranteePartnerCd() {
		return guaranteePartnerCd;
	}

	public void setGuaranteePartnerCd(String guaranteePartnerCd) {
		this.guaranteePartnerCd = guaranteePartnerCd;
	}

	public String getAgentPartnerCd() {
		return agentPartnerCd;
	}

	public void setAgentPartnerCd(String agentPartnerCd) {
		this.agentPartnerCd = agentPartnerCd;
	}

	public AgentFeeType getAgentFeeType() {
		return agentFeeType;
	}

	public void setAgentFeeType(AgentFeeType agentFeeType) {
		this.agentFeeType = agentFeeType;
	}

	public BigDecimal getAgentFeeRate() {
		return agentFeeRate;
	}

	public void setAgentFeeRate(BigDecimal agentFeeRate) {
		this.agentFeeRate = agentFeeRate;
	}

	public String getGlProductCd() {
		return glProductCd;
	}

	public void setGlProductCd(String glProductCd) {
		this.glProductCd = glProductCd;
	}

	public String getIsCycleDayChangeAudit() {
		return isCycleDayChangeAudit;
	}

	public void setIsCycleDayChangeAudit(String isCycleDayChangeAudit) {
		this.isCycleDayChangeAudit = isCycleDayChangeAudit;
	}

	public Indicator getIsCompen() {
		return isCompen;
	}

	public void setIsCompen(Indicator isCompen) {
		this.isCompen = isCompen;
	}

	public PartnerType getCompenPartnerType() {
		return compenPartnerType;
	}

	public void setCompenPartnerType(PartnerType compenPartnerType) {
		this.compenPartnerType = compenPartnerType;
	}

	public Indicator getIsNeedAuditCompen() {
		return isNeedAuditCompen;
	}

	public void setIsNeedAuditCompen(Indicator isNeedAuditCompen) {
		this.isNeedAuditCompen = isNeedAuditCompen;
	}

	public String getCompenTigger() {
		return compenTigger;
	}

	public void setCompenTigger(String compenTigger) {
		this.compenTigger = compenTigger;
	}

	public String getCompenFeeDef() {
		return compenFeeDef;
	}

	public void setCompenFeeDef(String compenFeeDef) {
		this.compenFeeDef = compenFeeDef;
	}

	public String getCycleIntervalTypeDeclare() {
		return cycleIntervalTypeDeclare;
	}

	public void setCycleIntervalTypeDeclare(String cycleIntervalTypeDeclare) {
		this.cycleIntervalTypeDeclare = cycleIntervalTypeDeclare;
	}

	public String getIsActualDaysInterestMapDeclare() {
		return isActualDaysInterestMapDeclare;
	}

	public void setIsActualDaysInterestMapDeclare(String isActualDaysInterestMapDeclare) {
		this.isActualDaysInterestMapDeclare = isActualDaysInterestMapDeclare;
	}

	public AdvSettleCurrServFeeInd getAdvSettleCurrServFeeInd() {
		return advSettleCurrServFeeInd;
	}

	public void setAdvSettleCurrServFeeInd(AdvSettleCurrServFeeInd advSettleCurrServFeeInd) {
		this.advSettleCurrServFeeInd = advSettleCurrServFeeInd;
	}

	public String getStmtDayType() {
		return stmtDayType;
	}

	public void setStmtDayType(String stmtDayType) {
		this.stmtDayType = stmtDayType;
	}

	public String getFixDate() {
		return fixDate;
	}

	public void setFixDate(String fixDate) {
		this.fixDate = fixDate;
	}

	public String getCycleAdjType() {
		return cycleAdjType;
	}

	public void setCycleAdjType(String cycleAdjType) {
		this.cycleAdjType = cycleAdjType;
	}

	public Integer getCycleAdjValue() {
		return cycleAdjValue;
	}

	public void setCycleAdjValue(Integer cycleAdjValue) {
		this.cycleAdjValue = cycleAdjValue;
	}
	/**
	 * 按实际天数计算利息
	 */
	private String isMonCountDay;
	public String getIsMonCountDay() {
		return isMonCountDay;
	}

	public void setIsMonCountDay(String isMonCountDay) {
		this.isMonCountDay = isMonCountDay;
	}
	/**
	 * 手续费基数
	 */
	@PropertyInfo(name="手续费基数", length=10)
	private String radix_compenFeeDef;

	public String getRadix_compenFeeDef() {
		return radix_compenFeeDef;
	}

	public void setRadix_compenFeeDef(String radix_compenFeeDef) {
		this.radix_compenFeeDef = radix_compenFeeDef;
	}

	public String getProflag() {
		return proflag;
	}

	public void setProflag(String proflag) {
		this.proflag = proflag;
	}

	public String getAcctingMode() {
		return acctingMode;
	}

	public void setAcctingMode(String acctingMode) {
		this.acctingMode = acctingMode;
	}

	public String getIsJointLoan() {
		return isJointLoan;
	}

	public void setIsJointLoan(String isJointLoan) {
		this.isJointLoan = isJointLoan;
	}
}
