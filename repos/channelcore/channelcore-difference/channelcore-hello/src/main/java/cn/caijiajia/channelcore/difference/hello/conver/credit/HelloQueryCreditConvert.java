package cn.caijiajia.channelcore.difference.hello.conver.credit;

import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.credit.HelloQueryCreditRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.credit.HelloQueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * @author xun.wang
 * @description CreditApplyConvert
 * @date 2020/7/22 1:58 下午
 */
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey =  "queryCredit")
public class HelloQueryCreditConvert extends HelloGroovyHttpConvertor {

    public static final String VALIDATE_TIME="2099-01-01 00:00:00";
    public static final Map<String,Integer> creditStatus= ImmutableMap.of(RespChannelCoreCode.STATUS_S.getCode(),0,
        RespChannelCoreCode.STATUS_F.getCode(),1,
        RespChannelCoreCode.STATUS_P.getCode(),2);
    @Override
    public Request convertorToRequest(Object obj) {
        HelloQueryCreditRequest helloAccessRequest= JSONObject.parseObject(obj.toString(), HelloQueryCreditRequest.class);
        ValidateUtil.validate(helloAccessRequest);

        QueryCreditRequest qcr=new QueryCreditRequest();
        qcr.setUserId(helloAccessRequest.getOpenId());
        qcr.setApplyNo(helloAccessRequest.getCreditApplyId());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse=(QueryCreditResponse)obj;


        HelloQueryCreditResponse response=new HelloQueryCreditResponse();
        response.setResult(creditStatus.get(queryCreditResponse.getResult()));

        if(StringUtils.equals(RespChannelCoreCode.STATUS_F.getCode(),queryCreditResponse.getResult())) {
            //授信拒绝
            response.setInValidateTime(VALIDATE_TIME);
            response.setMsg(queryCreditResponse.getReasonMsg());
        }else if(StringUtils.equals(RespChannelCoreCode.STATUS_S.getCode(),queryCreditResponse.getResult())){
            //授信成功
            Map<String,Object> args=HttpReqContextLocal.getArgs();
            AccountsResp accountResp =(AccountsResp)args.get("account");
            List<Float> loanRate=queryCreditResponse.getLoanRate();
            if(CollectionUtils.isNotEmpty(loanRate)){
                BigDecimal intRate=NumberUtil.multiply(loanRate.get(0),10000);
                response.setIntRate(intRate.intValue());
            }

            response.setValidateTime(VALIDATE_TIME);
            response.setRateCode(queryCreditResponse.getLoanUnit());
            response.setCreditQuota(accountResp.getLimit());
            response.setAvailableQuota(accountResp.getAvailableLimit());
            response.setPeriod(queryCreditResponse.getLoanTerm());
        }

        return response;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        String errMsg="服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException)throwable;
            errMsg=se.getErrorMessage();
        }else if(throwable instanceof BizException){
            BizException se = (BizException)throwable;
            errMsg=se.getErrorMessage();
        }

        HelloResponseBody responseBody = HelloResponseBody.builder()
                .result(3)
                .errMsg(errMsg)
                .build();

        return responseBody;
    }
}
