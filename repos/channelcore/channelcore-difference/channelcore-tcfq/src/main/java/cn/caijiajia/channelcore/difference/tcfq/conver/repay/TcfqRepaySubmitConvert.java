package cn.caijiajia.channelcore.difference.tcfq.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay.TcfqRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay.TcfqRepaySumitResponse;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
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
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Optional;

@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "repaySubmit")
public class TcfqRepaySubmitConvert extends TcfqGroovyHttpConvertor {

    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        TcfqRepaySubmitRequest yzfRepaySubmitRequest = JSON.parseObject(obj.toString(), TcfqRepaySubmitRequest.class);
        ValidateUtil.validate(yzfRepaySubmitRequest);

        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(yzfRepaySubmitRequest.getUserId())
                .thirdOrderNo(yzfRepaySubmitRequest.getThirdOrderNo())
                .repaymentId(yzfRepaySubmitRequest.getRepaymentId())
                .repayFrom(Optional.ofNullable(yzfRepaySubmitRequest.getRepayFrom()).map(RepayWay::valueOf).orElse(RepayWay.MANUAL_REPAY))
                .periodNos(yzfRepaySubmitRequest.getPeriodNos())
                .cardNo(yzfRepaySubmitRequest.getCardNo())
                .authCode(yzfRepaySubmitRequest.getAuthCode())
                .build();
        if (repaySubmitRequest.getRepayFrom() == RepayWay.MANUAL_DEDUCT) {
            if (StringUtils.isBlank(yzfRepaySubmitRequest.getDeductSeqNo())) {
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getCode(), "催收代扣时代扣申请流水号不能为空");
            } else {
                repaySubmitRequest.setExtInfo(JSON.toJSONString(ImmutableMap.of("deductSeqNo", yzfRepaySubmitRequest.getDeductSeqNo())));
            }
        }
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("tcfqRepaySubmitRequest", yzfRepaySubmitRequest);

        return repaySubmitRequest;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.BIND_CARD_NO_IMMEDIATELY_SMS.getCode().equals(se.getErrorCode())) {
                return TcfqRepaySumitResponse.tcfqRepaySumitResponse()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(se.getErrorCode())
                        .reasonMsg(se.getErrorMessage())
                        .userMobile(this.getUserMobile())
                        .build();
            } else {
                return TcfqRepaySumitResponse.tcfqRepaySumitResponse()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                        .reasonMsg(se.getErrorMessage())
                        .userMobile(this.getUserMobile())
                        .build();
            }
        }
        return TcfqRepaySumitResponse.tcfqRepaySumitResponse()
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
        return TcfqRepaySumitResponse.tcfqRepaySumitResponse()
                .result(defaultResponseBody.getResult())
                .reasonCode(defaultResponseBody.getReasonCode())
                .reasonMsg(defaultResponseBody.getReasonMsg())
                .userMobile(this.getUserMobile())
                .build();
    }

    private String getUserMobile() {
        HttpReqContextLocal.creation();
        if (HttpReqContextLocal.getArgs().containsKey("tcfqRepaySubmitRequest")) {
            TcfqRepaySubmitRequest request = (TcfqRepaySubmitRequest) HttpReqContextLocal.getArgs().get("tcfqRepaySubmitRequest");
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), SystemConstant.TCFQ_ROUTENAME, request.getCardNo(), CommonConsts.PAYMENT_BIND_CARD);
            return Optional.ofNullable(bindCard).map(BindCard::getMobile).orElse(null);
        }
        return null;
    }
}
