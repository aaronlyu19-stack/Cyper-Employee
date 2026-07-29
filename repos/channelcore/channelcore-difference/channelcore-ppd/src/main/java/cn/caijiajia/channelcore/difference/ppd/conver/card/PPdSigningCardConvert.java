package cn.caijiajia.channelcore.difference.ppd.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.card.PPdSigningCardRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.card.PPdSigningCardResponse;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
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

import javax.annotation.Resource;
import java.util.Optional;

@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code, routeKey = "signingCard")
public class PPdSigningCardConvert extends PPdGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdSigningCardRequest ppdSigningCardRequest = JSONObject.parseObject(obj.toString(), PPdSigningCardRequest.class);
        ValidateUtil.validate(ppdSigningCardRequest);
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(ppdSigningCardRequest.getOrderNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //查询验证码发送记录表获取seqNo
        Vcode vcode = vcodeService.getLastSeqNo(ppdSigningCardRequest.getUserMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if(vcode==null){
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND);
        }

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(userApply.getCuid());
        scr.setRequestNo(UuidUtil.uuid());
        scr.setVerifyCode(ppdSigningCardRequest.getVerifyCode());
        scr.setCardNo(ppdSigningCardRequest.getBankCard());
        scr.setSeqNo(vcode.getSeqNo());
        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;

        PPdOutDTO responseBody = PPdOutDTO.builder().build();
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            responseBody.setCode(RespPPdSysCode.ERROR_400.getCode());
            responseBody.setMsg(defaultResponseBody.getReasonMsg());
        }
        return responseBody;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String errMsg = "服务异常";
        PPdOutDTO out = PPdOutDTO.builder().build();
        PPdSigningCardResponse responseBody = new PPdSigningCardResponse();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getMessage();
            if (StringUtils.equals(ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode(),
                    se.getErrorCode())) {
                //轻资产需要两次签约的返回对方成功状态，可用在借款提交中二次确认
                responseBody.setNeedVerifyCode(0);
                out.setData(responseBody);
                return out;
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            errMsg = se.getMessage();
        }
        out.setCode(RespPPdSysCode.ERROR_400.getCode());
        out.setMsg(errMsg);
        return out;
    }
}
