package cn.sunline.cls.base.facility.posting;

import static cn.sunline.cls.param.constants.BucketConstants.DEPOSIT;
import static cn.sunline.cls.param.constants.BucketConstants.PRINCIPAL;

import java.math.BigDecimal;
import java.util.*;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.infrastructure.shared.model.*;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.backdate.BackdateManager;
import cn.sunline.cls.base.facility.loan.fee.FeeAcruManager;
import cn.sunline.cls.base.facility.loan.interest.IntSettleManager;
import cn.sunline.cls.base.facility.loan.xfr.Transfer;
import cn.sunline.cls.base.facility.loan.xfr.TransferFactory;
import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.trial.AdjustAmountInfoBo;
import cn.sunline.cls.base.facility.trial.IncomePlanRevokeTrial;
import cn.sunline.cls.base.facility.trial.IncomePlanTrial;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.param.def.HierarchyTable;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.OverDueStage;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.StmtStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.enums.TxnGroup;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;


/**
 * 还款分配
 * 
 */
@Component
public class PaymentHier{
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private UnifiedParameterFacility parameterFacility;
	@Autowired
	private BlockCodeManager blockCodeManager;
	@Autowired
	private IntSettleManager intSettleManager;
	@Autowired
	private RepayDetailManager repayDetailManager;
	@Autowired
	private BackdateManager backdateManager;
	@Autowired
	private FeeAcruManager feeAcruManager;
	@Autowired
	private AgeCodeManager ageCodeManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private StmtManager stmtManager;
	@Autowired
	private TransferFactory transferFactory;

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	/**
	 * 交易还款分配
	 * 1 息费回溯
	 * 2 还款分配
	 * 3 息费回溯补偿
	 * @param info
	 * @param txn 
	 * @param order
	 * @return
	 */
	public BigDecimal txnHier(LoanInfo info, ClsTxn txn, ClsOrder order){
		
		if(KcNumberUtils.leZero(txn.getPostAmt())){
			return BigDecimal.ZERO;
		}
		
		// 按交易还款分配
		// 1 息费回溯
		int backDays = 0;
		// 是否需要回溯
		boolean needBackdate = backdateManager.needBackdate(info.getLoan());
		if(needBackdate){//需要回溯
			info.setBackdateTxn(txn);
			
			// 计算需要回溯的日数
			backDays = backdateManager.calcBackDay(info, txn);
			
			if(backDays > 0){
				// 还款前，先回溯
				backdateManager.backdate(info);
			}
		}
		
		// 2 还款分配 如果需要回溯 还款日期按txnDate
		BigDecimal remainAmt = this.repayAssign(info, txn, order, txn.getPostAmt(), getRepayDate(info, txn, needBackdate));
				
		if(KcNumberUtils.gtZero(remainAmt)){
			return remainAmt;
		}
		
		// 统计一下loan
		loanManager.statLoan(info);
		
		//重算补偿天数
		backDays = backdateManager.calcBackDay(info, txn);
		
		// 3 息费回溯补偿
		if(needBackdate && backDays > 0){
			logger.debug("回溯补偿开始......");
			// 存在息费回溯
			boolean hasOverdueTerm = false;
			ClsLoan loan = info.getLoan();
			
			loan.setPenUpDate(null);
			Date penUpDate = null;
			
			// 记录回溯补偿标志
			info.setBackdateAcru(true);
			
			for (ClsTerm term : info.getTermList()) {
				// term余额>0，且回溯日期大于0
				if(KcNumberUtils.gtZero(term.getDueBal())){
					if(penUpDate == null){
						// 计算罚息升档日期
						penUpDate = backdateManager.calcPenUpDate(loan, term, info.getProduct());
					}
					
					//补偿滞纳金
					if(info.getProduct().isLateFee.getBooleanValue() && KcDateUtils.containsDateRightOpen(term.getGraceDate(), txn.getTxnDate(), txn.getPostDate())){
						feeAcruManager.acruLateFee(info, info.getProductSub().lateFeeDef, term);
					}
					hasOverdueTerm = true;
				}
			}
			loan.setPenUpDate(penUpDate);
			
			
			// 息费回溯补偿
			backdateManager.acruInt(info, txn, penUpDate, backDays);
			
			// FIXME loan上blockCode未回溯
			if (info.getProduct().isMulctFee.getBooleanValue()
					&& hasOverdueTerm
					&& !blockCodeManager.getMulctFeeWaiveInd(loan.getBlockCode()).getBooleanValue()) {
				// 累计罚金
				feeAcruManager.acruMulctFeeFillUp(info, KcDateUtils.trunMaxDate(txn.getTxnDate(), info.getLoan().getOverDueDate()), txn.getPostDate());
				
			}

			logger.debug("回溯补偿完成......");
		}
		info.setBackdateAcru(false);
		// 清空在途金额 不管需不需要回溯 回盘都清空
		intSettleManager.cleanTransitBnp(info.getLoan());
		
		return remainAmt;
	}


