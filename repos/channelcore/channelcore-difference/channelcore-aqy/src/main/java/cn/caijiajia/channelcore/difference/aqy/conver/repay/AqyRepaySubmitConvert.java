package cn.caijiajia.channelcore.difference.aqy.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.AqyRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.AqyRepaySubmitResponse;
import cn.caijiajia.channelcore.difference.aqy.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "repaySubmit")
public class AqyRepaySubmitConvert extends AqyGroovyHttpConvertor {

    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        AqyRepaySubmitRequest aqyRepaySubmitRequest = JSON.parseObject(obj.toString(), AqyRepaySubmitRequest.class);
        ValidateUtil.validate(aqyRepaySubmitRequest);

        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(aqyRepaySubmitRequest.getUserId())
                .thirdOrderNo(aqyRepaySubmitRequest.getThirdOrderNo())
                .repaymentId(aqyRepaySubmitRequest.getRepaymentId())
                .repayFrom(Optional.ofNullable(aqyRepaySubmitRequest.getRepayFrom()).map(RepayWay::valueOf).orElse(RepayWay.MANUAL_REPAY))
                .periodNos(aqyRepaySubmitRequest.getPeriodNos())
                .cardNo(aqyRepaySubmitRequest.getCardNo())
                .authCode(aqyRepaySubmitRequest.getAuthCode())
                .mobile(aqyRepaySubmitRequest.getUserMobile())
                .certificateNo(aqyRepaySubmitRequest.getIdNumber())
                .userName(aqyRepaySubmitRequest.getUserName())
                .verifyCode(aqyRepaySubmitRequest.getVerifyCode())
                .build();
        if (repaySubmitRequest.getRepayFrom() == RepayWay.MANUAL_DEDUCT) {
            if (StringUtils.isBlank(aqyRepaySubmitRequest.getDeductSeqNo())) {
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getCode(), "催收代扣时代扣申请流水号不能为空");
            } else {
                repaySubmitRequest.setExtInfo(JSON.toJSONString(ImmutableMap.of("deductSeqNo", aqyRepaySubmitRequest.getDeductSeqNo())));
            }
        }
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("aqyRepaySubmitRequest", aqyRepaySubmitRequest);

        return repaySubmitRequest;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            List<String> errorCodeList = Lists.newArrayList(
                    ChannelBusinessErrorEnum.BIND_CARD_NO_IMMEDIATELY_SMS.getCode(),
                    ChannelBusinessErrorEnum.REPAY_FAIL.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.BIND_CARD_SIGN_ERR.getCode(),
                    ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode());
            if (errorCodeList.contains(se.getErrorCode())) {
                return AqyRepaySubmitResponse.aqyRepaySubmitResponse()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(se.getErrorCode())
                        .reasonMsg(se.getErrorMessage())
                        .userMobile(this.getUserMobile())
                        .build();
            } else if(ChannelBusinessErrorEnum.REPEAT_REPAY.getCode().equals(se.getErrorCode())){
                return AqyRepaySubmitResponse.aqyRepaySubmitResponse()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(ChannelBusinessErrorEnum.REPEAT_ORDER.getCode())
                        .reasonMsg(se.getErrorMessage())
                        .userMobile(this.getUserMobile())
                        .build();
            }else {
                return AqyRepaySubmitResponse.aqyRepaySubmitResponse()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                        .reasonMsg(se.getErrorMessage())
                        .userMobile(this.getUserMobile())
                        .build();
            }
        }
        return AqyRepaySubmitResponse.aqyRepaySubmitResponse()
                .result(RespChannelCoreCode.STATUS_F.getCode())
                .reasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                .reasonMsg(throwable.getMessage())
                .userMobile(this.getUserMobile())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("RepaySubmitResponse Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        return AqyRepaySubmitResponse.aqyRepaySubmitResponse()
                .result(defaultResponseBody.getResult())
                .reasonCode(defaultResponseBody.getReasonCode())
                .reasonMsg(defaultResponseBody.getReasonMsg())
                .userMobile(this.getUserMobile())
                .build();
    }

    private String getUserMobile() {
        HttpReqContextLocal.creation();
        if (HttpReqContextLocal.getArgs().containsKey("aqyRepaySubmitRequest")) {
            AqyRepaySubmitRequest request = (AqyRepaySubmitRequest) HttpReqContextLocal.getArgs().get("aqyRepaySubmitRequest");
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), SystemConstant.TCFQ_ROUTENAME, request.getCardNo(), CommonConsts.PAYMENT_BIND_CARD);
            return Optional.ofNullable(bindCard).map(BindCard::getMobile).orElse(null);
        }
        return null;
    }
}
