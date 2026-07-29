package cn.caijiajia.channelcore.difference.zhx.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.ORDER_NOT_EXIST;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "sceneAgree")
public class ZhxSceneAgreeConvert extends ZhxGroovyHttpConvertor {

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        SceneAgreeRequest request = null ;
        if(obj instanceof String) {
            request = JSON.parseObject((String)obj, SceneAgreeRequest.class);
            logger.info("zhx协议请求参数:{}", obj);
        } else request = (SceneAgreeRequest)obj;
        if (StringUtils.isNotBlank(request.getUserId())){
            String channel = HttpReqContextLocal.getChannel();
            UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
            request.setUid(userInfo.getUid());
            LendOrder lendOrder = lendBasicService
                    .queryBySerialAndChannel(request.getOuterCreditApplyNo(), ZhxSystemConstant.ROUTENAME_CODE_VIVO);
            if(lendOrder==null){
                throw new ServiceException(ORDER_NOT_EXIST);
            }
            request.setOrderNo(lendOrder.getOrderNo());
        }
        return request;
    }

    @Override
    public Response convertToDto(Object var1) {
        return (SceneAgreeResponse) var1;
    }

}
