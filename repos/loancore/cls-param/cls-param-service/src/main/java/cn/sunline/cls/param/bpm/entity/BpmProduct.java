package cn.sunline.cls.param.bpm.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 产品定义
 *
 * @author yuyang
 */
public class BpmProduct implements Serializable {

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
	 * 还款方式
	 */
	@PropertyInfo(name="还款方式", length=20)
	public List<RepayMethod> repayMethod;

	/**
	 * 核算方式 2019-6月新增
	 */
	public AcctingMode acctingMode;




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








	/******************** 放款相关 ********************/

	/**
	 * 开户模式
	 */
	@PropertyInfo(name="开户模式", length=1)
	public SetupMode setupMode;


	/**
	 *   逾期违约金
	 */
	public Indicator isLateFee;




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
	 * 到期还款宽限天数
	 */
	@PropertyInfo(name="到期还款宽限天数", length=2)
	public Integer graceDays;




	/******************** 贷后相关 ********************/

	/**
	 * 账龄提升日类型
	 */
	@PropertyInfo(name="账龄提升日类型", length=1)
	public AgingType agingType;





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
     * 产品状态，停用，启用标识
     */
	@PropertyInfo(name = "productStatus")
    public Indicator productStatus;

    /**
     * 提前结清标识
     */
    @PropertyInfo(name="提前结清标识", length=1)
    public Indicator advSettleInd;

    public Indicator getAdvSettleInd() {
        return advSettleInd;
    }

    public void setAdvSettleInd(Indicator advSettleInd) {
        this.advSettleInd = advSettleInd;
    }

    public Indicator getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(Indicator productStatus) {
        this.productStatus = productStatus;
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

	public SetupMode getSetupMode() {
		return setupMode;
	}

	public void setSetupMode(SetupMode setupMode) {
		this.setupMode = setupMode;
	}

	

	public Indicator getIsLateFee() {
		return isLateFee;
	}

	public void setIsLateFee(Indicator isLateFee) {
		this.isLateFee = isLateFee;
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

	public Integer getGraceDays() {
		return graceDays;
	}

	public void setGraceDays(Integer graceDays) {
		this.graceDays = graceDays;
	}

	public AgingType getAgingType() {
		return agingType;
	}

	public void setAgingType(AgingType agingType) {
		this.agingType = agingType;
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

	

	
}