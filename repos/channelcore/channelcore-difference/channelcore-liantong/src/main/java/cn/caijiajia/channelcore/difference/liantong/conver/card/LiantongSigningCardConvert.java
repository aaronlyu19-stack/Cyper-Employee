package cn.caijiajia.channelcore.difference.liantong.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.card.LiantongSigningCardRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.card.LiantongSigningCardResponse;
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

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "signingCard")
public class LiantongSigningCardConvert extends LiantongGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongSigningCardRequest liantongSigningCardRequest = JSONObject.parseObject(obj.toString(), LiantongSigningCardRequest.class);
        ValidateUtil.validate(liantongSigningCardRequest);

        LiantongInDTO liantongInDTO=(LiantongInDTO)HttpReqContextLocal.get().getRequest();
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(liantongInDTO.getUserNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //查询验证码发送记录表获取seqNo
        Vcode vcode = vcodeService.getLastSeqNo(liantongSigningCardRequest.getBankMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if(vcode==null){
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND);
        }

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(userApply.getCuid());
        scr.setRequestNo(UuidUtil.uuid());
        scr.setVerifyCode(liantongSigningCardRequest.getVerifyCode());
        scr.setCardNo(liantongSigningCardRequest.getBankCard());
        scr.setSeqNo(vcode.getSeqNo());

        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        LiantongSigningCardResponse liantongSigningCardResponse=new LiantongSigningCardResponse();
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            liantongSigningCardResponse.setResult("1");
            liantongSigningCardResponse.setMsg(defaultResponseBody.getReasonMsg());
            return LiantongOutDTO.success(JSONObject.toJSONString(liantongSigningCardResponse));
        }

        liantongSigningCardResponse.setResult("0");
        return LiantongOutDTO.success(JSONObject.toJSONString(liantongSigningCardResponse));

    }

}
