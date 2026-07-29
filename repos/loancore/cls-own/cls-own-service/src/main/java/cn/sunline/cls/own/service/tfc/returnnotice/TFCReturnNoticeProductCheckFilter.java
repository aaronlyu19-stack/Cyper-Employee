package cn.sunline.cls.own.service.tfc.returnnotice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeReq;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 退货 校验
 * @author LHG
 *
 */
public class TFCReturnNoticeProductCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFCReturnNoticeReq, TFCReturnNoticeResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private SystemStatusService systemStatusService;
	@Autowired
	private ParamManager paramService;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFCReturnNoticeReq, TFCReturnNoticeResp> context) {
		TFCReturnNoticeReq req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();
		logger.info("退货校验开始执行,refundSerNo:[{}]",req.getRefundSerNo());
		//产品是否支持退货
		ClsLoan loan = info.getLoan();
		Product product = paramService.loadProduct(loan.getProductCd(), info);
		if(product.returnInd.equals(Indicator.N)){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"该产品不支持退货");
		}
		paramService.loadProductSub(loan.getRepayMethod() ,loan.getLoanTerm(), loan.getWithdrawAmt(), null, null, info);
		info.setBatch(false);
		info.setProcessDate(systemStatusService.getSystemStatus().getBizDate());
		
		return ExecuteStatus.CONTINUE;
	}
}
