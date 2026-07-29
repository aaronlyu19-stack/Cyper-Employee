package cn.caijiajia.paymentengine.service.pay;


import cn.caijiajia.paymentengine.domain.bo.pay.CloseTradeRequstBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayInput;
import cn.caijiajia.paymentengine.domain.bo.pay.PayResultInput;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeOutput;

/**
 * @author wuxiaoxing
 * @create 2019-01-31 14:39
 */
public interface IPayService {

    PayTradeOutput payResult(PayResultInput payResultInput);

    PayTradeOutput submit(PayInput payInput);

    /**
     * 交易关闭通知
     */
    void closeTradeNotify(CloseTradeRequstBo closeTradeRequstBo);

}
