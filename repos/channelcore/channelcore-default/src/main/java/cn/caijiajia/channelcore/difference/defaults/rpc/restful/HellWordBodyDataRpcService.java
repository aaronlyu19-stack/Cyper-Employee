package cn.caijiajia.channelcore.difference.defaults.rpc.restful;

import cn.caijiajia.channelcore.entity.webvo.defaults.HellWordJsonObjectRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.HellWordJsonObjectResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.RestRemotingController;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.AbsBodyDataRpcService;

@RestRemotingController
public class HellWordBodyDataRpcService extends AbsBodyDataRpcService<HellWordJsonObjectRequest, HellWordJsonObjectResponse>{
	@Override
	public void verifyParameter(HellWordJsonObjectRequest request) throws BizException {
		HellWordJsonObjectRequest req = (HellWordJsonObjectRequest)request ;
		logger.info(">>>>{}",req);
	} ;
	@Override
	public HellWordJsonObjectResponse handle(HellWordJsonObjectRequest request) throws ServiceException {
		HellWordJsonObjectRequest req = (HellWordJsonObjectRequest)request ;
		logger.info(">>>>{}",req);
		return null;
	} ;
	@Override
	public Object convertToDo(Request request) {
		return null;
	} ;
	@Override
	public Response convertToDto(Object value) {
		return null;
	} ;
}
