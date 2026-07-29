package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepaySubmitResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.difference.jingdong.service.JingdongBindCardService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.consts.CertificateType;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;

/**
 * @author xyq
 * @description RepaySubmitConvert
 */
@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code,routeKey = "repaySubmit")
public class JingdongRepaySubmitConvert extends JingdongGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private IBindCardService bindCardServiceImpl;
    @Resource(name = "threadPoolTaskExecutorForApply")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private JingdongBindCardService jingdongBindCardService;
    @Resource
    private IRepayBasicService repayBasicService;
    @Override
    public Request convertorToRequest(Object obj) {
        JingdongRepaySubmitRequest jingdongRepaySubmitRequest = JSON.parseObject(obj.toString(), JingdongRepaySubmitRequest.class);
        ValidateUtil.validate(jingdongRepaySubmitRequest);
        String channel = HttpReqContextLocal.getChannel();
        //还款提交幂等
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(jingdongRepaySubmitRequest.getRepaymentNo(),channel);
        if(repayOrder!=null){
            JingdongRepaySubmitResponse jingdongRepaySubmitResponse=JingdongRepaySubmitResponse.builder().build();
            jingdongRepaySubmitResponse.setRepaymentNo(jingdongRepaySubmitRequest.getRepaymentNo());
            jingdongRepaySubmitResponse.setTradeNo(repayOrder.getInnerSerial());
            jingdongRepaySubmitResponse.setTradeAmt(jingdongRepaySubmitRequest.getRepaymentAmount());
            jingdongRepaySubmitResponse.setTradeFinishTime(DateUtil.convert2Str(DateUtil.getNewDate(), JingdongCommonConstant.DATE_TIME_FORMAT));
            if (RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayOrder.getStatus())) {
                jingdongRepaySubmitResponse.setTradeStatus("SUCCESS");
            }else if(RepayOrderStatusEnum.SUBMIT_FAIL.name().equals(repayOrder.getStatus())
                || RepayOrderStatusEnum.REPAY_FAIL.name().equals(repayOrder.getStatus())){
                jingdongRepaySubmitResponse.setTradeStatus("FAILURE");
                jingdongRepaySubmitResponse.setBizCode(RespJingdongSysCode.INV40011.getCode());
                jingdongRepaySubmitResponse.setBizMsg(repayOrder.getMessage());
            }else {
                jingdongRepaySubmitResponse.setTradeStatus("PROCESSING");
            }
            throw new TerminationException(jingdongRepaySubmitResponse);
        }

        LendOrder lendOrder = lendBasicService
                .queryBySerialAndChannel(jingdongRepaySubmitRequest.getPaymentNo(), channel);
        //还款保存批扣协议号
        BindCardInBo bindCard = BindCardInBo.builder().cardType(CardType.DEBIT.name())
                .uid(lendOrder.getUid()).name(jingdongRepaySubmitRequest.getBankCardInfo().getUsername()).cardNo(jingdongRepaySubmitRequest.getBankCardInfo().getCardNo())
                .cuid(lendOrder.getCuid()).serial(jingdongRepaySubmitRequest.getPaymentNo())
                .certificateNo(jingdongRepaySubmitRequest.getBankCardInfo().getCertificateNo()).mobile(jingdongRepaySubmitRequest.getBankCardInfo().getUserTel())
                .certificateType(CertificateType.ID_CARD.name()).channel(channel)
                .agreementNo(jingdongRepaySubmitRequest.getBankCardInfo().getAgreementNo()).thirdPartyChannel(ThirdPartyChannel.WYZXPAY)
                .build();
        jingdongBindCardService.idempCompelBindCard(bindCard);

        RepaySubmitRequest repaySubmitRequest = convertRepaySubmitRequest(jingdongRepaySubmitRequest);
        HttpReqContextLocal.getArgs().put("jingdongRepaySubmitRequest",jingdongRepaySubmitRequest);
        return repaySubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof DefaultResponseBody)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return convertRepaySubmitResponse((DefaultResponseBody) obj);
    }

    private RepaySubmitRequest convertRepaySubmitRequest(JingdongRepaySubmitRequest request) {
        String periodNos = request.getPeriod();
        if ("9999" .equals(periodNos)) {
            periodNos = "all";
        }
        JSONObject extInfo=new JSONObject();
        extInfo.put("repayType",request.getType());
        extInfo.put("repayAmount",request.getRepaymentAmount());
        return  RepaySubmitRequest.builder()
                .userId(request.getUserId())
                .thirdOrderNo(request.getPaymentNo())
                .repaymentId(request.getRepaymentNo())
                .cardNo(request.getBankCardInfo().getCardNo())
                .periodNos(periodNos)
                .extInfo(JSON.toJSONString(extInfo))
                .build();
    }

    private JingdongRepaySubmitResponse convertRepaySubmitResponse(DefaultResponseBody response) {
        String innerSerial = (String) HttpReqContextLocal.get().getArguments().get("serviceData");
        JingdongRepaySubmitRequest jingdongRepaySubmitRequest = (JingdongRepaySubmitRequest)HttpReqContextLocal.getArgs().get("jingdongRepaySubmitRequest");
        JingdongRepaySubmitResponse jingdongRepaySubmitResponse=JingdongRepaySubmitResponse.builder().build();
        jingdongRepaySubmitResponse.setRepaymentNo(jingdongRepaySubmitRequest.getRepaymentNo());
        jingdongRepaySubmitResponse.setTradeNo(innerSerial);
        jingdongRepaySubmitResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongRepaySubmitResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        jingdongRepaySubmitResponse.setTradeAmt(jingdongRepaySubmitRequest.getRepaymentAmount());
        jingdongRepaySubmitResponse.setTradeFinishTime(DateUtil.convert2Str(DateUtil.getNewDate(), JingdongCommonConstant.DATE_TIME_FORMAT));
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            jingdongRepaySubmitResponse.setTradeStatus("PROCESSING");
        } else {
            jingdongRepaySubmitResponse.setTradeStatus("FAILURE");
            jingdongRepaySubmitResponse.setBizCode(RespJingdongSysCode.INV40011.getCode());
            jingdongRepaySubmitResponse.setBizMsg(response.getReasonMsg());
        }
        return jingdongRepaySubmitResponse;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        //幂等异常捕捉
        if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            return (JingdongRepaySubmitResponse)se.getResponse();

        }
        return super.exceptionConvert(throwable);
    }

}
