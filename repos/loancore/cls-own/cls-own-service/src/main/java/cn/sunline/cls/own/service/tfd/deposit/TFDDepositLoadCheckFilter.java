package cn.sunline.cls.own.service.tfd.deposit;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 溢缴款转出接口
 * Part1 校验数据
 * @author chenpengyu 13526652680
 * 2017年4月19日 下午2:24:56
 */
public class TFDDepositLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFDDepositReq, TFDDepositResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private OrderManager orderManager;
	
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDDepositReq, TFDDepositResp> context) {
		logger.debug("溢缴款转出接口开始执行,contrNbr:[{}]",context.getReqInfo().getContrNo());
		TFDDepositReq req = context.getReqInfo();
		LoanInfo loanInfo = new LoanInfo();
		
		if(req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"非法的金额");
		}
		
		ClsLoanAcct contr = contrInquirer.findContrByContrNo(req.getContrNo());
		if(contr == null) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"找不到合同");
		}
		ClsLoan loan = loanInquirer.findLoanByBillNo(req.getBillNo());
		if(loan == null) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"找不到借据");
		}
		
		// 存在在途订单，拒绝
		if(orderManager.hasJourneyOrder(loan.getBillNo())) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"存在在途订单");
		}
		
		Product pd = unifiedParameterFacility.retrieveParameterObject(loan.getProductCd(), Product.class);
		
		if(req.getAmount().compareTo(loan.getDepositBal()) == 1) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"转出金额大于溢缴款余额!");
		}
		
		
		loanInfo.setContr(contr);
		loanInfo.setLoan(loan);
		loanInfo.setProduct(pd);
		context.setLoanInfo(loanInfo);
		
		return ExecuteStatus.CONTINUE;
	}

}
