package cn.sunline.cls.own.service.tnt.withdraw;

import java.math.BigDecimal;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.comm.param.proto.ServiceFeeDefItem;
import cn.sunline.cls.own.service.api.tnt.proto.TNTWithdrawReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTWithdrawResp;
import cn.sunline.cls.base.service.comm.WithdrawService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.def.Product;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 借款试算参数加载
 * 
 * @author yuyang
 */
public class TNTWithdrawLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNTWithdrawReq, TNTWithdrawResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private WithdrawService withdrawService;
	@Autowired
	private ParamManager paramService;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNTWithdrawReq, TNTWithdrawResp> context) {
		TNTWithdrawReq req = context.getReqInfo();
		WithdrawReq wd = req.getWithdrawReq();
		AgreementRateReq ag = req.getAgreementReq();
		LoanInfo info = context.getLoanInfo();
		
		// 加载校验产品
		Product product = paramService.loadProduct(req.getProductCd(), info);
		paramService.checkProduct(context.getProcessDate(), info);
		
		paramService.loadProductSub(wd.getRepayMethod() ,wd.getLoanTerm(), wd.getWithdrawAmt(), null, wd.getCycleInterval(), info);
		paramService.checkProductSub(context.getProcessDate(), info);
		
		// 校验周期间隔值
		Integer cycleInterval = CollectionUtils.isEmpty(product.cycleIntervalMap) ? null : product.cycleIntervalMap.get(wd.getRepayMethod());
		info.setCycleInterval(wd.getCycleInterval() == null ? cycleInterval : wd.getCycleInterval());
		
		// 协议利率校验
		withdrawService.checkAgreementReq(ag, product);
		
		if(ag!=null){
			// 上送协议利率单位时必须上送协议利率
			if(ag.getInterestRatePeriod()!=null && ag.getInterestRate()==null){
				RespCode.E_001.exception("上送协议利率单位[interestRatePeriod]时, 必须上送协议利率[interestRate]");
			}
			// 上送协议利率单位时必须上送协议利率
			if(ag.getInterestRate()!=null && ag.getInterestRate().compareTo(BigDecimal.ZERO) <0){
				RespCode.E_001.exception("上送协议利率[interestRate]应不小于0");
			}
			// TODO 上送费定价校验
			
			// 自定义费必须产品定义
			for(ServiceFeeDefItem servFeeDef : ag.getServiceFeeList()){
				if(StringUtils.isNotBlank(servFeeDef.getServiceFeeCd())
						&& !info.getProduct().serviceFeeDeclare.keySet().contains(servFeeDef.getServiceFeeCd())){
					RespCode.E_001.exception("自定义费必须产品定义, 不存在服务费代码[serviceFeeCd]: " +servFeeDef.getServiceFeeCd());
				}
				// TODO 上送自定义费定价校验
			}
		}
		
		logger.debug("加载产品, 产品代码: {}, 子产品代码: {}", info.getProduct().productCd, info.getProductSub().productSubCd);
	
		return ExecuteStatus.CONTINUE;
	}
}