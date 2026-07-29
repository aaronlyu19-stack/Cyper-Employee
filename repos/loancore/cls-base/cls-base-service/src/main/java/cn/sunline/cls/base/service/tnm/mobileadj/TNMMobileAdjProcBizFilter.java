package cn.sunline.cls.base.service.tnm.mobileadj;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.sunline.cls.base.service.api.tnm.proto.TNMMobileAdjReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMMobileAdjResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 手机号修改业务处理
 * 
 * @author chenyy
 */
public class TNMMobileAdjProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNMMobileAdjReq, TNMMobileAdjResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Override
	public ExecuteStatus process(
			ClsTxnContext<TNMMobileAdjReq, TNMMobileAdjResp> context) {
		
		logger.debug("手机号码调整处理");
		
		//将返回对象放到context中
		TNMMobileAdjResp resp = context.getRespInfo();
		context.setRespInfo(resp);
		
		//更新resp
		makeResp(context.getReqInfo(),context.getRespInfo());
		
		return ExecuteStatus.CONTINUE;
	}

	private void makeResp(TNMMobileAdjReq reqInfo, TNMMobileAdjResp respInfo) {
		respInfo.setCustId(reqInfo.getCustId());
		respInfo.setContrNo(reqInfo.getContrNo());
		respInfo.setMobile(reqInfo.getMobile());
	}
	
}
