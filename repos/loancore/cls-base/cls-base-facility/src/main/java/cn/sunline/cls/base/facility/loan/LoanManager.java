package cn.sunline.cls.base.facility.loan;

import cn.sunline.cls.base.facility.attach.LoanDefItem;
import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.BillNoGenerate;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanEvent;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ServiceFeeDef;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;

import static cn.sunline.cls.param.constants.BucketConstants.*;

/**
 * 借据管理员
 * 
 * @see {@link ReadMe}
 * @author yuyang
 */
@Component
public class LoanManager {
	private Logger logger = LoggerFactory.getLogger(getClass());

	private static final int LOAN_STATUS_HST_LENGTH = 36;
	private static final int LOAN_ACTION_HST_LENGTH = 32;
	private static final String AGE_CD_0 = "0";

	@Autowired
	private BillNoGenerate billNoGenerate;
	@Autowired
	private DateEvaluator dateEvaluator;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private TermManager termManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private RClsLoanEvent rClsLoanEvent;
	@Autowired
	private RClsLoanReg rClsLoanReg;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoanReg qLoanReg = QClsLoanReg.clsLoanReg;

	/**
	 * 保存借据定价
	 * 
	 * @param withdrawAmt
	 * @param interestRatePeriod
	 * @param baseRate
	 * @param loanServFeeDef
	 * @param termServFeeDef
	 * @param guaranteeFeeDef
	 * @param info
	 */
	public void newLoanDef(BigDecimal withdrawAmt, String exBizOrderId, String purpose, RatePeriod interestRatePeriod, BigDecimal baseRate,
						   BigDecimal floatRate, ServiceFeeDef loanServFeeDef, ServiceFeeDef termServFeeDef,
						   ServiceFeeDef guaranteeFeeDef, LoanInfo info,
						   BigDecimal riskIntRate, BigDecimal fundDepIntRate, BigDecimal fundCostIntRate,Indicator isJointLoan) {
		try {
			Product product = info.getProduct();
			ProductSub productSub = info.getProductSub();

			LoanDefItem item = new LoanDefItem();
			item.setCyclePrinRateMap(productSub.cyclePrinRateMap);

			ClsLoanDef loanDef = new ClsLoanDef();
			loanDef.setExBizOrderId(exBizOrderId);
			loanDef.setOrg(info.getContr().getOrg());
			loanDef.setCustId(info.getContr().getCustId());
			loanDef.setLoanAcctNo(info.getContr().getLoanAcctNo());
			loanDef.setBillNo(info.getBillNo());
			loanDef.setLoanRegId("-1");
			loanDef.setPurpose(purpose);
			loanDef.setAgentPartnerCd(info.getProduct().agentPartnerCd);
			loanDef.setIsJointLoan(Objects.isNull(isJointLoan) ? Indicator.N : isJointLoan);

			loanDef.setProductGroupCd(product.productGroupCd);
			loanDef.setProductCd(product.productCd);
			loanDef.setProductSubCd(productSub.productSubCd);
			loanDef.setCycleInterval(info.getCycleInterval());


			loanDef.setLoanTerm(productSub.cycleCnt);
			loanDef.setWithdrawAmt(withdrawAmt);
			loanDef.setRepayMethod(productSub.repayMethod);

			loanDef.setIntRatePeriod(interestRatePeriod);
			loanDef.setIntRate(baseRate);
			loanDef.setFloatRate(floatRate);
			loanDef.setPenRadix(product.penaltyRadix);
			loanDef.setPenRatePeriod(product.penaltyRatePeriod);
			loanDef.setPenRate(productSub.penaltyRate==null? BigDecimal.ZERO : productSub.penaltyRate);
			loanDef.setPenUpRate(productSub.penaltyUpRate == null ? BigDecimal.ZERO : productSub.penaltyUpRate);
			loanDef.setPenPurposeRate(productSub.penaltyPurposeRate);
			loanDef.setCompRatePeriod(product.compoundRatePeriod);
			loanDef.setCompRate(productSub.compoundRate);

			loanDef.setLoanServFeeMethod(loanServFeeDef == null ? null : loanServFeeDef.serviceFeeMethod);
			loanDef.setLoanServFeeRadix(loanServFeeDef == null ? null : loanServFeeDef.serviceFeeRadix);
			loanDef.setLoanServFeeRate(loanServFeeDef == null ? null : loanServFeeDef.serviceFeeRate);
			loanDef.setLoanServFeeVal(loanServFeeDef == null ? null : loanServFeeDef.serviceFeeVal);
			loanDef.setTermServFeeMethod(termServFeeDef == null ? null : termServFeeDef.serviceFeeMethod);
			loanDef.setTermServFeeRadix(termServFeeDef == null ? null : termServFeeDef.serviceFeeRadix);
			loanDef.setTermServFeeRate(termServFeeDef == null ? null : termServFeeDef.serviceFeeRate);
			loanDef.setTermServFeeVal(termServFeeDef == null ? null : termServFeeDef.serviceFeeVal);
			loanDef.setGuaranteeFeeMethod(guaranteeFeeDef == null ? null : guaranteeFeeDef.serviceFeeMethod);
			loanDef.setGuaranteeFeeRadix(guaranteeFeeDef == null ? null : guaranteeFeeDef.serviceFeeRadix);
			loanDef.setGuaranteeFeeRate(guaranteeFeeDef == null ? null : guaranteeFeeDef.serviceFeeRate);
			loanDef.setGuaranteeFeeVal(guaranteeFeeDef == null ? null : guaranteeFeeDef.serviceFeeVal);

			loanDef.setAttachInfo(KC.json.serializerNoNull(item));
			loanDef.setUid(info.getContr().getUid());
			loanDef.setRiskIntRate(riskIntRate);
			loanDef.setFundDepIntRate(fundDepIntRate);
			loanDef.setFundCostIntRate(fundCostIntRate);
			
			info.setLoanDef(loanDef);
		} catch (Exception e) {
			logger.error("新建借据定价异常", e);
			throw new ProcessException(RespCode.E_999.name(), "新建借据定价异常");
		}
	}

	/**
	 * 保存其他费用定价
	 * 
	 * @param serviceFeeMap
	 * @param info
	 */
	public void newLoanFeeDef(Map<String, ServiceFeeDef> serviceFeeMap, LoanInfo info) {
		this.newLoanFeeDef(serviceFeeMap.values(), info);
	}

	/**
	 * 保存其他费用定价
	 * 
	 * @param serviceFeeList
	 * @param info
	 */
	public void newLoanFeeDef(Collection<ServiceFeeDef> serviceFeeList, LoanInfo info) {
		try {
			if (!CollectionUtils.isEmpty(serviceFeeList)) {
				for (ServiceFeeDef servFeeDef : serviceFeeList) {
					ClsLoanFeeDef loanFeeDef = new ClsLoanFeeDef();

					loanFeeDef.setOrg(info.getContr().getOrg());
					loanFeeDef.setCustId(info.getContr().getCustId());
					loanFeeDef.setLoanAcctNo(info.getContr().getLoanAcctNo());
					loanFeeDef.setBillNo(info.getBillNo());
					loanFeeDef.setLoanRegId("-1");
					loanFeeDef.setLoanFeeCd(servFeeDef.serviceFeeCd);
					loanFeeDef.setLoanFeeName(servFeeDef.serviceFeeName);
					loanFeeDef.setLoanFeeMethod(servFeeDef.serviceFeeMethod);
					loanFeeDef.setLoanFeeRadix(servFeeDef.serviceFeeRadix);
					loanFeeDef.setLoanFeeRate(servFeeDef.serviceFeeRate);
					loanFeeDef.setLoanFeeVal(servFeeDef.serviceFeeVal);
					loanFeeDef.setUid(info.getContr().getUid());
					
					info.getLoanFeeDefList().add(loanFeeDef);
				}
			}
		} catch (Exception e) {
			logger.error("创建借据费用信息异常", e);
			RespCode.E_999.exception("创建借据费用信息异常");
		}
	}

