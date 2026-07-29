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
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTxnItem;
import cn.sunline.cls.base.service.api.tnp.proto.TNPAdvSettleReq;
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
 * <p>提前结清结果推送</p>
 * @version 1.0 2017年7月10日 Zcoup 修改内容:初版
 */

public class TNPProcBizAdvSettleFliter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> implements IPPSynSupport {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Value("#{env['ipPort']}")
	private String ipPort;
	
	@Value("#{env['tnpSettleQueueUrl']}")
	private String tnpSettleQueueUrl;
	
	@Autowired
	private KiteHttpClient httpClient;
	@Autowired
	private TermManager termManager;
	@Autowired
	private BnpManager bnpManager;
	
	
	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		if (!this.isSupport(context.getLoanInfo().getOrder().getOrderType())) {
			return ExecuteStatus.CONTINUE;
		}
		logger.debug("提前结清结果推送处理");
		
		LoanInfo info = context.getLoanInfo();
		TNPAdvSettleReq req = new TNPAdvSettleReq();
		
		ClsLoanAcct contract = info.getContr();
		ClsOrder order = info.getOrder();
		ClsLoan loan = info.getLoan();
		
		if (!((order.getOrderStatus() == OrderStatus.S && order.getPostingFlag() == PostingFlag.F00) || order.getOrderStatus() == OrderStatus.F)) {
			return ExecuteStatus.CONTINUE;
		}
		
		req.setBillNo(loan.getBillNo());
		req.setContrNo(contract.getLoanAcctNo());
		req.setExBizOrderId(loan.getExBizOrderId());
		req.setExSystem(order.getExSystem());
		req.setTxnAmt(order.getDealAmt());
		req.setPaidOutDate(loan.getPaidOutDate());
		req.setContrOtb(BigDecimal.ZERO);
		req.setLoanRegStatus(info.getLoanReg().getLoanRegStatus());
		req.setLoanStatus(loan.getLoanStatus());
		req.setPushTime(info.getProcessTime());
		req.setApplyNo(info.getContr().getApplyNo());
		
		// 期供信息
		List<LoanTermItem> terms = new ArrayList<LoanTermItem>();
		Map<Integer, ClsTerm> termMap = info.getTermMap();
		if (null != termMap) {
			for (Integer key : termMap.keySet()) {
				ClsTerm term = termMap.get(key);
				
				if (term.getTermNo() <= 0)
					continue;
				
				BigDecimal overDueAmt = BigDecimal.ZERO;
				List<LoanBnpItem> bnpList = new ArrayList<LoanBnpItem>();
				for (String bnpType : bnpTypes) {
					LoanBnpItem loanBnpItem = new LoanBnpItem();
					loanBnpItem.setBnpType(bnpType);
					loanBnpItem.setBnpName(bnpNameMap.get(bnpType));
					loanBnpItem.setOverDueAmt(bnpManager.getDueBnpTypeBalWithAcru(term, info.getTermFeeMap(), bnpType, false, info.getProcessDate()));
					overDueAmt = overDueAmt.add(loanBnpItem.getOverDueAmt());
					loanBnpItem.setSchdAmt(bnpManager.getTotSchdBnpBal(term, info.getTermFeeMap(), bnpType));
					loanBnpItem.setPaidAmt(bnpManager.getPaidBnpBal(term, info.getTermFeeMap(), bnpType));
					loanBnpItem.setWavAmt(bnpManager.getWaiveBnpBal(term, info.getTermFeeMap(), bnpType));
					bnpList.add(loanBnpItem);
				}
				for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()) {
					ClsTermFee termFee = info.getTermFeeMap().get(termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd()));
					LoanBnpItem loanBnpItem = new LoanBnpItem();
					loanBnpItem.setBnpType(termFee.getLoanFeeCd());
					loanBnpItem.setBnpName(termFee.getLoanFeeName());
					loanBnpItem.setOverDueAmt(termFee.getCtdFeeAmt());
					overDueAmt = overDueAmt.add(termFee.getCtdFeeAmt());
					loanBnpItem.setSchdAmt(termFee.getSchdFeeAmt());
					loanBnpItem.setPaidAmt(termFee.getPaidFeeAmt());
					loanBnpItem.setWavAmt(termFee.getWavFeeAmt());
					bnpList.add(loanBnpItem);
				}
				
				LoanTermItem item = new LoanTermItem();
				item.setTermNo(term.getTermNo().toString());
				item.setPmtDueDate(term.getPmtDueDate());
				item.setSchdAmt(term.getSchdAmt());
				item.setOverDueAmt(overDueAmt);
				item.setPaidAmt(term.getPaidAmt());
				item.setWavAmt(term.getWavAmt());
				item.setPaidOutDate(term.getPaidOutDate());
				item.setTermStatus(term.getTermStatus());
				
				item.setBnpList(bnpList);
				
				terms.add(item);
			}
		}
		req.setTermList(terms);
		
		// 交易列表
		List<LoanTxnItem> txns = new ArrayList<LoanTxnItem>();
		// TODO 交易列表
		req.setTxnList(txns);
		
		logger.debug("结清通知url:[{}]", ipPort+tnpSettleQueueUrl);
		String resp = null;
		Map<String, String> param = new HashMap<String, String>();
		try {
			param.put("param", KC.json.serializerNoNull(req));
			resp = httpClient.sendPostFormReq(param, ipPort+tnpSettleQueueUrl, "utf-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
		// TODO KITE5.5
//		JSONObject obj = KC.json.serializerNoNull(resp);
//		logger.debug("结清通知返回内容,status:[{}],msg:[{}]", obj.get("status"), obj.get("msg"));
		
		return ExecuteStatus.CONTINUE;
	}
	
	@Override
	public boolean isSupport(OrderType orderType) {
		if(orderType == OrderType.ADV_SETTLE){
			return true;
		}
		return false;
	}
}
