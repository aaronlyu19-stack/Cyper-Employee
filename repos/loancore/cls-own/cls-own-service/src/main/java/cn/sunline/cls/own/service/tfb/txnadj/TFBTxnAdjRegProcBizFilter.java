package cn.sunline.cls.own.service.tfb.txnadj;

import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.manager.LoanSettleMsgManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.posting.Posting;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegResp;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnAdjStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static cn.sunline.cls.param.constants.BucketConstants.normalBnps;

/**
 * 调账 业务处理
 *
 * @author chenpengyu 13526652680
 */
public class TFBTxnAdjRegProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private SystemStatusService globalManagementService;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private Posting posting;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private LoadService loadService;
	@Autowired
	private TermManager termManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private OrderManager orderManager;

	@Autowired
	private RClsTxnAdjReg rClsTxnAdjReg;
	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;

	@Autowired
	private MessageCommonUtil messageCommonUtil;
	@Autowired
	private TermExtManager termExtManager;

	@Autowired
	private LoanCutMsgManager loanCutMsgManager;
	@Autowired
	private AccountService accountService;
	@Autowired
	private LoanSettleMsgManager loanSettleMsgManager;

	@Transactional
	@Override
	public ExecuteStatus process(ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp> context) {

		logger.debug("批量调账开始");
		TFBTxnAdjRegReq req = context.getReqInfo();
		String loanAdjustId = req.getExTxnSeq();
		List<Integer> termNos = Lists.newArrayList();
		List<TxnAdj> txnAdjList = req.getTxnAdjList();
		String billNo = req.getBillNo();
		// 调用台账处理逻辑，先获取调账前preLoan和preTerm
		// 先生成流水号
		String logUnionId = UUID.randomUUID().toString();
		ClsLoan preLoan = new ClsLoan();
		preLoan.fillValueFromBO(loanInquirer.findLoanByBillNo(billNo).toBO());
		logger.info("开始执行调账入库,BillNo:[{}]", billNo);
		/*--------------------------------------------------台账----------------------------------------------------*/
		Map<String, ClsTerm> preTerms = new HashMap<>();
		Map<String, ClsTermExt> preTermExts = new HashMap<>();
		for (TxnAdj txnTerm : txnAdjList) {
			ClsTerm term = termManager.findClsTermByBillNoAndTermId(billNo, txnTerm.getTermId());
			//调台账前数据准备
			ClsTerm preTerm = new ClsTerm();
			preTerm.fillValueFromBO(term.toBO());
			preTerms.put(txnTerm.getTermId(), preTerm);
			ClsTermExt termExt = termExtManager.findTermExt(txnTerm.getTermId());
			if (termExt != null) {
				ClsTermExt preTermExt = new ClsTermExt();
				preTermExt.fillValueFromBO(termExt.toBO());
				preTermExts.put(txnTerm.getTermId(), preTermExt);
			}
		}
		/*--------------------------------------------------台账----------------------------------------------------*/
		for (TxnAdj txnadj : txnAdjList) {
			ClsTerm clsTerm = termManager.findClsTermByBillNoAndTermId(billNo, txnadj.getTermId());
			
			ClsTxnAdjReg clsTxnAdjReg = new ClsTxnAdjReg();
			clsTxnAdjReg.setUid(clsTerm.getUid());
			clsTxnAdjReg.setOrg(KC.threadLocal.getCurrentOrg());
			clsTxnAdjReg.setTxnAdjId(req.getExTxnSeq());
			clsTxnAdjReg.setBillNo(billNo);
			clsTxnAdjReg.setTermNo(clsTerm.getTermNo());
			clsTxnAdjReg.setApplyMemo(txnadj.getAuditMemo());
			clsTxnAdjReg.setApplyTime(globalManagementService.getSystemStatus().getBizDateTime());
			clsTxnAdjReg.setAuditResult(AuditResult.U);
			clsTxnAdjReg.setTxnAdjStatus(TxnAdjStatus.S);
			clsTxnAdjReg.setIsNeedAudit(Indicator.N);
			clsTxnAdjReg.setTxnCode(TxnCode.valueOf(txnadj.getTxnCode()));
			clsTxnAdjReg.setTxnDesc(clsTxnAdjReg.getTxnCode().getDesc());
			clsTxnAdjReg.setTxnAmt(txnadj.getTxnAmt().negate());
			clsTxnAdjReg.setApplyUserId(KC.threadLocal.getUserId());
			clsTxnAdjReg.setApplyUserName("");
			clsTxnAdjReg.setBnpType(clsTxnAdjReg.getTxnCode().getLogicModule().getBucketType());

			try {
				rClsTxnAdjReg.save(clsTxnAdjReg);
			} catch (Exception e) {
				throw new ProcessException("调账申请异常" + e.getMessage());
			}

			logger.debug("开始执行调账接口,Id:[{}]", clsTxnAdjReg.getId());
			LoanInfo info = context.getLoanInfo();
			info.setProcessDate(globalManagementService.getSystemStatus().getBizDate());

			ClsTxnAdjReg adj = loanInquirer.loadTxnAdjRegById(clsTxnAdjReg.getId());
			if (adj == null) {
				throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "找不到数据");
			}

			if (!adj.getAuditResult().equals(AuditResult.U)) {
				throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "已处理过该申请");
			}

			adj.setAuditTime(globalManagementService.getSystemStatus().getBizDate());
			adj.setAuditUserId("");
			adj.setAuditUserName("");
			adj.setAuditMemo(txnadj.getAuditMemo());
			adj.setAuditResult(txnadj.getAuditResult());

			logger.debug("已修改审核信息,txnAdjId:[{}],审核结果:[{}],备注:", adj.getId());
			// if (!txnadj.getAuditResult().equals(AuditResult.S)) {
			// context.getRespInfo().setStatus("F");
			// context.getRespInfo().setRespDesc("存在在途订单，不允许调账");
			// return ExecuteStatus.STOP;
			// }

			KC.threadLocal.setCurrentOrg(adj.getOrg());

			// 加载借据信息
			ClsLoan loan = loadService.loadLoan(context, adj.getBillNo());
			loadService.loadContr(info, loan.getLoanAcctNo());

			// 加载产品参数
			paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), info);

			// 加载期供信息
			loadService.retrieveTermAndTermFee(context, loan.getBillNo());

			// 获取调账期供，不能为空
			ClsTerm adjTerm = info.getTermMap().get(adj.getTermNo());
			if (adjTerm == null) {
				adj.setTxnAdjStatus(TxnAdjStatus.V);
				adj.setAdjResult("无效期数，[" + adj.getTermNo() + "]");
				throw new ProcessException(RespCode.E_999.name(),
						RespCode.E_999.getDesc() + "无效期数，[" + adj.getTermNo() + "]");
			}

			// 获取调账期供费用，可以为空
			ClsTermFee adjTermFee = null;
			ClsTxn txn = null;
			// 自定义费用调账
			if (!normalBnps.contains(adj.getTxnCode().getLogicModule().getBucketType())) {
				adjTermFee = info.getTermFeeMap().get(termManager.getTermFeeKey(adjTerm.getTermNo(), adj.getBnpType()));
				if (adjTermFee == null) {
					adj.setTxnAdjStatus(TxnAdjStatus.V);
					adj.setAdjResult("无效余额成分类型[" + adj.getBnpType() + "]，期数[" + adj.getTermNo() + "]");
					throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "无效余额成分类型["
							+ adj.getBnpType() + "]，期数[" + adj.getTermNo() + "]");
				}
				txn = txnManager.saveTxn(loan, info.getOrder(), adj.getTxnCode(), adj.getTxnAmt(),
						info.getProcessDate(), info.getProcessTime(), adjTermFee);
			} else {
				txn = txnManager.saveTxn(loan, (ClsOrder) null, adjTerm, adj.getTxnCode(), adj.getTxnAmt(),
						info.getProcessDate(), info.getProcessTime());
			}

			posting.txnPosting(info, txn, adjTerm, adjTermFee);

			// 更新txn上的调整字段
			txn.setTxnAdjId(adj.getTxnAdjId());

			// 更新loan
			loanManager.statLoan(context.getLoanInfo());

			// 更新调整申请状态
			adj.setAdjResult("调账成功");
			adj.setTxnAdjStatus(TxnAdjStatus.S);
			context.getRespInfo().setStatus("S");
			// 记录调账审核事件
			loanManager.saveLoanEvent(info.getLoan(), LoanEventConstants.AUDIT, info.getProcessTime(),
					"第" + clsTerm.getTermNo() + "期[" + adj.getTxnDesc() + "|" + adj.getBnpType() + "]调整["
							+ adj.getTxnAmt() + "]元");
		}
		/*--------------------------------------------------台账----------------------------------------------------*/
		List<ClsTerm> postTermList = Lists.newArrayList();
		for (String termId : preTerms.keySet()) {
			// 调用台账逻辑处理，获取调整后的数据
			ClsTerm postTerm = termManager.findClsTermByBillNoAndTermId(billNo, termId);
			postTermList.add(postTerm);
			ClsTermExt postTermExt = termExtManager.findTermExt(termId);
			standingBookCom.generateTermLog(preTerms.get(termId), postTerm, AdjustType.ADJUST, loanAdjustId,
					null, logUnionId, preTermExts.get(termId), postTermExt);
			termNos.add(postTerm.getTermNo());
			
			//调账导致分期结清发送loan.exchange.repaySuccessInfoNew
			if(postTerm.getTermStatus()==TermStatus.S){
				messageCommonUtil.sendRepaySuccessInfoNew(preLoan, postTerm.getTermNo());
			}
			
		}
		// 调用台账逻辑处理，获取调整后的数据
		ClsLoan postLoan = loanInquirer.findLoanByBillNo(billNo);
        LoanLogSpecFiled logSpecFiled = new LoanLogSpecFiled();
        Optional.ofNullable(postLoan.getSubComponentType()).filter(s -> s.contains(BucketConstants.GUARANTEE_FEE)).ifPresent(s -> logSpecFiled.setUseDoubleGuarantee(true));
        standingBookCom.generateLoanLog(preLoan, postLoan, null, AdjustType.ADJUST, loanAdjustId, logSpecFiled,
				logUnionId,null,termNos);
		// 联合贷拆分子借据
		jointLoanService.generateJointLoanSubLoan(logUnionId, postLoan);
		// 发送借据变更消息
		loanCutMsgManager.sendLoanChangeAdjust(postLoan, loanAdjustId,Lists.newArrayList(preTerms.values()) , postTermList);
		/*--------------------------------------------------台账----------------------------------------------------*/
		//调账发送loan.exchange.userExceed消息
		String uid = postLoan.getUid();
		List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
		loanCutMsgManager.sendCutMsg(uid, Arrays.asList(postLoan.getBusinessType()), clsLoans);
		//资产接入消息
		loanCutMsgManager.sendApiAssetMsg(uid,clsLoans);
		// ~ 更新账户预期状态，并发送消息
		accountService.updateAccountOverDueStatusAndSendMessage(uid, Lists.newArrayList(postLoan.getBusinessType()),clsLoans);
		accountService.updateApiAccountOverDueStatusAndSendMessage(uid, clsLoans);
		// 发送订单结清通知
		if (postLoan.getLoanStatus().isEnd()) {
			loanSettleMsgManager.sendLoanSettleNotice(postLoan.getBillNo(), postLoan, null, null);
		}
		return ExecuteStatus.CONTINUE;
	}

}
