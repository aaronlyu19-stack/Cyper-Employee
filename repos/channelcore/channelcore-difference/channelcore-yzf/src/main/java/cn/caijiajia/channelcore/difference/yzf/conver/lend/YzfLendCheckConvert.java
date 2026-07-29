package cn.caijiajia.channelcore.difference.yzf.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend.YzfLendCheckRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "lendCheck")
public class YzfLendCheckConvert extends YzfGroovyHttpConvertor {
    @Autowired
    private IUserService userServiceImpl;

    @Override
    public Request convertorToRequest(Object obj) {
        YzfLendCheckRequest lendCheckRequest = JSON.parseObject(obj.toString(), YzfLendCheckRequest.class);
        ValidateUtil.validate(lendCheckRequest);
        UserInfo userInfo = userServiceImpl
                .queryByCuidAndChannel(lendCheckRequest.getUserId(), HttpReqContextLocal.getChannel());
        if (null == userInfo) {
            logger.warn("合作方userID非法:{}", new Object[]{lendCheckRequest.getUserId()});
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), "userId参数非法");
        }
        LendCheckRequest request = LendCheckRequest.builder().uid(userInfo.getUid()).channel(userInfo.getChannel()).build();
        return request;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof LendCheckResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return (LendCheckResponse) obj;
    }


}