	/**
	 * 创建借据
	 * 
	 * @param info
	 * @return
	 */
	public ClsLoan newLoan(LoanInfo info) {
		ClsLoanAcct contr = info.getContr();
		ClsLoanReg loanReg = info.getLoanReg();
		WithdrawItem loanRegAttach = (WithdrawItem) info.getAttachInfo();
		ClsLoanDef loanDef = info.getLoanDef();
		Product product = info.getProduct();
		ClsLoan loan = new ClsLoan();
		
		Date bizDate;
		if (contr.getStmtDay() != null && contr.getStmtDay() != 0) {
			bizDate =KC.date.setDays(info.getProcessDate(), contr.getStmtDay());
		}else{
			bizDate = info.getProcessDate();
		}
		loan.setOrg(contr.getOrg());
		if (KC.string.isNotBlank(info.getBillNo())) {
			loan.setBillNo(info.getBillNo());
		}else {
			loan.setBillNo(billNoGenerate.genBillNo(product.productCd));
		}
		loan.setLoanAcctNo(contr.getLoanAcctNo());
		loan.setCustId(contr.getCustId());
		loan.setExBizOrderId(loanReg.getExBizOrderId());
		loan.setLoanRegId(loanReg.getLoanRegId());
		loan.setProductGroupCd(contr.getProductGroupCd());
		loan.setProductCd(product.productCd);
		loan.setProductSubCd(loanReg.getProductSubCd());
		loan.setLoanTerm(loanRegAttach.getLoanTerm());
		loan.setInitTerm(loan.getLoanTerm());
		loan.setLoanPrin(loanReg.getLoanPrin());
		loan.setLoanOrigPrin(loanReg.getLoanPrin());
		loan.setXfrOutPrin(loan.getLoanPrin());
		loan.setRepayMethod(loanReg.getRepayMethod());
		loan.setCycleInterval(loanDef.getCycleInterval());
		loan.setLoanType(loanReg.getLoanType());
		loan.setPurpose(loanDef.getPurpose());
		loan.setIsJointLoan(loanDef.getIsJointLoan());

		loan.setLoanServFee(BigDecimal.ZERO);
		loan.setTermServFee(BigDecimal.ZERO);
		loan.setGuaranteeFee(BigDecimal.ZERO);
		loan.setTermFee(BigDecimal.ZERO);
        if(null != info.getDealTime()){
        	loan.setWithdrawDate(info.getDealTime());
        }else{
        	loan.setWithdrawDate(loanReg.getSetupDate());
        }
		loan.setWithdrawAmt(loanReg.getWithdrawAmt());
		loan.setLendingDate(info.getProcessDate());
		loan.setLendingAmt(loanReg.getLendingAmt());
		loan.setTermNo(1);
		loan.setDepositBal(BigDecimal.ZERO);
		if(product.stmtDayType != StmtDayType.N){
			loan.setCycleDay(dateEvaluator.getCycleDay(bizDate,product));
			int daysBetween = KC.date.truncatedDateCompareTo(info.getProcessDate(), bizDate);
			Date firstCyCleDate =  KC.date.setDays(info.getProcessDate(), loan.getCycleDay());
			if (daysBetween >= 0) {
				firstCyCleDate = KC.date.addMonths(firstCyCleDate, 1);
			} 
			int days = KC.date.daysBetween(info.getProcessDate(), firstCyCleDate);
			if (days >= info.getProduct().cycleDayChangeTermMinDays) {
				loan.setNextCycleDate(firstCyCleDate);
			} else {
				days = KC.date.daysBetween(info.getProcessDate(), KC.date.addMonths(firstCyCleDate, 1));
				if (days >= info.getProduct().cycleDayChangeTermMinDays) {
					loan.setNextCycleDate(KC.date.addMonths(firstCyCleDate, 1));
				} else {
					loan.setNextCycleDate(KC.date.addMonths(KC.date.addMonths(firstCyCleDate, 1),1));
				}
			}
		} else {
			loan.setCycleDay(dateEvaluator.getCycleDay(bizDate, loanReg.getRepayMethod(), product));
			loan.setNextCycleDate(DateUtils.getNextCycleDate(KC.date.setDays(bizDate, loan.getCycleDay()), product, loanReg.getRepayMethod(), loanDef.getCycleInterval()));
		}
		
		loan.setPmtDueDate(dateEvaluator.getPmtDueDate(loan.getNextCycleDate(), product));
		loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), product));
		loan.setGraceDate(dateEvaluator.getGraceDate(loan.getPmtDueDate(), product));
		loan.setNextAgingDate(dateEvaluator.getNextAgingDate(loan, product.agingType));

		loan.setOverDueDate(null);
		loan.setOverDueTerm(0);
		loan.setOverDueAmt(BigDecimal.ZERO);
		loan.setOverDuePrin(BigDecimal.ZERO);
		loan.setOverDueInt(BigDecimal.ZERO);
		loan.setOverDuePen(BigDecimal.ZERO);
		loan.setOverDueComp(BigDecimal.ZERO);
		loan.setOverDueMulctFee(BigDecimal.ZERO);
		loan.setOverDueLateFee(BigDecimal.ZERO);
		loan.setOverDueTxnFee(BigDecimal.ZERO);
		loan.setOverDueLoanServFee(BigDecimal.ZERO);
		loan.setOverDueTermServFee(BigDecimal.ZERO);
		loan.setOverDueGuaranteeFee(BigDecimal.ZERO);
		loan.setOverDueFee(BigDecimal.ZERO);
		loan.setCtdPaidAmt(BigDecimal.ZERO);
		loan.setPaidAmt(BigDecimal.ZERO);
		loan.setPaidPrin(BigDecimal.ZERO);
		loan.setPaidInt(BigDecimal.ZERO);
		loan.setPaidPen(BigDecimal.ZERO);
		loan.setPaidComp(BigDecimal.ZERO);
		loan.setPaidMulctFee(BigDecimal.ZERO);
		loan.setPaidLateFee(BigDecimal.ZERO);
		loan.setPaidTxnFee(BigDecimal.ZERO);
		loan.setPaidLoanServFee(BigDecimal.ZERO);
		loan.setPaidTermServFee(BigDecimal.ZERO);
		loan.setPaidGuaranteeFee(BigDecimal.ZERO);
		loan.setPaidTermFee(BigDecimal.ZERO);
		loan.setTotInt(BigDecimal.ZERO);
		loan.setTotPen(BigDecimal.ZERO);
		loan.setTotComp(BigDecimal.ZERO);
		loan.setTotMulctFee(BigDecimal.ZERO);
		loan.setTotLateFee(BigDecimal.ZERO);
		loan.setTotTxnFee(BigDecimal.ZERO);
		loan.setLoanStatus(LoanStatus.N);
		loan.setLoanStatusHst("");
		loan.setFiveTier(FiveTier.A);
		loan.setFiveTierAuto(FiveTier.A);
		loan.setFiveTierManual(FiveTier.A);
		loan.setBlockCode("");
		loan.setAgeCd(AGE_CD_0);
		loan.setAgeCdLast(AGE_CD_0);
		loan.setAgeCdMax(AGE_CD_0);
		loan.setAgeCdHst("");
		loan.setAgingType(product.agingType);
		loan.setLastCycleDate(null);
		loan.setLastRepayDate(null);
		loan.setLastDdAmt(BigDecimal.ZERO);
		loan.setLastDdDate(null);
		loan.setLastAgingDate(info.getProcessDate());
		loan.setLastAcctingDate(null);
		loan.setLastLoanAction(LoanAction.A);
		loan.setLastActionDate(info.getProcessDate());
		loan.setLoanActionHst("");
		loan.setRepayHst("");
		loan.setSetupDate(info.getProcessDate());
		/*loan.setExpireDate(dateEvaluator.getExpiredDate(loan.getNextCycleDate(), loan.getLoanTerm(),
				info.getLoanReg().getRepayMethod(),
				info.getProduct().cycleTypeMap.get(info.getLoanReg().getRepayMethod()), loanDef.getCycleInterval()));*/
		loan.setExpireDate(dateEvaluator.getExpiredDateNew(info));
		loan.setInitExpireDate(loan.getExpireDate());
		loan.setPaidOutTermNo(0);
		loan.setPaidOutDate(null);
		loan.setCompenDate(null);
		loan.setClaimDate(null);
		loan.setTerminateDate(null);
		loan.setTerminateReason(null);
		loan.setAdvRepayPrin(BigDecimal.ZERO);
		loan.setReturnAmt(BigDecimal.ZERO);
		loan.setReturnCnt(0);
		loan.setCollectReason(null);
		loan.setCollectBegDate(null);
		loan.setCollectEndDate(null);
		loan.setCollectCnt(0);
