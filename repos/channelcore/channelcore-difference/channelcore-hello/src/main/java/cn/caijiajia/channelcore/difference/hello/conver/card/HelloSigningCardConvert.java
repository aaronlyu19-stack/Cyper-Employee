package cn.caijiajia.channelcore.difference.hello.conver.card;

import javax.annotation.Resource;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.card.HelloSigningCardRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;


/**
 * @author xun.wang
 * @description CreditApplyConvert
 * @date 2020/7/22 1:58 下午
 */
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey = "signingCard")
public class HelloSigningCardConvert extends HelloGroovyHttpConvertor {

    @Resource
    private BindCardLocalService bindCardLocalService;
    @Override
    public Request convertorToRequest(Object obj) {
        HelloSigningCardRequest helloSigningCardRequest= JSONObject.parseObject(obj.toString(), HelloSigningCardRequest.class);
        ValidateUtil.validate(helloSigningCardRequest);
        String channel=HttpReqContextLocal.getChannel();

        BindCard bindCard =bindCardLocalService.getCardBySerial(channel,helloSigningCardRequest.getOpenId(),helloSigningCardRequest.getCardApplyId());

        SigningCardRequest scr=new SigningCardRequest();
        scr.setUserId(helloSigningCardRequest.getOpenId());
        scr.setRequestNo(UuidUtil.uuid());
        scr.setVerifyCode(helloSigningCardRequest.getSmsCode());
        scr.setCardNo(bindCard.getBankCardNo());
        scr.setSeqNo(helloSigningCardRequest.getMemFlowNo());
        return scr;
    }

    static final ImmutableMap<String,Integer> codeMap=ImmutableMap.of("S",0, "F",1);

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody=(DefaultResponseBody)obj;

        HelloResponseBody responseBody=new HelloResponseBody();
        responseBody.setResult(codeMap.get(defaultResponseBody.getResult()));
        responseBody.setErrMsg(defaultResponseBody.getReasonMsg());
        return responseBody;
    }

}
