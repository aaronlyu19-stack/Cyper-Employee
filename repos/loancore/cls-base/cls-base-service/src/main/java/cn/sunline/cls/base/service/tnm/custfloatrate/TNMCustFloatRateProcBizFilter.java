package cn.sunline.cls.base.service.tnm.custfloatrate;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.sunline.cls.base.service.api.tnm.proto.TNMCustFloatRateReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMCustFloatRateResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 客户浮动利率维护业务处理
 * 
 * @author SavageCe
 */
public class TNMCustFloatRateProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNMCustFloatRateReq, TNMCustFloatRateResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Override
	public ExecuteStatus process(
			ClsTxnContext<TNMCustFloatRateReq, TNMCustFloatRateResp> context) {
		
		logger.debug("浮动利率调整处理");

		return ExecuteStatus.CONTINUE;
	}
	
}
