package cn.caijiajia.channelcoreapi.api.handler.credit;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditLimitQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditLimitQueryResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.CreditQueryMapping;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 授信额度查询服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/26
 */
@Service
public class QueryCreditLimitApiHandlerImpl implements IApiHandler<CreditLimitQueryReq, CreditLimitQueryResp> {


    @Autowired
    private CreditQueryService creditQueryService;

    @Override
    public String method() {
        return Method.CREDIT_LIMIT.getMethod();
    }


    @Override
    public CreditLimitQueryResp handle(CreditLimitQueryReq creditLimitQueryReq) {
        final String cuid = creditLimitQueryReq.getCuid();
        final String applySerial = creditLimitQueryReq.getChannelCreditSerial();
        ValidateUtil.checkArgument(!StringUtils.isAllBlank(cuid, applySerial), "用户id和授信流水号不能同时为空");
        CreditLimitBO creditLimitBO = creditQueryService.queryCreditLimit(creditLimitQueryReq.getChannel(), cuid, applySerial);
        return RespUtil.createSuccessResp(CreditQueryMapping.INSTANCE.convertCreditLimitQueryResp(creditLimitBO));
    }

    @Override
    public Class<CreditLimitQueryReq> requestClass() {
        return CreditLimitQueryReq.class;
    }

}