	/**
	 * 交易还款分配
	 * 1 息费回溯
	 * 2 还款分配
	 * 3 息费回溯补偿
	 * @param info
	 * @param txn
	 * @param order
	 * @return
	 */
	public BigDecimal txnHier(LoanInfo info, ClsTxn txn, ClsOrder order,String repayInfo){
		if(KcNumberUtils.leZero(txn.getPostAmt())){
			return BigDecimal.ZERO;
		}
		//获取入账明细,执行入账
		List<IncomePlanTrial> incomePlanTrials = JSONObject.parseArray(repayInfo, IncomePlanTrial.class);
		Map<String, ClsTerm> termMap = info.getTermIdMap();
		Map<String, ClsTermExt> termExtMap = info.getTermExtMap();
		ClsLoan loan = info.getLoan();
		for (IncomePlanTrial incomePlanTrial:incomePlanTrials) {
			String termId = incomePlanTrial.getTermId();
			Map<String, AdjustAmountInfoBo> adjustAmountInfoMap = incomePlanTrial.getAdjustAmountInfoMap();

			ClsTerm term = termMap.get(termId);
			Optional<ClsTermExt> termExtOptional = MapUtil.getOptional(termId, termExtMap);
			if(Objects.isNull(term)){
				RespCode.E_001.exception("借据号为"+loan.getBillNo()+"期供id为"+termId+"信息不匹配");
			}
			term.setDeductType(order.getOrderType().name());
			TermStatus termStatus = term.getTermStatus();
			//还未来，进行结转
			if(termStatus == TermStatus.U){
				// 能还够清 结转 加入termsList
				Transfer transfer = transferFactory.defineXfr(loan.getRepayMethod().getXfrIn());
				term = transfer.cycleDayXfrClsTerm(info, term);
			}
			// 逾期在宽限期外，进行累计罚息.滞纳金，转ctd
			//2020-10-19;解决宽限期内跨日入账不计罚息的问题
			if(termStatus == TermStatus.O && KC.date.truncatedDateCompareTo(this.isNextDay(info,term), term.getGraceDate()) > 0){
				Transfer transfer = transferFactory.defineXfr(loan.getRepayMethod().getXfrIn());
				term = transfer.overDayXfrClsTerm(info, term);
			}
			for (String bnp :adjustAmountInfoMap.keySet()) {
				AdjustAmountInfoBo adjustAmountInfoBo = adjustAmountInfoMap.get(bnp);
				// 更新Plan的余额成份
				bnpManager.setDueBnpBal(info,txn,order,term, bnp, adjustAmountInfoBo, termExtOptional.orElse(null));
			}
			// 处理入账子成分
			Map<String, AdjustAmountInfoBo> subAdjustAmountInfoMap = incomePlanTrial.getSubAdjustAmountInfoMap();
			if (subAdjustAmountInfoMap != null && !subAdjustAmountInfoMap.isEmpty()) {
				ClsTermExt clsTermExt = termExtOptional.orElseThrow(() -> new ProcessException(RespCode.E_001.name(), "termId {} termExt not find", termId));
				for (Map.Entry<String, AdjustAmountInfoBo> entry : subAdjustAmountInfoMap.entrySet()) {
					String bnp = entry.getKey();
					AdjustAmountInfoBo adjustAmountInfoBo = entry.getValue();
					bnpManager.setSubDueBnpBal(clsTermExt, bnp, adjustAmountInfoBo);
				}
			}
			boolean isCompen = (txn != null && txn.getTxnGroup() == TxnGroup.COMPEN) ? true : false;
			//判断Term的unpaidAmt是否为负数，若为负数则报错
			this.compareUnpaid(term);
			// 还款完成，更新term信息
			//2020-10-19;解决宽限期内跨日入账不计罚息的问题
			if(KcNumberUtils.leZero(termManager.getTermBalWithAcru(term, this.isNextDay(info,term))) && term.getTermStatus()!= TermStatus.U){
				if(isCompen) {
					term.setTermStatus(TermStatus.C);
				} else {
					//逾期不管宽限日内、外；结清 结清都变为累计罚息、和累计复利都为0
					if(termStatus == TermStatus.O){
						term.setAcruPen(BigDecimal.ZERO);
						term.setAcruComp(BigDecimal.ZERO);
					}
					term.setPaidOutDate(info.getProcessDate());
					term.setPaidOutTime(info.getProcessDate());
					term.setTermStatus(TermStatus.S);
					term.setOverDueStage(OverDueStage.M0.name());
					// 兼容过宽限期立即还款unpaid为0但未结清
					term.setDueBal(BigDecimal.ZERO);
					List<ClsTerm> settleTerms = info.getSettleTerms();
					if(!settleTerms.contains(term)){
						info.getSettleTerms().add(term);
					}
				}
				ageCodeManager.resetAgeCode(term);
			}
			//覆盖更新后的值
			termMap.put(termId,term);
			info.setTermIdMap(termMap);
		}
		// 统计一下loan
		loanManager.statLoan(info);

		return null;
	}

