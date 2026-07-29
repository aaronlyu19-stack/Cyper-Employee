package cn.caijiajia.channelcore.difference.defaults.handle.contract;

import cn.caijiajia.channelcore.entity.webvo.defaults.SignCodeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignCodeResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlResponse;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.contract.ISignService;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * @author by XYQ
 * @Classname SignCodeHandlerService
 * @Description 获取签章协议code服务
 * @Date 20211118
 */
@RestFulHandler(name = "signCode", describe = "【接口】获取签章协议code服务")
@Slf4j
public class SignCodeHandlerService extends AbsRestFulHandlerService<SignCodeRequest,SignCodeResponse> {
    @Autowired
    private ISignService signService;
    @Autowired
    private Configs configs;

    @Override
    public void verifyParameter(SignCodeRequest request) throws BizException {

    }

    @Override
    public SignCodeResponse handle(SignCodeRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        List<SignCodeResponse.SignVo> list=new ArrayList<>();
        SceneCodeEnum[] sceneCodeEnums=SceneCodeEnum.values();
        Map<String,JSONObject> channelContractSceneMap=configs.getChannelContractSceneMap();
        JSONObject channelSign=channelContractSceneMap.get(channel);
        for(SceneCodeEnum sceneCodeEnum:sceneCodeEnums){
            String protocolType=sceneCodeEnum.name();
            Map<String,String> stepSign=(Map)channelSign.get(protocolType);
            if(stepSign==null){
                logger.info("协议未匹配到该环节:channel={},protocolType={},request={}",channel,protocolType,JSONObject.toJSON(request));
                continue;
            }
            List<SignCodeResponse.SignVo.SignCode> signCodes =new ArrayList<>();
            for(Map.Entry<String,String> entry:stepSign.entrySet()){
                signCodes.add(
                        SignCodeResponse.SignVo.SignCode
                                .builder()
                                .signCode(entry.getKey())
                                .signName(entry.getValue())
                                .build()
                );
            }
            list.add(

                    SignCodeResponse.SignVo.builder()
                            .stepType(protocolType)
                            .signCodes(signCodes)
                            .build()
            );

        }

        return SignCodeResponse.builder()
                .list(list)
                .build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

}
