package cn.sunline.cls.own.service.tfc.returnnotice;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeReq;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeResp;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;

/**
 * 退货数据加载及校验
 * @author LHG
 *
 */
public class TFCReturnNoticeLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFCReturnNoticeReq, TFCReturnNoticeResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoadService loadService;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private SystemStatusService systemStatusService;
	@Autowired
	private ClsTermArchContext clsTermArchContext;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFCReturnNoticeReq, TFCReturnNoticeResp> context) {
		TFCReturnNoticeReq req = context.getReqInfo();
		TFCReturnNoticeResp resp = context.getRespInfo();
		LoanInfo info = context.getLoanInfo();
		logger.info("退货校验开始执行,refundSerNo:[{}]",req.getRefundSerNo());
		
		//查询借据号判断是否存在借据信息
		/*ClsLoan loan =  loanInquirer.findLoanByBillNo(req.getBillNo());
		if(loan == null){
			RespCode.E_999.exception("该借据号:"+req.getBillNo()+"无对应借据信息");
		}else if (Indicator.Y.name().equals(loan.getFullRefundInd())) {
			RespCode.E_999.exception("该借据号:"+req.getBillNo()+"已全额退货");
		} 
		// 存在在途的，返回失败
		if (orderManager.hasJourneyOrder(loan.getBillNo())){
			RespCode.E_999.exception("该借据号:"+req.getBillNo()+"存在在途的交易，请稍后重试");
		}*/
		ClsLoan loan = info.getLoan();
		clsTermArchContext.checkLoanArch(loan);
		if (Indicator.Y.name().equals(loan.getFullRefundInd())) {
			RespCode.E_999.exception("该借据号:"+req.getBillNo()+"已全额退货");
		}
		// 存在在途的，返回失败
		if (orderManager.hasJourneyOrder(loan.getBillNo())){
			RespCode.E_001.exception("该借据号:"+req.getBillNo()+"存在在途的交易，请稍后重试");
		}

		loadService.loadContr(info, loan.getLoanAcctNo());
		info.setProcessDate(systemStatusService.getSystemStatus().getBizDate());
		
		resp.setBillNo(loan.getBillNo());
		resp.setContrNo(loan.getLoanAcctNo());
		resp.setSuccessInd(SuccessType.Y.name());
		
		return ExecuteStatus.CONTINUE;
	}

}