	/**
	 * 判断是否跨日，如果跨日返回锁订单日期，没跨日返回当前业务日期
	 * @param info
	 * @param term
	 * @return
	 */
	private Date isNextDay(LoanInfo info,ClsTerm term){
		if(info.getLockOrderDate() != null && KC.date.truncatedDateCompareTo(info.getLockOrderDate(),info.getProcessDate()) <0){
			return info.getLockOrderDate();
		}
		return info.getProcessDate();
	}

	/**
	 * 判断Term的各余额成分unpaid是否为负数，若为负数则报错
	 * @param term
	 */
	public void compareUnpaid(ClsTerm term){
		BigDecimal unpaidComp = term.getUnpaidComp();
		BigDecimal unpaidGuarFee = term.getUnpaidGuarFee();
		BigDecimal unpaidInt = term.getUnpaidInt();
		BigDecimal unpaidLateFee = term.getUnpaidLateFee();
		BigDecimal unpaidPen = term.getUnpaidPen();
		BigDecimal unpaidPreFee = term.getUnpaidPreFee();
		BigDecimal unpaidPrin = term.getUnpaidPrin();
		BigDecimal unpaidAmt = term.getUnpaidAmt();
		if(!Objects.isNull(unpaidComp) && BigDecimal.ZERO.compareTo(unpaidComp) > 0){
			RespCode.E_001.exception("[termId]：" + term.getTermId() + "的[unpaidComp]值已为负值：" + unpaidComp+",请核对后再入账");
		}
		if(!Objects.isNull(unpaidGuarFee) && BigDecimal.ZERO.compareTo(unpaidGuarFee) > 0){
			RespCode.E_001.exception("[termId]：" + term.getTermId() + "的[unpaidGuarFee]值已为负值：" + unpaidGuarFee+",请核对后再入账");
		}
		if(!Objects.isNull(unpaidInt) && BigDecimal.ZERO.compareTo(unpaidInt) > 0){
			RespCode.E_001.exception("[termId]：" + term.getTermId() + "的[unpaidInt]值已为负值：" + unpaidInt+",请核对后再入账");
		}
		if(!Objects.isNull(unpaidLateFee) && BigDecimal.ZERO.compareTo(unpaidLateFee) > 0){
			RespCode.E_001.exception("[termId]：" + term.getTermId() + "的[unpaidLateFee]值已为负值：" + unpaidLateFee+",请核对后再入账");
		}
		if(!Objects.isNull(unpaidPen) && BigDecimal.ZERO.compareTo(unpaidPen) > 0){
			RespCode.E_001.exception("[termId]：" + term.getTermId() + "的[unpaidPen]值已为负值：" + unpaidPen+",请核对后再入账");
		}
		if(!Objects.isNull(unpaidPreFee) && BigDecimal.ZERO.compareTo(unpaidPreFee) > 0){
			RespCode.E_001.exception("[termId]：" + term.getTermId() + "的[unpaidPreFee]值已为负值：" + unpaidPreFee+",请核对后再入账");
		}
		if(!Objects.isNull(unpaidPrin) && BigDecimal.ZERO.compareTo(unpaidPrin) > 0){
			RespCode.E_001.exception("[termId]：" + term.getTermId() + "的[unpaidPrin]值已为负值：" + unpaidPrin+",请核对后再入账");
		}
		if(!Objects.isNull(unpaidAmt) && BigDecimal.ZERO.compareTo(unpaidAmt) > 0){
			RespCode.E_001.exception("[termId]：" + term.getTermId() + "的[unpaidAmt]值已为负值：" + unpaidAmt+",请核对后再入账");
		}
	}
	
