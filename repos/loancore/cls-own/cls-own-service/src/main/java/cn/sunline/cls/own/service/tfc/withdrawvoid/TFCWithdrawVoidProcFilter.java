package cn.sunline.cls.own.service.tfc.withdrawvoid;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.ClsCollectionUtil;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.TFCWithdrawVoidReq;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.TFCWithdrawVoidResp;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class TFCWithdrawVoidProcFilter
		extends AbstractProcessFilter<ClsTxnContext<TFCWithdrawVoidReq, TFCWithdrawVoidResp>> {
	@SuppressWarnings("unused")
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;

	@Autowired
	private LoanInquirer loanInquirer;

	@Autowired
	private LoadService loadService;

	@Autowired
	private LoanManager loanManager;

	@Autowired
	private StmtManager stmtManager;

	@Autowired
	private LoanCutMsgManager loanCutMsgManager;

	@Autowired
	private TermExtManager termExtManager;
	@Autowired
	private AccountService accountService;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFCWithdrawVoidReq, TFCWithdrawVoidResp> context) {
		LoanInfo info = context.getLoanInfo();
		TFCWithdrawVoidResp resp = context.getRespInfo();
		
		Map<String, String> paramMap = info.getParamMap();
		Map<String, HashSet<String>> messageMap = new HashMap<>();
		for (ClsLoan clsLoan : info.getClsLoanList()) {
			String loanAdjustId=paramMap.get(clsLoan.getBillNo());
			String logUnionId = UUID.randomUUID().toString();
			List<Integer> termNos = Lists.newArrayList();
			info.setLoan(clsLoan);
			// 台账获取变化的前值
			ClsLoan preClsLoan = new ClsLoan();
			preClsLoan.fillValueFromBO(clsLoan.toBO());
			
			// 加载合同、借据、期供等数据
			ClsLoanAcct contr = loadService.retrieveContr(context.getLoanInfo(), clsLoan.getLoanAcctNo());
			// 生成LoanAction为V（退汇）的ClsLoanReg
			loanManager.saveLoanReg(contr, clsLoan, LoanAction.V, BigDecimal.ZERO, null, null, null, Indicator.N, null,
					info);
			info.getLoanReg().setLoanRegStatus(LoanRegStatus.S);
			info.getLoanReg().setBusinessType(clsLoan.getBusinessType());

			// 将期供信息表中CTD金额全部致为0，dueBal设为0
			List<ClsTerm> clsTerms = loanInquirer.findTermByBillNo(clsLoan.getBillNo());
			List<String> termIds = clsTerms.stream().map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
			List<ClsTermExt> termExts = termExtManager.findTermExts(clsLoan.getUid(), Lists.newArrayList(clsLoan.getBillNo()), termIds);
			Map<String, ClsTermExt> clsTermExtMap = ClsCollectionUtil.toMap(termExts, ClsTermExt::getTermId, clsTermExt -> clsTermExt);
			for (ClsTerm clsTerm : clsTerms) {
				ClsTerm preTerm = new ClsTerm();
				preTerm.fillValueFromBO(clsTerm.toBO());
				this.setBnpTerm(clsTerm);
				// 增加cls_term_ext扩展数据更新
				Optional<ClsTermExt> termExtOptional = MapUtil.getOptional(clsTerm.getTermId(), clsTermExtMap);
				if (termExtOptional.isPresent()) {
					ClsTermExt clsTermExt = termExtOptional.get();
					ClsTermExt preTermExt = new ClsTermExt();
					preTermExt.fillValueFromBO(clsTermExt.toBO());
					this.setBnpTermExt(clsTermExt);
					standingBookCom.generateTermLog(preTerm, clsTerm, AdjustType.ORDER_LEND_REVERSE, loanAdjustId,null, logUnionId, preTermExt, clsTermExt);
					termNos.add(clsTerm.getTermNo());
				} else {
					standingBookCom.generateTermLog(preTerm, clsTerm, AdjustType.ORDER_LEND_REVERSE, loanAdjustId,null, logUnionId);
					termNos.add(clsTerm.getTermNo());
				}
				//如果是账单制产品更新账单还款状态
				stmtManager.updateClsStmtRepayStatus(clsTerm);

			}
			updateLoanAmt(clsLoan);
			clsLoan.setLoanStatus(LoanStatus.R);
			loanManager.statLoan(info);

			if(messageMap.containsKey(clsLoan.getUid())){
				HashSet<String> bizType=messageMap.get(clsLoan.getUid());
				bizType.add(clsLoan.getBusinessType());
				messageMap.put(clsLoan.getUid(), bizType);
			}else{
				HashSet<String> bizType=new HashSet<String>();
				bizType.add(clsLoan.getBusinessType());
				messageMap.put(clsLoan.getUid(), bizType);
			}
			

			// 调台账操作
			LoanLogSpecFiled filed = new LoanLogSpecFiled();
			Optional.ofNullable(clsLoan.getSubComponentType()).filter(s -> s.contains(BucketConstants.GUARANTEE_FEE)).ifPresent(s -> filed.setUseDoubleGuarantee(true));
			standingBookCom.generateLoanLog(preClsLoan, clsLoan, null, AdjustType.ORDER_LEND_REVERSE,
					loanAdjustId, filed,logUnionId,null,termNos);
			// 联合贷拆分子借据
			jointLoanService.generateJointLoanSubLoan(logUnionId, clsLoan);
		}

		// 发送核心消息操作
		for(String uid:messageMap.keySet()){
			List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
			loanCutMsgManager.sendCutMsg(uid, new ArrayList<>(messageMap.get(uid)), clsLoans);
			//资产接入消息
			loanCutMsgManager.sendApiAssetMsg(uid,clsLoans);
			// ~ 更新账户逾期状态，并发送消息
			accountService.updateAccountOverDueStatusAndSendMessage(uid,Lists.newArrayList(messageMap.get(uid)),clsLoans);
			accountService.updateApiAccountOverDueStatusAndSendMessage(uid, clsLoans);
			//  发送账务变更消息
			loanCutMsgManager.sendLoanChangeMsgLendReverse(uid, paramMap,info.getClsLoanList());
		}
		

		context.setRespInfo(resp);
		
		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 1. 返现相关金额调零
	 * 2. 双保费子成分原始、应还、未还、优惠金额调零,调整值都增加到调整成分
	 *
	 * @param clsTermExt
	 */
	private void setBnpTermExt(ClsTermExt clsTermExt) {
		// 返现金额
		clsTermExt.setSchdTotalRebateAmt(0);
		clsTermExt.setSchdTotalRebatePrin(0);
		clsTermExt.setSchdTotalRebateInt(0);
		clsTermExt.setSchdTotalRebateGuarFee(0);
		clsTermExt.setSchdTotalRebatePreFee(0);
		clsTermExt.setSchdTotalRebateAmcFee(0);
		clsTermExt.setRebatedAmt(0);
		clsTermExt.setRebatedPrin(0);
		clsTermExt.setRebatedInt(0);
		clsTermExt.setRebatedGuarFee(0);
		clsTermExt.setRebatedPreFee(0);
		clsTermExt.setRebatedAmcFee(0);
		// 双保费子成分
		Integer adjGuarFeeIn = MathUtil.add(clsTermExt.getSchdTotalGuarFeeIn(), clsTermExt.getCoupGuarFeeIn());
		Integer adjGuarFeeOut = MathUtil.add(clsTermExt.getSchdTotalGuarFeeOut(), clsTermExt.getCoupGuarFeeOut());
		clsTermExt.setAdjGuarFeeIn(MathUtil.add(clsTermExt.getAdjGuarFeeIn(), adjGuarFeeIn));
		clsTermExt.setAdjGuarFeeOut(MathUtil.add(clsTermExt.getAdjGuarFeeOut(), adjGuarFeeOut));
		clsTermExt.setOrigSchdGuarFeeIn(0);
		clsTermExt.setOrigSchdGuarFeeOut(0);
		clsTermExt.setSchdGuaranteeFeeIn(0);
		clsTermExt.setSchdGuaranteeFeeOut(0);
		clsTermExt.setSchdTotalGuarFeeIn(0);
		clsTermExt.setSchdTotalGuarFeeOut(0);
		clsTermExt.setCoupGuarFeeIn(0);
		clsTermExt.setCoupGuarFeeOut(0);
		clsTermExt.setUnpaidGuarFeeIn(0);
		clsTermExt.setUnpaidGuarFeeOut(0);
	}

	/**
	 * REQ-14484 新增将订单应还\未还\未结转本金金额调零
	 * @param clsLoan
	 */
	private void updateLoanAmt(ClsLoan clsLoan) {
		clsLoan.setXfrOutPrin(BigDecimal.ZERO);
		clsLoan.setSchdTotalAmt(BigDecimal.ZERO);
		clsLoan.setUnpaidAmt(BigDecimal.ZERO);
	}

	/**
	 * 将term上的ctd初始化为0
	 * REQ-14484 新增将分期应还\未还\优惠金额调零,调整值都增加到调整成分
	 * @param clsTerm
	 */
	private void setBnpTerm(ClsTerm clsTerm) {
		clsTerm.setAcruInt(BigDecimal.ZERO);
		clsTerm.setAcruIntDelay(BigDecimal.ZERO);
		clsTerm.setAcruPen(BigDecimal.ZERO);
		clsTerm.setAcruPenPurpose(BigDecimal.ZERO);
		clsTerm.setAcruComp(BigDecimal.ZERO);
		
		clsTerm.setAcctingInt(BigDecimal.ZERO);
		clsTerm.setAcctingPen(BigDecimal.ZERO);

		clsTerm.setCtdPrin(BigDecimal.ZERO);
		clsTerm.setPastPrin(BigDecimal.ZERO);
		clsTerm.setCtdInt(BigDecimal.ZERO);
		clsTerm.setCtdGuaranteeFee(BigDecimal.ZERO);
		clsTerm.setCtdPen(BigDecimal.ZERO);
		clsTerm.setCtdComp(BigDecimal.ZERO);
		clsTerm.setCtdIntDelay(BigDecimal.ZERO);
		clsTerm.setCtdLateFee(BigDecimal.ZERO);
		clsTerm.setCtdLoanServFee(BigDecimal.ZERO);
		clsTerm.setCtdMulctFee(BigDecimal.ZERO);
		clsTerm.setCtdPenPurpose(BigDecimal.ZERO);
		clsTerm.setCtdTermServFee(BigDecimal.ZERO);
		clsTerm.setCtdTxnFee(BigDecimal.ZERO);
		clsTerm.setCtdAmcFee(BigDecimal.ZERO);
		clsTerm.setDueBal(BigDecimal.ZERO);
		
		clsTerm.setTotInt(BigDecimal.ZERO);
		clsTerm.setTotPen(BigDecimal.ZERO);
		clsTerm.setTotComp(BigDecimal.ZERO);
		clsTerm.setTotMulctFee(BigDecimal.ZERO);
		clsTerm.setTotLateFee(BigDecimal.ZERO);
		clsTerm.setTotTxnFee(BigDecimal.ZERO);
		
		clsTerm.setTermStatus(TermStatus.R);
		clsTerm.setOverdueDays(null);
		clsTerm.setOverDueStage(OverDueStage.M0.name());
		clsTerm.setHstMaxOverdueStage(OverDueStage.M0.name());
		// 设置调整值
		BigDecimal adjPrin = MathUtil.add(clsTerm.getSchdTotalPrin(), clsTerm.getCoupPrin());
		BigDecimal adjInt = MathUtil.add(clsTerm.getSchdTotalInt(), clsTerm.getCoupInt());
		BigDecimal adjGuarFee = MathUtil.add(clsTerm.getSchdTotalGuarFee(), clsTerm.getCoupGuarFee());
		BigDecimal adjPen = MathUtil.val(clsTerm.getSchdTotalPen());
		BigDecimal adjComp = MathUtil.val(clsTerm.getSchdTotalComp());
		BigDecimal adjLateFee = MathUtil.val(clsTerm.getSchdTotalLateFee());
		BigDecimal adjPreFee = MathUtil.val(clsTerm.getSchdTotalPreFee());
		BigDecimal adjAmcFee = MathUtil.val(clsTerm.getSchdTotalAmcFee());
		BigDecimal adjAmt = adjPrin.add(adjInt).add(adjGuarFee).add(adjPen).add(adjComp).add(adjLateFee).add(adjPreFee).add(adjAmcFee);
		clsTerm.setAdjPrin(MathUtil.add(adjPrin, clsTerm.getAdjPrin()));
		clsTerm.setAdjInt(MathUtil.add(adjInt, clsTerm.getAdjInt()));
		clsTerm.setAdjGuarFee(MathUtil.add(adjGuarFee, clsTerm.getAdjGuarFee()));
		clsTerm.setAdjPen(MathUtil.add(adjPen, clsTerm.getAdjPen()));
		clsTerm.setAdjComp(MathUtil.add(adjComp, clsTerm.getAdjComp()));
		clsTerm.setAdjLateFee(MathUtil.add(adjLateFee, clsTerm.getAdjLateFee()));
		clsTerm.setAdjPreFee(MathUtil.add(adjPreFee, clsTerm.getAdjPreFee()));
		clsTerm.setAdjAmcFee(MathUtil.add(adjAmcFee, clsTerm.getAdjAmcFee()));
		clsTerm.setAdjAmt(MathUtil.add(adjAmt, clsTerm.getAdjAmt()));
		// 设置应还金额为零
		clsTerm.setSchdTotalPrin(BigDecimal.ZERO);
		clsTerm.setSchdTotalInt(BigDecimal.ZERO);
		clsTerm.setSchdTotalGuarFee(BigDecimal.ZERO);
		clsTerm.setSchdTotalPen(BigDecimal.ZERO);
		clsTerm.setSchdTotalComp(BigDecimal.ZERO);
		clsTerm.setSchdTotalLateFee(BigDecimal.ZERO);
		clsTerm.setSchdTotalPreFee(BigDecimal.ZERO);
		clsTerm.setSchdTotalAmcFee(BigDecimal.ZERO);
		clsTerm.setSchdTotalAmt(BigDecimal.ZERO);

		clsTerm.setSchdPrin(BigDecimal.ZERO);
		clsTerm.setSchdInt(BigDecimal.ZERO);
		clsTerm.setSchdGuaranteeFee(BigDecimal.ZERO);
		clsTerm.setSchdAmcFee(BigDecimal.ZERO);
		clsTerm.setSchdAmt(BigDecimal.ZERO);
		// 设置未还金额为零
		clsTerm.setUnpaidPrin(BigDecimal.ZERO);
		clsTerm.setUnpaidInt(BigDecimal.ZERO);
		clsTerm.setUnpaidGuarFee(BigDecimal.ZERO);
		clsTerm.setUnpaidPen(BigDecimal.ZERO);
		clsTerm.setUnpaidComp(BigDecimal.ZERO);
		clsTerm.setUnpaidLateFee(BigDecimal.ZERO);
		clsTerm.setUnpaidPreFee(BigDecimal.ZERO);
		clsTerm.setUnpaidAmcFee(BigDecimal.ZERO);
		clsTerm.setUnpaidAmt(BigDecimal.ZERO);
		// 设置优惠金额为零
		clsTerm.setCoupPrin(BigDecimal.ZERO);
		clsTerm.setCoupInt(BigDecimal.ZERO);
		clsTerm.setCoupGuarFee(BigDecimal.ZERO);
		clsTerm.setCoupAmcFee(BigDecimal.ZERO);
		clsTerm.setCoupAmt(BigDecimal.ZERO);
	}

}
