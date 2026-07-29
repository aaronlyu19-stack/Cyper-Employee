package cn.caijiajia.channelcore.difference.vivo.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.card.VivoSigningCardRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.card.VivoSigningCardResponse;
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
import javax.annotation.Resource;
import static cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode.BIZ_ERROR;

import java.util.Optional;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "signingCard")
public class VivoSigningCardConvert extends VivoGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoSigningCardRequest vivoSigningCardRequest = JSONObject.parseObject(obj.toString(), VivoSigningCardRequest.class);
        ValidateUtil.validate(vivoSigningCardRequest);
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuidNoStatus(vivoSigningCardRequest.getOpenId(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //查询验证码发送记录表获取seqNo
        Vcode vcode = vcodeService.getLastSeqNo(vivoSigningCardRequest.getBankMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if(vcode==null){
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND);
        }

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(userApply.getCuid());
        scr.setRequestNo(UuidUtil.uuid());
        scr.setVerifyCode(vivoSigningCardRequest.getDynamicCode());
        scr.setCardNo(vivoSigningCardRequest.getBankCardNo());
        scr.setSeqNo(vcode.getSeqNo());

        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            return VivoResponseBody.failure(BIZ_ERROR.getCode(),defaultResponseBody.getReasonMsg());
        }
        VivoSigningCardResponse vivoSigningCardResponse=new VivoSigningCardResponse();
        BindCard bindCard=(BindCard)HttpReqContextLocal.getArgs().get("bindCard");
        vivoSigningCardResponse.setBankCardId(bindCard.getBankCardNo());
        return VivoResponseBody.success(vivoSigningCardResponse);

    }

}
