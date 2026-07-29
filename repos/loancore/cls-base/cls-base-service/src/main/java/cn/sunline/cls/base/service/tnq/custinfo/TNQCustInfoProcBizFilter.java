package cn.sunline.cls.base.service.tnq.custinfo;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.service.api.tnq.proto.TNQCustInfoReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQCustInfoResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 客户信息查询接口
 * Part2 组装返回报文
 * @author chenpengyu 13526652680
 * 2017年4月18日 下午7:48:01
 */
public class TNQCustInfoProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQCustInfoReq, TNQCustInfoResp>> {
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQCustInfoReq, TNQCustInfoResp> context) {
		
		TNQCustInfoResp resp = context.getRespInfo();
		
		context.setRespInfo(resp);
	
		return ExecuteStatus.CONTINUE;
	}
	
}
