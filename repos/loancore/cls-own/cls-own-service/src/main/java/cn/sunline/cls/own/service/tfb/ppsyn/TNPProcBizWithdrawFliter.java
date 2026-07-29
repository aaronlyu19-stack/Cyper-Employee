package cn.sunline.cls.own.service.tfb.ppsyn;

import static cn.sunline.cls.param.constants.BucketConstants.GUARANTEE_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.INTEREST;
import static cn.sunline.cls.param.constants.BucketConstants.LOAN_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.PRINCIPAL;
import static cn.sunline.cls.param.constants.BucketConstants.TERM_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.bnpNameMap;
import static cn.sunline.cls.param.constants.BucketConstants.schdBnpList;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTxnItem;
import cn.sunline.cls.base.service.api.tnp.proto.TNPWithdrawReq;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.tfb.ppsyn.abs.IPPSynSupport;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.http.KiteHttpClient;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * <p>放款结果通知</p>
 *
 * @version 1.0 2017年7月5日 Zcoup 修改内容:初版
 */
public class TNPProcBizWithdrawFliter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> implements IPPSynSupport {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['ipPort']}")
	private String ipPort;

	@Value("#{env['tnpWithdrawQueueUrl']}")
	private String tnpWithdrawQueueUrl;

	@Autowired
	private KiteHttpClient httpClient;
	@Autowired
	private TermManager termManager;
	@Autowired
	private LoanManager loanManager;


	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		if (!this.isSupport(context.getLoanInfo().getOrder().getOrderType())) {
			return ExecuteStatus.CONTINUE;
		}
		logger.debug("放款结果推送处理");
		if (StringUtils.isAnyBlank(ipPort, tnpWithdrawQueueUrl)) {
			logger.warn("推送地址:ipPort[{}]或tnpWithdrawQueueUrl[{}]为null，不推送", ipPort, tnpWithdrawQueueUrl);
			return ExecuteStatus.CONTINUE;
		}

		LoanInfo info = context.getLoanInfo();
		TNPWithdrawReq req = new TNPWithdrawReq();

		ClsLoanAcct contract = info.getContr();
		ClsOrder order = info.getOrder();
		ClsLoan loan = info.getLoan();

		if (!(order.getOrderStatus() == OrderStatus.S && order.getPostingFlag() == PostingFlag.F00)) {
			return ExecuteStatus.CONTINUE;
		}
		req.setBillNo(info.getBillNo());
		req.setContrNo(contract.getLoanAcctNo());
		req.setExBizOrderId(loan.getExBizOrderId());
		req.setExSystem(order.getExSystem());
		req.setExTxnSeq(order.getOrigOrderId());
		req.setWithdrawDate(loan.getWithdrawDate());
		req.setWithdrawAmt(loan.getWithdrawAmt());//by mengpeng 新增提款金额
		req.setLendingDate(loan.getSetupDate());
		req.setLendingAmt(loan.getLendingAmt());// by mengpeng 新增放款金额
		req.setContrOtb(BigDecimal.ZERO);
		req.setLoanRegStatus(info.getLoanReg().getLoanRegStatus());
		req.setPushTime(info.getProcessTime());
		req.setApplyNo(info.getContr().getApplyNo());

		// 期供信息
		List<LoanTermItem> terms = new ArrayList<LoanTermItem>();
		for (ClsTerm term : info.getTermMap().values()) {
			if (term.getTermNo() <= 0) {
				continue;
			}

			LoanTermItem item = new LoanTermItem();
			item.setTermNo(term.getTermNo().toString());
			item.setPmtDueDate(term.getPmtDueDate());
			item.setSchdAmt(term.getSchdAmt());
			item.setTermStatus(term.getTermStatus());

			List<LoanBnpItem> bnpList = new ArrayList<>();
			for (String bnpCode : schdBnpList) {
				LoanBnpItem loanBnpItem = new LoanBnpItem();
				loanBnpItem.setBnpType(bnpCode);
				loanBnpItem.setBnpName(bnpNameMap.get(bnpCode));
				loanBnpItem.setSchdAmt(this.getTermSchdAmt(term, bnpCode));
				bnpList.add(loanBnpItem);
			}
			for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()) {
				ClsTermFee termFee = info.getTermFeeMap().get(termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd()));
				LoanBnpItem loanBnpItem = new LoanBnpItem();
				loanBnpItem.setBnpType(termFee.getLoanFeeCd());
				loanBnpItem.setBnpName(termFee.getLoanFeeName());
				loanBnpItem.setSchdAmt(termFee.getSchdFeeAmt());
				bnpList.add(loanBnpItem);
			}
			item.setBnpList(bnpList);
			terms.add(item);
		}
		req.setTermList(terms);
		// 计算未还金额
		req.setUnpaidAmt(loanManager.unpaidAmt(loan, info.getTermMap()));

		// 交易列表
		List<LoanTxnItem> txns = new ArrayList<LoanTxnItem>();
//		// TODO 交易列表
//        ClsTxn clsTxn = info.getBackdateTxn();
//        if (null != clsTxn) {
//            LoanTxnItem item = new LoanTxnItem();
//            item.setTxnCode(clsTxn.getTxnCode().name());
//            item.setTxnDsc(clsTxn.getTxnDesc());
//            item.setTxnAmt(clsTxn.getTxnAmt());
//            item.setTxnDate(clsTxn.getTxnDate());
//            txns.add(item);
//        }
		req.setTxnList(txns);

		logger.debug("放款通知url:[{}]", ipPort + tnpWithdrawQueueUrl);
		String resp = null;
		Map<String, String> param = new HashMap<String, String>();
		try {
			param.put("param", KC.json.serializerNoNull(req));
			resp = httpClient.sendPostFormReq(param, ipPort + tnpWithdrawQueueUrl, "utf-8");
			if (resp != null) {
				// TODO KITE5.5
//				JSONObject obj = KC.json.reSerializerNoNull(resp);
//				logger.debug("放款通知返回内容,status:[{}],msg:[{}]", obj.get("status"), obj.get("msg"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return ExecuteStatus.CONTINUE;
	}

	@Override
	public boolean isSupport(OrderType orderType) {
		if (orderType == OrderType.WITHDRAW) {
			return true;
		}
		return false;
	}

	/**
	 * <p>获取期供上应还金额</p>
	 * <p>date：2017年7月5日下午5:35:00</p>
	 *
	 * @param term
	 * @param bnp
	 * @return
	 * @author Zcoup
	 */
	private BigDecimal getTermSchdAmt(ClsTerm term, String bnp) {
		switch (bnp) {
			case PRINCIPAL:
				return term.getSchdPrin();
			case INTEREST:
				return term.getSchdInt();
			case LOAN_SERV_FEE:
				return term.getSchdLoanServFee();
			case TERM_SERV_FEE:
				return term.getSchdTermServFee();
			case GUARANTEE_FEE:
				return term.getSchdGuaranteeFee();
			default:
				return BigDecimal.ZERO;
		}
	}
}