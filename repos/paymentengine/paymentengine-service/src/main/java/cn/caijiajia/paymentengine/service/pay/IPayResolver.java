package cn.caijiajia.paymentengine.service.pay;


import cn.caijiajia.paymentengine.domain.bo.pay.*;

/**
 * @author wuxiaoxing
 * @create 2019-02-12 09:32
 */
public interface IPayResolver {

    PayTradeOutput submit(PayInput payInput);

    PayResultBo pay(PayParams payParams);

    PayTradeOutput dealPayResult(PayResultBo payResultBo);

    PayResultBo getPayResult(PayTradeBo payTradeBo);

    String genPayTradeNo(PayInput payInput);
}
