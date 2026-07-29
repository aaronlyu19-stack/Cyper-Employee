//package cn.caijiajia.channelcore.difference.hello.restful;
//
//import cn.caijiajia.channelcore.entity.webvo.defaults.HellWordJsonObjectRequest;
//import cn.caijiajia.channelcore.entity.webvo.defaults.HellWordJsonObjectResponse;
//import cn.caijiajia.channelcore.exception.BizException;
//import cn.caijiajia.channelcore.exception.ServiceException;
//import cn.caijiajia.channelcore.facade.Request;
//import cn.caijiajia.channelcore.facade.Response;
//import cn.caijiajia.channelcore.module.remoting.rpc.restful.AbsBodyDataRpcService;
//
//public class HellWordBodyDataRpcService extends AbsBodyDataRpcService<HellWordJsonObjectRequest, HellWordJsonObjectResponse>{
//	@Override
//	public void verifyParameter(HellWordJsonObjectRequest request) throws BizException {
//		logger.info(">>>>{}",new Object[] {request});
//	} ;
//	@Override
//	public HellWordJsonObjectResponse handle(HellWordJsonObjectRequest request) throws ServiceException {
//		HellWordJsonObjectRequest req = (HellWordJsonObjectRequest)request ;
//		logger.info(">>>>{}",new Object[] {req});
//		return null;
//	} ;
//	@Override
//	public Object convertToDo(Request request) {
//		return null;
//	} ;
//	@Override
//	public Response convertToDto(Object value) {
//		return null;
//	} ;
//}
