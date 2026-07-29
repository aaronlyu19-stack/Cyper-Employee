package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindStatus;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjLendBindCardRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjLendBindCardResponse;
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
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;


/**
 * <pre>
 * 借款二次绑卡参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "lendBindCard")
public class TckjLendBindCardConvertor extends TckjGroovyHttpConvertor {

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Autowired
    private ILendBasicService lendBasicService;
    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjLendBindCardRequest tckjLendBindCardRequest = JSON.parseObject(requestBody, TckjLendBindCardRequest.class);
        ValidateUtil.validate(tckjLendBindCardRequest);
        final String openId = tckjLendBindCardRequest.getOpenId();
        final Long orderId = tckjLendBindCardRequest.getOrderId();
        // 查询借款信息
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(String.valueOf(orderId), SystemConstant.TCKJ_ROUTENAME);
        PreconditionUtil.checkArgument(lendOrder != null, () -> new ParamConvertException("orderId Illegal"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(lendOrder.getBankCardNo()), () -> new ParamConvertException("orderId Illegal"));
        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendOrder.getSerial(), SystemConstant.TCKJ_ROUTENAME);
        PreconditionUtil.checkArgument(lendOrderExt != null, () -> new ParamConvertException("orderId Illegal"));
        // 查询首次绑卡信息
        String bankCardNo = lendOrder.getBankCardNo();
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(openId, SystemConstant.TCKJ_ROUTENAME,bankCardNo);
        PreconditionUtil.checkArgument(bindCard != null, () -> new ParamConvertException("bankCardNo Illegal"));

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.TCKJ_ROUTENAME);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("credit Illegal"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(bindCard.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ParamConvertException("短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }

        return BindCardRequest.builder()
                .bankCard(bankCardNo)
                .bankNo(bindCard.getBankCode())
                .cardType(CardType.DEBIT.name())
                .idNumber(bindCard.getIdNo())
                .requestNo(String.valueOf(tckjLendBindCardRequest.getSerialid()))
                .userId(openId)
                .userMobile(bindCard.getMobile())
                .userName(bindCard.getName())
                .assetBank(lendOrderExt.getBank())
                .assetId(lendOrderExt.getAssetId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof BindCardResponse, () -> new ParamConvertException("BindCardResponse Illegal"));
        BindCardResponse defaultResponseBody = (BindCardResponse) obj;

        if (RespChannelCoreCode.isSuccess(defaultResponseBody.getResult())) {
            return TckjLendBindCardResponse.builder()
                    .status(CardBindStatus.BIND_SUCCESS.getCode())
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
        return TckjLendBindCardResponse.builder()
                .status(CardBindStatus.BIND_FAILED.getCode())
                .desc(defaultResponseBody.getReasonMsg())
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            final String errorMessage = ex.getErrorMessage();
            return TckjLendBindCardResponse.builder()
                    .status(CardBindStatus.BIND_FAILED.getCode())
                    .desc(errorMessage)
                    .build();
        }
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            final String errorMessage = ex.getErrorMessage();
            return TckjLendBindCardResponse.builder()
                    .status(CardBindStatus.BIND_FAILED.getCode())
                    .desc(errorMessage)
                    .build();
        }
        return super.exceptionConvert(throwable);
    }
}
