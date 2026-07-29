package cn.caijiajia.channelcore.difference.defaults.controller;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.common.access.impl.AccessExecutorServiceImpl;
import cn.caijiajia.channelcore.service.common.feature.FeatureService;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Optional;


/**
 * 对外提供撞库功能
 *
 *  */
@RestController
public class AccessController extends BaseController {

    @Autowired
    private AccessExecutorServiceImpl accessExecutorServiceImpl;
    @Resource
    private FeatureService featureService;

    /**
     * 对外提供撞库功能
     * AccessExtendRequest
     *
     *
     *  */
    @RequestMapping(value = "/access", method = RequestMethod.POST)
    public DefaultResponseBody getAccessResult(@RequestBody AccessExtendRequest accessExtendRequest) {
        HttpReqContextLocal.creation().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,
                accessExtendRequest.getChannel());
        accessExtendRequest.setExtJsonObject( new JSONObject());
        String channel= HttpReqContextLocal.getChannel();
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(accessExtendRequest).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo = new JSONObject();
        extInfo.putAll((JSONObject)featureService.getFeature(null,channel, SceneCodeEnum.FUSE_STEP.name(),null));
        AccessInBo accessInBo = AccessInBo.builder().channel(channel).accessStep(AccessStepEnum.CREDIT_APPLY)
                .idNo(accessExtendRequest.getIdNo()).idNoMd5(accessExtendRequest.getIdNoMd5()).md5(accessExtendRequest.getMd5())
                .md5Type(accessExtendRequest.getMd5Type()).mobile(accessExtendRequest.getMobile()).mobileMd5(accessExtendRequest.getMobileMd5())
                .name(accessExtendRequest.getName()).userId(accessExtendRequest.getUserId()).productId(accessExtendRequest.getProductId())
                .extInfo(extInfo)
                .build();
        boolean hasAccess = accessExecutorServiceImpl.accessRoute(accessInBo);
        DefaultResponseBody response = DefaultResponseBody.success();
        if(!hasAccess){
            Object refusedMsg = HttpReqContextLocal.getArgs().get("refusedMsg");
            response = (refusedMsg != null)?DefaultResponseBody.failure(ChannelBusinessErrorEnum.ACCESS_USER_EXIST.getCode(), (String)refusedMsg
            ): DefaultResponseBody.failure(ChannelBusinessErrorEnum.ACCESS_USER_EXIST);
        }
        return response;


    }


}
