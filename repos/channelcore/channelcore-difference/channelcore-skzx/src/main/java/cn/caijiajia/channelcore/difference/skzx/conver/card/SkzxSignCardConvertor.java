package cn.caijiajia.channelcore.difference.skzx.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.skzx.constants.CommonResult;
import cn.caijiajia.channelcore.difference.skzx.constants.card.SignCardReasonCode;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.card.SkzxSignCardRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.card.SkzxSignCardResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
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
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * <pre>
 * 绑卡签约请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "signingCard")
public class SkzxSignCardConvertor extends SkzxGroovyHttpConvertor {

    private static final String SKZX_SIGN_CARD_REQUEST = "skzxSignCardRequest";

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private UserInfoLocalService userInfoLocalService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        SkzxSignCardRequest skzxSignCardRequest = JSON.parseObject(requestBody, SkzxSignCardRequest.class);
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SKZX_SIGN_CARD_REQUEST, skzxSignCardRequest);
        ValidateUtil.validate(skzxSignCardRequest);
        final String openId = skzxSignCardRequest.getUserId();
        final String certificationApplyNo = skzxSignCardRequest.getCertificationApplyNo();
        final String cdKey = skzxSignCardRequest.getCdKey();

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.SKZX_ROUTENAME);

        if(Objects.isNull(userApply)){
            UserInfo userInfo = userInfoLocalService.getUserByCuidAndChannel(openId, SystemConstant.SKZX_ROUTENAME);
            PreconditionUtil.checkArgument(userInfo != null, () -> new ParamConvertException("userId Illegal"));
            HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userInfo.getUid());
        }else{
            ////埋点 traceUser
            HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        }

        //查询验证码发送记录表获取seqNo
        BindCard bindCard = bindCardWrapMapper.getCardBySerial(SystemConstant.SKZX_ROUTENAME, openId, certificationApplyNo);
        PreconditionUtil.checkArgument(bindCard != null, () -> new ParamConvertException("serial Illegal"));
        Vcode vcode = vcodeService.getLastSeqNo(bindCard.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        PreconditionUtil.checkArgument(vcode != null, () -> new ParamConvertException("serial Illegal"));
        PreconditionUtil.checkArgument(vcode.getSeqNo().equals(cdKey), () -> new BizException(ChannelBusinessErrorEnum.VCODE_EXPIRE.getCode()));

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(openId);
        scr.setRequestNo(certificationApplyNo);
        scr.setVerifyCode(skzxSignCardRequest.getVerificationCode());
        scr.setCardNo(bindCard.getBankCardNo());
        scr.setSeqNo(vcode.getSeqNo());
        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("DefaultResponseBody Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;

        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            return this.buildSignCardResponse()
                    .verifyResult(CommonResult.S.name())
                    .build();
        }

        final String reasonCode = defaultResponseBody.getReasonCode();
        final String reasonMsg = defaultResponseBody.getReasonMsg();
        if (ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode().equals(reasonCode)) {
            return this.buildSignCardResponse()
                    .verifyResult(CommonResult.S.name())
                    .build();
        }
        if (ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode().equals(reasonCode)) {
            return this.buildSignCardResponse()
                    .verifyResult(CommonResult.F.name())
                    .reasonCode(SignCardReasonCode.ICE3728.name())
                    .reasonMsg(StringUtils.defaultIfBlank(reasonMsg, SignCardReasonCode.ICE3728.getMsg()))
                    .build();
        }
        return this.buildSignCardResponse()
                .verifyResult(CommonResult.F.name())
                .reasonCode(SignCardReasonCode.ICE3726.name())
                .reasonMsg(StringUtils.defaultIfBlank(reasonMsg, SignCardReasonCode.ICE3726.getMsg()))
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            final String errorMessage = ex.getErrorMessage();
            final String errorCode = ex.getErrorCode();
            if (ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode().equals(errorCode)) {
                return this.buildSignCardResponse()
                        .verifyResult(CommonResult.F.name())
                        .reasonCode(SignCardReasonCode.ICE3727.name())
                        .reasonMsg(SignCardReasonCode.ICE3727.getMsg())
                        .build();
            }
            return this.buildSignCardResponse()
                    .verifyResult(CommonResult.F.name())
                    .reasonCode(SignCardReasonCode.ICE3729.name())
                    .reasonMsg(StringUtils.defaultIfBlank(errorMessage, SignCardReasonCode.ICE3729.getMsg()))
                    .build();
        }
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            final String errorCode = ex.getErrorCode();
            final String errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode().equals(errorCode)) {
                return this.buildSignCardResponse()
                        .verifyResult(CommonResult.F.name())
                        .reasonCode(SignCardReasonCode.ICE3728.name())
                        .reasonMsg(StringUtils.defaultIfBlank(errorMessage, SignCardReasonCode.ICE3728.getMsg()))
                        .build();
            }
            return this.buildSignCardResponse()
                    .verifyResult(CommonResult.F.name())
                    .reasonCode(SignCardReasonCode.ICE3729.name())
                    .reasonMsg(StringUtils.defaultIfBlank(errorMessage, SignCardReasonCode.ICE3729.getMsg()))
                    .build();
        }
        return super.exceptionConvert(throwable);
    }

    /**
     * 构建响应对象
     *
     * @return
     */
    private SkzxSignCardResponse.SkzxSignCardResponseBuilder buildSignCardResponse() {
        SkzxSignCardRequest signCardRequest = (SkzxSignCardRequest) HttpReqContextLocal.getArgs().get(SKZX_SIGN_CARD_REQUEST);
        return SkzxSignCardResponse.builder()
                .userId(signCardRequest.getUserId())
                .certificationApplyNo(signCardRequest.getCertificationApplyNo());
    }

}
