package cn.caijiajia.channelcore.difference.aqy.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.aqy.constants.lend.LoanPurposeEnum;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.lend.AqyLendSubmitRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.lend.AqyLendSubmitResponse;
import cn.caijiajia.channelcore.difference.aqy.mapstruct.ExtendInfoReqMapping;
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
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;


@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "lendSubmit")
public class AqyLendSubmitConvert extends AqyGroovyHttpConvertor {

    @Autowired
    private IUserService userServiceImpl;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;

    @Override
    public Request convertorToRequest(Object obj) {
        AqyLendSubmitRequest aqyLendSubmitRequest = JSON
                .parseObject(obj.toString(), AqyLendSubmitRequest.class);
        long beginTime = System.currentTimeMillis();
        ValidateUtil.validate(aqyLendSubmitRequest);
        logger.info("借款提交静态验证成功,cost:{}", System.currentTimeMillis() - beginTime);
        UserInfo userInfo = userServiceImpl
                .queryByCuidAndChannel(aqyLendSubmitRequest.getUserId(), HttpReqContextLocal.getChannel());
        if (null == userInfo) {
            logger.warn("合作方userID非法:{}", aqyLendSubmitRequest.getUserId());
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), "userId参数非法");
        }
        JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userInfo.getUid());
        HttpReqContextLocal.getArgs().put("aqyLendSubmitRequest", aqyLendSubmitRequest);
        JSONObject extInfoObj = new JSONObject();
        extInfoObj.put("idNumber", aqyLendSubmitRequest.getIdNumber());
        extInfoObj.put("userMobile", aqyLendSubmitRequest.getUserMobile());
        extInfoObj.put("userName", aqyLendSubmitRequest.getUserName());
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(aqyLendSubmitRequest.getUserId());
        lendSubmitRequest.setThirdOrderNo(aqyLendSubmitRequest.getThirdOrderNo());
        lendSubmitRequest.setProductId(channelParam.getString("productId"));
        lendSubmitRequest.setAmount(aqyLendSubmitRequest.getAmount());
        lendSubmitRequest.setStage(aqyLendSubmitRequest.getStage());
        lendSubmitRequest.setTermUnit(aqyLendSubmitRequest.getTermUnit());
        lendSubmitRequest.setMobile(aqyLendSubmitRequest.getUserMobile());
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(SystemConstant.AQY_ROUTENAME,
                        aqyLendSubmitRequest.getLoanPurpose(),
                        LoanPurposeEnum.valueOf("PURPOSE" + aqyLendSubmitRequest.getLoanPurpose()).getDesc()));
        lendSubmitRequest.setBankCard(aqyLendSubmitRequest.getBankCard());
        lendSubmitRequest.setVerifyCode(aqyLendSubmitRequest.getVerifyCode());
        lendSubmitRequest.setExtInfo(extInfoObj.toJSONString());
        lendSubmitRequest.setCertificateNo(aqyLendSubmitRequest.getIdNumber());

        //线下扩展信息
        ExtendInfoReq extendInfoReq = new ExtendInfoReq();
        extendInfoReq.setExtendFaceInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendFaceInfoReq(aqyLendSubmitRequest.getFaceInfo()));
        lendSubmitRequest.setExtendInfoReq(extendInfoReq);
        return lendSubmitRequest;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            List<String> errorCodeList = Lists.newArrayList(
                    ChannelBusinessErrorEnum.BIND_CARD_NO_IMMEDIATELY_SMS.getCode(),
                    ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(),
                    ChannelBusinessErrorEnum.REPEAT_ORDER.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.LEND_NEED_FACE.getCode(),
                    ChannelBusinessErrorEnum.BIND_CARD_SIGN_ERR.getCode(),
                    ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode());
            if (errorCodeList.contains(se.getErrorCode())) {
                return AqyLendSubmitResponse.aqyLendSubmitResponseBuilder()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(se.getErrorCode())
                        .reasonMsg(se.getErrorMessage())
                        .userMobile(this.getUserMobile())
                        .build();
            } else {
                return AqyLendSubmitResponse.aqyLendSubmitResponseBuilder()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                        .reasonMsg(se.getErrorMessage())
                        .build();
            }
        }
        return AqyLendSubmitResponse.aqyLendSubmitResponseBuilder()
                .result(RespChannelCoreCode.STATUS_F.getCode())
                .reasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                .reasonMsg(throwable.getMessage())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody resp = (DefaultResponseBody) obj;
        return AqyLendSubmitResponse.aqyLendSubmitResponseBuilder()
                .result(RespChannelCoreCode.STATUS_P.getCode())
                .reasonCode(resp.getReasonCode())
                .reasonMsg(resp.getReasonMsg())
                .userMobile(this.getUserMobile())
                .build();
    }

    private String getUserMobile() {
        HttpReqContextLocal.creation();
        if (HttpReqContextLocal.getArgs().containsKey("aqyLendSubmitRequest")) {
            AqyLendSubmitRequest request = (AqyLendSubmitRequest) HttpReqContextLocal.getArgs().get("aqyLendSubmitRequest");
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), SystemConstant.AQY_ROUTENAME, request.getBankCard(), CommonConsts.PAYMENT_BIND_CARD);
            return Optional.ofNullable(bindCard).map(BindCard::getMobile).orElse(null);
        }
        return null;
    }

}
