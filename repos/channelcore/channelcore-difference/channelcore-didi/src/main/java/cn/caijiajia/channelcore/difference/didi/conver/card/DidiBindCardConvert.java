package cn.caijiajia.channelcore.difference.didi.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.card.DidiBindCardRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.card.DidiBindCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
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
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;

import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.*;

import java.util.Optional;


@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "bindCard")
public class DidiBindCardConvert extends DidiGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiBindCardRequest didiBindCardRequest = JSONObject.parseObject(obj.toString(), DidiBindCardRequest.class);
        ValidateUtil.validate(didiBindCardRequest);
        //查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(didiBindCardRequest.getApplicationId(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(didiBindCardRequest.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < 60000) {
            throw new ServiceException("短信发送太快，" + (60000 - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }

        HttpReqContextLocal.getArgs().put("applicationId",didiBindCardRequest.getApplicationId());

        return BindCardRequest.builder()
                .requestNo(didiBindCardRequest.getInstructionId())
                .cardType(CardType.DEBIT.name())
                .bankCard(didiBindCardRequest.getBankCardNo())
                .userMobile(didiBindCardRequest.getMobile())
                .userId(userApply.getCuid())
                .userName(didiBindCardRequest.getName())
                .idNumber(didiBindCardRequest.getIdNo())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        BindCardResponse bindCardResponse = (BindCardResponse) obj;
        logger.info("DiDi bindCard bindCardResponse={}",JSONObject.toJSON(obj));
        DidiBindCardResponse didiBindCardResponse = new DidiBindCardResponse();
        didiBindCardResponse.setApplicationId(String.valueOf(HttpReqContextLocal.getArgs().get("applicationId")));
        if (!RespChannelCoreCode.isSuccess(bindCardResponse.getResult())) {
            return DidiOutDTO.failure(JSONObject.toJSONString(didiBindCardResponse),bindCardResponse.getReasonMsg());
        }
        return didiBindCardResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        return DidiOutDTO.failure(null,throwable.getMessage());
    }

}
