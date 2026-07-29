package cn.sunline.cls.base.service.tnm.contractcard;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.service.api.tnm.proto.TNMContractCardReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMContractCardResp;
import cn.sunline.cls.base.service.comm.SetupService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.param.def.Product;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 合同银行卡维护接口
 * Part2 组装返回报文
 * @author chenpengyu 13526652680
 * 2017年4月19日 上午11:39:37
 */
public class TNMContractCardProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNMContractCardReq, TNMContractCardResp>> {
	
	@Autowired
	private SetupService setupService;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNMContractCardReq, TNMContractCardResp> context) {
		TNMContractCardReq req = context.getReqInfo();
		ClsLoanAcct contr = context.getLoanInfo().getContr();
		Product product = context.getLoanInfo().getProduct();
		
		
		return ExecuteStatus.CONTINUE;
	}
}
