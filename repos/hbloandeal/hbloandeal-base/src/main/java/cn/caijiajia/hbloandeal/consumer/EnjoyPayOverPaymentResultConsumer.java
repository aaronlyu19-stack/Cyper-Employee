package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.cashier.common.constant.TransType;
import cn.caijiajia.cashier.common.resp.vo.TransResultMsgVo;
import cn.caijiajia.hbloandeal.service.EnjoyPayOverPaymentService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizType;
import cn.caijiajia.tradeorder.common.msg.TradeResultMsg;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EnjoyPayOverPaymentResultConsumer {

    @Autowired
    private EnjoyPayOverPaymentService enjoyPayOverPaymentService;

    @Autowired
    private DistributedLock distributedLock;

    public void dealWithDrawResult(@Payload TradeResultMsg message) {
        if (null == message) {
            log.warn("dealWithDrawResult消息体为空");
            return;
        }
        String uid = message.getUid();
        String bizSerial = message.getBizSerial();
        String lockKey = uid + bizSerial;
        //过滤非余额提现
        if (!TradeBizType.BALANCE_WITHDRAW.equals(message.getTradeBizType())) {
            return;
        }
        try {
            distributedLock.lock(lockKey);
            if (enjoyPayOverPaymentService.checkIdempotent(uid, bizSerial)) {
                enjoyPayOverPaymentService.dealTradeResult(message, null);
            } else {
                //do nothing
            }
        } catch (Exception e) {
            if (!(e instanceof CjjClientException)) {
                log.error("dealWithDrawResult error:" + JSONObject.toJSONString(message), e);
            }
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }


    /**
     * 配合paymentcore下线  cashier
     *
     * @param transResultMsgVo cashier溢缴款提现结果对象
     */
    public void dealWithDrawResultFromCashier(@Payload TransResultMsgVo transResultMsgVo) {
        if (null == transResultMsgVo) {
            log.warn("dealWithDrawResult消息体为空");
            return;
        }
        String uid = transResultMsgVo.getUid();
        String bizSerial = transResultMsgVo.getBizSerial();
        String lockKey = uid + bizSerial;
        //过滤非余额提现
        if (!TransType.BALANCE_WITHDRAW.name().equals(transResultMsgVo.getTransType())) {
            return;
        }
        try {
            distributedLock.lock(lockKey);
            if (enjoyPayOverPaymentService.checkIdempotent(uid, bizSerial)) {
                enjoyPayOverPaymentService.dealTradeResult(null, transResultMsgVo);
            } else {
                //do nothing
            }
        } catch (Exception e) {
            if (!(e instanceof CjjClientException)) {
                log.error("dealWithDrawResultFromCashier error:" + JSONObject.toJSONString(transResultMsgVo), e);
            }
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }
}
