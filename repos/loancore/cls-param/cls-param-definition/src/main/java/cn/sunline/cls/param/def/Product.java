package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 产品定义
 *
 * @author yuyang
 */
public class Product implements Serializable {

	/******************** 基础信息 ********************/

	/**
	 * 产品代码
	 */
	@PropertyInfo(name="产品代码", length=8)
	public String productCd;

	/**
	 * 产品名称
	 */
	@PropertyInfo(name="产品名称", length=40)
	public String productName;

	/**
	 * 产品类型 (数据字典中取)
	 */
	@PropertyInfo(name="产品类型", length=1)
	public String productType;

	/**
	 * 分期类型
	 */
	@PropertyInfo(name="分期类型", length=1)
	public LoanType loanType;

	/**
	 * 资产类型
	 */
	@PropertyInfo(name="资产类型", length=1)
	public AssetType assetsType;

	/**
	 * 描述
	 */
	@PropertyInfo(name="描述", length=40)
	public String description;

	/**
	 * 产品组代码
	 * {@link ProductGroup #productGroupCd}
	 */
	@PropertyInfo(name="产品组代码", length=8)
	public String productGroupCd;

	/**
	 * 子产品期数列表
	 * {@link ProductSub #cycleCnt}
	 */
	@PropertyInfo(name="子产品期数列表", length=2)
	public List<Integer> cycleCntList;

	/**
	 * 支付机构代码
	 *  暂时直接指定支付机构代码
	 */
	@PropertyInfo(name="支付机构代码", length=40)
	public String payOrgCd;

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
	 * 还款方式
	 */
	@PropertyInfo(name="还款方式", length=20)
	public List<RepayMethod> repayMethod;

	/**
	 * 核算方式 2019-6月新增
	 */
	public AcctingMode acctingMode;

	/**
	 * 是否联合贷款(是否支持下游资方) 2019-6月新增
	 */
	public Indicator isJointLoan;

	/**
	 * 到期还款日合并规则
	 */
	@PropertyInfo(name="到期还款日合并规则", length=1)
	public StmtDayType stmtDayType;

