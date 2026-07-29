package cn.sunline.cls.base.service.tnm.custcard;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.service.api.tnm.proto.TNMCustCardReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMCustCardResp;
import cn.sunline.cls.base.service.comm.SetupService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 客户银行卡维护接口
 * Part2 组装返回报文
 * @author chenpengyu 13526652680
 * 2017年4月19日 上午11:42:25
 */
public class TNMCustCardProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNMCustCardReq, TNMCustCardResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private SetupService setupService;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNMCustCardReq, TNMCustCardResp> context) {
		logger.debug("银行卡[{}], 支付机构[{}]", context.getReqInfo().getCardNo(), context.getReqInfo().getPayOrgCd());
		TNMCustCardReq req = context.getReqInfo();
		
		
		return ExecuteStatus.CONTINUE;
	}
}
