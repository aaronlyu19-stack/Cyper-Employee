package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.debitaccountengine.common.bo.QrCodeTransNotice;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayQrCodeService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EnjoyPayQrCodeResultConsumer {

    @Autowired
    private EnjoyPayQrCodeService qrCodeService;

    @Autowired
    private DistributedLock distributedLock;

    public void dealQrCodePayResult(@Payload QrCodeTransNotice transNotice) {
        if (null == transNotice) {
            log.warn("dealQrCodePayResult消息体为空");
            return;
        }
        String lockKey = transNotice.getTradeSeqNo();

        try {
            distributedLock.lock(lockKey);
            if(qrCodeService.checkIdempotent(lockKey)){
                qrCodeService.dealPayResult(transNotice);
            }else {
                //do nothing
            }
        } catch (Exception e) {
            if (!(e instanceof CjjClientException)) {
                log.error("dealQrCodePayResult error:" + JSONObject.toJSONString(transNotice), e);
            }
            throw e;
        }finally {
            distributedLock.unlock(lockKey);
        }
    }
}
