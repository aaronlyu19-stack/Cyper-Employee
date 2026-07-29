package cn.sunline.cls.own.service.tfc.returnnotice;

import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.ReturnConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.message.manager.LoanSettleMsgManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.migrate.TermLogSpecFiled;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.ClsCollectionUtil;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.comm.respcode.ReturnRespCode;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsReturnFlow;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.server.repos.RClsTermExt;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.RefundList;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeReq;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeResp;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static cn.sunline.cls.param.constants.BucketConstants.*;
/**
 * 退货处理
 * 特殊的退货场景，不在根据交易驱动数据，直接在此方法中处理
 *
 */
@Service
public class TFCReturnNoticeProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFCReturnNoticeReq, TFCReturnNoticeResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private LedgerCommonUtil ledgerCommonUtil;
	@Autowired
	private JointLoanService jointLoanService;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private SystemStatusService systemStatusService;
	@Autowired
	private DateEvaluator dateEvaluator;
	
	@Autowired
	private RClsReturnFlow rClsReturnFlow;
	@Autowired
	private RClsTerm rClsTerm;
	@Autowired
	private RClsLoan rClsLoan;
	@Autowired
	private TermExtManager termExtManager;
	@Autowired
	private RClsTermExt rClsTermExt;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private LoanSettleMsgManager loanSettleMsgManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFCReturnNoticeReq, TFCReturnNoticeResp> context) {
        TFCReturnNoticeReq req = context.getReqInfo();	
        TFCReturnNoticeResp resp = context.getRespInfo();
        LoanInfo info = context.getLoanInfo();
        String loanAdjustId = req.getRefundSerNo();
		List<Integer> termNos = Lists.newArrayList();
        ClsLoan loan =  info.getLoan();
        //台账获取loan前值
        ClsLoan preLoan = new ClsLoan();
        preLoan.fillValueFromBO(loan.toBO());
        //台账变化uuid
        String logUnionId = UUID.randomUUID().toString();
        try {
        	//（1）保存退货交易
        	this.saveReturnFlow(req, loan);
        	
        	// 生成loanReg信息
    		ClsLoanReg loanReg = loanManager.saveLoanReg(info.getContr(), loan, LoanAction.R, BigDecimal.ZERO, null, null, null, Indicator.N, new WithdrawItem(), info);
    		loanReg.setLoanRegStatus(LoanRegStatus.S);
    		loanReg.setBusinessType(loan.getBusinessType());
    		
        	List<ClsTerm> clsTerms = loanInquirer.findTermByBillNo(req.getBillNo());
        	Map<String, ClsTerm> termMap = new HashMap<>();
        	Map<Integer, ClsTerm> termNoMap = Maps.newLinkedHashMap();
			List<String> termIds = clsTerms.stream().map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
			List<ClsTermExt> termExts = termExtManager.findTermExts(loan.getUid(), Lists.newArrayList(req.getBillNo()), termIds);
			Map<String, ClsTermExt> termExtMap = ClsCollectionUtil.toMap(termExts, ClsTermExt::getTermId, clsTermExt -> clsTermExt);

        	Map<String, ClsStmt> stmtMap = loanInquirer.findStmtMapByContrNo(loan.getLoanAcctNo());

        	for (ClsTerm clsTerm : clsTerms) {
        		termMap.put(clsTerm.getTermId(), clsTerm);
        		termNoMap.put(clsTerm.getTermNo(), clsTerm);
			}
        	info.setTermMap(termNoMap);
        	// 特殊账期标识
        	boolean specTermInd = false;
        	for(RefundList refund : req.getRefundList()){
        		if (termMap.containsKey(refund.getTermId()) && termNoMap.containsKey(refund.getTermNo())) {
        			ClsTerm term = termMap.get(refund.getTermId());
					ClsTermExt clsTermExt = null;
					if (MathUtil.anyNotEqualsZero(refund.getRebateAdjPrin(), refund.getRebateAdjInt(), refund.getRebateAdjGuarFee())) {
						clsTermExt = MapUtil.getOptional(refund.getTermId(), termExtMap).orElseThrow(ReturnRespCode.RENO_001::getProcessException);
					}

					//台账变化term前值
        			ClsTerm preTerm = new ClsTerm();
        			preTerm.fillValueFromBO(term.toBO());
					ClsTermExt preTermExt = new ClsTermExt();
					if (clsTermExt != null) {
						preTermExt.fillValueFromBO(clsTermExt.toBO());
					}

        			BalSheet balSheet = acctingManager.getBalSheet(term, info.getProcessDate(), false);
        			for (String bnpCode : schdBnpList) {
        				this.setBnpAmt(info, loan, refund, term, bnpCode, balSheet, clsTermExt);
        			}
        			// 更新溢缴款金额
        			term.setReturnDepositBal(term.getReturnDepositBal().add(refund.getDepositBal()));
        			// 请求中还款日不为空时，更新term的还款日
        			/**
                	 * 特殊的需求：当发生提前还款然后在账单日前发生退货时，还款日变更为最近一期的还款日
                	 * 因此会出现不同账期但是还款日相同的情况，此时需要将loan上的termNo+1
                	 */
        			if (refund.getPmtDueDate() != null && !term.getPmtDueDate().equals(refund.getPmtDueDate())) {
        				specTermInd = true;
        				term.setPmtDueDate(refund.getPmtDueDate());
        				// 20200811,账期跟着变动
        				String stmtNo = DateUtils.format(term.getPmtDueDate(), DateUtils.YYYYMM);
        				term.setStmtNo(stmtNo);
        				// 20200813存在未结清的账期时，更新账单表账期为U
        				if (stmtMap.containsKey(stmtNo)) {
        					ClsStmt stmt = stmtMap.get(stmtNo);
        					stmt.setRepayStatus(RepayStatus.U.name());
        					// 兼容缩期导致的账期未出账
        					if (systemStatusService.getSystemStatus().getBizDate().compareTo(stmt.getStmtDate()) >= 0 && StmtStatus.U.equals(stmt.getStmtStatus())) {
								stmt.setStmtStatus(StmtStatus.N);
							}
        					em.merge(stmt);
						}
        				term.setGraceDate(dateEvaluator.getGraceDate(term.getPmtDueDate(), info.getProduct()));
        				loan.setTermNo(loan.getTermNo()+1);
					}
        			if (!term.getTermStatus().isEnd()) {
        				// 已到期并且余额<=0或者未到期并且应还为0时，更新termStatus=A
        				if (term.getTermNo() < loan.getTermNo() && KcNumberUtils.leZero(termManager.getTermBalWithAcru(term))
        						|| term.getTermNo() >= loan.getTermNo() && KcNumberUtils.leZero(term.getUnpaidAmt())) {
        					term.setTermStatus(TermStatus.A);
        					term.setPaidOutDate(systemStatusService.getSystemStatus().getBizDate());
        					term.setPaidOutTime(systemStatusService.getSystemStatus().getBizDateTime());
        				}
					}
        			term.setDeductType(AdjustType.REFUND.name());
					ReturnConfig returnConfig = loanCoreAppConfig.getReturnConfig();
					boolean bnpAmtCheck = bnpManager.termBnpAmtCheck(term, PRINCIPAL, INTEREST, GUARANTEE_FEE);
					boolean termAmtCheck = bnpManager.termAmtCheck(term);
					if (returnConfig.isCheckTermAmt() && (!bnpAmtCheck || !termAmtCheck)) {
						ReturnRespCode.RENO_002.processException();
					}
        			rClsTerm.saveAndFlush(term);
					if (clsTermExt != null) {
						boolean checkRebateAmt = termExtManager.checkRebateAmt(clsTermExt);
						if (returnConfig.isCheckTermAmt() && !checkRebateAmt) {
							ReturnRespCode.RENO_003.processException();
						}
						rClsTermExt.saveAndFlush(clsTermExt);
					}
        			
        			//调台账分期处理逻辑
        			TermLogSpecFiled filed = new TermLogSpecFiled();
        			filed.setRefundFee(refund.getRefundInt());
        			filed.setRefundPrincipal(refund.getRefundPrin());
        			filed.setRefundWarrantyFee(refund.getRefundGuarFee());
        			filed.setReturnDepositBal(refund.getDepositBal());
					if (clsTermExt != null) {
						ledgerCommonUtil.generateTermLog(preTerm, term, AdjustType.REFUND, loanAdjustId, filed,logUnionId, preTermExt, clsTermExt);
						termNos.add(term.getTermNo());
					} else {
						ledgerCommonUtil.generateTermLog(preTerm, term, AdjustType.REFUND, loanAdjustId, filed,logUnionId);
						termNos.add(term.getTermNo());
					}
				}else {
					RespCode.E_001.exception("借据号"+req.getBillNo()+"根据传入的termId:"+refund.getTermId()+",termNo:"+refund.getTermNo()+"未匹配到对应的期供数据");
				}
        	}
        	// 退货金额
        	if (req.getReturnAmt() != null) {
				loan.setReturnAmt(loan.getReturnAmt().add(req.getReturnAmt()));
			}
        	// 退货笔数
        	loan.setReturnCnt(loan.getReturnCnt()+1);
        	// 全额退货标识
        	loan.setFullRefundInd(req.getFullRefundInd().equals(Indicator.Y.name()) ? Indicator.Y.name() : Indicator.N.name());
        	// 设置借据状态
        	this.setLoanStatus(loan, termMap, info);
        	
        	rClsLoan.saveAndFlush(loan);
        	
        	// 设置账单状态
        	this.setStmtStatus(loan, stmtMap, specTermInd);

			LoanLogSpecFiled filed = new LoanLogSpecFiled();
			filed.setRefundType(req.getRefundType());
			filed.setMarketingRefundAmt(req.getMarketingRefundAmt()!= null?req.getMarketingRefundAmt().intValue(): null);
        	//调台账借据处理逻辑
        	ledgerCommonUtil.generateLoanLog(preLoan, loan,null, AdjustType.REFUND,
					loanAdjustId, filed,logUnionId,null,termNos);
			// 联合贷拆分子借据
			jointLoanService.generateJointLoanSubLoan(logUnionId, loan);
			// 发送订单结清通知
			if (loan.getLoanStatus().isEnd()) {
				loanSettleMsgManager.sendLoanSettleNotice(loan.getBillNo(), loan, null, null);
			}
		} catch (ProcessException e){
			logger.error("退货处理异常:",e);
			throw new ProcessException(e.getErrorCode(), e.getMessage());
		}catch (Exception e) {
			logger.error("退货处理异常:",e);
			RespCode.E_999.exception(RespCode.E_998.getDesc());
		}finally {
			resp.setBillNo(req.getBillNo());
			resp.setContrNo(loan.getLoanAcctNo());
			context.setRespInfo(resp);
		}
		return ExecuteStatus.CONTINUE;
	}
	/**
	 * 更新账单表中的账单状态
	 * @param loan
	 * @param stmtMap
	 */
	private void setStmtStatus(ClsLoan loan, Map<String, ClsStmt> stmtMap, boolean specTermInd) {
		for (ClsStmt stmt : stmtMap.values()) {
			if (!RepayStatus.S.name().equals(stmt.getRepayStatus())) {
				List<ClsTerm> terms = loanInquirer.findTermByContrNoAndPmtDate(loan.getLoanAcctNo(), stmt.getPmtDueDate());
				List<String> termIds = terms.stream().map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
				List<String> uids = terms.stream().map(ClsTerm::getUid).distinct().collect(Collectors.toList());
				List<ClsTermTag> clsTermTags = loanInquirer.findClsTermTagByTermIds(uids, termIds);
				Map<String, List<ClsTermTag>> termTagGroup = clsTermTags.stream().collect(Collectors.groupingBy(ClsTermTag::getTermId));
				if (!CollectionUtils.isEmpty(terms)) {
					boolean unSettle = terms.stream().anyMatch(clsTerm -> (!clsTerm.getTermStatus().isEnd() || KcNumberUtils.gtZero(clsTerm.getUnpaidAmt())) && !loanInquirer.checkTermSold(clsTerm.getTermId(), termTagGroup));
					if (!unSettle) {
						stmt.setRepayStatus(RepayStatus.S.name());
						em.merge(stmt);
					}
				}else {
					// 存在特殊账期时，更新本账期账单状态为S
					if (specTermInd) {
						stmt.setRepayStatus(RepayStatus.S.name());
						em.merge(stmt);
					}
				}
			}
			
		}
	}
	/**
	 * 设置借据状态
	 * @param loan
	 * @param termMap
	 */
	private void setLoanStatus(ClsLoan loan, Map<String, ClsTerm> termMap, LoanInfo info) {
		int i = 0;
		for (ClsTerm term : termMap.values()) {
			// 已到期并且余额<=0或者未到期并且应还为0时
			if (term.getTermStatus().isEnd()
					|| isXfr(loan, term) && KcNumberUtils.leZero(termManager.getTermBalWithAcru(term))
					|| term.getTermNo() >= loan.getTermNo() && KcNumberUtils.leZero(term.getSchdAmt())) {
				i++;
			}
		}
		if (termMap.size() == i) {
			loanManager.updateLoanStatusHst(loan);
			if (!loan.getLoanStatus().isEnd()) {
				loan.setLoanStatus(LoanStatus.A);
			}
		}
		loan.setPaidOutTermNo(i);
		loanManager.statLoan(info);
	}
	
	/**
	 * 设置term上的应还、未还、调整、欠款等字段
	 * 业务要求：退货时，已还金额保持不变，更新应还、未还、退货金额、溢缴款金额
	 * @param loan
	 * @param refund
	 * @param term
	 * @param bnpCode
	 */
	private void setBnpAmt(LoanInfo info, ClsLoan loan, RefundList refund, ClsTerm term, String bnpCode, BalSheet balSheet, ClsTermExt clsTermExt) {
		switch (bnpCode) {
		case PRINCIPAL:
			term.setRefundPrin(term.getRefundPrin().add(refund.getRefundPrin()));
			if (!term.getTermStatus().isEnd()) {
				term.setSchdTotalPrin(term.getSchdTotalPrin().add(refund.getSchdAdjPrin()));
				term.setSchdTotalAmt(term.getSchdTotalAmt().add(refund.getSchdAdjPrin()));
				// 调增和unpaid同向
				term.setUnpaidPrin(term.getUnpaidPrin().add(refund.getUnpaidAdjPrin()));
				term.setUnpaidAmt(term.getUnpaidAmt().add(refund.getUnpaidAdjPrin()));
				// schd和未还同向
				term.setSchdPrin(term.getUnpaidPrin());
				term.setSchdAmt(term.getSchdAmt().add(refund.getUnpaidAdjPrin()));
				// 已出账单，调整CTD
				if (isXfr(loan, term)) {
					term.setCtdPrin(term.getUnpaidPrin());
					term.setDueBal(term.getDueBal().add(refund.getUnpaidAdjPrin()));
				}
				// 设置分期调整值
				term.setAdjPrin(term.getAdjPrin().subtract(refund.getSchdAdjPrin()));
				term.setAdjAmt(term.getAdjAmt().subtract(refund.getSchdAdjPrin()));

				// 优惠金额调整
				term.setCoupPrin(MathUtil.add(term.getCoupPrin(), (refund.getCoupAdjPrin())));
				term.setCoupAmt(MathUtil.add(term.getCoupAmt(), (refund.getCoupAdjPrin())));

				// 返现金额调整
				if (clsTermExt != null && refund.getRebateAdjPrin() != null) {
					clsTermExt.setSchdTotalRebatePrin(MathUtil.add(clsTermExt.getSchdTotalRebatePrin(), refund.getRebateAdjPrin()));
					clsTermExt.setSchdTotalRebateAmt(MathUtil.add(clsTermExt.getSchdTotalRebateAmt(), refund.getRebateAdjPrin()));
				}

				//未结转本金调整，更新未结转本金
				BigDecimal xfrOutPrin = info.getLoan().getXfrOutPrin().add(refund.getUnpaidAdjPrin());
				loan.setXfrOutPrin(KcNumberUtils.geZero(xfrOutPrin) ? xfrOutPrin : BigDecimal.ZERO);
				loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(refund.getSchdAdjPrin()));
				loan.setUnpaidAmt(loan.getUnpaidAmt().add(refund.getUnpaidAdjPrin()));
			}
			break;
		case INTEREST:
			term.setRefundInt(term.getRefundInt().add(refund.getRefundInt()));
			if (!term.getTermStatus().isEnd()) {
				term.setSchdTotalInt(term.getSchdTotalInt().add(refund.getSchdAdjInt()));
				term.setSchdTotalAmt(term.getSchdTotalAmt().add(refund.getSchdAdjInt()));
				term.setUnpaidInt(term.getUnpaidInt().add(refund.getUnpaidAdjInt()));
				term.setUnpaidAmt(term.getUnpaidAmt().add(refund.getUnpaidAdjInt()));
				term.setSchdInt(term.getUnpaidInt());
				term.setSchdAmt(term.getSchdAmt().add(refund.getUnpaidAdjInt()));
				// 已出账单，调整CTD
				if (isXfr(loan, term)) {
					term.setCtdInt(term.getUnpaidInt());
					term.setDueBal(term.getDueBal().add(refund.getUnpaidAdjInt()));
				}
				// 设置分期调整值
				term.setAdjInt(term.getAdjInt().subtract(refund.getSchdAdjInt()));
				term.setAdjAmt(term.getAdjAmt().subtract(refund.getSchdAdjInt()));

				// 优惠金额调整
				term.setCoupInt(MathUtil.add(term.getCoupInt(), (refund.getCoupAdjInt())));
				term.setCoupAmt(MathUtil.add(term.getCoupAmt(), (refund.getCoupAdjInt())));

				// 返现金额调整
				if (clsTermExt != null && refund.getRebateAdjInt() != null) {
					clsTermExt.setSchdTotalRebateInt(MathUtil.add(clsTermExt.getSchdTotalRebateInt(), refund.getRebateAdjInt()));
					clsTermExt.setSchdTotalRebateAmt(MathUtil.add(clsTermExt.getSchdTotalRebateAmt(), refund.getRebateAdjInt()));
				}

				loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(refund.getSchdAdjInt()));
				loan.setUnpaidAmt(loan.getUnpaidAmt().add(refund.getUnpaidAdjInt()));
			}
			break;
		case GUARANTEE_FEE:
			term.setRefundGuarFee(term.getRefundGuarFee().add(refund.getRefundGuarFee()));
			if (!term.getTermStatus().isEnd()) {
				term.setSchdTotalGuarFee(term.getSchdTotalGuarFee().add(refund.getSchdAdjGuarFee()));
				term.setSchdTotalAmt(term.getSchdTotalAmt().add(refund.getSchdAdjGuarFee()));
				term.setUnpaidGuarFee(term.getUnpaidGuarFee().add(refund.getUnpaidAdjGuarFee()));
				term.setUnpaidAmt(term.getUnpaidAmt().add(refund.getUnpaidAdjGuarFee()));
				term.setSchdGuaranteeFee(term.getUnpaidGuarFee());
				term.setSchdAmt(term.getSchdAmt().add(refund.getUnpaidAdjGuarFee()));
				// 已出账单，调整CTD
				if (isXfr(loan, term)) {
					term.setCtdGuaranteeFee(term.getUnpaidGuarFee());
					term.setDueBal(term.getDueBal().add(refund.getUnpaidAdjGuarFee()));
				}
				// 设置分期调整值
				term.setAdjGuarFee(term.getAdjGuarFee().subtract(refund.getSchdAdjGuarFee()));
				term.setAdjAmt(term.getAdjAmt().subtract(refund.getSchdAdjGuarFee()));

				// 优惠金额调整
				term.setCoupGuarFee(MathUtil.add(term.getCoupGuarFee(), (refund.getCoupAdjGuarFee())));
				term.setCoupAmt(MathUtil.add(term.getCoupAmt(), (refund.getCoupAdjGuarFee())));

				// 返现金额调整
				if (clsTermExt != null && refund.getRebateAdjGuarFee() != null) {
					clsTermExt.setSchdTotalRebateGuarFee(MathUtil.add(clsTermExt.getSchdTotalRebateGuarFee(), refund.getRebateAdjGuarFee()));
					clsTermExt.setSchdTotalRebateAmt(MathUtil.add(clsTermExt.getSchdTotalRebateAmt(), refund.getRebateAdjGuarFee()));
				}

				loan.setSchdTotalAmt(loan.getSchdTotalAmt().add(refund.getSchdAdjGuarFee()));
				loan.setUnpaidAmt(loan.getUnpaidAmt().add(refund.getUnpaidAdjGuarFee()));
			}
			break;
		default:
			break;
		}
		// 保存交易流水表及总账记录表
		this.procTxnAndGl(info, loan, refund, term, balSheet, bnpCode, true);
		// 未还变更记录
		this.procTxnAndGl(info, loan, refund, term, balSheet, bnpCode, false);
	}
	/**
	 * 判断是否为已出账单
	 * @param loan
	 * @param term
	 * @return
	 */
	private boolean isXfr(ClsLoan loan, ClsTerm term) {
		return term.getTermNo() < loan.getTermNo() || term.getTermStatus().isXfr();
	}
	/**
	 * 处理交易流水表及总账记录表
	 * @param info
	 * @param loan
	 * @param refund
	 * @param term
	 * @param balSheet
	 * @param bnpCode
	 * @param schdInd
	 */
	private void procTxnAndGl(LoanInfo info, ClsLoan loan, RefundList refund, ClsTerm term, BalSheet balSheet, String bnpCode, boolean schdInd) {
		ClsTxn txn = null;
		BigDecimal txnAmt = BigDecimal.ZERO;
		String desc = null;
		switch (bnpCode) {
		case PRINCIPAL:
			txnAmt = refund.getSchdAdjPrin();
			desc = "应还本金调整:";
			if (!schdInd) {
				txnAmt = refund.getUnpaidAdjPrin();
				desc = "未还本金调整:";
			}
			txn = this.saveTxnAndGl(info, loan, term, txn, txnAmt, TxnCode.G205, TxnCode.G206, desc, balSheet, bnpCode);
			break;
		case INTEREST:
			txnAmt = refund.getSchdAdjInt();
			desc = "应还利息调整:";
			if (!schdInd) {
				txnAmt = refund.getUnpaidAdjInt();
				desc = "未还利息调整:";
			}
			txn = this.saveTxnAndGl(info, loan, term, txn, txnAmt, TxnCode.G207, TxnCode.G208, desc, balSheet, bnpCode);
			break;
		case GUARANTEE_FEE:
			txnAmt = refund.getSchdAdjGuarFee();
			desc = "应还担保费调整:";
			if (!schdInd) {
				txnAmt = refund.getUnpaidAdjGuarFee();
				desc = "未还担保费调整:";
			}
			txn = this.saveTxnAndGl(info, loan, term, txn, txnAmt, TxnCode.G547, TxnCode.G548, desc, balSheet, bnpCode);
			break;
		default:
			break;
		}
	}
	/**
	 * 保存交易流水表及总账记录表
	 * @param info
	 * @param loan
	 * @param term
	 * @param txn
	 * @param txnAmt
	 * @param gtTxnCode
	 * @param ltTxnCode
	 * @param desc
	 * @param balSheet
	 * @param bnpCode
	 * @return
	 */
	private ClsTxn saveTxnAndGl(LoanInfo info, ClsLoan loan, ClsTerm term, ClsTxn txn, BigDecimal txnAmt,
			TxnCode gtTxnCode, TxnCode ltTxnCode, String desc, BalSheet balSheet, String bnpCode) {
		if (KcNumberUtils.neZero(txnAmt)) {
			if (KcNumberUtils.gtZero(txnAmt)) {
				txn = txnManager.saveTxn(loan, null, term, gtTxnCode, txnAmt, info.getProcessDate(), info.getProcessTime());
			}else if (KcNumberUtils.ltZero(txnAmt)) {
				txn = txnManager.saveTxn(loan, null, term, ltTxnCode, txnAmt, info.getProcessDate(), info.getProcessTime());
			}
			txn.setTxnDesc(desc+txn.getTxnDesc());
			txnManager.saveTxnGl(null, info.getLoan(), term, txn, bnpCode, txn.getPostAmt(), balSheet, info.getProcessDate());
		}
		return txn;
	}
	/**
	 * 保存退货流水表
	 * @param req
	 * @param loan
	 */
	private void saveReturnFlow(TFCReturnNoticeReq req, ClsLoan loan) {
		ClsReturnFlow returnFlow = new ClsReturnFlow();
		returnFlow.setUid(loan.getUid());
		returnFlow.setBillNo(req.getBillNo());
		returnFlow.setLoanAcctNo(loan.getLoanAcctNo());
		returnFlow.setOrg(loan.getOrg());
		returnFlow.setRefundSerNo(req.getRefundSerNo());
		returnFlow.setReturnAmt(req.getReturnAmt() == null ? BigDecimal.ZERO : req.getReturnAmt());
		returnFlow.setScheduleList(KC.json.serializerNoNull(req.getRefundList()));
		rClsReturnFlow.save(returnFlow);
	}

}
