package cn.sunline.cls.own.service.tnt.advsettle;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.trial.LoanSettleTrial;
import cn.sunline.cls.base.facility.trial.LoanSettleTrialItem;
import cn.sunline.cls.own.service.api.tnt.proto.TNTAdvSettleFeeItem;
import cn.sunline.cls.own.service.api.tnt.proto.TNTAdvSettleReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTAdvSettleResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/** 
 * 提前结清试算接口
 * 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0 
 */
@Service
public class TNTAdvSettleProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNTAdvSettleReq, TNTAdvSettleResp>>{

	@Autowired
	private LoanSettleTrial settleTrial;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNTAdvSettleReq, TNTAdvSettleResp> context) {
		LoanInfo info = context.getLoanInfo();
		TNTAdvSettleReq req = context.getReqInfo();
		
		LoanSettleTrialItem trialItem = settleTrial.trial(info, req.getWaivedMap(), LoanAction.S);
		
		//响应体中的各项费用
		TNTAdvSettleResp resp = new TNTAdvSettleResp();
		
		//赋值本息、总金额
		resp.setInterest(trialItem.getCurrTermInt().add(trialItem.getPastInt()));
		resp.setPrincipal(trialItem.getPastPrin().add(trialItem.getUnStmtPrin()));
		resp.setTotalCutAmt(trialItem.getTotSettAmt());
		
		//赋值自定义费用
		List<TNTAdvSettleFeeItem> respFeeList = new ArrayList<TNTAdvSettleFeeItem>();
		
		//往期自定义费用
		Map<String,BigDecimal> totCostomFeeMap = new HashMap<String,BigDecimal>();
		totCostomFeeMap.putAll(trialItem.getPastCustomFeeMap());
		//当期自定义费用
		if(trialItem.getCurrCustomFeeMap()!=null){
			for(String feeCd : trialItem.getCurrCustomFeeMap().keySet()){
				if(totCostomFeeMap.containsKey(feeCd)){
					totCostomFeeMap.put(feeCd, totCostomFeeMap.get(feeCd).add(trialItem.getCurrCustomFeeMap().get(feeCd)));
				}else{
					totCostomFeeMap.putAll(trialItem.getCurrCustomFeeMap());
					break;
				}
			}
		}
		
		for(Entry<String, BigDecimal> entry : totCostomFeeMap.entrySet()){
			this.addFeeList(respFeeList,entry.getKey(),totCostomFeeMap.get(entry.getKey()));
		}
		
		//灵活还款包
		this.addFeeList(respFeeList,BucketConstants.GUARANTEE_FEE,trialItem.getPastGuaranteeFee().add(trialItem.getCurrGuaranteeFee()==null?BigDecimal.ZERO:trialItem.getCurrGuaranteeFee()));
		//贷款服务费
		this.addFeeList(respFeeList, BucketConstants.LOAN_SERV_FEE, trialItem.getPastLoanServFee().add(trialItem.getCurrLoanServFee()==null?BigDecimal.ZERO:trialItem.getCurrLoanServFee()));
		//分期服务费
		this.addFeeList(respFeeList, BucketConstants.TERM_SERV_FEE, trialItem.getPastTermServFee().add(trialItem.getCurrTermServFee()==null?BigDecimal.ZERO:trialItem.getCurrTermServFee()));
		//交易费
		this.addFeeList(respFeeList, BucketConstants.TXN_FEE, trialItem.getPastTxnFee());
		//罚金
		this.addFeeList(respFeeList, BucketConstants.MULCT_FEE, trialItem.getMulct());
		//复利
		this.addFeeList(respFeeList, BucketConstants.COMPOUND, trialItem.getCompound());
		//罚息
		this.addFeeList(respFeeList, BucketConstants.PENALTY, trialItem.getPenalty());
		//滞纳金
		this.addFeeList(respFeeList, BucketConstants.LATE_FEE, trialItem.getLateFee());
		
		resp.setSettleFeeList(respFeeList);
		
		//灵活还款包减免费用
		resp.setFlexReduceAmt(trialItem.getFelxReduceAmt());
		resp.setTxnFeeAmt(trialItem.getCurrTxnFee());
		
		resp.setContrNo(req.getContrNo());
		resp.setBillNo(req.getBillNo());
		resp.setApplyNo(info.getContr().getApplyNo());
		context.setRespInfo(resp);
		
		return ExecuteStatus.CONTINUE;
	}

	private void addFeeList(List<TNTAdvSettleFeeItem> respFeeList,String feeCd, BigDecimal feeAmt) {
		if(feeAmt.compareTo(BigDecimal.ZERO)==0) return;
		
		TNTAdvSettleFeeItem feeItem = new TNTAdvSettleFeeItem();
		feeItem.setSettleFeeCode(feeCd);
		feeItem.setSettleFeeSum(feeAmt);
		respFeeList.add(feeItem);
	}
}
