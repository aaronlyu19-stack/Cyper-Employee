package cn.caijiajia.channelcore.difference.ppd.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendSubmitRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendSubmitResponse;
import cn.caijiajia.channelcore.difference.ppd.enums.LoanPurposeEnum;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Optional;

@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code, routeKey = "lendSubmit")
public class PPdLendSubmitConvert extends PPdGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdLendSubmitRequest ppdLendSubmitRequest = JSON.parseObject(obj.toString(), PPdLendSubmitRequest.class);
        ValidateUtil.validate(ppdLendSubmitRequest);
        return convertLendSubmitRequest(ppdLendSubmitRequest);
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof DefaultResponseBody)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        PPdLendSubmitResponse ppdLendSubmitResponse = convertLendSubmitResponse((DefaultResponseBody) obj);
        return ppdLendSubmitResponse;
    }

    private LendSubmitRequest convertLendSubmitRequest(PPdLendSubmitRequest request) {
        JSONObject extInfo = new JSONObject();
        extInfo.put("order_no", request.getOrderNo());
        extInfo.put("operation_type", request.getOperationType());
        extInfo.put("term_unit", request.getTermUnit());
        extInfo.put("loan_term", request.getLoanTerm());
        extInfo.put("loan_purpose", request.getLoanPurpose());
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(request.getOrderNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(request.getOrderNo(), HttpReqContextLocal.getChannel());
        CreditApplyRequest applyRequest = JSONObject.parseObject(userApplyLog.getApplyInfo(), CreditApplyRequest.class);
        int loanAmount = NumberUtil.multiply(Double.valueOf(request.getLoanAmount()), 100).intValue();

        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(userApply.getCuid());
        lendSubmitRequest.setThirdOrderNo(request.getLoanNo());
        lendSubmitRequest.setProductId(channelParam.getString("productId"));
        lendSubmitRequest.setAmount(loanAmount);
        lendSubmitRequest.setStage(request.getLoanTerm());
        lendSubmitRequest.setTermUnit(request.getTermUnit());
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(PPdSystemConstant.RouteName_Code,
                        request.getLoanPurpose(),
                        LoanPurposeEnum.valueOf("PURPOSE" + request.getLoanPurpose()).getDesc()));
        lendSubmitRequest.setBankCard(request.getBankCard());
        lendSubmitRequest.setExtInfo(JSON.toJSONString(extInfo));
        //贷中绑卡相关字段
        lendSubmitRequest.setVerifyCode(request.getVerifyCode());
        lendSubmitRequest.setNeedVcode(true);
        lendSubmitRequest.setName(applyRequest.getUserBaseInfoBO().getName());
        //签约手机号如果没有传递，从授信里面获取
        lendSubmitRequest.setMobile(StringUtils.isNotBlank(request.getBankMobile()) ? request.getBankMobile() : applyRequest.getUserBaseInfoBO().getMobile());
        lendSubmitRequest.setCertificateNo(applyRequest.getUserBaseInfoBO().getIdentificationNo());

        return lendSubmitRequest;
    }

    private PPdLendSubmitResponse convertLendSubmitResponse(DefaultResponseBody response) {
        return PPdLendSubmitResponse.builder().build();

    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        //捕捉到借款需要验证码异常，返回特定标识
        PPdOutDTO out = PPdOutDTO.builder().build();
        PPdLendSubmitResponse responseBody=new PPdLendSubmitResponse ();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.LEND_NEED_VCODE.getCode().equals(se.getErrorCode())) {
                logger.warn("拍拍贷借款需要验证码，终止借款提交");
                responseBody.setCodeStatus(1);
                responseBody.setBindCardFlag(1);
                out.setData(responseBody);
                return out;
            }
            if (ChannelBusinessErrorEnum.REPEAT_ORDER.getCode().equals(se.getErrorCode())) {
                out.setData(PPdLendSubmitResponse.builder().build());
                return out;
            }

        }

        return super.exceptionConvert(throwable);
    }

}
