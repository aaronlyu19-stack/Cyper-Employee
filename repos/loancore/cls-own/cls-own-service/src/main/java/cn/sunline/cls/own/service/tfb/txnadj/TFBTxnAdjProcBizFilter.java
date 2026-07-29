package cn.sunline.cls.own.service.tfb.txnadj;

import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.TxnAdjManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.posting.Posting;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjResp;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.cls.param.enums.TxnAdjStatus;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import static cn.sunline.cls.param.constants.BucketConstants.normalBnps;

/**
 * 调账 业务处理
 *
 * @author chenpengyu 13526652680
 */
public class TFBTxnAdjProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFBTxnAdjReq, TFBTxnAdjResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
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
	private TxnAdjManager txnAdjManager;
	@Autowired
	private OrderManager orderManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFBTxnAdjReq, TFBTxnAdjResp> context) {
		logger.debug("开始执行调账接口,txnAdjRegId:[{}]", context.getReqInfo().getTxnAdjRegId());
		LoanInfo info = context.getLoanInfo();
		TFBTxnAdjReq req = context.getReqInfo();

		ClsTxnAdjReg adj = loanInquirer.loadTxnAdjReg(req.getTxnAdjRegId());
		if (adj == null) {
			throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "找不到数据");
		}

		if (!adj.getAuditResult().equals(AuditResult.U)) {
			throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "已处理过该申请");
		}

		adj.setAuditTime(globalManagementService.getSystemStatus().getBizDateTime());
		adj.setAuditUserId(KC.threadLocal.getUserId());
		adj.setAuditUserName(KC.threadLocal.getUserName());
		adj.setAuditMemo(req.getAuditMemo());

		if (!txnAdjManager.isCanAdj(req.getBillNo(), req.getTermNo())) {  //该期供已不允许调整 作废
			adj.setAuditResult(AuditResult.F);
			adj.setTxnAdjStatus(TxnAdjStatus.V);
			adj.setAuditMemo(req.getAuditMemo() + "(无效的调整请求)");
			return ExecuteStatus.STOP;
		} else if (orderManager.hasJourneyOrder(adj.getBillNo())) {
			adj.setAuditResult(AuditResult.F);
			adj.setTxnAdjStatus(TxnAdjStatus.V);
			adj.setAuditMemo("存在在途订单，不允许调账");
			return ExecuteStatus.STOP;
		} else {
			adj.setAuditResult(req.getAuditResult());
		}

		logger.debug("已修改审核信息,txnAdjId:[{}],审核结果:[{}],备注:", req.getTxnAdjRegId());
		if (!req.getAuditResult().equals(AuditResult.S)) {
			return ExecuteStatus.STOP;
		}

		KC.threadLocal.setCurrentOrg(adj.getOrg());

		//加载借据信息
		ClsLoan loan = loadService.loadLoan(context, adj.getBillNo());
		loadService.loadContr(context.getLoanInfo(), loan.getLoanAcctNo());

		//加载产品参数
		paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), info);

		//加载期供信息
		loadService.retrieveTermAndTermFee(context, loan.getBillNo());

		//获取调账期供，不能为空
		ClsTerm adjTerm = info.getTermMap().get(adj.getTermNo());
		if (adjTerm == null) {
			adj.setTxnAdjStatus(TxnAdjStatus.V);
			adj.setAdjResult("无效期数，[" + adj.getTermNo() + "]");
			return ExecuteStatus.CONTINUE;
		}

		//获取调账期供费用，可以为空
		ClsTermFee adjTermFee = null;
		ClsTxn txn = null;
		//自定义费用调账
		if (!normalBnps.contains(adj.getTxnCode().getLogicModule().getBucketType())) {
			adjTermFee = info.getTermFeeMap().get(termManager.getTermFeeKey(adjTerm.getTermNo(), adj.getBnpType()));
			if (adjTermFee == null) {
				adj.setTxnAdjStatus(TxnAdjStatus.V);
				adj.setAdjResult("无效余额成分类型[" + adj.getBnpType() + "]，期数[" + adj.getTermNo() + "]");
				return ExecuteStatus.CONTINUE;
			}
			txn = txnManager.saveTxn(loan, info.getOrder(), adj.getTxnCode(), adj.getTxnAmt(), info.getProcessDate(), info.getProcessTime(), adjTermFee);
		} else {
			txn = txnManager.saveTxn(loan, null, adjTerm, adj.getTxnCode(), adj.getTxnAmt(), info.getProcessDate(), info.getProcessTime());
		}

		posting.txnPosting(info, txn, adjTerm, adjTermFee);

		//更新txn上的调整字段
		txn.setTxnAdjId(adj.getTxnAdjId());

		// 更新loan
		loanManager.statLoan(context.getLoanInfo());

		// 更新调整申请状态
		adj.setAdjResult("调账成功");
		adj.setTxnAdjStatus(TxnAdjStatus.S);

		// 记录调账审核事件
		loanManager.saveLoanEvent(info.getLoan(), LoanEventConstants.AUDIT, info.getProcessTime(),
				"第" + req.getTermNo() + "期[" + adj.getTxnDesc() + "|" + adj.getBnpType() + "]调整[" + adj.getTxnAmt() + "]元");

		return ExecuteStatus.CONTINUE;
	}
}
