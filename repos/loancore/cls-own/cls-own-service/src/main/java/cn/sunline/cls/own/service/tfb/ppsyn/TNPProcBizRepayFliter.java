package cn.sunline.cls.own.service.tfb.ppsyn;

import static cn.sunline.cls.param.constants.BucketConstants.bnpNameMap;
import static cn.sunline.cls.param.constants.BucketConstants.bnpTypes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTxnItem;
import cn.sunline.cls.base.service.api.tnp.proto.TNPRepayReq;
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
 * <p>还款结果通知</p>
 *
 * @version 1.0 2017年7月6日 Zcoup 修改内容:初版
 */

public class TNPProcBizRepayFliter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> implements IPPSynSupport {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['ipPort']}")
	private String ipPort;

	@Value("#{env['tnpRepayQueueUrl']}")
	private String tnpRepayQueueUrl;

	@Autowired
	private KiteHttpClient httpClient;
	@Autowired
	private TermManager termManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private BnpManager bnpManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		if (!this.isSupport(context.getLoanInfo().getOrder().getOrderType())) {
			return ExecuteStatus.CONTINUE;
		}
		logger.debug("还款结果推送处理");

		LoanInfo info = context.getLoanInfo();
		TNPRepayReq req = new TNPRepayReq();

		ClsLoanAcct contract = info.getContr();
		ClsOrder order = info.getOrder();
		ClsLoan loan = info.getLoan();

		if (!((order.getOrderStatus() == OrderStatus.S && order.getPostingFlag() == PostingFlag.F00) || order.getOrderStatus() == OrderStatus.F)) {
			return ExecuteStatus.CONTINUE;
		}

		req.setExTxnSeq(order.getOrigOrderId());
		req.setExBizOrderId(loan.getExBizOrderId());
		req.setExSystem(order.getExSystem());
		req.setBillNo(loan.getBillNo());
		req.setContrNo(contract.getLoanAcctNo());
		req.setTxnAmt(order.getDealAmt());
		req.setTxnDate(order.getSetupDate());
		req.setContrOtb(BigDecimal.ZERO);
		req.setOrderStatus(order.getOrderStatus());
		req.setLoanStatus(loan.getLoanStatus());
		req.setPushTime(info.getProcessTime());
		req.setOrderType(order.getOrderType());
		req.setApplyNo(info.getContr().getApplyNo());

		// 期供信息
		List<LoanTermItem> terms = new ArrayList<LoanTermItem>();
		Map<Integer, ClsTerm> termMap = info.getTermMap();
		if (null != termMap) {
			for (Integer key : termMap.keySet()) {

				ClsTerm term = termMap.get(key);
				if (term.getTermNo() <= 0)
					continue;

				LoanTermItem item = new LoanTermItem();
				item.setTermNo(term.getTermNo().toString());
				item.setPmtDueDate(term.getPmtDueDate());
				item.setSchdAmt(term.getSchdAmt());
				item.setOverDueAmt(term.getCtdPrin());
				item.setPaidAmt(term.getPaidAmt());
				item.setWavAmt(term.getWavAmt());
				item.setPaidOutDate(term.getPaidOutDate());
				item.setTermStatus(term.getTermStatus());

				List<LoanBnpItem> bnpList = new ArrayList<>();
				for (String bnpCode : bnpTypes) {
					LoanBnpItem loanBnpItem = new LoanBnpItem();
					loanBnpItem.setBnpType(bnpCode);
					loanBnpItem.setBnpName(bnpNameMap.get(bnpCode));
					loanBnpItem.setOverDueAmt(bnpManager.getDueBnpTypeBalWithAcru(term, info.getTermFeeMap(), bnpCode, false, info.getProcessDate()));
					loanBnpItem.setSchdAmt(bnpManager.getTotSchdBnpBal(term, info.getTermFeeMap(), bnpCode));
					loanBnpItem.setPaidAmt(bnpManager.getPaidBnpBal(term, info.getTermFeeMap(), bnpCode));
					loanBnpItem.setWavAmt(bnpManager.getWaiveBnpBal(term, info.getTermFeeMap(), bnpCode));
					bnpList.add(loanBnpItem);
				}
				for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()) {
					ClsTermFee termFee = info.getTermFeeMap().get(termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd()));
					LoanBnpItem loanBnpItem = new LoanBnpItem();
					loanBnpItem.setBnpType(termFee.getLoanFeeCd());
					loanBnpItem.setBnpName(termFee.getLoanFeeName());
					loanBnpItem.setOverDueAmt(termFee.getCtdFeeAmt());
					loanBnpItem.setSchdAmt(termFee.getSchdFeeAmt());
					loanBnpItem.setPaidAmt(termFee.getPaidFeeAmt());
					loanBnpItem.setWavAmt(termFee.getWavFeeAmt());
					bnpList.add(loanBnpItem);
				}
				item.setBnpList(bnpList);
				terms.add(item);
			}
		}
		req.setTermList(terms);

		// 计算未还金额
		req.setUnpaidAmt(loanManager.unpaidAmt(loan, info.getTermMap()));
		// 交易列表
		List<LoanTxnItem> txns = new ArrayList<LoanTxnItem>();
		// TODO 交易列表
		req.setTxnList(txns);

		logger.debug("还款通知url:[{}]", ipPort + tnpRepayQueueUrl);
		String resp = null;
		Map<String, String> param = new HashMap<String, String>();
		try {
			param.put("param", KC.json.serializerNoNull(req));
			resp = httpClient.sendPostFormReq(param, ipPort + tnpRepayQueueUrl, "utf-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
		// TODO KITE5.5
//		JSONObject obj = KC.json.reSerializerNoNull(resp);
//		logger.debug("还款通知返回内容,status:[{}],msg:[{}]", obj.get("status"), obj.get("msg"));

		return ExecuteStatus.CONTINUE;
	}

	@Override
	public boolean isSupport(OrderType orderType) {
		if (orderType == OrderType.REPAY_ALL || orderType == OrderType.REPAY_CURR || orderType == OrderType.REPAY_DEPOSIT ||
				orderType == OrderType.DD_REPAY || orderType == OrderType.OVER_DUE_REPAY) {
			return true;
		}
		return false;
	}
}
