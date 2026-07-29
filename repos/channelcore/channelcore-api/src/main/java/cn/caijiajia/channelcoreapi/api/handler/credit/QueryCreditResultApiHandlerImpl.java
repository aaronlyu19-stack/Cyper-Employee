package cn.caijiajia.channelcoreapi.api.handler.credit;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditResultReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditResultResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.CreditQueryMapping;
import cn.caijiajia.channelcoreapi.domain.credit.CreditResultBO;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 授信结果查询服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/26
 */
@Service
public class QueryCreditResultApiHandlerImpl implements IApiHandler<CreditResultReq, CreditResultResp> {


    @Autowired
    private CreditQueryService creditQueryService;

    @Override
    public String method() {
        return Method.CREDIT_RESULT.getMethod();
    }


    @Override
    public CreditResultResp handle(CreditResultReq creditResultReq) {
        final String cuid = creditResultReq.getCuid();
        final String applySerial = creditResultReq.getChannelCreditSerial();
        ValidateUtil.checkArgument(!StringUtils.isAllBlank(cuid, applySerial), "用户id和授信流水号不能同时为空");
        final CreditResultBO creditResultBO = creditQueryService.queryCreditResult(creditResultReq.getChannel(), cuid, applySerial);
        return CreditQueryMapping.INSTANCE.convertCreditApplyResultResp(creditResultBO);
    }

    @Override
    public Class<CreditResultReq> requestClass() {
        return CreditResultReq.class;
    }

}