	/**
	 * 交易还款撤销
	 * 1 息费回溯
	 * 2 还款分配
	 * 3 息费回溯补偿
	 * @param info
	 * @param txn
	 * @param order
	 * @return
	 */
	public BigDecimal txnHierRevoke(LoanInfo info, ClsTxn txn, ClsOrder order,String repayInfo){
		if(KcNumberUtils.leZero(txn.getPostAmt())){
			return BigDecimal.ZERO;
		}
		//获取入账明细,执行入账
		List<IncomePlanRevokeTrial> incomePlanRevokeTrials = JSONObject.parseArray(repayInfo, IncomePlanRevokeTrial.class);
		Map<String, ClsTerm> termMap = info.getTermIdMap();
		Map<String, ClsTermExt> termExtMap = info.getTermExtMap();
		ClsLoan loan = info.getLoan();
		for (IncomePlanRevokeTrial incomePlanRevokeTrial:incomePlanRevokeTrials) {
			String termId = incomePlanRevokeTrial.getTermId();
			Optional<ClsTermExt> termExtOptional = MapUtil.getOptional(termId, termExtMap);
			Map<String, AdjustAmountInfoBo> adjustAmountInfoMap = incomePlanRevokeTrial.getAdjustAmountInfoMap();
			
			ClsTerm term = termMap.get(termId);
			if(Objects.isNull(term)){
				RespCode.E_001.exception("借据号为"+loan.getBillNo()+"期供id为"+termId+"信息不匹配");
			}
			for (String bnp :adjustAmountInfoMap.keySet()) {
				AdjustAmountInfoBo adjustAmountInfoBo = adjustAmountInfoMap.get(bnp);
				// 更新Plan的余额成份
				bnpManager.setDueBnpBalRevoke(info,txn,order,term, bnp, adjustAmountInfoBo);
			}
			// 处理入账子成分
			Map<String, AdjustAmountInfoBo> subAdjustAmountInfoMap = incomePlanRevokeTrial.getSubAdjustAmountInfoMap();
			if (subAdjustAmountInfoMap != null && !subAdjustAmountInfoMap.isEmpty()) {
				ClsTermExt clsTermExt = termExtOptional.orElseThrow(() -> new ProcessException(RespCode.E_001.name(), "termId {} termExt not find", termId));
				for (Map.Entry<String, AdjustAmountInfoBo> entry : subAdjustAmountInfoMap.entrySet()) {
					String bnp = entry.getKey();
					AdjustAmountInfoBo adjustAmountInfoBo = entry.getValue();
					bnpManager.setDueBnpBalRevoke(clsTermExt, bnp, adjustAmountInfoBo);
				}
			}
			boolean isCompen = (txn != null && txn.getTxnGroup() == TxnGroup.COMPEN) ? true : false;
			String stmtNo = term.getStmtNo();
			Boolean isStmt = false;
			if(!Objects.isNull(stmtNo)){
				isStmt = true;
			}
			// 撤销完成，更新term信息
			if(KcNumberUtils.leZero(termManager.getTermBalWithAcru(term, info.getProcessDate())) && term.getTermStatus()!= TermStatus.U){
				if(isCompen) {
					term.setTermStatus(TermStatus.C);
				} else {
					term.setTermStatus(TermStatus.S);
//					info.getSettleTerms().add(term);
				}
				ageCodeManager.resetAgeCode(term);
			}else {
				int overdueDays =DateUtils.getOverDueDays(term.getPmtDueDate(),info.getProcessDate(),false);
				ClsStmt clsStmt= null;
				if(isStmt){
					clsStmt=stmtManager.findStmtByStmtNo(term.getLoanAcctNo(), term.getUid(), term.getStmtNo());
					clsStmt.setRepayStatus(RepayStatus.U.name());
				}
				if(overdueDays > 0){
					term.setTermStatus(TermStatus.O);
					term.setOverdueDays(overdueDays);
					String overDueStage = termManager.calOverDueStage(overdueDays);
					term.setOverDueStage(overDueStage);
					String hstMaxOverdueStage = ObjectUtils.defaultIfNull(term.getHstMaxOverdueStage(), OverDueStage.M0.name());
					if (hstMaxOverdueStage.compareTo(overDueStage) < 0) {
						term.setHstMaxOverdueStage(overDueStage);
					}
					if(isStmt){
						//账期设置为逾期
						clsStmt.setStmtStatus(StmtStatus.D);
					}
				}else {
					if(isStmt){
						//账单日
						Date stmtDate = clsStmt.getStmtDate();
						//还款日
						Date pmtDueDate = clsStmt.getPmtDueDate();
						//给还款日加一天
						Calendar cl = Calendar.getInstance();
						cl.setTime(pmtDueDate);
						cl.add(Calendar.DATE,1);
						Date time = cl.getTime();
						Integer integer = DateUtils.compareDate(info.getProcessDate(), stmtDate, time);
						if(integer ==1){
							clsStmt.setStmtStatus(StmtStatus.U);
						}else if(integer == 2){
							clsStmt.setStmtStatus(StmtStatus.N);
						}else {
							RespCode.E_999.exception("系统账单数据处理异常，异常账单信息为uid:["+clsStmt.getUid()+"],stmt_no:["+clsStmt.getStmtNo()+"]");
						}
					}
					term.setTermStatus(TermStatus.X);
					term.setOverDueStage("M0");
					term.setOverdueDays(0);
				}
				/*//已还清期数
				Integer paidOutTermNo = loan.getPaidOutTermNo();
				if(paidOutTermNo == 0){
					loan.setPaidOutTermNo(0);
				}else {
					loan.setPaidOutTermNo(paidOutTermNo-1);
				}*/
				term.setPaidOutDate(null);
				term.setPaidOutTime(null);
				loan.setPaidOutDate(null);
			}
			//覆盖更新后的值
			termMap.put(termId,term);
		}
		// 统计一下loan
		loanManager.statLoan(info);

		
		return null;
	}

