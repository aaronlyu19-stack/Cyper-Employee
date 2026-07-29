package cn.caijiajia.channelcore.difference.liantong.conver.contract;

import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.contract.LiantongSignCodeRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.contract.LiantongSignCodeResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignCodeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignCodeResponse;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code,routeKey =  "signCode")

public class LiantongSignCodeConvert extends LiantongGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongSignCodeRequest liantongSignCodeRequest = JSONObject.parseObject(obj.toString(), LiantongSignCodeRequest.class);
        ValidateUtil.validate(liantongSignCodeRequest);

        HttpReqContextLocal.getArgs().put("protocolType",liantongSignCodeRequest.getProtocolType());

        return SignCodeRequest.builder()
                .protocolType(liantongSignCodeRequest.getProtocolType())
                .build();


    }

    @Override
    public Response convertToDto(Object o) {
        SignCodeResponse signCodeResponse=(SignCodeResponse) o;
        Object protocolType=HttpReqContextLocal.getArgs().get("protocolType");
        String stepType=null;
        if("1".equals(protocolType)){
            stepType= SceneCodeEnum.APPLY_STEP.name();
        }

        if("2".equals(protocolType)){
            stepType= SceneCodeEnum.LOAN_STEP.name();
        }

        if("3".equals(protocolType)){
            stepType= SceneCodeEnum.BINDCARD_STEP.name();
        }
        List<String> sceneCodes=new ArrayList<>();
        if(signCodeResponse!=null && CollectionUtils.isNotEmpty(signCodeResponse.getList())){
            for(SignCodeResponse.SignVo signVo:signCodeResponse.getList()){
                if(stepType.equals(signVo.getStepType())){
                    List<SignCodeResponse.SignVo.SignCode> signCodes=signVo.getSignCodes();
                        for(SignCodeResponse.SignVo.SignCode signCode:signCodes){
                            sceneCodes.add(signCode.getSignCode());
                        }
                }
            }
        }

// mock
//        if("1".equals(protocolType)){
////            sceneCodes= Arrays.asList("ZCFWXY","yhysxy","API_FZXD_GRZX","API-HBDZQMSQWTS","API-HBZXJGRXXSYSQS","shuhe_cnh");
//            sceneCodes= Arrays.asList("ZCFWXY");
//        }
//        if("2".equals(protocolType)){
////            sceneCodes= Arrays.asList("API_HBJKXXJSFWXY","bqdbank.grxxcx","bqdbank.qdjkxy","bqdbank.grdkdb","bqdbank.zhwtkksqs","jdjr_sjb_wtdbht",
////                    "jdjr_sjb_zxsqs","jdjr_sjb_grjkht","htyh_grxfdkht","htyh_grxxcxsysqs","htyh_gezxsqs","htyh_grwtdbht");
//            sceneCodes= Arrays.asList("API_HBJKXXJSFWXY");
//        }
//        if("3".equals(protocolType)){
//            sceneCodes= Arrays.asList("API-HBZHWTKKSQS","API_HBZDHKXY");
//        }

        LiantongSignCodeResponse liantongSignCodeResponse=LiantongSignCodeResponse.builder()
                .contractNoList(sceneCodes)
                .build();

        return LiantongOutDTO.success(JSONObject.toJSONString(liantongSignCodeResponse));
    }
}
