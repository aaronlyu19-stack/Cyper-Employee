package cn.caijiajia.paymentengine.service.manage;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.enums.PayBizTypeCode;
import cn.caijiajia.paymentengine.service.pay.IPayResolver;
import cn.caijiajia.paymentengine.service.resolver.*;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import lombok.Setter;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @create 2019-02-11 10:32
 */
@Component
public class PayResolverFactory {

    private static final Map<String, IPayResolver> PAYSERVICES = new HashMap<>();

    @Setter
    @Resource(name = "merchPayResolver")
    private MerchPayResolver merchPayResolver;

    @Resource(name = "balanceWithdrawResolver")
    private BalanceWithdrawResolver balanceWithdrawResolver;

    @Resource(name = "balancePayResolver")
    private BalancePayResolver balancePayResolver;

    @Resource(name = "pointPayResolver")
    private PointPayResolver pointPayResolver;

    @Resource(name = "wechatPayResolver")
    private WechatPayResolver wechatPayResolver;

    @Resource(name = "wechatRefundResolver")
    private WechatRefundResolver wechatRefundResolver;

    @Resource(name = "aliPayResolver")
    private AliPayResolver aliPayResolver;

    @Resource(name = "aliRefundResolver")
    private AliRefundResolver aliRefundResolver;

    @Resource(name = "userPayResolver")
    private UserPayResolver userPayResolver;

    @Resource(name = "corporatePayResolver")
    private CorporatePayResolver corporatePayResolver;

    @PostConstruct
    public void start() {
        PAYSERVICES.put(PayBizTypeCode.MERCH_PAY.name(), merchPayResolver);
        PAYSERVICES.put(PayBizTypeCode.BALANCE_WITHDRAW.name(), balanceWithdrawResolver);
        PAYSERVICES.put(PayBizTypeCode.BALANCE.name(), balancePayResolver);
        PAYSERVICES.put(PayBizTypeCode.POINT.name(), pointPayResolver);
        PAYSERVICES.put(PayBizTypeCode.WECHAT.name(), wechatPayResolver);
        PAYSERVICES.put(PayBizTypeCode.WECHAT_REFUND.name(), wechatRefundResolver);
        PAYSERVICES.put(PayBizTypeCode.ALIPAY.name(), aliPayResolver);
        PAYSERVICES.put(PayBizTypeCode.ALI_REFUND.name(), aliRefundResolver);
        PAYSERVICES.put(PayBizTypeCode.USER_PAY.name(), userPayResolver);
        PAYSERVICES.put(PayBizTypeCode.CORPORATE_PAY.name(), corporatePayResolver);
    }

    public IPayResolver getPayResolver(String payBizTypeCode) throws CjjServerException {
        Args.notNull(payBizTypeCode, "payBizTypeCode");
        IPayResolver resolver = PAYSERVICES.get(payBizTypeCode);
        if (resolver == null) {
            throw ExceptionUtils.innerError(String.format("意外的没有找到%s的payService实现类：", payBizTypeCode));
        }
        return resolver;
    }
}