	/**
	 * 指定金额还款分配
	 * @param info
	 * @param txn
	 * @param order
	 * @param repayAmt
	 * @return
	 */
	public BigDecimal amtHier(LoanInfo info, ClsTxn txn, ClsOrder order, BigDecimal repayAmt) {
		return this.repayAssign(info, txn, order, repayAmt, info.getProcessDate());
	}
	
	/**
	 * 溢缴款还款分配
	 * @param info
	 */
	public void depositHier(LoanInfo info){
		BigDecimal depositAmt = info.getLoan().getDepositBal();
		if(KcNumberUtils.leZero(depositAmt)){
			return;
		}
		info.getLoan().setDepositBal(BigDecimal.ZERO);
		
		// 保存溢缴款分配的memo交易
		ClsTxn txn = txnManager.saveTxn(info.getLoan(), null, TxnCode.G900, depositAmt, info.getProcessDate(), info.getProcessTime());
		
		BigDecimal remainAmt = this.amtHier(info, txn, null, depositAmt);
		if(depositAmt.compareTo(remainAmt) == 0 ){
			em.remove(txn);
		} else {
			BigDecimal postAmt = depositAmt.subtract(remainAmt);
			txn.setPostAmt(postAmt);
		}
		
		// 溢缴款入账
		depositPost(info, txn, null, remainAmt);
		
	}
	
