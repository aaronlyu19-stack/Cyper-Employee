package cn.caijiajia.channelcore.difference.tcfq.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.TcfqCardInfo;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend.TcfqLendSumitRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend.TcfqLendSumitResponse;
import cn.caijiajia.channelcore.difference.tcfq.enums.LoanPurposeEnum;
import cn.caijiajia.channelcore.difference.tcfq.mapstruct.ExtendInfoReqMapping;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.ExtendInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Optional;


@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "lendSubmit")
public class TcfqLendSubmitConvert extends TcfqGroovyHttpConvertor {

    @Autowired
    private IUserService userServiceImpl;
    @Resource
    private ICardBasicService cardBasicService;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Override
    public Request convertorToRequest(Object obj) {
        TcfqLendSumitRequest tcfqLendSumitRequest = JSONObject
                .parseObject(obj.toString(), TcfqLendSumitRequest.class);
        long beginTime = System.currentTimeMillis();
        ValidateUtil.validate(tcfqLendSumitRequest);
        logger.info("借款提交静态验证成功,cost:{}", System.currentTimeMillis() - beginTime);
        UserInfo userInfo = userServiceImpl
                .queryByCuidAndChannel(tcfqLendSumitRequest.getUserId(), HttpReqContextLocal.getChannel());
        if (null == userInfo) {
            logger.warn("合作方userID非法:{}", tcfqLendSumitRequest.getUserId());
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), "userId参数非法");
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userInfo.getUid());
        HttpReqContextLocal.getArgs().put("tcfqLendSumitRequest", tcfqLendSumitRequest);
        JSONObject extInfoObj = new JSONObject();
        extInfoObj.put("idNumber", tcfqLendSumitRequest.getIdNumber());
        extInfoObj.put("userMobile", tcfqLendSumitRequest.getUserMobile());
        extInfoObj.put("userName", tcfqLendSumitRequest.getUserName());
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(tcfqLendSumitRequest.getUserId());
        lendSubmitRequest.setThirdOrderNo(tcfqLendSumitRequest.getThirdOrderNo());
        lendSubmitRequest.setProductId(null);
        lendSubmitRequest.setAmount(tcfqLendSumitRequest.getAmount());
        lendSubmitRequest.setStage(tcfqLendSumitRequest.getStage());
        lendSubmitRequest.setTermUnit(tcfqLendSumitRequest.getTermUnit());
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(SystemConstant.TCFQ_ROUTENAME,
                        tcfqLendSumitRequest.getLoanPurpose(),
                        LoanPurposeEnum.valueOf("PURPOSE" + tcfqLendSumitRequest.getLoanPurpose()).getDesc()));
        lendSubmitRequest.setBankCard(tcfqLendSumitRequest.getBankCard());
        lendSubmitRequest.setVerifyCode(tcfqLendSumitRequest.getVerifyCode());
        lendSubmitRequest.setExtInfo(extInfoObj.toJSONString());
        lendSubmitRequest.setBankArea(tcfqLendSumitRequest.getBankArea());

        //线下扩展信息
        ExtendInfoReq extendInfoReq = new ExtendInfoReq();
        extendInfoReq.setExtendMerchantInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendMerchantInfoReq(tcfqLendSumitRequest.getMerchantInfo()));
        extendInfoReq.setExtendTrackingInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendTrackingInfoReq(tcfqLendSumitRequest.getTrackingInfo()));
        extendInfoReq.setExtendOtherInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendOtherInfoReq(tcfqLendSumitRequest.getExtendInfo()));
        extendInfoReq.setExtendDeviceInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendDeviceInfoReq(tcfqLendSumitRequest.getDeviceInfo()));
        extendInfoReq.setExtendMutualInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendMutualInfoReq(tcfqLendSumitRequest.getMutualInfo()));
        extendInfoReq.setExtendCardInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendCardInfoReq(TcfqCardInfo.builder()
                .cardNo(tcfqLendSumitRequest.getBankCard())
                .idNumber(tcfqLendSumitRequest.getIdNumber())
                .userMobile(tcfqLendSumitRequest.getUserMobile())
                .userName(tcfqLendSumitRequest.getUserName()).build()));
        lendSubmitRequest.setExtendInfoReq(extendInfoReq);
        return lendSubmitRequest;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.BIND_CARD_NO_IMMEDIATELY_SMS.getCode().equals(se.getErrorCode())) {
                return TcfqLendSumitResponse.tcfqLendSumitResponseBuilder()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(se.getErrorCode())
                        .reasonMsg(se.getErrorMessage())
                        .userMobile(this.getUserMobile())
                        .build();
            } else {
                return TcfqLendSumitResponse.tcfqLendSumitResponseBuilder()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                        .reasonMsg(se.getErrorMessage())
                        .build();
            }
        }
        return TcfqLendSumitResponse.tcfqLendSumitResponseBuilder()
                .result(RespChannelCoreCode.STATUS_F.getCode())
                .reasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                .reasonMsg(throwable.getMessage())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody resp = (DefaultResponseBody) obj;
        return TcfqLendSumitResponse.tcfqLendSumitResponseBuilder()
                .result(resp.getResult())
                .reasonCode(resp.getReasonCode())
                .reasonMsg(resp.getReasonMsg())
                .userMobile(this.getUserMobile())
                .build();
    }

    private String getUserMobile() {
        HttpReqContextLocal.creation();
        if (HttpReqContextLocal.getArgs().containsKey("tcfqLendSumitRequest")) {
            TcfqLendSumitRequest request = (TcfqLendSumitRequest) HttpReqContextLocal.getArgs().get("tcfqLendSumitRequest");
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), SystemConstant.TCFQ_ROUTENAME, request.getBankCard(), CommonConsts.PAYMENT_BIND_CARD);
            return Optional.ofNullable(bindCard).map(BindCard::getMobile).orElse(null);
        }
        return null;
    }

}
