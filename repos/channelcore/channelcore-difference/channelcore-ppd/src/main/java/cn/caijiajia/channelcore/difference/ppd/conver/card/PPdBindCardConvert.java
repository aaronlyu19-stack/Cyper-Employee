package cn.caijiajia.channelcore.difference.ppd.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.card.PPdBindCardRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.card.PPdBindCardResponse;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.BizException;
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
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

import javax.annotation.Resource;


@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code, routeKey = "bindCard")
public class PPdBindCardConvert extends PPdGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdBindCardRequest ppdBindCardRequest = JSONObject.parseObject(obj.toString(), PPdBindCardRequest.class);
        ValidateUtil.validate(ppdBindCardRequest);
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(ppdBindCardRequest.getOrderNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(ppdBindCardRequest.getUserMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < 60000) {
            throw new ServiceException("短信发送太快，" + (60000 - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }

        BindCardRequest bcr = BindCardRequest.builder()
                .bankCard(ppdBindCardRequest.getBankCard())
                .bankNo(ppdBindCardRequest.getOpenBank())
                .cardType(ppdBindCardRequest.getBankCardType() == 1 ? CardType.CREDIT.name() : CardType.DEBIT.name())
                .idNumber(ppdBindCardRequest.getIdNumber())
                .requestNo(UuidUtil.randomUUID())
                .userId(userApply.getCuid())
                .userMobile(ppdBindCardRequest.getUserMobile())
                .userName(ppdBindCardRequest.getUserName())
                .build();

        return bcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        BindCardResponse bindCardResponse = (BindCardResponse) obj;
        PPdOutDTO out = PPdOutDTO.builder().build();
        PPdBindCardResponse cardResponse = new PPdBindCardResponse();

        String errMsg = bindCardResponse.getReasonMsg();
        if (!RespChannelCoreCode.isSuccess(bindCardResponse.getResult())) {
            String reasonCode = bindCardResponse.getReasonCode();
            if (StringUtils.equals(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(), reasonCode)) {
                cardResponse.setBindStatus(1);
                cardResponse.setBindCardFlag(0);
                out.setData(cardResponse);
                return out;
            } else {
                out.setCode(RespPPdSysCode.ERROR_400.getCode());
                out.setMsg(errMsg);
                return out;
            }
        } else {
            cardResponse.setBindStatus(0);
            cardResponse.setBindCardFlag(0);
            out.setData(cardResponse);
            return out;
        }


    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String errMsg = "服务异常";
        PPdOutDTO out = PPdOutDTO.builder().build();
        PPdBindCardResponse responseBody = new PPdBindCardResponse();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getMessage();
            if (StringUtils.equals(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(),
            		se.getErrorCode())) {
                //已经绑定的不抛出异常
                responseBody.setBindCardFlag(0);
                out.setData(responseBody);
                return out;
            } ;
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
        	errMsg = se.getMessage();
        } ;
        out.setCode(RespPPdSysCode.ERROR_400.getCode());
        out.setMsg(errMsg);
        return out;
    }
}