	/**
	 * 退货还款分配
	 * @param info
	 * @param txn
	 * @param order
	 * @param repayAmt
	 */
	public void returnHier(LoanInfo info, ClsTxn txn, ClsOrder order, BigDecimal repayAmt){
		BigDecimal remainAmt = repayAssign(info, txn, order, repayAmt, info.getProcessDate());

		// 溢缴款入账
		depositPost(info, txn, order, remainAmt);
	}
	
	/**
	 * 溢缴款入账处理
	 * @param info
	 * @param txn
	 * @param order
	 * @param remainAmt
	 */
	public void depositPost(LoanInfo info, ClsTxn txn, ClsOrder order, BigDecimal remainAmt) {
		if (KcNumberUtils.gtZero(remainAmt)) {
			info.getLoan().setDepositBal(info.getLoan().getDepositBal().add(remainAmt));
			if(txn.getTxnCode().getTxnGroup() != TxnGroup.MEMO ){
				// 保存还款明细
				repayDetailManager.saveClsRepayDetail(info.getLoan(), null, txn, order, info.getProcessDate(), PRINCIPAL, remainAmt);
				// 生成会计
				txnManager.saveDepositTxnGl(order, info.getLoan(), txn, DEPOSIT, remainAmt, BalSheet.N);
			}
		}
	}
 	private BigDecimal repayAssign(LoanInfo info, ClsTxn txn, ClsOrder order, BigDecimal remainAmt, Date repayDate) {
		if(KcNumberUtils.leZero(remainAmt)) return BigDecimal.ZERO;
		
		ClsLoan loan = info.getLoan();
		List<ClsTerm> terms = info.getTermList();
		
		
		// FIXME loan上ageCode未回溯
		logger.debug("产品代码［{}］，账龄［{}］", loan.getProductCd(), loan.getAgeCd());
		HierarchyTable hierTable = parameterFacility.retrieveParameterObject(info.getProduct().hierarchyTableMap.get(loan.getAgeCd()), HierarchyTable.class);
		logger.debug("还款冲销代码［{}］，BNP优先顺序{}，期内BNP顺序{}", hierTable.hierarchyTableCd, hierTable.bnpList, hierTable.hierarchyList);
		// 再按term还
		if(hierTable.hierarchyList == null) throw new ProcessException("未配置还款冲销顺序参数hierarchyList");

		Map<String, ClsRepayDetail> repayDetailMap = Maps.newHashMap();

		// 按优先还指定的BNP还款
		if (hierTable.bnpList != null ){
			remainAmt = assignBnpFirst(info, txn, order, remainAmt, repayDate, terms, hierTable, repayDetailMap);
		}
		
		// 按期还款
		if(KcNumberUtils.gtZero(remainAmt)){
			remainAmt = assignTermFirst(info, txn, order, remainAmt, repayDate, terms, hierTable, repayDetailMap);
		}
		
		// 随借随还 xfrOut入账
		if(info.getLoan().getRepayMethod() == RepayMethod.AT) {
			remainAmt = repayXfrOut(info, hierTable, txn, order, remainAmt, repayDate, repayDetailMap);
		}
		
		boolean isCompen = (txn != null && txn.getTxnGroup() == TxnGroup.COMPEN) ? true : false;

		// 还款完成，更新term信息
		for (ClsTerm term : terms) {
			if(KcNumberUtils.leZero(termManager.getTermBalWithAcru(term, info.getProcessDate())) && term.getTermStatus()!= TermStatus.U){
				// 余额<=0 免息（还款前已经结息了）
				intSettleManager.checkAndWaive(info, term, repayDate);
				if(term.getPaidOutDate() == null){
					term.setPaidOutDate(repayDate);
				}
				if(isCompen) {
					term.setTermStatus(TermStatus.C);
				} else {
					term.setTermStatus(TermStatus.S);
				}
				ageCodeManager.resetAgeCode(term);
			}
		}
		int paidOutTerm = 0;
		for (ClsTerm term : info.getTermMap().values()) {
			if(term.getTermNo() != null && term.getTermNo().intValue() > 0 && term.getTermStatus().isEnd()){
				paidOutTerm++;
			}
		}
		info.getLoan().setPaidOutTermNo(paidOutTerm);
		return remainAmt;
	}

