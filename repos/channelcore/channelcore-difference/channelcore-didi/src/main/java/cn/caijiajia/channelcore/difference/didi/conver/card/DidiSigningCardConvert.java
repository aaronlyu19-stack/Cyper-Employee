package cn.caijiajia.channelcore.difference.didi.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.card.DidiSigningCardRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.card.DidiSigningCardResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;

import java.util.Optional;

import javax.annotation.Resource;

@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "signingCard")
public class DidiSigningCardConvert extends DidiGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiSigningCardRequest didiSigningCardRequest = JSONObject.parseObject(obj.toString(), DidiSigningCardRequest.class);
        ValidateUtil.validate(didiSigningCardRequest);
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(didiSigningCardRequest.getApplicationId(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //查询验证码发送记录表获取seqNo
        Vcode vcode = vcodeService.getLastSeqNo(didiSigningCardRequest.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if(vcode==null){
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND);
        }

        HttpReqContextLocal.getArgs().put("applicationId",didiSigningCardRequest.getApplicationId());

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(userApply.getCuid());
        scr.setRequestNo(didiSigningCardRequest.getInstructionId());
        scr.setVerifyCode(didiSigningCardRequest.getSmsCode());
        scr.setCardNo(didiSigningCardRequest.getBankCardNo());
        scr.setSeqNo(vcode.getSeqNo());

        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        DidiSigningCardResponse didiSigningCardResponse=new DidiSigningCardResponse();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            didiSigningCardResponse.setApplicationId(String.valueOf(HttpReqContextLocal.getArgs().get("applicationId")));
        }else {
            return DidiOutDTO.failure(null,"卡签约失败");
        }
        return didiSigningCardResponse;

    }

}
