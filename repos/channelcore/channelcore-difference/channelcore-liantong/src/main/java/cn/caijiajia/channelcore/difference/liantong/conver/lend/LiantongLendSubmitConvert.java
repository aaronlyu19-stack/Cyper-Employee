package cn.caijiajia.channelcore.difference.liantong.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend.LiantongLendSubmitRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend.LiantongLendSubmitResponse;
import cn.caijiajia.channelcore.difference.liantong.enums.LiantongLoanPurposeEnum;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.Optional;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "lendSubmit")
public class LiantongLendSubmitConvert extends LiantongGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;

    private static final String CONTEXT_LOANNO = "LendSubmitConvert-loanNo";

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongLendSubmitRequest liantongLendSumit = JSON
                .parseObject(obj.toString(), LiantongLendSubmitRequest.class);
        ValidateUtil.validate(liantongLendSumit);
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(liantongLendSumit.getCreditNo(), channel);
        if (ua == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));
        /////渠道方要求幂等
        LendOrder lendOrder = lendBasicService
                .queryBySerialAndChannel(liantongLendSumit.getLoanNo(), channel);
        if (lendOrder != null) {
            String loanStatus = lendOrder.getLoanStatus();
            LiantongLendSubmitResponse response = new LiantongLendSubmitResponse();
            do {
                if (!(loanStatus.equals("PROCESSING") || loanStatus.equals("LEND_SUCCESS") ||
                        loanStatus.equals("LEND_FAIL") || loanStatus.equals("SUBMIT_FAIL")))
                    break;
                String status = "";
                String resultMsg = "";
                String loanTime = "";
                if (loanStatus.equals("PROCESSING")) {
                    status = "M";
                    resultMsg = "借款处理中";
                    loanTime = DateUtil.format(lendOrder.getUpdatedAt(), "yyyyMMddHHmmss");
                } else if (loanStatus.equals("LEND_SUCCESS")) {
                    status = "S";
                    resultMsg = "借款成功";
                    loanTime = DateUtil.format(lendOrder.getLendDate(), "yyyyMMddHHmmss");
                } else {
                    status = "F";
                    resultMsg = "借款失败";
                    loanTime = DateUtil.format(lendOrder.getUpdatedAt(), "yyyyMMddHHmmss");
                }
                LiantongLendSubmitResponse.LiantongLendSubmitResponseBuilder builder
                        = LiantongLendSubmitResponse.builder();
                builder.loanNo(liantongLendSumit.getLoanNo()).hzfLoanNo(lendOrder.getOrderNo())
                        .fundCode(null).status(status).loanTime(loanTime).resultMsg(resultMsg)
                        .resultCode(null);
                response = builder.build();
            } while (false);
            throw new TerminationException(response);
        }
        JSONObject extInfoObj = new JSONObject();
        extInfoObj.put("mobile", liantongLendSumit.getMobile());
        extInfoObj.put("channel", liantongLendSumit.getChannel());
        extInfoObj.put("vouchersId", liantongLendSumit.getVouchersId());
        HttpReqContextLocal.get().getArguments().put(CONTEXT_LOANNO, liantongLendSumit.getLoanNo());
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(ua.getCuid());
        lendSubmitRequest.setThirdOrderNo(liantongLendSumit.getLoanNo());
        lendSubmitRequest.setProductId(channelParam.getString("productId"));
        lendSubmitRequest.setAmount(Integer.valueOf(liantongLendSumit.getLoanAmount().trim()) * 100);
        lendSubmitRequest.setStage(Integer.valueOf(liantongLendSumit.getTotalInstallmentNo().trim()));
        lendSubmitRequest.setTermUnit(2);
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(LiantongSystemConstant.RouteName_Code,
                        liantongLendSumit.getLoanPurpose(),
                        LiantongLoanPurposeEnum.valueOf("CODE_" + liantongLendSumit.getLoanPurpose()).getDesc()));
        lendSubmitRequest.setBankCard(liantongLendSumit.getDebitCardInfo().getBankCard());
        lendSubmitRequest.setExtInfo(extInfoObj.toJSONString());
        return lendSubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        String orderNo = (String) HttpReqContextLocal.getArgs().get("serviceData");
        String loanNo = (String) HttpReqContextLocal.getArgs().get(CONTEXT_LOANNO);
        LiantongLendSubmitResponse.LiantongLendSubmitResponseBuilder builder
                = LiantongLendSubmitResponse.builder();
        builder.loanNo(loanNo).hzfLoanNo(orderNo)
                .fundCode(null).status("M").resultMsg("借款处理中")
                .resultCode(null);
        return builder.build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (se.getErrorCode().equals(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode())) {
                return LiantongOutDTO.failure(null, RespLiantongSysCode.FAIL.getCode(), "‘授信流水号’参数非法");
            }
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            return LiantongOutDTO.success(JSON.toJSONString(se.getResponse()
            ));
        }
        return super.exceptionConvert(throwable);
    }
}