//		loan.setCpdDate(null);
//		loan.setCpdMaxDays(0);
//		loan.setDpdDate(null);
//		loan.setDpdMaxDays(0);
		loan.setOwningBranch(contr.getOwningBranch());
		loan.setCycleChangeCnt(0);
		loan.setIntRatePeriod(loanDef.getIntRatePeriod());
		loan.setIntRate(loanDef.getIntRate());
		if (loanDef.getFloatRate() != null) {
			loan.setIntRate(loan.getIntRate().multiply(loanDef.getFloatRate()));
		}
		loan.setPenRadix(loanDef.getPenRadix());
		loan.setPenRatePeriod(loanDef.getPenRatePeriod());
		loan.setPenRate(loanDef.getPenRate());
		loan.setPenUpRate(loanDef.getPenUpRate());
		loan.setPenPurposeRate(loanDef.getPenPurposeRate());
		loan.setCompRatePeriod(loanDef.getCompRatePeriod());
		loan.setCompRate(loanDef.getCompRate());
		loan.setAgentPartnerCd(loanDef.getAgentPartnerCd());
		loan.setGuarPartnerCd(product.guaranteePartnerCd);
		loan.setCompenPartnerType(product.compenPartnerType);
		loan.setUnmemoStatus(UnmemoStatus.N);
		
		loan.setUid(contr.getUid());
		
		loan.setBankCardId(loanReg.getBankCardId());
		
		if(StringUtils.isNotBlank(loanRegAttach.getBank())){
			loan.setBank(loanRegAttach.getBank());
		}else{
			loan.setBank(loanReg.getBank());
		}
		
		if(StringUtils.isNotBlank(loanRegAttach.getAssetId())){
			loan.setAssetId(loanRegAttach.getAssetId());
		}else{
			loan.setAssetId(loanReg.getAssetId());
		}
		
		if(StringUtils.isNotBlank(loanRegAttach.getLendFundCode())){
			loan.setLendFundId(loanRegAttach.getLendFundCode());
		}else{
			loan.setLendFundId(loanReg.getLendFundId());
		}
		
		loan.setBusinessType(loanRegAttach.getBusinessType());
		
		// 对客订单编号
		loan.setCusOrderNo(loanReg.getCusOrderNo());
		loan.setCoupInfo(loanRegAttach.getCouponInfo());
		loan.setOverDueStage(OverDueStage.M0.name());
		
		loan.setOrigSchdAmt(BigDecimal.ZERO);
		loan.setSchdTotalAmt(BigDecimal.ZERO);
		loan.setUnpaidAmt(BigDecimal.ZERO);
		loan.setCutOverDueStage(OverDueStage.M0.name());

		//外部风险机构
		loan.setOuterRiskCode(info.getOuterRiskCode());
		loan.setCollaborativeEntity(info.getCollaborativeEntity());

		// amc
		loan.setWhetherAmc(Optional.ofNullable(info.getWhetherAmc()).map(Indicator::name).orElse(Indicator.N.name()));
		loan.setAmcCompany(info.getAmcCompany());

		logger.debug("借据号[{}]", loan.getBillNo());
		return loan;
	}

	/**
	 * 创建并保存借据
	 * 
	 * @param info
	 * @return
	 */
	public ClsLoan saveLoan(LoanInfo info) {
		ClsLoan loan = newLoan(info);
		em.persist(loan);
		info.setLoan(loan);
		return loan;
	}

	/**
	 * 创建借据登记信息
	 * 
	 * @param contr
	 * @param billNo
	 * @param exBizOrderId
	 * @param repayMethod
	 * @param loanAction
	 * @param txnFeeAmt
	 * @param applyUserId
	 * @param applyUserName
	 * @param applyMemo
	 * @param isNeedAudit
	 * @param attachInfo
	 * @param info
	 * @return
	 */
	public ClsLoanReg newLoanReg(ClsLoanAcct contr, String billNo, BigDecimal loanPrin, String exBizOrderId,
			RepayMethod repayMethod, LoanAction loanAction, BigDecimal txnFeeAmt, String applyUserId,
			String applyUserName, String applyMemo, Indicator isNeedAudit, Object attachInfo, LoanInfo info) {
		ClsLoanReg loanReg = new ClsLoanReg();

		loanReg.setLoanRegId(SimpleUUIDUtils.generator());
		loanReg.setOrg(contr.getOrg());
		loanReg.setCustId(contr.getCustId());
		loanReg.setLoanAcctNo(contr.getLoanAcctNo());
		if (KC.string.isNotBlank(info.getBillNo())) {
			loanReg.setBillNo(info.getBillNo());
		}else {
			loanReg.setBillNo(billNo);
		}
		loanReg.setExBizOrderId(exBizOrderId);
		loanReg.setOrderId(null);
		loanReg.setProductGroupCd(contr.getProductGroupCd());
		loanReg.setProductCd(info.getProduct().productCd);
		loanReg.setProductSubCd(info.getProductSub().productSubCd);
		loanReg.setLoanType(info.getProduct().loanType);
		loanReg.setLoanPrin(loanPrin);
		WithdrawItem item = (WithdrawItem) attachInfo;
		if (loanAction == LoanAction.A) {
			loanReg.setWithdrawAmt(item.getWithdrawAmt()); // 2017/7/7增加提款金额
			loanReg.setLendingAmt(item.getLendingAmt());
		} else {
			loanReg.setWithdrawAmt(BigDecimal.ZERO);
			loanReg.setLendingAmt(BigDecimal.ZERO);
		}
		loanReg.setRepayMethod(repayMethod);
		loanReg.setLoanAction(loanAction);
		loanReg.setActionDate(info.getProcessDate()); // 2017/7/7增加动作变更日期
		loanReg.setTxnFeeAmt(txnFeeAmt == null ? BigDecimal.ZERO : txnFeeAmt);
		if (attachInfo != null) {
			loanReg.setAttachInfo(KC.json.serializerNoNull(attachInfo));
		}
		loanReg.setSetupDate(info.getProcessDate());

		loanReg.setIsNeedAudit(isNeedAudit);
		if (isNeedAudit.getBooleanValue()) {
			loanReg.setAuditResult(AuditResult.U);
			loanReg.setLoanRegStatus(LoanRegStatus.U);
		} else {
			loanReg.setAuditResult(null);
			loanReg.setLoanRegStatus(LoanRegStatus.P);
		}
		loanReg.setAuditUserId(null);
		loanReg.setAuditMemo(null);
		loanReg.setAuditUserName(null);
		loanReg.setAuditTime(null);
		loanReg.setAgentPartnerCd(info.getProduct().agentPartnerCd);
		
		loanReg.setUid(contr.getUid());
		if(!Objects.isNull(item)){
			loanReg.setBank(item.getBank());
			loanReg.setAssetId(item.getAssetId());
			loanReg.setLendFundId(item.getLendFundCode());
//			loanReg.setRiskIntRate(item.getRiskIntRate());
//			loanReg.setFundCostIntRate(item.getFundCostIntRate());
//			loanReg.setFundDepIntRate(item.getFundDepIntRate());
			loanReg.setBankCardId(item.getBankCardId());
			loanReg.setBusinessType(item.getBusinessType()); // 赋值businessType
		}
		
		info.setLoanReg(loanReg);
		return loanReg;
	}

	/**
	 * 保存贷款登记信息
	 * 
	 * @param contr
	 * @param billNo
	 * @param exBizOrderId
	 * @param repayMethod
	 * @param loanAction
	 * @param txnFeeAmt
	 * @param applyUserId
	 * @param applyUserName
	 * @param applyMemo
	 * @param isNeedAudit
	 * @param attachInfo
	 * @param info
	 * @return
	 */
	public ClsLoanReg saveLoanReg(ClsLoanAcct contr, String billNo, BigDecimal loanPrin, String exBizOrderId,
			RepayMethod repayMethod, LoanAction loanAction, BigDecimal txnFeeAmt, String applyUserId,
			String applyUserName, String applyMemo, Indicator isNeedAudit, Object attachInfo, LoanInfo info) {
		ClsLoanReg loanReg = this.newLoanReg(contr, billNo, loanPrin, exBizOrderId, repayMethod, loanAction, txnFeeAmt,
				applyUserId, applyUserName, applyMemo, isNeedAudit, attachInfo, info);
		rClsLoanReg.save(loanReg);
//		em.persist(loanReg);
		return loanReg;
	}

	/**
	 * 保存贷款登记信息
	 * 
	 * @param contr
	 * @param loan
	 * @param loanAction
	 * @param txnFeeAmt
	 * @param applyUserId
	 * @param applyUserName
	 * @param applyMemo
	 * @param isNeedAudit
	 * @param attachInfo
	 * @param info
	 * @return
	 */
	public ClsLoanReg saveLoanReg(ClsLoanAcct contr, ClsLoan loan, LoanAction loanAction, BigDecimal txnFeeAmt,
			String applyUserId, String applyUserName, String applyMemo, Indicator isNeedAudit, Object attachInfo,
			LoanInfo info) {
		ClsLoanReg loanReg = this.newLoanReg(contr, loan.getBillNo(), loan.getLoanPrin(), loan.getExBizOrderId(),
				loan.getRepayMethod(), loanAction, txnFeeAmt, applyUserId, applyUserName, applyMemo, isNeedAudit,
				attachInfo, info);
		rClsLoanReg.save(loanReg);
//		em.persist(loanReg);
		return loanReg;
	}

	/**
	 * 校验是否存在在途的loanReg 如存在 抛异常
	 *
	 * @param billNo
	 */
	public void checkJourneyLoanReg(String billNo) {
		if (this.hasJourneyLoanReg(billNo)) {
			RespCode.E_001.exception("存在未完成的贷款变更");
		}
	}

	/**
	 * 校验是否存在在途loanReg
	 *
	 * @param billNo
	 * @return true ： false
	 */
	public boolean hasJourneyLoanReg(String billNo) {
		List<ClsLoanReg> loanRegs = loanInquirer.findLoanRegOnJourney(billNo);
		return loanRegs.size() > 0;
	}

	/**
	 * 是否需要审核
	 * 
	 * @param product
	 * @param withdrawAmt
	 * @param processDate
	 * @return
	 */
	public String needAudit(Product product, BigDecimal withdrawAmt, Date processDate) {
		switch (product.withdrawAuditType) {
		case A:
			// 自动提款熔断
			return isGtAutoWithdrawDayLimit(product, processDate);
		case B:
			if (withdrawAmt.compareTo(product.autoAuditMaxAmt) > 0) {
				return "达到人工审核阈值";
			} else {
				return isGtAutoWithdrawDayLimit(product, processDate);
			}
		case M:
			return "需人工审核";
		default:
			throw new ProcessException(RespCode.E_003.name(), "未知放款审核类型[" + product.withdrawAuditType + "]");
		}
	}

	/**
	 * 是否超出当日自动放款限额
	 * 
	 * @param product
	 * @param processDate
	 * @return
	 */
	private String isGtAutoWithdrawDayLimit(Product product, Date processDate) {
		BigDecimal withdrawDayAmt = getWithdrawDayAmt(product, processDate);
		logger.debug("当日放款金额: {}", withdrawDayAmt);

		if (withdrawDayAmt.compareTo(product.autoWithdrawDayLimit) > 0) {

			logger.debug("产品代码: {}", product.productCd);
			logger.debug("当日自动放款限额: {}", product.autoWithdrawDayLimit);
			logger.debug("触发自动提款熔断");

			return "超出当日自动放款限额";
		}
		return null;
	}

	/**
	 * 获取当日放款金额
	 * 
	 * @param product
	 * @param processDate
	 * @return
	 */
	private BigDecimal getWithdrawDayAmt(Product product, Date processDate) {
		BigDecimal withdrawDayAmt = new JPAQueryFactory(em).select(qLoanReg.lendingAmt.sum()).from(qLoanReg)
				.where(qLoanReg.productCd.eq(product.productCd), qLoanReg.setupDate.eq(processDate),
						qLoanReg.loanAction.eq(LoanAction.A),
						qLoanReg.loanRegStatus.in(LoanRegStatus.S, LoanRegStatus.P, LoanRegStatus.F))
				.fetchOne();
		return withdrawDayAmt == null ? BigDecimal.ZERO : withdrawDayAmt;
	}

	/**
	 * 获取溢缴款余额
	 * 
	 * @param loan
	 * @return
	 */
	public BigDecimal getDepositBal(ClsLoan loan) {
		return loan.getDepositBal();
	}

	/**
	 * 数禾逾期统计
	 *
	 * @param info
	 * @return
	 */
	public LoanInfo statLoan(LoanInfo info) {
		ClsLoan loan = info.getLoan();
		//该借据下是否所以的期供都结清
		Boolean isS = true;
		// 重置统计信息
		loan.setOverDueDate(null);
		loan.setOverDueTerm(0);
		loan.setOverDuePrin(BigDecimal.ZERO);
		loan.setOverDueInt(BigDecimal.ZERO);
		loan.setOverDuePen(BigDecimal.ZERO);
		loan.setOverDueComp(BigDecimal.ZERO);
		loan.setOverDueMulctFee(BigDecimal.ZERO);
		loan.setOverDueLateFee(BigDecimal.ZERO);
		loan.setOverDueTxnFee(BigDecimal.ZERO);
		loan.setOverDueLoanServFee(BigDecimal.ZERO);
		loan.setOverDueTermServFee(BigDecimal.ZERO);
		loan.setOverDueGuaranteeFee(BigDecimal.ZERO);
		loan.setOverDueFee(BigDecimal.ZERO);
		loan.setOverDueAmcFee(BigDecimal.ZERO);
		loan.setOverDueAmt(BigDecimal.ZERO);
		if (loan.getLoanStatus() == LoanStatus.A) {
			this.setLoanData(info, loan);
			return info;
		}

		//已还金额
		loan.setPaidAmt(BigDecimal.ZERO);
		//已还复利
		loan.setPaidComp(BigDecimal.ZERO);
		//已还担保费
		loan.setPaidGuaranteeFee(BigDecimal.ZERO);
		//已还利息
		loan.setPaidInt(BigDecimal.ZERO);
		//已还滞纳金
		loan.setPaidLateFee(BigDecimal.ZERO);
		//已还贷款服务费
		loan.setPaidLoanServFee(BigDecimal.ZERO);
		//已还罚金
		loan.setPaidMulctFee(BigDecimal.ZERO);
		//已还滞纳金
		loan.setPaidTxnFee(BigDecimal.ZERO);
		//已还罚息
		loan.setPaidPen(BigDecimal.ZERO);
		//已还本金
		loan.setPaidPrin(BigDecimal.ZERO);
		//已还分期服务费
		loan.setPaidTermServFee(BigDecimal.ZERO);
		//已还其他费用
		loan.setPaidTermFee(BigDecimal.ZERO);
		//已还提前结清费用
		loan.setPaidPreFee(BigDecimal.ZERO);
		//已还amc费用
		loan.setPaidAmcFee(BigDecimal.ZERO);
		//已结清期数
		loan.setPaidOutTermNo(0);
		if (loan.getLoanStatus() == LoanStatus.R) {
			this.setLoanData(info, loan);
			return info;
		}

		int i = 0;
		int paidOutTermNo =0;


		for (ClsTerm term : info.getTermMap().values()) {
			if(!term.getTermStatus().isEnd()){
				isS = false;
			}else {
				paidOutTermNo ++;
			}
			//汇总已还
			loan.setPaidAmt(loan.getPaidAmt().add(term.getPaidAmt()));
			loan.setPaidComp(loan.getPaidComp().add(term.getPaidComp()));
			loan.setPaidGuaranteeFee(loan.getPaidGuaranteeFee().add(term.getPaidGuaranteeFee()));
			loan.setPaidInt(loan.getPaidInt().add(term.getPaidInt()));
			loan.setPaidLateFee(loan.getPaidLateFee().add(term.getPaidLateFee()));
			loan.setPaidLoanServFee(loan.getPaidLoanServFee().add(term.getPaidLoanServFee()));
			loan.setPaidMulctFee(loan.getPaidMulctFee().add(term.getPaidMulctFee()));
			loan.setPaidTxnFee(loan.getPaidTxnFee().add(term.getPaidTermFee()));
			loan.setPaidPen(loan.getPaidPen().add(term.getPaidPen()));
			loan.setPaidPrin(loan.getPaidPrin().add(term.getPaidPrin()));
			loan.setPaidTermServFee(loan.getPaidTermServFee().add(term.getPaidTermServFee()));
			loan.setPaidTermFee(loan.getPaidTermFee().add(term.getPaidTermFee()));
			loan.setPaidPreFee(loan.getPaidPreFee().add(term.getPaidPreFee()!=null?term.getPaidPreFee():BigDecimal.ZERO));
			loan.setPaidAmcFee(MathUtil.add(loan.getPaidAmcFee(), term.getPaidAmcFee()));

			//逾期了
			if(termManager.getTermBalWithAcru(term).compareTo(BigDecimal.ZERO) > 0 && term.getTermStatus() == TermStatus.O){
				// 汇总逾期
				i++;
				//逾期多期，借据逾期日期逻辑处理，取期供逾期最早的到期还款日
				if (loan.getOverDueDate() == null) {
					loan.setOverDueDate(term.getPmtDueDate());
				}else {
					Date overDueDate = loan.getOverDueDate();
					Date pmtDueDate = term.getPmtDueDate();
					if(pmtDueDate.before(overDueDate)){
						loan.setOverDueDate(pmtDueDate);
					}
				}

				loan.setOverDuePrin(loan.getOverDuePrin().add(term.getCtdPrin()).add(term.getPastPrin()));
				loan.setOverDueInt(loan.getOverDueInt().add(term.getCtdInt())
						.add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
								term.getCtdIntDelay(), term.getAcruIntDelay())));
				loan.setOverDuePen(loan.getOverDuePen()
						.add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
								term.getCtdPen(), term.getAcruPen()))
						.add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
								term.getCtdPenPurpose(), term.getAcruPenPurpose())));
				loan.setOverDueComp(loan.getOverDueComp().add(Calculator.calcGraceAmt(info.isBatch(),
						term.getGraceDate(), info.getProcessDate(), term.getCtdComp(), term.getAcruComp())));
				loan.setOverDueMulctFee(loan.getOverDueMulctFee().add(term.getCtdMulctFee()));
				loan.setOverDueLateFee(loan.getOverDueLateFee().add(term.getCtdLateFee()));
				loan.setOverDueTxnFee(loan.getOverDueTxnFee().add(term.getCtdTxnFee()));
				loan.setOverDueLoanServFee(loan.getOverDueLoanServFee().add(term.getCtdLoanServFee()));
				loan.setOverDueTermServFee(loan.getOverDueTermServFee().add(term.getCtdTermServFee()));
				loan.setOverDueGuaranteeFee(loan.getOverDueGuaranteeFee().add(term.getCtdGuaranteeFee()));
				loan.setOverDueFee(loan.getOverDueFee().add(term.getCtdTermFee()));
				loan.setOverDueAmcFee(MathUtil.add(loan.getOverDueAmcFee(), term.getCtdAmcFee()));
			}

		}
		//重新统计结清期数
		loan.setPaidOutTermNo(paidOutTermNo);
		// 逾期时
		if (loan.getOverDueDate() != null) {
			Integer loanOverDueDays = DateUtils.getOverDueDays(loan.getOverDueDate(), info.getProcessDate(), info.isBatch());
			// 罚息利率升档
			if (info.getProduct().penaltyUpType != null) {
			switch (info.getProduct().penaltyUpType) {
				case N:
					break;
				case O:
					updatePenUpDate(loan, loanOverDueDays, info.getProduct().penaltyUpVal, info.getProcessDate());
					break;
				case C:
				case D:
					break;
				default:
					RespCode.E_003.exception("罚息利率升档类型异常[" + info.getProduct().penaltyUpType + "]");
			}
			}
			loan.setOverDueTerm(i);
			loan.setOverDueAmt(loan.getOverDuePrin().add(loan.getOverDueInt()).add(loan.getOverDuePen())
					.add(loan.getOverDueComp()).add(loan.getOverDueMulctFee()).add(loan.getOverDueLateFee())
					.add(loan.getOverDueTxnFee()).add(loan.getOverDueLoanServFee()).add(loan.getOverDueTermServFee())
					.add(loan.getOverDueGuaranteeFee()).add(loan.getOverDueFee()).add(loan.getOverDueAmcFee()));

			// 更新宽限日
			loan.setGraceDate(dateEvaluator.getGraceDate(loan.getOverDueDate(), info.getProduct()));
			// 逾期天数
			loan.setOverdueDays(loanOverDueDays);
			// 逾期阶段
			loan.setOverDueStage(termManager.calOverDueStage(loanOverDueDays));
			// 更新借据状态
			if (!loan.getLoanStatus().isOverDue()) {
				this.updateLoanStatusHst(loan);
				loan.setLoanStatus(LoanStatus.O);
			}
		}

		// 还清或结转
		else {
			// 重置cpdDate
			loan.setPenUpDate(null);
			// 逾期天数
			loan.setOverdueDays(null);
			loan.setOverDueStage(OverDueStage.M0.name());
			// 更新宽限日
			loan.setGraceDate(dateEvaluator.getGraceDate(loan.getPmtDueDate(), info.getProduct()));
			if ((loan.getXfrOutPrin().compareTo(BigDecimal.ZERO) <= 0 && isS)
					|| (loanCoreAppConfig.getRepayCfgBo().getSupportShrinkStageBank().contains(loan.getBank()) && isS)) {
				if (!loan.getLoanStatus().isEnd()) {
					this.updateLoanStatusHst(loan);
					loan.setLoanStatus(LoanStatus.S);
					loan.setPaidOutDate(info.getProcessDate());
					loan.setFiveTier(FiveTier.A);
					loan.setFiveTierAuto(FiveTier.A);
					loan.setOverDueStage(OverDueStage.M0.name());

					// 联机出催 因为核心批量不处理结清数据
					if (loan.getCollectReason() != null) {
						loan.setCollectReason(null);
						loan.setCollectEndDate(info.getProcessDate());

						// 记录事件
						this.saveLoanEvent(loan, LoanEventConstants.COLLECT_OUT, info.getProcessTime(), "出催");

						logger.debug("借据[{}]结清出催", loan.getBillNo());
					}

					if (null == info.getLoanReg())
						this.saveLoanEvent(loan, LoanEventConstants.SETTLE, info.getProcessTime(), "结清成功");
					info.getSettleBillNos().add(loan.getBillNo());
				}
			} else {
				// 更新借据状态
				if (loan.getLoanStatus() != LoanStatus.N) {
					this.updateLoanStatusHst(loan);
					loan.setLoanStatus(LoanStatus.N);
				}
			}

		}
		//批量不执行这段代码
		if(!info.isBatch()){
			this.checkOverDueDays(loan,info.getProcessDate());
		}
		//对于逾期90天以上的贷款，还是非应计状态，未到期的期供不再转为正常本金；只有逾期90天以内或者未逾期的贷款，状态为不是非应计状态，对应的未到期的期供的本金（应还减去已还）转为正常本金
		Integer overDueDays= DateUtils.getOverDueDays(loan.getOverDueDate(), info.getProcessDate(), false);
		if(UnmemoStatus.Y.equals(loan.getUnmemoStatus())&&overDueDays<=90){
			loan.setUnmemoStatus(UnmemoStatus.R);
			logger.debug("借据[{}],转为非应计贷款状态取消",loan.getBillNo());
			for(ClsTerm term:info.getTermMap().values()){
				if(TermStatus.U.equals(term.getTermStatus()))
					txnManager.saveTxnGl(loan, term, PRINCIPAL, term.getSchdPrin().subtract(term.getPaidPrin()),TxnCode.G907, BalSheet.I, info.getProcessDate());
			}
		}
		return info;
	}

	/**
	 * 联机交易根据逾期天数换算五级分类等级（只有联机交易的时候执行）
	 *
	 * @param loan
	 * @return
	 */
	private void checkOverDueDays(ClsLoan loan, Date processDate) {
		FiveTier fiveTier = null;
		if(loan.getOverDueDate() == null){
			fiveTier = FiveTier.A;
		}else {
			// 可以根据cpdDays或dpdDays
			int days = KC.date.daysBetween(loan.getOverDueDate(), processDate);
			if(days == 0){
				fiveTier = FiveTier.A;
			}else if(days <= 90){
				fiveTier = FiveTier.B;
			}else if(days <= 180){
				fiveTier = FiveTier.C;
			}else if(days <= 360){
				fiveTier = FiveTier.D;
			}else{
				fiveTier = FiveTier.E;
			}
		}
		loan.setFiveTier(fiveTier);
		loan.setFiveTierAuto(fiveTier);
	}

	private void setLoanData(LoanInfo info, ClsLoan loan) {
		loan.setXfrOutPrin(BigDecimal.ZERO);
		if (loan.getLoanStatus() == LoanStatus.R) {
			loan.setLastLoanAction(LoanAction.V);
		}
		loan.setOverDueDate(null);
		loan.setOverdueDays(null);
		loan.setOverDueStage(OverDueStage.M0.name());
		loan.setPaidOutDate(info.getProcessDate());
		loan.setFiveTier(FiveTier.A);
		loan.setFiveTierAuto(FiveTier.A);
	}

	/**
	 * 逾期统计
	 * 
	 * @param info
	 * @return
	 */
	/*public LoanInfo statLoan(LoanInfo info) {
		ClsLoan loan = info.getLoan();

		// 重置统计信息
		loan.setOverDueDate(null);
		loan.setOverDueTerm(0);
		loan.setOverDuePrin(BigDecimal.ZERO);
		loan.setOverDueInt(BigDecimal.ZERO);
		loan.setOverDuePen(BigDecimal.ZERO);
		loan.setOverDueComp(BigDecimal.ZERO);
		loan.setOverDueMulctFee(BigDecimal.ZERO);
		loan.setOverDueLateFee(BigDecimal.ZERO);
		loan.setOverDueTxnFee(BigDecimal.ZERO);
		loan.setOverDueLoanServFee(BigDecimal.ZERO);
		loan.setOverDueTermServFee(BigDecimal.ZERO);
		loan.setOverDueGuaranteeFee(BigDecimal.ZERO);
		loan.setOverDueFee(BigDecimal.ZERO);
		loan.setOverDueAmt(BigDecimal.ZERO);

		//已还金额
		loan.setPaidAmt(BigDecimal.ZERO);
		//已还复利
		loan.setPaidComp(BigDecimal.ZERO);
		//已还担保费
		loan.setPaidGuaranteeFee(BigDecimal.ZERO);
		//已还利息
		loan.setPaidInt(BigDecimal.ZERO);
		//已还滞纳金
		loan.setPaidLateFee(BigDecimal.ZERO);
		//已还贷款服务费
		loan.setPaidLoanServFee(BigDecimal.ZERO);
		//已还罚金
		loan.setPaidMulctFee(BigDecimal.ZERO);
		//已还滞纳金
		loan.setPaidTxnFee(BigDecimal.ZERO);
		//已还罚息
		loan.setPaidPen(BigDecimal.ZERO);
		//已还本金
		loan.setPaidPrin(BigDecimal.ZERO);
		//已还分期服务费
		loan.setPaidTermServFee(BigDecimal.ZERO);
		//已还其他费用
		loan.setPaidTermFee(BigDecimal.ZERO);

		int i = 0;
		for (ClsTerm term : info.getTermMap().values()) {
			//汇总已还
			loan.setPaidAmt(loan.getPaidAmt().add(term.getPaidAmt()));
			loan.setPaidComp(loan.getPaidComp().add(term.getPaidComp()));
			loan.setPaidGuaranteeFee(loan.getPaidGuaranteeFee().add(term.getPaidGuaranteeFee()));
			loan.setPaidInt(loan.getPaidInt().add(term.getPaidInt()));
			loan.setPaidLateFee(loan.getPaidLateFee().add(term.getPaidLateFee()));
			loan.setPaidLoanServFee(loan.getPaidLoanServFee().add(term.getPaidLoanServFee()));
			loan.setPaidMulctFee(loan.getPaidMulctFee().add(term.getPaidMulctFee()));
			loan.setPaidTxnFee(loan.getPaidTxnFee().add(term.getPaidTermFee()));
			loan.setPaidPen(loan.getPaidPen().add(term.getPaidPen()));
			loan.setPaidPrin(loan.getPaidPrin().add(term.getPaidPrin()));
			loan.setPaidTermServFee(loan.getPaidTermServFee().add(term.getPaidTermServFee()));
			loan.setPaidTermFee(loan.getPaidTermFee().add(term.getPaidTermFee()));
			// 汇总逾期
			if (termManager.getTermBalWithAcru(term).compareTo(BigDecimal.ZERO) > 0) {
				i++;

				if (loan.getOverDueDate() == null) {
					loan.setOverDueDate(term.getPmtDueDate());
				}

				loan.setOverDuePrin(loan.getOverDuePrin().add(term.getCtdPrin()).add(term.getPastPrin()));
				loan.setOverDueInt(loan.getOverDueInt().add(term.getCtdInt())
						.add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
								term.getCtdIntDelay(), term.getAcruIntDelay())));
				loan.setOverDuePen(loan.getOverDuePen()
						.add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
								term.getCtdPen(), term.getAcruPen()))
						.add(Calculator.calcGraceAmt(info.isBatch(), term.getGraceDate(), info.getProcessDate(),
								term.getCtdPenPurpose(), term.getAcruPenPurpose())));
				loan.setOverDueComp(loan.getOverDueComp().add(Calculator.calcGraceAmt(info.isBatch(),
						term.getGraceDate(), info.getProcessDate(), term.getCtdComp(), term.getAcruComp())));
				loan.setOverDueMulctFee(loan.getOverDueMulctFee().add(term.getCtdMulctFee()));
				loan.setOverDueLateFee(loan.getOverDueLateFee().add(term.getCtdLateFee()));
				loan.setOverDueTxnFee(loan.getOverDueTxnFee().add(term.getCtdTxnFee()));
				loan.setOverDueLoanServFee(loan.getOverDueLoanServFee().add(term.getCtdLoanServFee()));
				loan.setOverDueTermServFee(loan.getOverDueTermServFee().add(term.getCtdTermServFee()));
				loan.setOverDueGuaranteeFee(loan.getOverDueGuaranteeFee().add(term.getCtdGuaranteeFee()));
				loan.setOverDueFee(loan.getOverDueFee().add(term.getCtdTermFee()));
			}
		}

		// 逾期时
		if (loan.getOverDueDate() != null) {
			Integer overDueDays = DateUtils.getOverDueDays(loan.getOverDueDate(), info.getProcessDate(), info.isBatch());

			// 罚息利率升档
			if (info.getProduct().penaltyUpType != null) {
				switch (info.getProduct().penaltyUpType) {
				case N:
					break;
				case O:
					updatePenUpDate(loan, overDueDays, info.getProduct().penaltyUpVal, info.getProcessDate());
					break;
				case C:
//					updatePenUpDate(loan, cpdDays, info.getProduct().penaltyUpVal, info.getProcessDate());
					break;
				case D:
//					updatePenUpDate(loan, dpdDays, info.getProduct().penaltyUpVal, info.getProcessDate());
					break;
				default:
					RespCode.E_003.exception("罚息利率升档类型异常[" + info.getProduct().penaltyUpType + "]");
				}
			}
			
			loan.setOverDueTerm(i);
			loan.setOverDueAmt(loan.getOverDuePrin().add(loan.getOverDueInt()).add(loan.getOverDuePen())
					.add(loan.getOverDueComp()).add(loan.getOverDueMulctFee()).add(loan.getOverDueLateFee())
					.add(loan.getOverDueTxnFee()).add(loan.getOverDueLoanServFee()).add(loan.getOverDueTermServFee())
					.add(loan.getOverDueGuaranteeFee()).add(loan.getOverDueFee()));

			// 更新约扣日
//			loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), info.getProduct()));
			// 更新宽限日
			loan.setGraceDate(dateEvaluator.getGraceDate(loan.getOverDueDate(), info.getProduct()));
			// 逾期天数
			loan.setOverdueDays(overDueDays);
			// 逾期阶段
			loan.setOverDueStage(termManager.calOverDueStage(overDueDays));
			// 更新借据状态
			if (!loan.getLoanStatus().isOverDue()) {
				this.updateLoanStatusHst(loan);
				loan.setLoanStatus(LoanStatus.O);
			}
		}

		// 还清时
		else {
			// 重置cpdDate
//			loan.setCpdDate(null);
			loan.setPenUpDate(null);
			// 逾期天数
			loan.setOverdueDays(null);
			loan.setOverDueStage(OverDueStage.M0.name());
			// 更新约扣日
			*//*loan.setLastDdDate(loan.getDdDate());
			loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), info.getProduct()));*//*
			// 更新宽限日
//			loan.setGraceDate(dateEvaluator.getGraceDate(loan.getPmtDueDate(), info.getProduct()));

			if (loan.getXfrOutPrin().compareTo(BigDecimal.ZERO) <= 0) {
				if (!loan.getLoanStatus().isEnd()) {
					this.updateLoanStatusHst(loan);
					loan.setLoanStatus(LoanStatus.S);

					loan.setPaidOutDate(info.getProcessDate());
					loan.setFiveTier(FiveTier.A);
					loan.setFiveTierAuto(FiveTier.A);

					// 结清时需要将减值准备冲销到0
					// Bal_Sheet无用，此处赋任意值
					FiveTierAccting fiveTierAccting = unifiedParameterFacility.retrieveParameterObject(null,
							FiveTierAccting.class);
					if (fiveTierAccting != null) {
						txnManager.saveTxnGlWithZero(loan, null, PRINCIPAL, BigDecimal.ZERO, TxnCode.G981, BalSheet.N,
								info.getProcessDate());
					}
					// 联机出催 因为核心批量不处理结清数据
					if (loan.getCollectReason() != null) {
						loan.setCollectReason(null);
						loan.setCollectEndDate(info.getProcessDate());

						// 记录事件
						this.saveLoanEvent(loan, LoanEventConstants.COLLECT_OUT, info.getProcessTime(), "出催");

						logger.debug("借据[{}]结清出催", loan.getBillNo());
					}

					if (null == info.getLoanReg())
						this.saveLoanEvent(loan, LoanEventConstants.SETTLE, info.getProcessTime(), "结清成功");
					info.getSettleBillNos().add(loan.getBillNo());
				}
			} else {
				// 更新借据状态
				if (loan.getLoanStatus() != LoanStatus.N) {
					this.updateLoanStatusHst(loan);
					loan.setLoanStatus(LoanStatus.N);
				}
			}

		}
		//对于逾期90天以上的贷款，还是非应计状态，未到期的期供不再转为正常本金；只有逾期90天以内或者未逾期的贷款，状态为不是非应计状态，对应的未到期的期供的本金（应还减去已还）转为正常本金
		Integer overDueDays= DateUtils.getOverDueDays(loan.getOverDueDate(), info.getProcessDate(), info.isBatch());
		if(UnmemoStatus.Y.equals(loan.getUnmemoStatus())&&overDueDays<=90){
			loan.setUnmemoStatus(UnmemoStatus.R);
			logger.debug("借据[{}],转为非应计贷款状态取消",loan.getBillNo());
			for(ClsTerm term:info.getTermMap().values()){
				if(TermStatus.U.equals(term.getTermStatus()))
					txnManager.saveTxnGl(loan, term, PRINCIPAL, term.getSchdPrin().subtract(term.getPaidPrin()),TxnCode.G907, BalSheet.I, info.getProcessDate());
			}
		}
		return info;
	}*/

	/**
	 * 更新升档罚息日期
	 * 
	 * @param loan
	 * @param days
	 * @param penaltyUpValue
	 * @param processDate
	 */
	private void updatePenUpDate(ClsLoan loan, Integer days, Integer penaltyUpValue, Date processDate) {

		if (days > penaltyUpValue) {
			if (loan.getPenUpDate() == null) {
				loan.setPenUpDate(processDate);
			}
		} else {
			loan.setPenUpDate(null);
		}
	}

	/**
	 * 更新借据状态历史
	 * 
	 * @param loan
	 */
	public void updateLoanStatusHst(ClsLoan loan) {
		String origHst = StringUtils.defaultString(loan.getLoanStatusHst());
		if (origHst.length() < LOAN_STATUS_HST_LENGTH) {
			loan.setLoanStatusHst(loan.getLoanStatus() + origHst);
		} else {
			loan.setLoanStatusHst(loan.getLoanStatus() + origHst.substring(0, LOAN_STATUS_HST_LENGTH - 1));
		}
	}

	/**
	 * 更新借据动作历史
	 * 
	 * @param loan
	 */
	public void updateLoanActionHst(ClsLoan loan) {
		String origHst = StringUtils.defaultString(loan.getLoanActionHst());
		if (origHst.length() < LOAN_ACTION_HST_LENGTH) {
			loan.setLoanActionHst(loan.getLastLoanAction() + origHst);
		} else {
			loan.setLoanActionHst(loan.getLastLoanAction() + origHst.substring(0, LOAN_ACTION_HST_LENGTH - 1));
		}
	}

	/**
	 * 通过逾期日期(OverDueDate)判断loan是否逾期
	 * 
	 * @param loan
	 * @return
	 */
	public boolean isLoanOverDue(ClsLoan loan) {
		return loan.getOverDueDate() != null;
	}


	/**
	 * 更新借据号
	 */
	public void fixBillNo(LoanInfo info) {
		ClsLoanReg loanReg = info.getLoanReg();
		Product product = info.getProduct();

		logger.info("根据产品类型加载信息，loanRegId[{}]，productType[{}]", loanReg.getLoanRegId(), product.productType);
	}

	/**
	 * 保存贷款事件
	 * 
	 * @param loan
	 * @param loanEventType
	 * @param setupTime
	 * @param memo
	 * @return
	 */
	public void saveLoanEvent(ClsLoan loan, String loanEventType, Date setupTime, String memo) {
		ClsLoanEvent loanEvent = new ClsLoanEvent();
		loanEvent.setOrg(loan.getOrg());
		loanEvent.setCustId(loan.getCustId());
		loanEvent.setLoanAcctNo(loan.getLoanAcctNo());
		loanEvent.setBillNo(loan.getBillNo());
		loanEvent.setTermNo(loan.getTermNo());
		loanEvent.setLoanEventType(loanEventType);
		loanEvent.setMemo(memo);
		loanEvent.setSetupTime(setupTime);
		loanEvent.setOptUserName(KC.threadLocal.getUserName());
		loanEvent.setUid(loan.getUid());
//		em.persist(loanEvent);
		rClsLoanEvent.save(loanEvent);
	}


	/**
	 * 保存贷款事件
	 * 
	 * @param contr
	 * @param loanEventType
	 * @param setupTime
	 * @param memo
	 * @return
	 */
	public void saveLoanEvent(ClsLoanAcct contr, String loanEventType, Date setupTime, String memo) {
		ClsLoanEvent loanEvent = new ClsLoanEvent();
		loanEvent.setOrg(contr.getOrg());
		loanEvent.setCustId(contr.getCustId());
		loanEvent.setLoanAcctNo(contr.getLoanAcctNo());
		loanEvent.setBillNo("");
		loanEvent.setTermNo(null);
		loanEvent.setLoanEventType(loanEventType);
		loanEvent.setMemo(memo);
		loanEvent.setSetupTime(setupTime);
		loanEvent.setOptUserName(KC.threadLocal.getUserName());

		em.persist(loanEvent);
	}

	/**
	 * 保存贷款事件
	 * 
	 * @param loanReg
	 * @param loanEventType
	 * @param setupTime
	 * @param memo
	 * @return
	 */
	public void saveLoanEvent(ClsLoanReg loanReg, String loanEventType, Date setupTime, String memo) {
		ClsLoanEvent loanEvent = new ClsLoanEvent();
		loanEvent.setOrg(loanReg.getOrg());
		loanEvent.setCustId(loanReg.getCustId());
		loanEvent.setLoanAcctNo(loanReg.getLoanAcctNo());
		loanEvent.setBillNo("");
		loanEvent.setTermNo(null);
		loanEvent.setLoanEventType(loanEventType);
		loanEvent.setMemo(memo);
		loanEvent.setSetupTime(setupTime);
		loanEvent.setOptUserName(KC.threadLocal.getUserName());

		em.persist(loanEvent);
	}


	// /**
	// * 计算交易服务费
	// * @param Product
	// * @param ProductSub
	// * @param ChargeFeeDef
	// * @param LoanReg
	// * @param Loan
	// * @param TermList
	// *
	// * @return
	// */
	// public BigDecimal calcTxnFee(LoanInfo info){
	//
	// ProductSub productSub = info.getProductSub();
	// Product product = info.getProduct();
	// ChargeFeeDef feeDef = null;
	// switch (info.getLoanReg().getLoanAction()){
	// case A:feeDef=productSub.withdrawFeeDef;break;
	// case B:feeDef=productSub.broadenFeeDef;break;
	// //case D:
	// case C:feeDef=productSub.cycleDayChangeFeeDef;break;
	// case E:feeDef=productSub.extendFeeDef;break;
	// case W:feeDef=productSub.withdrawFeeDef;break;
	// case K:feeDef=productSub.shrinkFeeDef;break;
	// case S:feeDef=productSub.advSettleFeeDef;break;
	// //case L:feeDef=
	// case R:feeDef=productSub.returnFeeDef;break;
	// //case T:feeDef=
	// case P:feeDef=product.compenFeeDef;break;
	// default:
	// throw new ProcessException("不支持的手续费计算方式");
	// }
	//
	// BigDecimal txnFee = RadixUtils.getRadixTotAmt(feeDef.chargeFeeRadix,
	// info.getLoan(),
	// info.getTermList()).multiply(feeDef.chargeFeeRate).add(feeDef.chargeFeeVal);
	//
	// return txnFee;
	// }

	/**
	 * 减少Loan上应还金额
	 */
	public void reduceLoanSchdBnp(List<ClsTerm> terms, List<ClsTermFee> fees, ClsLoan loan) {
		BigDecimal reduceFlexAmt = BigDecimal.ZERO;
		BigDecimal reduceTermAmt = BigDecimal.ZERO;
		BigDecimal reduceLoanAmt = BigDecimal.ZERO;
		BigDecimal reduceFeeAmt = BigDecimal.ZERO;

		for (ClsTerm term : terms) {
			reduceFlexAmt = reduceFlexAmt.add(term.getSchdGuaranteeFee());
			reduceTermAmt = reduceTermAmt.add(term.getSchdTermServFee());
			reduceLoanAmt = reduceLoanAmt.add(term.getSchdLoanServFee());
		}
		for (ClsTermFee fee : fees) {
			reduceFeeAmt = reduceFeeAmt.add(fee.getSchdFeeAmt());
		}

		loan.setGuaranteeFee(loan.getGuaranteeFee().subtract(reduceFlexAmt));
		loan.setTermServFee(loan.getTermServFee().subtract(reduceTermAmt));
		loan.setLoanServFee(loan.getLoanServFee().subtract(reduceLoanAmt));
		loan.setTermFee(loan.getTermFee().subtract(reduceFeeAmt));
	}

	/**
	 * 计算未还金额（逾期金额+没到期金额）
	 * 
	 * @param loan
	 * @param termMap
	 * @return
	 */
	public BigDecimal unpaidAmt(ClsLoan loan, Map<Integer, ClsTerm> termMap) {
		BigDecimal unpaidAmt = loan.getOverDueAmt();
		if (termMap != null && !termMap.isEmpty()) {
			for (ClsTerm term : termMap.values()) {
				if (term.getTermNo() == BuilderHelper.SINGLE_TERM_NO) {
					continue;
				}
				if (!term.getTermStatus().isXfr()) {
					unpaidAmt = unpaidAmt.add(term.getSchdAmt());
				}else if(TermStatus.X.equals(term.getTermStatus())) {
					unpaidAmt = unpaidAmt.add(term.getDueBal());
				}
			}
		}
		return unpaidAmt;
	}

	public BigDecimal getOverDueBnpGroupAmt(ClsLoan loan, List<ClsTerm> xfrTerms, Map<String, ClsTermFee> termFeeMap,
			String bnpGroup, boolean isBatch, Date processDate) {
		BigDecimal overdueAmt = BigDecimal.ZERO;
		switch (bnpGroup) {
		case PRINCIPAL:
		case COMPOUND:
		case MULCT_FEE:
		case LATE_FEE:
		case TXN_FEE:
		case LOAN_SERV_FEE:
		case TERM_SERV_FEE:
		case GUARANTEE_FEE:
			return this.getOverdueAmt(loan, xfrTerms, termFeeMap, bnpGroup, isBatch, processDate);
		case INTEREST:
			for (ClsTerm term : xfrTerms) {
				overdueAmt = overdueAmt
						.add(bnpManager.getDueBnpTypeBalWithAcru(term, termFeeMap, bnpGroup, isBatch, processDate));
				overdueAmt = overdueAmt.add(
						bnpManager.getDueBnpTypeBalWithAcru(term, termFeeMap, INTEREST_DELAY, isBatch, processDate));
			}
			break;
		case PENALTY:
			for (ClsTerm term : xfrTerms) {
				overdueAmt = overdueAmt
						.add(bnpManager.getDueBnpTypeBalWithAcru(term, termFeeMap, bnpGroup, isBatch, processDate));
				overdueAmt = overdueAmt.add(
						bnpManager.getDueBnpTypeBalWithAcru(term, termFeeMap, PENALTY_PURPOSE, isBatch, processDate));
			}
			break;
		case INTEREST_DELAY:
		case PENALTY_PURPOSE:
			logger.debug("获取逾期金额，[{}]不是bnpGroup返回0", bnpGroup);
			break;
		default:
			logger.debug("获取逾期金额，未知bnpGroup[{}]返回0", bnpGroup);
			break;
		}
		return overdueAmt;
	}

	/**
	 * 根据bnpType
	 * 
	 * @param loan
	 * @param xfrTerms
	 * @param termFeeMap
	 * @param bnpType
	 * @param isBatch
	 * @param processDate
	 * @return
	 */
	public BigDecimal getOverdueAmt(ClsLoan loan, List<ClsTerm> xfrTerms, Map<String, ClsTermFee> termFeeMap,
			String bnpType, boolean isBatch, Date processDate) {
		BigDecimal overdueAmt = BigDecimal.ZERO;
		switch (bnpType) {
		case PRINCIPAL:
			return loan.getOverDuePrin();
		case INTEREST:
		case INTEREST_DELAY:
		case PENALTY:
		case PENALTY_PURPOSE:
			for (ClsTerm term : xfrTerms) {
				overdueAmt = overdueAmt
						.add(bnpManager.getDueBnpTypeBalWithAcru(term, termFeeMap, bnpType, isBatch, processDate));
			}
			return overdueAmt;
		case COMPOUND:
			return loan.getOverDueComp();
		case MULCT_FEE:
			return loan.getOverDueMulctFee();
		case LATE_FEE:
			return loan.getOverDueLateFee();
		case TXN_FEE:
			return loan.getOverDueTxnFee();
		case LOAN_SERV_FEE:
			return loan.getOverDueLoanServFee();
		case TERM_SERV_FEE:
			return loan.getOverDueTermServFee();
		case GUARANTEE_FEE:
			return loan.getOverDueGuaranteeFee();

		default:
			logger.debug("获取逾期金额，未知bnpType[{}]返回0", bnpType);
			return overdueAmt;
		}
	}

	/**
	 * 借据成分应还
	 * @param clsTermList
	 * @param bnpCode
	 * @return
	 */
	public BigDecimal queryLoanBnqSchdAmt(List<ClsTerm> clsTermList, String bnpCode){
		if (CollectionUtils.isEmpty(clsTermList)){
			return null;
		}
		BigDecimal returnAmt = BigDecimal.ZERO;
		for (ClsTerm item : clsTermList) {
			returnAmt = returnAmt.add(bnpManager.getTermSchdTotAmt(item, bnpCode));
		}
		return returnAmt;

	}

	/**
	 * 借据成分未还
	 * @param clsTermList
	 * @param bnpCode
	 * @return
	 */
	public BigDecimal queryLoanBnqUnpaidAmt(List<ClsTerm> clsTermList, String bnpCode){
		if (CollectionUtils.isEmpty(clsTermList)){
			return null;
		}
		BigDecimal returnAmt = BigDecimal.ZERO;
		for (ClsTerm item : clsTermList) {
			returnAmt = returnAmt.add(bnpManager.getTermUnpaidAmt(item, bnpCode));
		}
		return returnAmt;
	}

	/**
	 * 返回订单是否在贷标识
	 * 非在贷场景
	 * 1. 出让\退货\退汇\结清
	 * 2. 预出让
	 * 3. 配置的非在贷资方订单（notLendingBankList，默认含大地资方）
	 *
	 * @param clsLoan
	 * @return 是否在贷 Y:是/N:否
	 */
	public String isLending(ClsLoanReg clsLoanReg, ClsLoan clsLoan, ClsLoanTag clsLoanTag) {
		if (clsLoanReg != null && LoanRegStatus.F == clsLoanReg.getLoanRegStatus()) {
			return Indicator.N.name();
		}
		if (clsLoan != null) {
			final LoanStatus loanStatus = clsLoan.getLoanStatus();
			if (loanStatus.isEnd()) {
				return Indicator.N.name();
			}
			List<String> notLendingBankList = loanCoreAppConfig.getNotLendingBankList();
			if (notLendingBankList != null && notLendingBankList.contains(clsLoan.getBank())) {
				return Indicator.N.name();
			}
		}
//		if (clsLoanTag != null && AssetTagEnum.PRE_SOLD_LOAN_CORE.getTagType().equals(clsLoanTag.getProcessTagType())) {
//			return Indicator.N.name();
//		}
		return Indicator.Y.name();
	}
}
