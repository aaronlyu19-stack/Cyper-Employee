package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindStatus;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjRepayBindCardRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjRepayBindCardResponse;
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
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;


/**
 * <pre>
 * 还款二次绑卡参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "repayBindCard")
public class TckjRepayBindCardConvertor extends TckjGroovyHttpConvertor {

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Resource
    private ICardBasicService cardBasicService;
    @Autowired
    private IRepayBasicService repayBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjRepayBindCardRequest tckjRepayBindCardRequest = JSON.parseObject(requestBody, TckjRepayBindCardRequest.class);
        ValidateUtil.validate(tckjRepayBindCardRequest);
        final String openId = tckjRepayBindCardRequest.getOpenId();
        // 查询还款信息
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(String.valueOf(tckjRepayBindCardRequest.getRepayNo()), SystemConstant.TCKJ_ROUTENAME);
        PreconditionUtil.checkArgument(repayOrder != null, () -> new ParamConvertException("orderId Illegal"));
        // 查询首次绑卡信息
        String extInfo = repayOrder.getExtInfo();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(extInfo), () -> new ParamConvertException("orderId Illegal"));
        JSONObject ext = JSONObject.parseObject(extInfo);
        String bankCardNo = ext.getString("bankCard");
        String assetBank = ext.getString("assetBank");
        String assetId = ext.getString("assetId");
        PreconditionUtil.checkArgument(StringUtils.isNoneBlank(bankCardNo, assetBank, assetId), () -> new ParamConvertException("orderId Illegal"));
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
                .requestNo(String.valueOf(tckjRepayBindCardRequest.getSerialid()))
                .userId(openId)
                .userMobile(bindCard.getMobile())
                .userName(bindCard.getName())
                .assetBank(assetBank)
                .assetId(assetId)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof BindCardResponse, () -> new ParamConvertException("BindCardResponse Illegal"));
        BindCardResponse defaultResponseBody = (BindCardResponse) obj;

        if (RespChannelCoreCode.isSuccess(defaultResponseBody.getResult())) {
            return TckjRepayBindCardResponse.builder()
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
        return TckjRepayBindCardResponse.builder()
                .status(CardBindStatus.BIND_FAILED.getCode())
                .desc(defaultResponseBody.getReasonMsg())
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            final String errorMessage = ex.getErrorMessage();
            return TckjRepayBindCardResponse.builder()
                    .status(CardBindStatus.BIND_FAILED.getCode())
                    .desc(errorMessage)
                    .build();
        }
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            final String errorMessage = ex.getErrorMessage();
            return TckjRepayBindCardResponse.builder()
                    .status(CardBindStatus.BIND_FAILED.getCode())
                    .desc(errorMessage)
                    .build();
        }
        return super.exceptionConvert(throwable);
    }
}
