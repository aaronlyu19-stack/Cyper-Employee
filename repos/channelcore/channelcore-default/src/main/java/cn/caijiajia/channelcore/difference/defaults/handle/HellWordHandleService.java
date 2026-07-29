package cn.caijiajia.channelcore.difference.defaults.handle;

import java.util.HashMap;
import java.util.Map;
import cn.caijiajia.channelcore.entity.webvo.defaults.HellWordHandleRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.HellWordHandleResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;

@RestFulHandler(name = "httpHellWordHandle" ,describe = "【接口】案例demo服务")
public class HellWordHandleService extends AbsRestFulHandlerService<HellWordHandleRequest, HellWordHandleResponse>{
	@Override
	public void verifyParameter(HellWordHandleRequest request) throws BizException {
		if (!request.getName().equals("duansw")) {
			logger.warn("参数非法.");
			throw new BizException ("请填写‘错误Code’","请填写‘错误描述’") ;
		}
	} ;

	@Override
	public HellWordHandleResponse handle(HellWordHandleRequest request) throws ServiceException {
		///// 转换逻辑层
		@SuppressWarnings("unchecked")
		HashMap<String,Object> data = (HashMap<String,Object>)convertToDo (request);
//		data.get("test");
		///// 逻辑代码
		return (HellWordHandleResponse) convertToDto (request);
	} ;

	@Override
	public Object convertToDo(Request request) {
		HellWordHandleRequest req = (HellWordHandleRequest)request;
		Map<String,Object> data = new HashMap<>();
		data.put("test", req.getName());
		return data;
	} ;

	@Override
	public Response convertToDto(Object value) {
		HellWordHandleRequest req = (HellWordHandleRequest)value ;
		HellWordHandleResponse resp = new HellWordHandleResponse();
		resp.setResult(req.getName());
		return resp;
	} ;

}