	/**
	 * 按term优先还款
	 * 提取方法，否则if里多层循环，break标签， IDE会出问题，没有提示
	 * @param info
	 * @param remainAmt
	 * @param repayDate
	 * @param terms
	 * @param hierTable
	 * @return
	 */
	private BigDecimal assignTermFirst(LoanInfo info, ClsTxn txn, ClsOrder order, BigDecimal remainAmt, Date repayDate, List<ClsTerm> terms,
			HierarchyTable hierTable, Map<String, ClsRepayDetail> repayDetailMap) {
		logger.debug("按term还款冲销");
		TERM_LOOP: for (ClsTerm term : terms) {
			for (String bnp : hierTable.hierarchyList) {
				remainAmt = repayTermBnp(info, term, bnp, txn, order, remainAmt, repayDate, repayDetailMap);
				if (remainAmt.compareTo(BigDecimal.ZERO) <= 0) break TERM_LOOP;
			}
		}
		return remainAmt;
	}

	/**
	 * 按bnp优先还款
	 * @param info
	 * @param remainAmt
	 * @param repayDate
	 * @param terms
	 * @param hierTable
	 * @return
	 */
	private BigDecimal assignBnpFirst(LoanInfo info, ClsTxn txn, ClsOrder order, BigDecimal remainAmt, Date repayDate, List<ClsTerm> terms,
			HierarchyTable hierTable, Map<String, ClsRepayDetail> repayDetailMap) {
		// 优先按bnplist还 即先还bnp
		logger.debug("按bnp还款冲销");
		BNP_LOOP:for (String bnp : hierTable.bnpList) {
			for (ClsTerm term : terms) {
				if(termManager.getTermBalWithAcru(term).compareTo(BigDecimal.ZERO) <= 0){
					logger.debug("第[{}]期，无余额，不需还款", term.getTermNo());
					continue;
				}
				remainAmt = repayTermBnp(info, term, bnp, txn, order, remainAmt, repayDate, repayDetailMap);
				if (remainAmt.compareTo(BigDecimal.ZERO) <= 0) break BNP_LOOP;
			}
		}
		return remainAmt;
	}

	

