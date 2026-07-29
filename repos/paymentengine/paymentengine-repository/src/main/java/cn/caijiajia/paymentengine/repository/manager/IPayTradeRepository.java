package cn.caijiajia.paymentengine.repository.manager;


import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;

/**
 * @author wuxiaoxing
 * @create 2019-01-30 15:55
 */
public interface IPayTradeRepository {

    String insert(PayTradeBo payTradeBo);

    void updateHandleStatus(String payTradeNo, PayTradeHandleStatus payTradeHandleStatus, String handleDesc, String backendBizNo, String payDigest);

    PayTradeBo getByPayTradeNoOrBizSerial(String bizSerial, String payTradeNo);

}