	/**
	 * 产品固定还款日期
	 */
	@PropertyInfo(name="产品固定还款日期", length=2)
	public Integer fixDate;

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
	public CycleAdjType cycleAdjType;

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
	 * 周期类型
	 * <p>eg.
	 * <table border>
	 * <tr><th>{@link #cycleTypeMap}</th><th>{@link #cycleIntervalMap}</th><th>cycle</th>
	 * <tr align=right><td>M</td><td>1</td><td>1个月</td>
	 * <tr align=right><td>D</td><td>7</td><td>7天</td>
	 */
	@PropertyInfo(name="周期类型", length=1)
	public Map<RepayMethod, CycleType> cycleTypeMap;

	/**
	 * 周期间隔类型
	 * 一次性还本付息 {@link #repayMethod}
	 */
	@PropertyInfo(name="周期间隔类型", length=2)
	public Map<RepayMethod, CycleIntervalType> cycleIntervalType;

	/**
	 * 周期间隔值
	 * 随借随还 一次性还本付息 {@link #repayMethod}
	 * <p>eg.
	 * <table border>
	 * <tr><th>{@link #cycleTypeMap}</th><th>{@link #cycleIntervalMap}</th><th>cycle</th>
	 * <tr align=right><td>M</td><td>1</td><td>1个月</td>
	 * <tr align=right><td>D</td><td>7</td><td>7天</td>
	 */
	@PropertyInfo(name="周期间隔值", length=2)
	public Map<RepayMethod, Integer> cycleIntervalMap;

	/**
	 * 按实际天数计算利息
	 */
	@PropertyInfo(name="按实际天数计算利息", length=1)
	public Map<RepayMethod, Indicator> isActualDaysInterestMap;


	/**
	 * 结息日月末调整类型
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
	public Map<RepayMethod, CycleAdjType> cycleAdjTypeMap;

	/**
	 * 结息日月末调整值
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
	public Map<RepayMethod, Integer> cycleAdjValueMap;

	/**
	 * 等额本息调整规则
	 */
	@PropertyInfo(name = "等额本息调整规则", length = 4)
	public AdjustmentRules adjustmentRules;

	/**
	 * 额度账户
	 */
	@PropertyInfo(name = "额度账户", length = 32)
	public String  quotaAccount;

	/**
	 * 是否计逾期利息
	 */
	@PropertyInfo(name="是否计逾期利息", length=1)
	public Indicator isAcruDelayInt;

	/**
	 * 罚息计息基数
	 */
	@PropertyInfo(name="罚息计息基数", length=25)
	public BucketRadix penaltyRadix;

	/**
	 * 罚息利率单位
	 */
	@PropertyInfo(name="罚息利率单位", length=1)
	public RatePeriod penaltyRatePeriod;

	/**
	 * 罚息利率升档类型
	 * <p>eg.
	 * <table border>
	 * <tr><th>{@link #penaltyUpType}</th><th>{@link #penaltyUpVal}</th><th>结果</th>
	 * <tr align=right><td>N|不启用</td><td>null</td><td>不启用升档罚息利率</td>
	 * <tr align=right><td>A|账龄</td><td>3</td><td>账龄到达3时,启用升档利率</td>
	 * <tr align=right><td>O|逾期天数</td><td>30</td><td>逾期30天,启用升档利率</td>
	 * <tr align=right><td>C|cpd天数</td><td>60</td><td>cpd逾期60天,启用升档利率</td>
	 * <tr align=right><td>D|dpd天数</td><td>90</td><td>dpd逾期90天,启用升档利率</td>
	 */
	@PropertyInfo(name="罚息利率升档类型", length=1)
	public PenaltyUpType penaltyUpType;

	/**
	 * 罚息利率升档值
	 * <p>eg.
	 * <table border>
	 * <tr><th>{@link #penaltyUpType}</th><th>{@link #penaltyUpVal}</th><th>结果</th>
	 * <tr align=right><td>N|不启用</td><td>null</td><td>不启用升档罚息利率</td>
	 * <tr align=right><td>A|账龄</td><td>3</td><td>账龄到达3时,启用升档利率</td>
	 * <tr align=right><td>O|逾期天数</td><td>30</td><td>逾期30天,启用升档利率</td>
	 * <tr align=right><td>C|cpd天数</td><td>60</td><td>cpd逾期60天,启用升档利率</td>
	 * <tr align=right><td>D|dpd天数</td><td>90</td><td>dpd逾期90天,启用升档利率</td>
	 */
	@PropertyInfo(name="罚息利率升档值", length=1)
	public Integer penaltyUpVal;

	/**
	 * 复利利率单位
	 */
	@PropertyInfo(name="复利利率单位", length=1)
	public RatePeriod compoundRatePeriod;

	/**
	 * 最大账单日修改次数/年
	 */
//	@PropertyInfo(name="最大账单日修改次数", length=2)
//	public Integer cycleChangeMax;

	/**
	 * 账单记录保留期限
	 */
//	@PropertyInfo(name="账单记录保留期限", length=2)
//	public Integer stmtKeepMonth;

	/**
	 * IRR
	 */
	@PropertyInfo(name="综合利率IRR", length=2)
	public Integer stmtKeepMonth;

	/**
	 * 是否启用
	 */
	@PropertyInfo(name="是否启用", length=1)
	public Indicator productStatus;


	/******************** 额度控制 ********************/

	/**
	 * 额度用途种类
	 */
	@PropertyInfo(name="额度用途种类", length=1)
	public String limitCategory;

	/**
	 * 是否控制商户/分支机构/合作机构 的额度/规模
	 */

	/**
	 * 额度恢复类型
	 */
	@PropertyInfo(name="额度恢复类型", length=1)
	public LimitRecover limitRecover;

	/**
	 * 用信类型
	 */
	@PropertyInfo(name="用信类型", length=1)
	public WithdrawType withdrawType;

	/**
	 * 产品默认有效期限(月)
	 */
	@PropertyInfo(name="产品默认有效期限(月)", length=2)
	public Integer expireMonth;

	/**
	 * 共享额度
	 */
	@PropertyInfo(name="共享额度", length=1)
	public List<LimitLevel> limitLevelList;

	/**
	 * 息费是否占用额度
	 */
//	@PropertyInfo(name="息费是否占用额度", length=1)
//	public Indicator intOccupyLimit;

	/**
	 * 额度账户
	 */
	@PropertyInfo(name="额度账户", length=32)
	public String exLmtAcctNo;

	/******************** 放款相关 ********************/

	/**
	 * 开户模式
	 */
	@PropertyInfo(name="开户模式", length=1)
	public SetupMode setupMode;

	/**
	 * 放款模式
	 */
	@PropertyInfo(name="放款模式", length=1)
	public WithdrawMode withdrawMode;


	@PropertyInfo(name="放款银行卡类型", length = 23)
	public BankCardAttributes bankCardType;


	/**
	 * 估算报警阈值
	 */
	@PropertyInfo(name="估算报警阈值", length=1)
	public BigDecimal estiWarnAmt;

	/**
	 * 提款款审核方式
	 */
	@PropertyInfo(name="提款审核方式", length=1)
	public WithdrawAuditType withdrawAuditType;

	/**
	 * 转人工审核阈值
	 */
	@PropertyInfo(name="转人工审核阈值", length=15)
	public BigDecimal autoAuditMaxAmt;

	/**
	 * 自动放款日限额
	 */
	@PropertyInfo(name="自动放款日限额", length=15)
	public BigDecimal autoWithdrawDayLimit;

	/**
	 * 提款有效天数
	 */
	@PropertyInfo(name="提款有效天数", length=3)
	public Integer withdrawingAllowDays;

	/**
	 * 提款最小金额
	 */
	@PropertyInfo(name="提款最小金额", length=15)
	public BigDecimal withdrawingMinAmt;

	/**
	 * 合同模板代码
	 */



	/******************** 还款相关 ********************/

	/**
	 * 还款冲销表代码
	 * key - fundPartnerCd|tag
	 * value - hierarchyTableCd
	 * <p>eg.
	 * <table border>
	 * <tr><th>fundPartnerCd|tag</th><th>描述</th>
	 * <tr align=right><td>bosc|pay</td><td>上海银行支付</td>
	 * <tr align=right><td>sh|pay</td><td>数禾支付</td>
	 * <tr align=right><td>sh|coup</td><td>数禾优惠券</td>
	 */
	@PropertyInfo(name="还款冲销表代码", length=12)
	public Map<String, String> hierarchyTableMap;



	/**
	 * 主动还款最小金额
	 */
	@PropertyInfo(name="主动还款最小金额", length=15)
	public BigDecimal pmtMinAmt;

	/**
	 * 到期还款日类型
	 * <p>eg.
	 * <table border>
	 * <tr><th>{@link #pmtDueDayType}</th><th>{@link #}</th><th>cycleDate</th><th>pmtDueDate</th>
	 * <tr align=right><td>C</td><td>null</td><td>20160828</td><td>20160828</td>
	 * <tr align=right><td>D</td><td>5</td><td>20160805</td><td>20160810</td>
	 * <tr align=right><td>D</td><td>5</td><td>20160810</td><td>20160815</td>
	 */
	@PropertyInfo(name="到期还款日类型", length=1)
	public PmtDueDayType pmtDueDayType;


	/**
	 * 到期还款宽限天数
	 */
	@PropertyInfo(name="到期还款宽限天数", length=2)
	public Integer graceDays;


	/**
	 * 约定还款提前天数 如果为空则不约扣
	 */
	@PropertyInfo(name="约定还款提前天数", length=2)
	public Integer ddDays;

	/**
	 * 持续约定扣款天数
	 */
	@PropertyInfo(name="持续约定扣款天数", length=2)
	public Integer keepingDdDays;

	/**
	 * 到期还款提醒提前天数
	 * </br>支持","分隔
	 */
	@PropertyInfo(name="到期还款提醒提前天数", length=1)
	public String pmtDueNoticeAdvDays;

	/**
	 * 是否享受免息期
	 */
//	@PropertyInfo(name="是否享受免息期", length=1)
//	public Indicator isInterestWaive;

	/**
	 * 银行卡存放位置
	 */
	@PropertyInfo(name="银行卡存放位置", length=1)
	public CardPlace cardPlace;

	/**
	 * 延迟监管报送天数
	 */
	@PropertyInfo(name = "延迟监管报送天数", length = 2)
	public Integer superviseDays;

	/**
	 * 还款当日是否收息
	 */
	@PropertyInfo(name = "还款当日是否收息", length = 1)
	public Indicator isRepayTodayAcruInt;





	/******************** 贷后相关 ********************/

	/**
	 * 账龄提升日类型
	 */
	@PropertyInfo(name="账龄提升日类型", length=1)
	public AgingType agingType;

	/**
	 * 拖欠容差比例
	 */
//	@PropertyInfo(name="拖欠容差比例", length=7, precision=4)
//	public BigDecimal overDueTolerRate;

	/**
	 * 拖欠容差金额
	 */
//	@PropertyInfo(name="拖欠容差金额", length=15, precision=2)
//	public BigDecimal overDueTolerAmt;

	/**
	 * 免催最大金额
	 */
	@PropertyInfo(name="免催最大金额", length=2)
	public BigDecimal collectInMaxAmt;

	/**
	 * 溢缴款转出距离结息日提前天数
	 */
//	@PropertyInfo(name="溢缴款转出距离结息日提前天数", length=2)
//	public Integer depositXfrAdvDays;

	/**
	 * 贷款停息费标识
	 */
	@PropertyInfo(name="贷款停息费标识", length=1)
	public TerminateInd terminateInd;

	/**
	 * 停息费值
	 */
	@PropertyInfo(name="停息费值", length=3)
	public Integer terminateValue;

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


	/******************** 费项定义 ********************/

	/**
	 * 是否收取提款提货手续费
	 */
	@PropertyInfo(name="是否收取提款提货手续费", length=1)
	public Indicator isWithdrawFee;

	/**
	 *   逾期违约金
	 */
	public Indicator overdueLiquidatedDamages;

	/**
	 *   自定义费项
	 */
	public  List<Fees> fees ;

	/**
	 * 是否收取罚金
	 */
	@PropertyInfo(name="是否收取罚金", length=1)
	public Indicator isMulctFee;

	/**
	 * 是否收取滞纳金
	 */
	@PropertyInfo(name="是否收取滞纳金", length=1)
	public Indicator isLateFee;

	/**
	 * 是否收取贷款服务费
	 */
	@PropertyInfo(name="是否收取贷款服务费", length=1)
	public Indicator isLoanServFee;

	/**
	 * 是否收取分期服务费
	 */
	@PropertyInfo(name="是否收取分期服务费", length=1)
	public Indicator isTermServFee;

	/**
	 * 是否收取印花税
	 */
	@PropertyInfo(name="是否收取印花税", length=1)
	public Indicator isStampTax;

	/**
	 * 是否收取增值税
	 */
	@PropertyInfo(name="是否收取增值税", length=1)
	public Indicator isValueAddTax;

	/**
	 * 是否支持担保费
	 */
	@PropertyInfo(name="是否支持担保费", length=1)
	public Indicator isGuaranteeFee;

	/**
	 * 其他服务费定义
	 * 定价在子产品{@link ProductSub #serviceFeeList}
	 * key - serviceFeeCd
	 * value - ServiceFeeName
	 */
	@PropertyInfo(name="其他服务费定义", length=1)
	public Map<String, String> serviceFeeDeclare;

	/**
	 * 灵活包包含服务列表
	 */
	@PropertyInfo(name="灵活包包含服务列表", length=1)
	public List<LoanAction> GuaranteeFeeList;



	/******************** 贷后服务 ********************/

	/******************** 还款日变更 ********************/

	/**
	 * 是否支持还款日变更
	 */
	@PropertyInfo(name="是否支持还款日变更", length=1)
	public Indicator isCycleDayChange;

	/**
	 * 是否支持还款日变更审核
	 */
	@PropertyInfo(name="是否支持还款日变更审核", length=1)
	public Indicator isCycleDayChangeAudit;

	/**
	 * 还款日变更最小周期天数
	 */
	@PropertyInfo(name="还款日变更最小周期天数", length=2)
	public Integer cycleDayChangeTermMinDays;

	/**
	 * 还款日变更申请足额还款期数
	 */
	@PropertyInfo(name="还款日变更申请足额还款期数", length=2)
	public Integer cycleDayChangeApplyMinPaidTerm;

	/**
	 * 还款日变更再次申请距离上次足额还款期数
	 */
	@PropertyInfo(name="还款日变更再次申请距离上次足额还款期数", length=2)
	public Integer cycleDayChangeApplyIntervalTerm;

	/**
	 * 还款日变更最大次数
	 */
	@PropertyInfo(name="还款日变更最大次数", length=2)
	public Integer cycleDayChangeMaxCnt;


	/******************** 展期相关 ********************/

	/**
	 * 是否支持展期
	 */
	@PropertyInfo(name="是否支持展期", length=1)
	public Indicator isExtend;

	/**
	 * 是否支持展期审核
	 */
	@PropertyInfo(name="是否支持展期审核", length=1)
	public Indicator isExtendAudit;

	/**
	 * 展期最小本金
	 */
	@PropertyInfo(name="展期最小本金", length=15, precision=2)
	public BigDecimal extendMinPrincipal;

	/**
	 * 展期最小期数
	 */
	@PropertyInfo(name="展期最小期数", length=15, precision=2)
	public Integer extendMinTerm;


	/******************** 缩期相关 ********************/

	/**
	 * 是否支持缩期
	 */
	@PropertyInfo(name="是否支持缩期", length=1)
	public Indicator isShorten;

	/**
	 * 是否支持缩期审核
	 */
	@PropertyInfo(name="是否支持缩期审核", length=1)
	public Indicator isShortenAudit;

	/**
	 * 缩期最小本金
	 */
//	@PropertyInfo(name="缩期最小本金", length=15, precision=2)
//	public BigDecimal shortenMinPrincipal;

	/**
	 * 缩期最小还款额
	 */
//	@PropertyInfo(name="缩期最小还款额", length=15, precision=2)
//	public BigDecimal shortenPmtMinAmt;

	/**
	 * 缩期最小期数
	 */
//	@PropertyInfo(name="缩期最小期数", length=15, precision=2)
//	public Integer shortenMinTerm;


	/******************** 降额相关 ********************/

	/**
	 * 是否支持降额
	 */
	@PropertyInfo(name="是否支持降额", length=1)
	public Indicator isShrink;

	/**
	 * 是否支持降额审核
	 */
	@PropertyInfo(name="是否支持降额审核", length=1)
	public Indicator isShrinkAudit;

//	/**
//	 * 降额最小本金
//	 */
//	@PropertyInfo(name="降额最小本金", length=15, precision=2)
//	public BigDecimal shrinkMinPrincipal;

//	/**
//	 * 降额最小还款额
//	 */
//	@PropertyInfo(name="降额最小还款额", length=15, precision=2)
//	public BigDecimal shrinkPmtMinAmt;


	/******************** 提前结清 ********************/

	/**
	 * 提前结清标识
	 */
	@PropertyInfo(name="提前结清标识", length=1)
	public Indicator advSettleInd;

	/**
	 * 是否支持提前结清审核
	 */
	@PropertyInfo(name="提前结清审核标识", length=1)
	public Indicator isAdvSettleAudit;

	/**
	 * 提前结清当期服务费标准
	 */
	@PropertyInfo(name="提前结清当期服务费标准", length=1)
	public AdvSettleCurrServFeeInd advSettleCurrServFeeInd;

	/**
	 * 提前结清退还服务费标准
	 */
//	@PropertyInfo(name="提前结清退还服务费标准", length=1)
//	public AdvSettleReturnServFeeInd advSettleReturnServFeeInd;

	/**
	 * 提前结清申请提前天数
	 */
	@PropertyInfo(name="提前结清申请提前天数", length=3)
	public Integer advSettleApplyAdvDays;

	/**
	 * 提前还款扣款提前天数
	 */
	@PropertyInfo(name="提前还款申请扣款提前天数",length=2)
	public Integer advSettleDeductAdvDays;


	/******************** 退货相关 ********************/

	/**
	 * 退货支持标志
	 */
	@PropertyInfo(name="退货支持标志", length=1)
	public Indicator returnInd;

	/**
	 * 退款方向
	 */
	@PropertyInfo(name="退款方向", length=2)
	public RefundDirectionType refundDirectionType;

	/**
	 * 是否支持退货审核
	 */
	@PropertyInfo(name="退货支持标志审核", length=1)
	public Indicator isReturnAudit;


	/**
	 * 免费退货最大天数
	 */
	@PropertyInfo(name="免费退货最长天数", length=2)
	public Integer returnForFreeDays;



	/******************** 合作管理 ********************/

	/**
	 * 资金计划代码
	 * 对应资管系统资金计划
	 */
	@PropertyInfo(name="资金计划代码", length=16)
	public String fundsPlanCd;

	/**
	 * 商户计划代码
	 * {@link MerchantPlan #merchantPlanCd}
	 */
	@PropertyInfo(name="商户计划代码", length=40)
	public String merchantPlanCd;

	/**
	 * 保障服务方代码
	 */
	@PropertyInfo(name="保障服务方代码", length=40)
	public String guaranteePartnerCd;

	/**
	 * 渠道协作方代码
	 */
	@PropertyInfo(name="渠道协作方代码", length=40)
	public String agentPartnerCd;

	/**
	 * 代渠道协作方收费方式
	 */
	@PropertyInfo(name="代渠道协作方收费方式", length=1)
	public AgentFeeType agentFeeType;

	/**
	 * 代渠道协作方收费率/比例
	 */
	@PropertyInfo(name="代渠道协作方收费率/比例", length=12, precision=8)
	public BigDecimal agentFeeRate;



	/*************************代偿***********************/
	/**
	 * 是否支持代偿
	 */
	@PropertyInfo(name="是否支持代偿", length=1)
	public Indicator isCompen;
	/**
	 * 合作方类型
	 */
	@PropertyInfo(name="合作方类型", length=20)
	public PartnerType compenPartnerType;
	/**
	 * 是否支持代偿审核
	 */
	@PropertyInfo(name = "是否支持代偿审核", length = 1)
	public Indicator isNeedAuditCompen;
	/**
	 * 代偿触发条件
	 */
	@PropertyInfo(name="代偿触发条件")
	public Map<CompenTriggerType,String> compenTigger;
	/**
	 * 代偿手续费
	 */
	public ChargeFeeDef compenFeeDef;

	/**
	 * 产品风险定价参数
	 */
	@PropertyInfo(name="产品风险定价参数")
	public ProductRiskLv productRiskLv;

	/*************************放款额度上限控制***********************/
	/**
	 * 产品额度上限
	 */
	private Integer upperLimitOfProductAccount;
	/**
	 * 是否支持灵活还款
	 */
	private String supportAnyRepayInd;

	//是否支持逾期非逾期同时还款
	private String supportDueAndUndueRepay;

	//是否支持打包还款
	private String supportPackingRepay;
	//是否支持逾期前部分还款
	private String supportPartRepayBeforeOverDue;
	//是否支持逾期后部分还款
	private String supportPartRepayAfterOverDue;

	public String getSupportDueAndUndueRepay() {
		return supportDueAndUndueRepay;
	}

	public void setSupportDueAndUndueRepay(String supportDueAndUndueRepay) {
		this.supportDueAndUndueRepay = supportDueAndUndueRepay;
	}

	public String getSupportPackingRepay() {
		return supportPackingRepay;
	}

	public void setSupportPackingRepay(String supportPackingRepay) {
		this.supportPackingRepay = supportPackingRepay;
	}

	public String getSupportPartRepayBeforeOverDue() {
		return supportPartRepayBeforeOverDue;
	}

	public void setSupportPartRepayBeforeOverDue(String supportPartRepayBeforeOverDue) {
		this.supportPartRepayBeforeOverDue = supportPartRepayBeforeOverDue;
	}

	public String getSupportPartRepayAfterOverDue() {
		return supportPartRepayAfterOverDue;
	}

	public void setSupportPartRepayAfterOverDue(String supportPartRepayAfterOverDue) {
		this.supportPartRepayAfterOverDue = supportPartRepayAfterOverDue;
	}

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

	public String getProductType() {
		return productType;
	}

	public void setProductType(String productType) {
		this.productType = productType;
	}

	public LoanType getLoanType() {
		return loanType;
	}

	public void setLoanType(LoanType loanType) {
		this.loanType = loanType;
	}

	public AssetType getAssetsType() {
		return assetsType;
	}

	public void setAssetsType(AssetType assetsType) {
		this.assetsType = assetsType;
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

	public List<Integer> getCycleCntList() {
		return cycleCntList;
	}

	public void setCycleCntList(List<Integer> cycleCntList) {
		this.cycleCntList = cycleCntList;
	}

	public String getPayOrgCd() {
		return payOrgCd;
	}

	public void setPayOrgCd(String payOrgCd) {
		this.payOrgCd = payOrgCd;
	}

	public String getGlProductCd() {
		return glProductCd;
	}

	public void setGlProductCd(String glProductCd) {
		this.glProductCd = glProductCd;
	}

	public String getSmsProductCd() {
		return smsProductCd;
	}

	public void setSmsProductCd(String smsProductCd) {
		this.smsProductCd = smsProductCd;
	}

	public List<RepayMethod> getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(List<RepayMethod> repayMethod) {
		this.repayMethod = repayMethod;
	}

	public AcctingMode getAcctingMode() {
		return acctingMode;
	}

	public void setAcctingMode(AcctingMode acctingMode) {
		this.acctingMode = acctingMode;
	}

	public Indicator getIsJointLoan() {
		return isJointLoan;
	}

	public void setIsJointLoan(Indicator isJointLoan) {
		this.isJointLoan = isJointLoan;
	}

	public StmtDayType getStmtDayType() {
		return stmtDayType;
	}

	public void setStmtDayType(StmtDayType stmtDayType) {
		this.stmtDayType = stmtDayType;
	}

	public Integer getFixDate() {
		return fixDate;
	}

	public void setFixDate(Integer fixDate) {
		this.fixDate = fixDate;
	}

	public CycleAdjType getCycleAdjType() {
		return cycleAdjType;
	}

	public void setCycleAdjType(CycleAdjType cycleAdjType) {
		this.cycleAdjType = cycleAdjType;
	}

	public Integer getCycleAdjValue() {
		return cycleAdjValue;
	}

	public void setCycleAdjValue(Integer cycleAdjValue) {
		this.cycleAdjValue = cycleAdjValue;
	}

	public Map<RepayMethod, CycleType> getCycleTypeMap() {
		return cycleTypeMap;
	}

	public void setCycleTypeMap(Map<RepayMethod, CycleType> cycleTypeMap) {
		this.cycleTypeMap = cycleTypeMap;
	}

	public Map<RepayMethod, CycleIntervalType> getCycleIntervalType() {
		return cycleIntervalType;
	}

	public void setCycleIntervalType(Map<RepayMethod, CycleIntervalType> cycleIntervalType) {
		this.cycleIntervalType = cycleIntervalType;
	}

	public Map<RepayMethod, Integer> getCycleIntervalMap() {
		return cycleIntervalMap;
	}

	public void setCycleIntervalMap(Map<RepayMethod, Integer> cycleIntervalMap) {
		this.cycleIntervalMap = cycleIntervalMap;
	}

	public Map<RepayMethod, Indicator> getIsActualDaysInterestMap() {
		return isActualDaysInterestMap;
	}

	public void setIsActualDaysInterestMap(Map<RepayMethod, Indicator> isActualDaysInterestMap) {
		this.isActualDaysInterestMap = isActualDaysInterestMap;
	}

	public Map<RepayMethod, CycleAdjType> getCycleAdjTypeMap() {
		return cycleAdjTypeMap;
	}

	public void setCycleAdjTypeMap(Map<RepayMethod, CycleAdjType> cycleAdjTypeMap) {
		this.cycleAdjTypeMap = cycleAdjTypeMap;
	}

	public Map<RepayMethod, Integer> getCycleAdjValueMap() {
		return cycleAdjValueMap;
	}

	public void setCycleAdjValueMap(Map<RepayMethod, Integer> cycleAdjValueMap) {
		this.cycleAdjValueMap = cycleAdjValueMap;
	}

	public AdjustmentRules getAdjustmentRules() {
		return adjustmentRules;
	}

	public void setAdjustmentRules(AdjustmentRules adjustmentRules) {
		this.adjustmentRules = adjustmentRules;
	}

	public String getQuotaAccount() {
		return quotaAccount;
	}

	public void setQuotaAccount(String quotaAccount) {
		this.quotaAccount = quotaAccount;
	}

	public Indicator getIsAcruDelayInt() {
		return isAcruDelayInt;
	}

	public void setIsAcruDelayInt(Indicator isAcruDelayInt) {
		this.isAcruDelayInt = isAcruDelayInt;
	}

	public BucketRadix getPenaltyRadix() {
		return penaltyRadix;
	}

	public void setPenaltyRadix(BucketRadix penaltyRadix) {
		this.penaltyRadix = penaltyRadix;
	}

	public RatePeriod getPenaltyRatePeriod() {
		return penaltyRatePeriod;
	}

	public void setPenaltyRatePeriod(RatePeriod penaltyRatePeriod) {
		this.penaltyRatePeriod = penaltyRatePeriod;
	}

	public PenaltyUpType getPenaltyUpType() {
		return penaltyUpType;
	}

	public void setPenaltyUpType(PenaltyUpType penaltyUpType) {
		this.penaltyUpType = penaltyUpType;
	}

	public Integer getPenaltyUpVal() {
		return penaltyUpVal;
	}

	public void setPenaltyUpVal(Integer penaltyUpVal) {
		this.penaltyUpVal = penaltyUpVal;
	}

	public RatePeriod getCompoundRatePeriod() {
		return compoundRatePeriod;
	}

	public void setCompoundRatePeriod(RatePeriod compoundRatePeriod) {
		this.compoundRatePeriod = compoundRatePeriod;
	}

	public Integer getStmtKeepMonth() {
		return stmtKeepMonth;
	}

	public void setStmtKeepMonth(Integer stmtKeepMonth) {
		this.stmtKeepMonth = stmtKeepMonth;
	}

	public Indicator getProductStatus() {
		return productStatus;
	}

	public void setProductStatus(Indicator productStatus) {
		this.productStatus = productStatus;
	}

	public String getLimitCategory() {
		return limitCategory;
	}

	public void setLimitCategory(String limitCategory) {
		this.limitCategory = limitCategory;
	}

	public LimitRecover getLimitRecover() {
		return limitRecover;
	}

	public void setLimitRecover(LimitRecover limitRecover) {
		this.limitRecover = limitRecover;
	}

	public WithdrawType getWithdrawType() {
		return withdrawType;
	}

	public void setWithdrawType(WithdrawType withdrawType) {
		this.withdrawType = withdrawType;
	}

	public Integer getExpireMonth() {
		return expireMonth;
	}

	public void setExpireMonth(Integer expireMonth) {
		this.expireMonth = expireMonth;
	}

	public List<LimitLevel> getLimitLevelList() {
		return limitLevelList;
	}

	public void setLimitLevelList(List<LimitLevel> limitLevelList) {
		this.limitLevelList = limitLevelList;
	}

	public String getExLmtAcctNo() {
		return exLmtAcctNo;
	}

	public void setExLmtAcctNo(String exLmtAcctNo) {
		this.exLmtAcctNo = exLmtAcctNo;
	}

	public SetupMode getSetupMode() {
		return setupMode;
	}

	public void setSetupMode(SetupMode setupMode) {
		this.setupMode = setupMode;
	}

	public WithdrawMode getWithdrawMode() {
		return withdrawMode;
	}

	public void setWithdrawMode(WithdrawMode withdrawMode) {
		this.withdrawMode = withdrawMode;
	}

	public BankCardAttributes getBankCardType() {
		return bankCardType;
	}

	public void setBankCardType(BankCardAttributes bankCardType) {
		this.bankCardType = bankCardType;
	}

	public BigDecimal getEstiWarnAmt() {
		return estiWarnAmt;
	}

	public void setEstiWarnAmt(BigDecimal estiWarnAmt) {
		this.estiWarnAmt = estiWarnAmt;
	}

	public WithdrawAuditType getWithdrawAuditType() {
		return withdrawAuditType;
	}

	public void setWithdrawAuditType(WithdrawAuditType withdrawAuditType) {
		this.withdrawAuditType = withdrawAuditType;
	}

	public BigDecimal getAutoAuditMaxAmt() {
		return autoAuditMaxAmt;
	}

	public void setAutoAuditMaxAmt(BigDecimal autoAuditMaxAmt) {
		this.autoAuditMaxAmt = autoAuditMaxAmt;
	}

	public BigDecimal getAutoWithdrawDayLimit() {
		return autoWithdrawDayLimit;
	}

	public void setAutoWithdrawDayLimit(BigDecimal autoWithdrawDayLimit) {
		this.autoWithdrawDayLimit = autoWithdrawDayLimit;
	}

	public Integer getWithdrawingAllowDays() {
		return withdrawingAllowDays;
	}

	public void setWithdrawingAllowDays(Integer withdrawingAllowDays) {
		this.withdrawingAllowDays = withdrawingAllowDays;
	}

	public BigDecimal getWithdrawingMinAmt() {
		return withdrawingMinAmt;
	}

	public void setWithdrawingMinAmt(BigDecimal withdrawingMinAmt) {
		this.withdrawingMinAmt = withdrawingMinAmt;
	}

	public Map<String, String> getHierarchyTableMap() {
		return hierarchyTableMap;
	}

	public void setHierarchyTableMap(Map<String, String> hierarchyTableMap) {
		this.hierarchyTableMap = hierarchyTableMap;
	}

	public BigDecimal getPmtMinAmt() {
		return pmtMinAmt;
	}

	public void setPmtMinAmt(BigDecimal pmtMinAmt) {
		this.pmtMinAmt = pmtMinAmt;
	}

	public PmtDueDayType getPmtDueDayType() {
		return pmtDueDayType;
	}

	public void setPmtDueDayType(PmtDueDayType pmtDueDayType) {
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

	public CardPlace getCardPlace() {
		return cardPlace;
	}

	public void setCardPlace(CardPlace cardPlace) {
		this.cardPlace = cardPlace;
	}

	public Integer getSuperviseDays() {
		return superviseDays;
	}

	public void setSuperviseDays(Integer superviseDays) {
		this.superviseDays = superviseDays;
	}

	public Indicator getIsRepayTodayAcruInt() {
		return isRepayTodayAcruInt;
	}

	public void setIsRepayTodayAcruInt(Indicator isRepayTodayAcruInt) {
		this.isRepayTodayAcruInt = isRepayTodayAcruInt;
	}

	public AgingType getAgingType() {
		return agingType;
	}

	public void setAgingType(AgingType agingType) {
		this.agingType = agingType;
	}

	public BigDecimal getCollectInMaxAmt() {
		return collectInMaxAmt;
	}

	public void setCollectInMaxAmt(BigDecimal collectInMaxAmt) {
		this.collectInMaxAmt = collectInMaxAmt;
	}

	public TerminateInd getTerminateInd() {
		return terminateInd;
	}

	public void setTerminateInd(TerminateInd terminateInd) {
		this.terminateInd = terminateInd;
	}

	public Integer getTerminateValue() {
		return terminateValue;
	}

	public void setTerminateValue(Integer terminateValue) {
		this.terminateValue = terminateValue;
	}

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

	public Indicator getIsWithdrawFee() {
		return isWithdrawFee;
	}

	public void setIsWithdrawFee(Indicator isWithdrawFee) {
		this.isWithdrawFee = isWithdrawFee;
	}

	public Indicator getOverdueLiquidatedDamages() {
		return overdueLiquidatedDamages;
	}

	public void setOverdueLiquidatedDamages(Indicator overdueLiquidatedDamages) {
		this.overdueLiquidatedDamages = overdueLiquidatedDamages;
	}

	public List<Fees> getFees() {
		return fees;
	}

	public void setFees(List<Fees> fees) {
		this.fees = fees;
	}

	public Indicator getIsMulctFee() {
		return isMulctFee;
	}

	public void setIsMulctFee(Indicator isMulctFee) {
		this.isMulctFee = isMulctFee;
	}

	public Indicator getIsLateFee() {
		return isLateFee;
	}

	public void setIsLateFee(Indicator isLateFee) {
		this.isLateFee = isLateFee;
	}

	public Indicator getIsLoanServFee() {
		return isLoanServFee;
	}

	public void setIsLoanServFee(Indicator isLoanServFee) {
		this.isLoanServFee = isLoanServFee;
	}

	public Indicator getIsTermServFee() {
		return isTermServFee;
	}

	public void setIsTermServFee(Indicator isTermServFee) {
		this.isTermServFee = isTermServFee;
	}

	public Indicator getIsStampTax() {
		return isStampTax;
	}

	public void setIsStampTax(Indicator isStampTax) {
		this.isStampTax = isStampTax;
	}

	public Indicator getIsValueAddTax() {
		return isValueAddTax;
	}

	public void setIsValueAddTax(Indicator isValueAddTax) {
		this.isValueAddTax = isValueAddTax;
	}

	public Indicator getIsGuaranteeFee() {
		return isGuaranteeFee;
	}

	public void setIsGuaranteeFee(Indicator isGuaranteeFee) {
		this.isGuaranteeFee = isGuaranteeFee;
	}

	public Map<String, String> getServiceFeeDeclare() {
		return serviceFeeDeclare;
	}

	public void setServiceFeeDeclare(Map<String, String> serviceFeeDeclare) {
		this.serviceFeeDeclare = serviceFeeDeclare;
	}

	public List<LoanAction> getGuaranteeFeeList() {
		return GuaranteeFeeList;
	}

	public void setGuaranteeFeeList(List<LoanAction> guaranteeFeeList) {
		GuaranteeFeeList = guaranteeFeeList;
	}

	public Indicator getIsCycleDayChange() {
		return isCycleDayChange;
	}

	public void setIsCycleDayChange(Indicator isCycleDayChange) {
		this.isCycleDayChange = isCycleDayChange;
	}

	public Indicator getIsCycleDayChangeAudit() {
		return isCycleDayChangeAudit;
	}

	public void setIsCycleDayChangeAudit(Indicator isCycleDayChangeAudit) {
		this.isCycleDayChangeAudit = isCycleDayChangeAudit;
	}

	public Integer getCycleDayChangeTermMinDays() {
		return cycleDayChangeTermMinDays;
	}

	public void setCycleDayChangeTermMinDays(Integer cycleDayChangeTermMinDays) {
		this.cycleDayChangeTermMinDays = cycleDayChangeTermMinDays;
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

	public Indicator getIsExtend() {
		return isExtend;
	}

	public void setIsExtend(Indicator isExtend) {
		this.isExtend = isExtend;
	}

	public Indicator getIsExtendAudit() {
		return isExtendAudit;
	}

	public void setIsExtendAudit(Indicator isExtendAudit) {
		this.isExtendAudit = isExtendAudit;
	}

	public BigDecimal getExtendMinPrincipal() {
		return extendMinPrincipal;
	}

	public void setExtendMinPrincipal(BigDecimal extendMinPrincipal) {
		this.extendMinPrincipal = extendMinPrincipal;
	}

	public Integer getExtendMinTerm() {
		return extendMinTerm;
	}

	public void setExtendMinTerm(Integer extendMinTerm) {
		this.extendMinTerm = extendMinTerm;
	}

	public Indicator getIsShorten() {
		return isShorten;
	}

	public void setIsShorten(Indicator isShorten) {
		this.isShorten = isShorten;
	}

	public Indicator getIsShortenAudit() {
		return isShortenAudit;
	}

	public void setIsShortenAudit(Indicator isShortenAudit) {
		this.isShortenAudit = isShortenAudit;
	}

	public Indicator getIsShrink() {
		return isShrink;
	}

	public void setIsShrink(Indicator isShrink) {
		this.isShrink = isShrink;
	}

	public Indicator getIsShrinkAudit() {
		return isShrinkAudit;
	}

	public void setIsShrinkAudit(Indicator isShrinkAudit) {
		this.isShrinkAudit = isShrinkAudit;
	}

	public Indicator getAdvSettleInd() {
		return advSettleInd;
	}

	public void setAdvSettleInd(Indicator advSettleInd) {
		this.advSettleInd = advSettleInd;
	}

	public Indicator getIsAdvSettleAudit() {
		return isAdvSettleAudit;
	}

	public void setIsAdvSettleAudit(Indicator isAdvSettleAudit) {
		this.isAdvSettleAudit = isAdvSettleAudit;
	}

	public AdvSettleCurrServFeeInd getAdvSettleCurrServFeeInd() {
		return advSettleCurrServFeeInd;
	}

	public void setAdvSettleCurrServFeeInd(AdvSettleCurrServFeeInd advSettleCurrServFeeInd) {
		this.advSettleCurrServFeeInd = advSettleCurrServFeeInd;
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

	public Indicator getReturnInd() {
		return returnInd;
	}

	public void setReturnInd(Indicator returnInd) {
		this.returnInd = returnInd;
	}

	public RefundDirectionType getRefundDirectionType() {
		return refundDirectionType;
	}

	public void setRefundDirectionType(RefundDirectionType refundDirectionType) {
		this.refundDirectionType = refundDirectionType;
	}

	public Indicator getIsReturnAudit() {
		return isReturnAudit;
	}

	public void setIsReturnAudit(Indicator isReturnAudit) {
		this.isReturnAudit = isReturnAudit;
	}

	public Integer getReturnForFreeDays() {
		return returnForFreeDays;
	}

	public void setReturnForFreeDays(Integer returnForFreeDays) {
		this.returnForFreeDays = returnForFreeDays;
	}

	public String getFundsPlanCd() {
		return fundsPlanCd;
	}

	public void setFundsPlanCd(String fundsPlanCd) {
		this.fundsPlanCd = fundsPlanCd;
	}

	public String getMerchantPlanCd() {
		return merchantPlanCd;
	}

	public void setMerchantPlanCd(String merchantPlanCd) {
		this.merchantPlanCd = merchantPlanCd;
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

	public Map<CompenTriggerType, String> getCompenTigger() {
		return compenTigger;
	}

	public void setCompenTigger(Map<CompenTriggerType, String> compenTigger) {
		this.compenTigger = compenTigger;
	}

	public ChargeFeeDef getCompenFeeDef() {
		return compenFeeDef;
	}

	public void setCompenFeeDef(ChargeFeeDef compenFeeDef) {
		this.compenFeeDef = compenFeeDef;
	}

	public ProductRiskLv getProductRiskLv() {
		return productRiskLv;
	}

	public void setProductRiskLv(ProductRiskLv productRiskLv) {
		this.productRiskLv = productRiskLv;
	}
	


    /******************** bpm相关 ********************/
    @PropertyInfo(name = "审批状态", length = 2)
    private ApprovalStatus approvalStatus;

    @PropertyInfo(name = "审批订单号",length = 100)
    private String orderNo ;

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(ApprovalStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

	public Integer getUpperLimitOfProductAccount() {
		return upperLimitOfProductAccount;
	}

	public void setUpperLimitOfProductAccount(Integer upperLimitOfProductAccount) {
		this.upperLimitOfProductAccount = upperLimitOfProductAccount;
	}

	public String getSupportAnyRepayInd() {
		return supportAnyRepayInd;
	}

	public void setSupportAnyRepayInd(String supportAnyRepayInd) {
		this.supportAnyRepayInd = supportAnyRepayInd;
	}
}