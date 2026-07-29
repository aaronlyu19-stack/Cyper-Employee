package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.debitaccountengine.common.bo.QrCodePwdNotice;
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
public class EnjoyPayQrCodePwdConsumer {

    @Autowired
    private EnjoyPayQrCodeService qrCodeService;

    @Autowired
    private DistributedLock distributedLock;

    public void dealTradePassWordResult(@Payload QrCodePwdNotice qrCodePwdNotice) {
        if (null == qrCodePwdNotice) {
            log.warn("dealTradePassWordResult消息体为空");
            return;
        }
        String lockKey = "PWD-" + qrCodePwdNotice.getTradeSeqNo();

        try {
            distributedLock.lock(lockKey);
            if(qrCodeService.checkIdempotentForPwd(lockKey)){
                qrCodeService.dealPwdDisPlayResult(qrCodePwdNotice);
            }else {
                //do nothing
            }
        } catch (Exception e) {
            if (!(e instanceof CjjClientException)) {
                log.error("dealTradePassWordResult error:" + JSONObject.toJSONString(qrCodePwdNotice), e);
            }
            throw e;
        }finally {
            distributedLock.unlock(lockKey);
        }
    }

}