	/**
	 * 按期、BNP还款入账
	 * @param info
	 * @param term
	 * @param bnp
	 * @param remainAmt
	 * @param repayDate
	 * @return
	 */
	private BigDecimal repayTermBnp(LoanInfo info, ClsTerm term, String bnp, ClsTxn txn, ClsOrder order, BigDecimal remainAmt, Date repayDate, Map<String, ClsRepayDetail> repayDetailMap) {
		// 检查宽限日，如果在宽限日后还款结息
		if(KC.date.truncatedDateCompareTo(repayDate, term.getGraceDate()) > 0){
			// 入账日大于宽限日则结息，还款完成后如果余额<=0，则免息
			intSettleManager.settleTermInt(info, term, remainAmt, bnp);
		}
		
		BigDecimal bnpAmt = bnpManager.getDueBnpBal(term, info.getTermFeeMap(), bnp);
		// 余额成份 <= 零，则退出循环
		if (KcNumberUtils.leZero(bnpAmt)) return remainAmt;
		
		// 入账金额
		BigDecimal postAmt = BigDecimal.ZERO;
		
		if (remainAmt.compareTo(bnpAmt) >= 0){
			remainAmt = remainAmt.subtract(bnpAmt);
			postAmt = bnpAmt;
		} else {
			postAmt = remainAmt;
			remainAmt = BigDecimal.ZERO;
		}
		
		// 更新Plan的余额成份
		bnpManager.setDueBnpBal(info.getLoan(), term, info.getTermFeeMap(), bnp, bnpAmt.subtract(postAmt));
		
		// 更新还款统计字段
		bnpManager.addPaidBnpBal(info.getLoan(), term, info.getTermFeeMap(), bnp, postAmt);

		String repayDetailKey = repayDetailManager.getRepayDetailKey(info.getLoan(), term);
		ClsRepayDetail repayDetail = repayDetailMap.get(repayDetailKey);

		if(repayDetail != null){
			// 更新还款明细
			repayDetailManager.setRepayAmt(repayDetail, bnp, postAmt);
		} else {
			// 新增还款明细
			repayDetail = repayDetailManager.saveClsRepayDetail(info.getLoan(), term, txn, order, info.getProcessDate(), bnp, postAmt);
			repayDetailMap.put(repayDetailKey, repayDetail);
		}

		// 生成会计
		txnManager.saveTxnGl(order, info.getLoan(), term, txn, bnpManager.getBnpType(bnp), postAmt, info.getBalSheetMap().get(term.getTermNo()), info.getProcessDate());
		return remainAmt;
	}

	/**
	 * 随借随还转出计划还款
	 * @param info
	 * @param hierTable
	 * @param remainAmt
	 * @return
	 */
	private BigDecimal repayXfrOut(LoanInfo info, HierarchyTable hierTable, ClsTxn txn, ClsOrder order, BigDecimal remainAmt, Date repayDate, Map<String, ClsRepayDetail> repayDetailMap) {
		for (String bnp : hierTable.hierarchyList) {
			remainAmt = repayTermBnp(info, info.getXfrOutTerm(), bnp, txn, order, remainAmt, repayDate, repayDetailMap);
			if (remainAmt.compareTo(BigDecimal.ZERO) <= 0) break;
		}
		return remainAmt;
	}


	/**
	 * 获取日期（如果需要回溯，取还款交易的）
	 * @param info
	 * @param txn
	 * @param needBackdate
	 */
	private Date getRepayDate(LoanInfo info, ClsTxn txn, boolean needBackdate) {
		Date repayDate = null;
		if(needBackdate){
			repayDate = txn.getTxnDate();
		} else {
			repayDate = txn.getPostDate();
		}
		return repayDate;
	}
	
}
