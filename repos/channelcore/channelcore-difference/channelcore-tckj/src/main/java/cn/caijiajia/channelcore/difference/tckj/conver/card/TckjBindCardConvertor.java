package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindError;
import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindStatus;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjBindCardRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjBindCardResponse;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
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
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;


/**
 * <pre>
 * 撞库请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "bindCard")
public class TckjBindCardConvertor extends TckjGroovyHttpConvertor {

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjBindCardRequest tckjBindCardRequest = JSON.parseObject(requestBody, TckjBindCardRequest.class);
        ValidateUtil.validate(tckjBindCardRequest);
        final String openId = tckjBindCardRequest.getOpenId();
        final String bankCard = tckjBindCardRequest.getBankCard();

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.TCKJ_ROUTENAME);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("credit Illegal"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(tckjBindCardRequest.getPhone(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ParamConvertException("短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }

        return BindCardRequest.builder()
                .bankCard(bankCard)
                .bankNo(tckjBindCardRequest.getOpenBank())
                .cardType(CardType.DEBIT.name())
                .idNumber(tckjBindCardRequest.getIdCard())
                .requestNo(String.valueOf(tckjBindCardRequest.getBindNo()))
                .userId(openId)
                .userMobile(tckjBindCardRequest.getPhone())
                .userName(tckjBindCardRequest.getUserName())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof BindCardResponse, () -> new ParamConvertException("BindCardResponse Illegal"));
        BindCardResponse defaultResponseBody = (BindCardResponse) obj;

        if (RespChannelCoreCode.isSuccess(defaultResponseBody.getResult())) {
            return TckjBindCardResponse.builder()
                    .bindStatus(CardBindStatus.SEND_CODE.getCode())
                    .codeLength(6)
                    .build();
        }

        String reasonCode = defaultResponseBody.getReasonCode();
        // 系统异常
        if (ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode().equals(reasonCode)) {
            return TckjResponseWrapper.builder()
                    .code(ResCode.BIZ_ERROR.getCode())
                    .msg(reasonCode)
                    .build();
        }
        CardBindError cardBindError = CardBindError.BIND_ERROR;
        // 验卡失败
        if (ChannelBusinessErrorEnum.CARD_VALID_ERROR.getCode().equals(reasonCode)) {
            cardBindError = CardBindError.CARD_STATUS_ERROR;
        }
        return TckjBindCardResponse.builder()
                .bindStatus(CardBindStatus.BIND_FAILED.getCode())
                .errorCode(cardBindError.getCode())
                .bindDesc(defaultResponseBody.getReasonMsg())
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            final String errorCode = ex.getErrorCode();
            final String errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.CARD_VALID_ERROR.getCode().equals(errorCode)) {
                return TckjBindCardResponse.builder()
                        .bindStatus(CardBindStatus.BIND_FAILED.getCode())
                        .errorCode(CardBindError.CARD_STATUS_ERROR.getCode())
                        .bindDesc(errorMessage)
                        .build();
            }
            return TckjBindCardResponse.builder()
                    .bindStatus(CardBindStatus.BIND_FAILED.getCode())
                    .errorCode(CardBindError.BIND_ERROR.getCode())
                    .bindDesc(errorMessage)
                    .build();
        }
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            final String errorCode = ex.getErrorCode();
            final String errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(errorCode)) {
                return TckjBindCardResponse.builder()
                        .bindStatus(CardBindStatus.BIND_FAILED.getCode())
                        .errorCode(CardBindError.CARD_STATUS_ERROR.getCode())
                        .bindDesc(errorMessage)
                        .build();
            }
            return TckjBindCardResponse.builder()
                    .bindStatus(CardBindStatus.BIND_FAILED.getCode())
                    .errorCode(CardBindError.BIND_ERROR.getCode())
                    .bindDesc(errorMessage)
                    .build();
        }
        return super.exceptionConvert(throwable);
    }
}
