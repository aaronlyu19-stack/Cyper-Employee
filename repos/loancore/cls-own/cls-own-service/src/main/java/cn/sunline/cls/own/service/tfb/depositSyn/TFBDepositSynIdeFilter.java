package cn.sunline.cls.own.service.tfb.depositSyn;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsAcctFlow;
import cn.sunline.cls.own.service.api.tfb.proto.TFBDepositSynReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBDepositSynResp;
import cn.sunline.cls.param.enums.AcctFlowStatus;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 溢缴款转出回调 幂等处理
 * @author gaomeiling
 *
 */
public class TFBDepositSynIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFBDepositSynReq, TFBDepositSynResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private OrderInquirer OrderInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFBDepositSynReq, TFBDepositSynResp> context) {
		TFBDepositSynReq req = context.getReqInfo();
		
		//按外部流水号查CLS_ACCT_FLOW
		ClsAcctFlow acctFlow = OrderInquirer.findAcctFlowOrder(req.getExTxnSeq());
		if(null != acctFlow) {
			if(!(acctFlow.getAcctFlowStatus().equals(AcctFlowStatus.J))){
				logger.warn("溢缴款转出幂等处理, exTxnSeq:[{}]", req.getExTxnSeq());
				TFBDepositSynResp resp = context.getRespInfo();
				resp.setExTxnSeq(acctFlow.getOrderId());
				resp.setDepositAmt(req.getDepositAmt());
				resp.setSuccessInd("Y");
				context.setRespInfo(resp);
				return ExecuteStatus.STOP;
			}
		}else{
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"不存在该用户的外部交易流水号");
		}
		
		context.setClsAcctFlow(acctFlow);
		return ExecuteStatus.CONTINUE;
	}

}

