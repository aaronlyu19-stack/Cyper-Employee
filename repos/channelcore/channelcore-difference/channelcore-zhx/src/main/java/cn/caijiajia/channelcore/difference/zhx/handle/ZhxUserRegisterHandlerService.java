package cn.caijiajia.channelcore.difference.zhx.handle;

import cn.caijiajia.channelcore.difference.zhx.entity.webvo.userinfo.ZhxUserRegisterRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.userinfo.ZhxUserRegisterResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;

import javax.annotation.Resource;

@RestFulHandler(name = "zhxUserRegister", describe = "【接口】用户注册接口")
public class ZhxUserRegisterHandlerService extends AbsRestFulHandlerService<ZhxUserRegisterRequest, ZhxUserRegisterResponse>{
	@Resource
	private IUserService userService;

	@Override
	public Object convertToDo(Request var1) {
		return null;
	}

	@Override
	public Response convertToDto(Object var1) {
		return null;
	}

	@Override
	public ZhxUserRegisterResponse handle(ZhxUserRegisterRequest userRegisterRequest) throws ServiceException {
		String cuid = userRegisterRequest.getUserId(),
				channel = HttpReqContextLocal.getChannel();
		UserInfo userInfo= userService.queryByCuidAndChannel(cuid, channel);
		if (userInfo == null) {
			String mobile=userRegisterRequest.getMobile();
			String mobileMd5= MD5Util.md5Hex(mobile);
			userInfo = userService.registerUser(channel, cuid, mobile,mobileMd5);
		}
		ZhxUserRegisterResponse userRegisterResponse=new ZhxUserRegisterResponse();
		userRegisterResponse.setUid(userInfo.getUid());
		return userRegisterResponse;
	}

	@Override
	public void verifyParameter(ZhxUserRegisterRequest var1) throws BizException {
	}

}
