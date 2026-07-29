package cn.sunline.cls.base.service.tnq.contractstatus;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractStatusReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractStatusResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 合同状态查询接口
 * 业务处理
 * @author chenpengyu 13526652680
 * 2017年5月8日 下午2:49:40
 */
public class TNQContractStatusProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQContractStatusReq, TNQContractStatusResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private ContrInquirer contrInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQContractStatusReq, TNQContractStatusResp> context) {
		logger.debug("开始执行合同状态查询接口,applyNo:[{}]", context.getReqInfo().getApplyNo());
		
		TNQContractStatusReq req = context.getReqInfo();
		TNQContractStatusResp resp = context.getRespInfo();
		
		ClsLoanAcct contr = contrInquirer.findContrByApplyNo(req.getApplyNo()); 
		
		if(contr == null) {
			resp.setIsSuccess(Indicator.N);
			resp.setContrNo("");
			resp.setIsValid("");
		} else {
			resp.setIsSuccess(Indicator.Y);
			resp.setContrNo(contr.getLoanAcctNo());
			resp.setIsValid(contr.getIsValid().toString());
		}
		
		return ExecuteStatus.CONTINUE;
	}
	
	
}
