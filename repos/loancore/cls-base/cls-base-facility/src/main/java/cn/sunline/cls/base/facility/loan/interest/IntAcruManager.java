package cn.sunline.cls.base.facility.loan.interest;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.base.facility.constants.Constants.isDailyAccting;
import static cn.sunline.cls.param.constants.BucketConstants.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.common.enums.Indicator;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess.FinesRule;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.TerminateValueHelper;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.backdate.BackdateManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.FundProxyUtils;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.BackdateDirection;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 息累计管理
 * 
 * @see {@link ReadMe}
 * @author liruilin
 */
@Component
public class IntAcruManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BlockCodeManager blockCodeManager;
	@Autowired
	private BackdateManager backdateManager;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private OrderInquirer orderInquirer;
	@Autowired
	private TermManager termManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private FundProxyUtils fundProxyUtils;
	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private MessageCommonUtil messageCommonUtil;
	@Autowired
	private RClsTerm rClsTerm;
	@Autowired
	private TerminateValueHelper terminateValueHelper;

	
	public static final String ACRU_LOG_PATTERN = "借据［{}］第［{}］期［{}］成分息费累计，基数金额[{}]，日利率[{}]，天数［{}］，累计金额［{}］";
	
	
	/**
	 * 累计所有息
	 * @param info
	 * @param acruDays
	 */
	public void acruAllInt(LoanInfo info, int acruDays) {
		if(acruDays <= 0){
			return;
		}
		for (String bnp : acruBnps) {
			if (ACRU_PEN.equals(bnp)) {
				ClsLoan loan = info.getLoan();
				if (blockCodeManager.getPenatlyAcruInd(loan.getBlockCode()).getBooleanValue()
						&& loan.getOverDueDate() != null){
					this.acruPenModule(info, acruDays);
				}
			}
		}
//		acruBnps.parallelStream()
//                .filter(bnp -> checkAcru(bnp, info.getLoan(), info.getProduct(), acruDays))
//                .forEach(bnp -> {
//                    this.acruInt(bnp, info, acruDays);
//                });
	}
	
	
	/**
	 * 还款撤销补记罚息
	 * @param info
	 * @param acruDays
	 */
	public void acruRevokePen(LoanInfo info, int acruDays,Date origOrderDate) {
		if(acruDays <= 0){
			return;
		}
		if (blockCodeManager.getPenatlyAcruInd(info.getLoan().getBlockCode()).getBooleanValue()
				&& info.getLoan().getOverDueDate() != null){
			this.acruRevokePen(ACRU_PEN, info, acruDays,origOrderDate);
		}
	}

	/**
	 * 打标撤销补记罚息
	 *
	 * @param info
	 * @param acruDays
	 */
	public void acruRevokePenTagRevert(LoanInfo info, int acruDays, Date origOrderDate) {
		if (acruDays <= 0) {
			return;
		}
		if (blockCodeManager.getPenatlyAcruInd(info.getLoan().getBlockCode()).getBooleanValue()) {
			this.acruRevokePen(ACRU_PEN_TAG_REVERT, info, acruDays, origOrderDate);
		}
	}
	
	
	public boolean checkAcru(String acruBnp, ClsLoan loan, Product product, int days){
		if(days <= 0){
			logger.debug("累计天数为0，不累计息费");
			return false;
		}
		switch(acruBnp){
		case ACRU_INT: 
			if (loan.getRepayMethod() == RepayMethod.AT 
					&& blockCodeManager.getInterestAcruInd(loan.getBlockCode()).getBooleanValue()
					&& loan.getOverDueDate() != null){
				return true;
			}
			break;
		case ACRU_INT_DELAY: 
			if(product.isAcruDelayInt != null && product.isAcruDelayInt.getBooleanValue()
					&& blockCodeManager.getInterestAcruInd(loan.getBlockCode()).getBooleanValue()
					&& loan.getOverDueDate() != null){
				return true;
			}
			break;
		case ACRU_PEN: 
			if (blockCodeManager.getPenatlyAcruInd(loan.getBlockCode()).getBooleanValue()
					&& loan.getOverDueDate() != null){
				return true;
			}
			break;
		case ACRU_PEN_PURPOSE: 
			return false;
		case ACRU_COMP: 
			if (blockCodeManager.getCompoundAcruInd(loan.getBlockCode()).getBooleanValue()
					&& loan.getOverDueDate() != null){
				return true;
			}
			break;
		default: 
			throw new ProcessException("未知的计息类型：" + acruBnp);
		}
		return false;
	}
	
	/**
	 * 计息
	 * @param bnp
	 * @param info
	 * @param days
	 */
	public void acruInt(String bnp, LoanInfo info, int days){
		switch (bnp) {
		case ACRU_INT: 
			this.acruSingleTerm(info, info.getXfrOutTerm(), ACRU_INT, info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days, CTD_PRINCIPAL, PAST_PRINCIPAL);// 利息只有随借随还表外累计
			break;
		case ACRU_INT_DELAY: 
			ClsTerm term = termManager.findLastTermO(info);
			if(term == null){
				logger.warn("借据[{}]找不到延迟利息入账对应期[{}]，无法利息入账", info.getLoan().getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0  ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
				break;
			}
			this.acruSingleTerm(info, term, ACRU_INT_DELAY, RadixUtils.getRadixAmt(BucketRadix.UNPAID_PRIN, info.getLoan(), term), info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
			break;
		case ACRU_PEN: 
			this.acruPenModule(info, days); 
			break;
		case ACRU_PEN_PURPOSE: 
			// TODO 挪用罚息计息逻辑还不清晰
			logger.info("挪用罚息暂时不计息");
			break;
		case ACRU_COMP: 
			this.acruEachTerm(info, ACRU_COMP , info.getLoan().getCompRate(), info.getLoan().getCompRatePeriod(), days, CTD_INTEREST, CTD_INTEREST_DELAY); 
			break;
		default: 
			throw new ProcessException("未知的计息类型：" + bnp);
		}
	}
	/**
	 * 还款撤销补记罚息
	 * @param bnp
	 * @param info
	 * @param days
	 */
	public void acruRevokePen(String bnp, LoanInfo info, int days,Date origOrderDate){
		switch (bnp) {
		case ACRU_INT:
			this.acruSingleTerm(info, info.getXfrOutTerm(), ACRU_INT, info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days, CTD_PRINCIPAL, PAST_PRINCIPAL);// 利息只有随借随还表外累计
			break;
		case ACRU_INT_DELAY:
			ClsTerm term = termManager.findLastTermO(info);
			if(term == null){
				logger.warn("借据[{}]找不到延迟利息入账对应期[{}]，无法利息入账", info.getLoan().getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0  ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
				break;
			}
			this.acruSingleTerm(info, term, ACRU_INT_DELAY, RadixUtils.getRadixAmt(BucketRadix.UNPAID_PRIN, info.getLoan(), term), info.getLoan().getIntRate(), info.getLoan().getIntRatePeriod(), days);
			break;
		case ACRU_PEN: 
			this.acruPenRevokeModule(info, days,origOrderDate);
			break;
		case ACRU_PEN_TAG_REVERT:
			this.acruPenRevokeTagRevert(info, days, origOrderDate);
			break;
		case ACRU_PEN_PURPOSE:
			// TODO 挪用罚息计息逻辑还不清晰
			logger.info("挪用罚息暂时不计息");
			break;
		case ACRU_COMP:
			this.acruEachTerm(info, ACRU_COMP , info.getLoan().getCompRate(), info.getLoan().getCompRatePeriod(), days, CTD_INTEREST, CTD_INTEREST_DELAY); 
			break;
		default: 
			throw new ProcessException("未知的还款撤销罚息补记类型：" + bnp);
		}
	}

	/**
	 * 累计罚息
	 * @param info
	 * @param days
	 */
	private void acruPenModule(LoanInfo info, int days) {
		Date bizDate = info.getBizDate();
		
		ClsLoan loan = info.getLoan();
		if(info.getLoan().getRepayMethod() == RepayMethod.AT && info.getLoan().getPenRadix() != BucketRadix.UNPAID_PRIN){
			RespCode.E_002.exception("随借随还产品只能使用未还本金作为罚息基数");
		}
		// 获取罚息利率
		BigDecimal rate = BigDecimal.ZERO;
		if(info.getLoan().getPenUpDate() == null){
			rate = info.getLoan().getPenRate();
		} else {
			rate = info.getLoan().getPenUpRate();
			logger.debug("罚息已升档，按照升档罚息利率[{}]计算", rate);
		}
		// 计算日利率
		BigDecimal dailyRate = Calculator.calcDayIntRt(rate, info.getLoan().getPenRatePeriod());
		// 数禾的罚息利率从confplus中获取罚息利率,key=bank-assetId
//		dailyRate = this.loadFinesRate(loan, dailyRate);
		
		switch(info.getLoan().getPenRadix()){
		case UNPAID_PRIN:
			ClsTerm termO = termManager.findLastTermO(info);
			if(termO == null){
				logger.warn("借据[{}]找不到罚息入账对应期[{}]，无法罚息入账", info.getLoan().getBillNo(), KC.date.truncatedCompareTo(info.getProcessDate(), info.getLoan().getExpireDate(), Calendar.DATE) > 0  ? info.getLoan().getTermNo() : info.getLoan().getTermNo() - 1);
				break;
			}
			if (!isAcruPenOrFee(info, termO)) {
				logger.debug("借据[{}],期供ID[{}]对应的期供处理类型为[{}],不计算罚息",
						info.getLoan().getBillNo(), termO.getTermId(), termO.getTermDealType());
				break;
			}
//			this.acruSingleTerm(info, termO, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), null), rate, info.getLoan().getPenRatePeriod(), days);
			if(Indicator.N.name().equals(termO.getPayFlag())){
				this.acruSingleTerm(info, termO, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), null), dailyRate, days);
			}else {
				logger.warn("借据[{}],期供ID[{}]的期供正在还款处理中，不计算罚息",info.getLoan().getBillNo(), termO.getTermId());
			}

			break;
		case SCHD_PRIN:
		case SCHD_PRIN_INT:
		case CTD_PRIN:
		case CTD_PRIN_INT:
		case CTD_PRIN_INT_FEE:
			for (ClsTerm term : info.getTermList()) {
				if (!isAcruPenOrFee(info, term)) {
					logger.debug("借据[{}],期供ID[{}]对应的期供处理类型为[{}],不计算罚息",
							info.getLoan().getBillNo(), term.getTermId(), term.getTermDealType());
					continue;
				}
				if(Indicator.N.name().equals(term.getPayFlag())){
					this.acruBnpBal(info, term, ACRU_PEN, RadixUtils.getRadixAmt(info.getLoan().getPenRadix(), info.getLoan(), term), dailyRate, days);
					if(term.getGraceDate().before(bizDate)){
						IntAcruMessageBody body = new IntAcruMessageBody();
						body.setUid(loan.getUid());
						body.setBank(loan.getBank());
						body.setStageOrderNo(loan.getBillNo());
						body.setStagePlanNo(term.getTermId());
						// 保存发送消息到表
						messageCommonUtil.saveGenerateMessageRec(JSON.toJSONString(body), MessageExcnangeConstant.LOAN_EXCHANGE_STAGEPLANCUTDAY, null, loan.getOrg());
					}
				}else{
					logger.warn("借据[{}],期供ID[{}]的期供正在还款处理中，不计算罚息",info.getLoan().getBillNo(), term.getTermId());
				}
			}
			break;
		case ZERO: 
			break;
		default:
			throw new ProcessException(RespCode.E_002.name(), "累计罚息失败，不支持的罚息计息基数" + info.getLoan().getPenRadix());
		}
	}
	
	
	

	/**
	 * 还款撤销后累计罚息 TODO
	 * @param info
	 * @param days
	 */
	private void acruPenRevokeModule(LoanInfo info, int days,Date origOrderDate) {
		ClsLoan loan = info.getLoan();
		//获取变化前的loan
		ClsLoan preLoan = new ClsLoan();
		preLoan.fillValueFromBO(loan.toBO());
		if(info.getLoan().getRepayMethod() == RepayMethod.AT && info.getLoan().getPenRadix() != BucketRadix.UNPAID_PRIN){
			RespCode.E_002.exception("随借随还产品只能使用未还本金作为罚息基数");
		}
		// 获取罚息利率
		BigDecimal rate = BigDecimal.ZERO;
		if(info.getLoan().getPenUpDate() == null){
			rate = info.getLoan().getPenRate();
		} else {
			rate = info.getLoan().getPenUpRate();
			logger.debug("罚息已升档，按照升档罚息利率[{}]计算", rate);
		}
		// 计算日利率
		BigDecimal dailyRate = Calculator.calcDayIntRt(rate, info.getLoan().getPenRatePeriod());
		// 数禾的罚息利率从confplus中获取罚息利率,key=bank-assetId
//		dailyRate = this.loadFinesRate(loan, dailyRate);
		
		//统计撤销的本金还款集合
		List<ClsTxnGl> clsTxnGlRevokeList = txnManager.queryClsTxnGlByOrderId(info.getOrder().getOrderId());
		//撤销对应期数，对应撤销本金
		Map<Integer,BigDecimal> termNoRevokeAmt= new HashMap<Integer,BigDecimal>();
		//撤销还款对应期数，对应还款本金
		Map<Integer,BigDecimal> termRepayAmt= new HashMap<Integer,BigDecimal>();
		for(ClsTxnGl clsTxnGl:clsTxnGlRevokeList){
			if(termNoRevokeAmt.get(clsTxnGl.getTermNo())==null){
				termNoRevokeAmt.put(clsTxnGl.getTermNo(), clsTxnGl.getBnpAmt());
			}else{
				termNoRevokeAmt.put(clsTxnGl.getTermNo(),termNoRevokeAmt.get(clsTxnGl.getTermNo()).add(clsTxnGl.getBnpAmt()));
			}
		}
		//统计还款本金还款集合
		List<ClsTxnGl> clsTxnGlRepayList = new ArrayList<ClsTxnGl>();
		for(ClsOrder clsOrder : info.getClsOrderList()){
			List<ClsTxnGl> clsTxnGlList = txnManager.queryClsTxnGlByOrderId(clsOrder.getOrderId());
			clsTxnGlRepayList.addAll(clsTxnGlList);
		}
		//撤销当天撤销期数对应还款期数，对应还款本金
		for(ClsTxnGl clsTxnGl : clsTxnGlRepayList){
			if(termNoRevokeAmt.containsKey(clsTxnGl.getTermNo())){
				if(termRepayAmt.get(clsTxnGl.getTermNo())==null){
					termRepayAmt.put(clsTxnGl.getTermNo(), clsTxnGl.getBnpAmt());
				}else{
					termRepayAmt.put(clsTxnGl.getTermNo(), termRepayAmt.get(clsTxnGl.getTermNo()).add(clsTxnGl.getBnpAmt()));
				}
			}
		}
		Map<Integer, ClsTerm> termMap = info.getTermMap();
		Boolean ledgerFlag=false;
		//获取变化前的ClsTerm
		Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
			for (Integer termNo : termNoRevokeAmt.keySet()) {
				if (!termMap.containsKey(termNo)) {
					continue;
				}
				// 【缺陷修复1】将 isAcruPenOrFee() 拆分：
				// 保留 termDealType 检查（分期被业务标记为停息时跳过）
				// 移除 overdueDays 检查（补罚息补的是历史区间，不应被当前逾期天数阻断）
				// 改用 expireDate 天数上限截断（对齐打标撤销 acruPenRevokeTagRevert）
				ClsTerm termO = termMap.get(termNo);
				if (termO.getTermDealType() != null
						&& !termO.getTermDealType().isAcruPen()
						&& !termO.getTermDealType().isCalLateFee()) {
					logger.debug("借据[{}],期供ID[{}]对应的期供处理类型为[{}],不计算罚息",
							termO.getBillNo(), termO.getTermId(), termO.getTermDealType());
					continue;
				}


				//计算撤销-还款金额
				BigDecimal baseAmt = BigDecimal.ZERO;
				//当天还款金额
				if(!Objects.isNull(termRepayAmt.get(termNo))){
					baseAmt = (termRepayAmt.get(termNo).add(termNoRevokeAmt.get(termNo))).negate();
				}else {
					baseAmt = termNoRevokeAmt.get(termNo).negate();
				}
				if(baseAmt.compareTo(BigDecimal.ZERO)>0){
					//根据不同的期供的到期还款日,计算出不同罚息天数
					ClsTerm clsTerm = termMap.get(termNo);
					Date pmtDueDate = clsTerm.getPmtDueDate();
					// 【缺陷修复2】停息天数上限：pmtDueDate + effectiveTerminateValue
					int effectiveTerminateValue = terminateValueHelper.getEffectiveTerminateValue(
							info.getLoan(), info.getProduct().terminateValue);
					Date expireDate = KC.date.addDays(pmtDueDate, effectiveTerminateValue);
					// 补记结束时间取 min(processDate+1, expireDate)
					Date bizDate = KC.date.addDays(info.getProcessDate(), 1);
					Date endDay = bizDate.before(expireDate) ? bizDate : expireDate;
					//宽限日
					Date graceDate = clsTerm.getGraceDate();
					// 补记开始时间
					Date startDay;
					if(DateUtils.compareDate(origOrderDate,graceDate)){
						startDay = origOrderDate;
					}else{
						startDay = pmtDueDate;
					}
					days = KC.date.daysBetween(startDay, endDay);
					//计算撤销罚息补记
					if(days > 0){
						logger.info("补计罚息天数为{},termId:{},startDay:{},endDay:{},effectiveTerminateValue:{}",
								days, clsTerm.getTermId(), startDay, endDay, effectiveTerminateValue);
						ledgerFlag=true;
						//获取补记前的term
						ClsTerm preTerm = new ClsTerm();
						preTerm.fillValueFromBO(termMap.get(termNo).toBO());
						preTermMap.put(termNo,preTerm);
						this.acruBnpBalRevoke(info, termMap.get(termNo), ACRU_PEN, baseAmt, dailyRate, days);
					}
				}
			}

		    //TODO  更新loan
			if(ledgerFlag){
				//获取补罚息变话的clsLoan和Term的前值
				info.setPreClsLoan(preLoan);
				info.setPreTermMap(preTermMap);
			}


	}

	/**
	 * 打标撤销后累计罚息
	 *
	 * @param info
	 * @param days
	 */
	private void acruPenRevokeTagRevert(LoanInfo info, int days, Date origOrderDate) {
		ClsLoan loan = info.getLoan();
		//获取变化前的loan
		ClsLoan preLoan = new ClsLoan();
		preLoan.fillValueFromBO(loan.toBO());
		if (info.getLoan().getRepayMethod() == RepayMethod.AT && info.getLoan().getPenRadix() != BucketRadix.UNPAID_PRIN) {
			RespCode.E_002.exception("随借随还产品只能使用未还本金作为罚息基数");
		}
		// 获取罚息利率
		BigDecimal rate;
		if (info.getLoan().getPenUpDate() == null) {
			rate = info.getLoan().getPenRate();
		} else {
			rate = info.getLoan().getPenUpRate();
			logger.info("罚息已升档，按照升档罚息利率[{}]计算", rate);
		}
		// 计算日利率
		BigDecimal dailyRate = Calculator.calcDayIntRt(rate, info.getLoan().getPenRatePeriod());

		//统计撤销的本金还款集合
		Map<Integer, BigDecimal> termNoRevokeAmt = info.getTermList().stream().collect(Collectors.toMap(ClsTerm::getTermNo, ClsTerm::getUnpaidPrin));
		Map<Integer, ClsTerm> termMap = info.getTermMap();
		boolean ledgerFlag = false;
		//获取变化前的ClsTerm
		Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
		for (Map.Entry<Integer, BigDecimal> entry : termNoRevokeAmt.entrySet()) {
			Integer termNo = entry.getKey();
			ClsTerm termO = termMap.get(termNo);
			//计算撤销金额
			BigDecimal baseAmt = entry.getValue();
			logger.info("借据[{}],期供ID[{}]对应的期供处理类型为[{}],撤销金额{},开始计算罚息",
					termO.getBillNo(), termO.getTermId(), termO.getTermDealType(), baseAmt);
			if (baseAmt.compareTo(BigDecimal.ZERO) > 0) {
				//根据不同的期供的到期还款日,计算出不同罚息天数
				ClsTerm clsTerm = termMap.get(termNo);
				Date pmtDueDate = clsTerm.getPmtDueDate();
				int effectiveTerminateValue = terminateValueHelper.getEffectiveTerminateValue(
						loan, info.getProduct().terminateValue);
				Date expireDate = KC.date.addDays(pmtDueDate, effectiveTerminateValue);
				Date bizDate = KC.date.addDays(info.getProcessDate(), 1);
				// 补记开始时间为max(应还款日,上次打标时间),结束时间为min(当前时间,订单过期时间)
				Date startDay = pmtDueDate.after(origOrderDate) ? pmtDueDate : origOrderDate;
				Date endDay = bizDate.before(expireDate) ? bizDate : expireDate;
				days = KC.date.daysBetween(startDay, endDay);
				//计算撤销罚息补记
				logger.info("补计罚息天数为:{},termId:{},startDay:{},endDay:{}", days, clsTerm.getTermId(), startDay, endDay);
				if (days > 0) {
					ledgerFlag = true;
					//获取补记前的term
					ClsTerm preTerm = new ClsTerm();
					preTerm.fillValueFromBO(termMap.get(termNo).toBO());
					preTermMap.put(termNo, preTerm);
					this.acruBnpBalRevoke(info, termMap.get(termNo), ACRU_PEN, baseAmt, dailyRate, days);
				}
			}
		}
		if (ledgerFlag) {
			//获取补罚息变话的clsLoan和Term的前值
			info.setPreClsLoan(preLoan);
			info.setPreTermMap(preTermMap);
		}
	}

	/**
	 * 1、根据term表中的TermDealType判断是否停止计息计费
	 * 2、产品上配置了停计息费的
	 * false-不计
	 * @param termO
	 * @return
	 */
	public boolean isAcruPenOrFee(LoanInfo info, ClsTerm termO) {
		if (termO.getTermDealType() != null) {
			return termO.getTermDealType().isAcruPen() || termO.getTermDealType().isCalLateFee();
		}
		ClsLoan loan = info.getLoan();
		// 贷款停息费标识
		switch (info.getProduct().terminateInd) {
		case N: 
			break;
		case A:
			Integer ageCd = Integer.valueOf(loan.getAgeCd());
			if (ageCd > info.getProduct().terminateValue) {
				logger.debug("逾期账龄[{}],停止计息计费", loan.getAgeCd());
				return false;
			}
			break;
		case D:
			if (termO.getTermStatus().isOverDue()) {
//				Integer overDueDays = KC.date.daysBetween(loan.getOverDueDate(), info.getProcessDate()) +1;
				// 20200606逾期天数按照term级别的
				Integer overDueDays = null;
				if (termO.getOverdueDays() == null) {
					overDueDays = 1;
				}else {
					overDueDays = termO.getOverdueDays() + 1;
				}
				int effectiveTerminateValue = terminateValueHelper.getEffectiveTerminateValue(
						loan, info.getProduct().terminateValue);
				if(overDueDays > effectiveTerminateValue){
					logger.debug("逾期天数[{}], 逾期日期[{}], 有效停息阈值[{}], 停止计息计费",
							overDueDays,
							KC.date.format(loan.getOverDueDate(), KC.datetimePattern.DATE),
							effectiveTerminateValue);
					return false;
				}
				break;
			}
		default:
			return true;
		}
		return true;
	}

	/**
	 * 通过bank-assetId获取资金配置中心的罚息利率
	 * 取到的罚息利率为 日利率
	 * @param loan
	 * @param dailyRate
	 * @return
	 */
	private BigDecimal loadFinesRate(ClsLoan loan, BigDecimal dailyRate) {
		Map<String, AccountingProcess> map = fundProxyUtils.getAccountingProcess();
		
		if (!CollectionUtils.isEmpty(map)) {
			AccountingProcess process = map.get(loan.getBank()+Constants.FUND_SPLIT+loan.getAssetId());
			logger.debug("借据号{},资金方[{}],资产[{}]从资金配置中心获取到的账务配置数据为:{}",
					loan.getBillNo(), loan.getBank(), loan.getAssetId(), KC.json.serializerNoNull(process));
			if (process != null && process.getFinesRule() != null) {
				FinesRule finesRule = process.getFinesRule();
				if (finesRule.getFinesRate() != null) {
					dailyRate = finesRule.getFinesRate();
					// 由于送过来的dailyRate是乘以100的，此处需要再除以100
					dailyRate = dailyRate.divide(BigDecimal.valueOf(100));
					
					if (loan.getPenRatePeriod() != null) {
						loan.setPenRate(dailyRate.multiply(BigDecimal.valueOf(loan.getPenRatePeriod().getSmall())));
					}
					logger.debug("借据号{},资金方[{}],资产[{}]从资金配置中心获取到的罚息日利率为[{}],年化罚息利率[{}]",
							loan.getBillNo(), loan.getBank(), loan.getAssetId(), dailyRate, loan.getPenRate());
				}
			}
		}
		return dailyRate;
	}
	
	/**
	 * 每期都累计息
	 * 逾期利息、复利等
	 * @param info
	 * @param targetBnp 累计目标bnp
	 * @param rate 利率
	 * @param ratePeriod 附加金额
	 * @param days 天数
	 * @param baseBnps 计算基数bnp
	 */
	private void acruEachTerm(LoanInfo info, String targetBnp, BigDecimal rate, RatePeriod ratePeriod, int days, String... baseBnps) {
		if(rate.compareTo(BigDecimal.ZERO) <= 0) return;
		// 计算日利率
		BigDecimal dailyRate = Calculator.calcDayIntRt(rate, ratePeriod);
		
		for (ClsTerm term : info.getTermList()) {
			BigDecimal baseAmt = BigDecimal.ZERO;
			// 累计计息基数
			for (String baseBnp : baseBnps) {
				baseAmt = baseAmt.add(bnpManager.getDueBnpBal(term, info.getTermFeeMap(), baseBnp));
			}
			
			if(baseAmt.compareTo(BigDecimal.ZERO) <= 0) continue;
			
			// 累计利息
			this.acruBnpBal(info, term, targetBnp, baseAmt, dailyRate, days);
		}
	}
	
	/**
	 * 指定term、bnp累计利息
	 * @param term
	 * @param bnp
	 * @param baseAmt
	 * @param rate
	 * @param ratePeriod
	 * @param days
	 */
	public void acruSingleTerm(LoanInfo info, ClsTerm term, String bnp, BigDecimal baseAmt, BigDecimal rate, RatePeriod ratePeriod, int days){
		if(baseAmt.compareTo(BigDecimal.ZERO) <= 0 || rate.compareTo(BigDecimal.ZERO) <= 0 ) return;
		
		// 计算日利率
		BigDecimal dailyRate = Calculator.calcDayIntRt(rate, ratePeriod);
		
		// 累计利息
		this.acruBnpBal(info, term, bnp, baseAmt, dailyRate, days);
	}
	
	/**
	 * 指定term、bnp累计利息
	 * @param info
	 * @param term
	 * @param bnp
	 * @param baseAmt
	 * @param dailyRate  日利率
	 * @param days
	 */
	public void acruSingleTerm(LoanInfo info, ClsTerm term, String bnp, BigDecimal baseAmt, BigDecimal dailyRate, int days){
		if(baseAmt.compareTo(BigDecimal.ZERO) <= 0 || dailyRate.compareTo(BigDecimal.ZERO) <= 0 ) return;
		
		// 累计利息
		this.acruBnpBal(info, term, bnp, baseAmt, dailyRate, days);
	}
	
	/**
	 * 指定term、bnp累计利息
	 * @param info
	 * @param term
	 * @param bnp
	 * @param rate
	 * @param ratePeriod
	 * @param days
	 */
	public void acruSingleTerm(LoanInfo info, ClsTerm term, String bnp, BigDecimal rate, RatePeriod ratePeriod, int days, String... baseBnps){
		if(rate.compareTo(BigDecimal.ZERO) <= 0 ) return;
		
		// 计算日利率
		BigDecimal dailyRate = Calculator.calcDayIntRt(rate, ratePeriod);
		
		BigDecimal baseAmt = BigDecimal.ZERO;
		// 累计计息基数
		for (String baseBnp : baseBnps) {
			baseAmt = baseAmt.add(bnpManager.getDueBnpBal(term, info.getTermFeeMap(), baseBnp));
		}
		
		if(baseAmt.compareTo(BigDecimal.ZERO) <= 0) return;
		
		// 累计利息
		this.acruBnpBal(info, term, bnp, baseAmt, dailyRate, days);
	}
	
	/**
	 * 指定term、bnp累计利息等
	 * @param term
	 * @param bnp
	 * @param baseAmt
	 * @param dailyRate
	 * @param days
	 */
	private void acruBnpBal(LoanInfo info, ClsTerm term, String bnp, BigDecimal baseAmt, BigDecimal dailyRate, int days){
		if(baseAmt.compareTo(BigDecimal.ZERO) <= 0 || dailyRate.compareTo(BigDecimal.ZERO) <= 0 ) return;

		// 超放补建订单罚息逻辑：逾期天数内根据逾期天数累计罚息，逾期超过阈值的已经停息只需记阈值天数的罚息即可。
		if (ShuHeCommonConstans.OVER_REBUILD.equals(info.getLoan().getExtOrderType())
				&& info.getLoan().getSetupDate().compareTo(info.getProcessDate()) == 0) {
			days = DateUtils.getOverDueDays(term.getPmtDueDate(), info.getProcessDate(), info.isBatch());
			int effectiveTerminateValue = terminateValueHelper.getEffectiveTerminateValue(
					info.getLoan(), info.getProduct().terminateValue);
			if(days > effectiveTerminateValue){
				days = effectiveTerminateValue;
			}
			logger.info("借据号:{}超放补建订单罚息处理:计算出的逾期天数overdueDays={},effectiveTerminateValue={}",info.getLoan().getBillNo(), days, effectiveTerminateValue);
		}
		
		// 计算累计金额 8位小数
		BigDecimal acruInt = Calculator.calcAcruAmt(baseAmt, dailyRate, days);
		
		if(info.isBackdateAcru()){
			// 记录回溯补偿日志 8位
			backdateManager.saveBackdateLog(info, info.getBackdateTxn(), term, BackdateDirection.A, bnp, acruInt);
		} else {
			// 在途累计
//			transitAcru(info.getLoan(), bnp, term, acruInt);
		}

		// 8位小数
		BigDecimal bnpBal = bnpManager.getAcruBnpBal(term, bnp).add(acruInt);
		
		if(isDailyAccting.getBooleanValue()){
			// 罚息应收会计
			BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch());
			
			// 2位小数
			BigDecimal acctingAmt = bnpBal.setScale(RESULT_SCALE, ROUNDING_MODE).subtract(bnpManager.getAcruBnpBal(term, bnp).setScale(RESULT_SCALE, ROUNDING_MODE));
			
			logger.debug("借据[{}]第[{}]期[{}]应收流水，原bnp金额[{}]，新bnp金额[{}]，应收流水金额[{}]", info.getLoan().getBillNo(), term.getTermNo(), bnp, bnpManager.getAcruBnpBal(term, bnp), bnpBal, acctingAmt);
			// 记录罚息应收流水
			txnManager.saveTxnGl(info.getLoan(), term, bnpManager.getBnpType(bnp), acctingAmt, acctingManager.getAcctingTxnCode(bnp), balSheet, info.getProcessDate());
		}
		
		// acru赋值
		bnpManager.setAcruBnpBal(term, bnp, bnpBal);

		// #2019-10-18：修改罚息应计累计
		if(StringUtils.equals(bnp, BucketConstants.ACRU_PEN)) {
			acctingManager.acctingPen(term);
		}
		logger.debug(ACRU_LOG_PATTERN, info.getLoan().getBillNo(), term.getTermNo(), bnp, baseAmt, dailyRate, days, acruInt);
	}
	/**
	 * 指定term、bnp累计利息等
	 * @param term
	 * @param bnp
	 * @param baseAmt
	 * @param dailyRate
	 * @param days
	 */
	private void acruBnpBalRevoke(LoanInfo info, ClsTerm term, String bnp, BigDecimal baseAmt, BigDecimal dailyRate, int days){
		if(baseAmt.compareTo(BigDecimal.ZERO) <= 0 || dailyRate.compareTo(BigDecimal.ZERO) <= 0 ) return;
		
		// 计算累计金额 8位小数
		BigDecimal acruInt = Calculator.calcAcruAmt(baseAmt, dailyRate, days);
		
		if(info.isBackdateAcru()){
			// 记录回溯补偿日志 8位
			backdateManager.saveBackdateLog(info, info.getBackdateTxn(), term, BackdateDirection.A, bnp, acruInt);
		} else {
			// 在途累计
			transitAcru(info.getLoan(), bnp, term, acruInt);
		}
		
		// 8位小数
		BigDecimal bnpBal = bnpManager.getAcruBnpBal(term, bnp).add(acruInt);
		
		if(isDailyAccting.getBooleanValue()){
			// 罚息应收会计
			BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch());
			
			// 2位小数
			BigDecimal acctingAmt = bnpBal.setScale(RESULT_SCALE, ROUNDING_MODE).subtract(bnpManager.getAcruBnpBal(term, bnp).setScale(RESULT_SCALE, ROUNDING_MODE));
			
			logger.debug("借据[{}]第[{}]期[{}]应收流水，原bnp金额[{}]，新bnp金额[{}]，应收流水金额[{}]", info.getLoan().getBillNo(), term.getTermNo(), bnp, bnpManager.getAcruBnpBal(term, bnp), bnpBal, acctingAmt);
			// 记录罚息应收流水
			txnManager.saveTxnGl(info.getLoan(), term, bnpManager.getBnpType(bnp), acctingAmt, acctingManager.getAcctingTxnCode(bnp), balSheet, info.getProcessDate());
		}
		// acru赋值
		bnpManager.setAcruBnpBal(term, bnp, bnpBal);
		rClsTerm.save(term);

		
		// #2019-10-18：修改罚息应计累计
		if(StringUtils.equals(bnp, BucketConstants.ACRU_PEN)) {
			acctingManager.acctingPen(term);
		}
		logger.debug(ACRU_LOG_PATTERN, info.getLoan().getBillNo(), term.getTermNo(), bnp, baseAmt, dailyRate, days, acruInt);
	}
	
	/**
	 * 如果存在在途订单，累计在途bnp
	 * @param loan
	 * @param bnp
	 * @param term
	 * @param acruInt
	 */
	private void transitAcru(ClsLoan loan, String bnp, ClsTerm term, BigDecimal acruInt) {
		// 非还款在途, 不累计transitBnp
		ClsOrder order = orderInquirer.findJourneyOrder(loan.getBillNo());
		// 还款在途或者 代偿／回购在途
		if(order!=null && order.getOrderType().isRepay() || orderInquirer.countJourneyCompenOrder(loan.getBillNo()) > 0){
			String transitBnp = transitMap.get(bnp);
			// 存在在途订单 累计在途利息
			bnpManager.setTransitBnpBal(term, transitBnp, bnpManager.getTransitBnpBal(term, transitBnp).add(acruInt));
		}
	}

}
