package cn.sunline.cls.base.service.tfd.setupwithdraw;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.api.comm.cust.proto.CustInfo;
import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.comm.WithdrawService;
import cn.sunline.cls.base.service.comm.bo.RiskIntRateCheckResp;
import cn.sunline.cls.base.service.comm.bo.WithdrawAmtCheckResp;
import cn.sunline.cls.base.service.comm.respcode.WithdrawRespCode;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.SetupMode;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Optional;

/**
 * 开户放款参数校验
 * 
 * @author yuyang
 */
public class TFDSetupWithdrawLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFDSetupWithdrawReq, TFDSetupWithdrawResp>> {
	@Autowired
	private WithdrawService withdrawService;
	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private LoanInquirer loanInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDSetupWithdrawReq, TFDSetupWithdrawResp> context) {
		TFDSetupWithdrawReq req = context.getReqInfo();
		WithdrawReq wd = req.getWithdrawReq();
		AgreementRateReq ag = req.getAgreementRateReq();
		LoanInfo info = context.getLoanInfo();
		
		if (KC.string.isNotBlank(req.getContrNo())) {
			ClsLoanAcct contr = contrInquirer.findContrByContrNo(req.getContrNo());
			if(contr != null) {
				RespCode.E_001.exception("系统中已存在合同号[" + req.getContrNo() + "]的合同");
			}
		}
		
		// 加载校验产品组
		paramService.loadProductGroup(req.getProductGroupCd(), info);
		
		if (wd != null && KC.string.isNotBlank(wd.getProductCd()) ) {
			// 加载校验产品
			Product product = paramService.loadProduct(wd.getProductCd(), info);
			paramService.checkProduct(context.getProcessDate(), info);
			// 校验周期间隔值
			Integer cycleInterval = CollectionUtils.isEmpty(product.cycleIntervalMap) ? null : product.cycleIntervalMap.get(wd.getRepayMethod());
			info.setCycleInterval(wd.getCycleInterval() == null ? cycleInterval : wd.getCycleInterval());
			
			if(info.getProduct().setupMode==SetupMode.L){
				paramService.loadProductSub(wd.getRepayMethod() ,wd.getLoanTerm(), wd.getWithdrawAmt(), null, info.getCycleInterval(), info);
				paramService.checkProductSub(context.getProcessDate(), info);

				withdrawService.checkWithdrawReq(wd, ag, info, product);

				// 外部业务订单号重复
				ClsLoanReg loanReg = loanInquirer.findLoanRegByExBizOrderId(wd.getExBizOrderId());
				if(loanReg != null){ // 直接找loan会丢失未建借据的数据
					RespCode.E_001.exception("外部业务订单号[exBizOrderId]重复: " +wd.getExBizOrderId());
				}
				loanInquirer.queryLoanReg(wd.getBillNo());
			}

			// 提款额度上限校验
			CustInfo custInfo = req.getCustInfo();
			if (custInfo != null && !StringUtils.isEmpty(custInfo.getUid())) {
				WithdrawAmtCheckResp checkResp = withdrawService.checkWithdrawAmt(custInfo.getUid(), wd, product, req.getAgreementRateReq());
				if (checkResp.isOverLimit()) {
					WithdrawRespCode.WDCS_001.putResp(context.getRespInfo(), JSONObject.toJSONString(checkResp));
					return ExecuteStatus.STOP;
				}
			}
			// 校验借款定价利率限上限
			RiskIntRateCheckResp riskIntRateCheckResp = withdrawService.checkRiskIntRate(ag, product, info.getProductSub());
			if (riskIntRateCheckResp.isOverLimit()) {
				WithdrawRespCode.WDCS_002.putResp(context.getRespInfo(), JSONObject.toJSONString(riskIntRateCheckResp));
				return ExecuteStatus.STOP;
			}
		}
		
		return ExecuteStatus.CONTINUE;
	}

}