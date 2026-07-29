package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.producer.HbLoanDealProducer;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.insure.common.msg.SimpleInsureMsg;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizCode;
import cn.caijiajia.tradeorder.common.msg.ExecutableTradeResultMsg;
import cn.caijiajia.tradeorder.common.msg.TradeResultMsg;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
/**
 * @author shehong
 * @date 2019/7/23
 */
@Slf4j
@Service
public class TradeOrderConsumer {

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private Configs configs;

    @Autowired
    private HbLoanDealProducer hbLoanDealProducer;

    private static final String REPAY_LOCK_KEY = ".hbloandeal.repayresult";

    private static final Integer MAX_TRANS_LOG_BIZ_TYPE_LEN = 32;

    /**
     * 更新还款日志 repay_log
     * 还款的消息不会用，所以去除了逻辑：2022-1-11修改
     * 借款订单不会记录trans_log，所以去除了逻辑：2022-1-11修改
     * 整体直接返回处理
     */
    public void dealTradeResult(@Payload TradeResultMsg message) {
    }

    /**
     * 插入父订单保险信息到trans_log_extend
     */
    public void dealExecutableTradeResult(@Payload ExecutableTradeResultMsg message) {
        if (null == message) {
            log.debug("dealExecutableTradeResult消息体为空");
            return;
        }
        String uid = message.getUid();
        String lockKey = uid + message.getSubmitTradeNo();
        try {
            distributedLock.lock(lockKey);
            if (TradeBizCode.LEND_INSURE.equals(message.getTradeBizCode())) {
                //关联父订单的保险信息
                SimpleInsureMsg simpleInsureMsg = JSONObject.parseObject(message.getTradeDigest(), SimpleInsureMsg.class);
                transLogService.insertTranslogExtend(simpleInsureMsg.getOrderNo(), JSON.toJSONString(simpleInsureMsg));
            }
        } catch (Exception e) {
            if (!(e instanceof CjjClientException)) {
                log.error("dealExecutableTradeResult error:" + JSONObject.toJSONString(message), e);
            }
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }
}
