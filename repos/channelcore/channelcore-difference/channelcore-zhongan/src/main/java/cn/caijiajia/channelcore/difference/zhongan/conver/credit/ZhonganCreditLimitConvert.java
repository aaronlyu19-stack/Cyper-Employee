package cn.caijiajia.channelcore.difference.zhongan.conver.credit;

import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganApplyResponse;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganCreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import javax.validation.Validator;
import java.util.Optional;


@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "creditLimit")
public class ZhonganCreditLimitConvert extends ZhonganGroovyHttpConvertor {
    @Autowired
    private Validator validator;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganCreditLimitRequest zhonganCreditLimitRequest = JSON.parseObject(obj.toString(), ZhonganCreditLimitRequest.class);
        ValidateUtil.validate(validator, zhonganCreditLimitRequest);
        ////埋点 traceUser
//        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
//        		MD5Util.md5Hex(Optional.ofNullable(zhonganCreditLimitRequest).map(ZhonganCreditLimitRequest::getCertiNo).orElse("")));
        return CreditLimitRequest.builder()
                .applyNo(zhonganCreditLimitRequest.getOuterCreditApplyNo())
                .userId(zhonganCreditLimitRequest.getThirdUserNo())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        CreditLimitResponse creditLimitResponse=(CreditLimitResponse)obj;
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(creditLimitResponse);
        return zhonganResponseBody;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        return super.exceptionConvert(throwable);
    }

}
