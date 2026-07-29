package cn.caijiajia.hbloandeal.service.card.query;

import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.delegator.PaymentFeignClient;
import cn.caijiajia.payment.common.req.QueryChannelContractStatusReq;
import cn.caijiajia.payment.common.resp.QueryChannelContractStatusResp;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: 协议支付状态查询处理
 * @date:2020/2/19
 **/
@Slf4j
@Service
public class SignCardProcessor {
    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;

    public Map<String, Boolean> process(String uid, List<String> cardNoList) {
        if (CollectionUtils.isEmpty(cardNoList)) {
            return null;
        }
        Map<String, Boolean> signCardMap = Maps.newHashMap();

        Map<String, Future<QueryChannelContractStatusResp>> resultMap = Maps.newHashMap();
        for (String cardNo : cardNoList) {
            resultMap.put(cardNo, taskExecutor.submit(new SignCardProcessor.ContractStatusWorker(uid, cardNo)));
        }
        resultMap.forEach((cardNo, statusRespFuture) -> {
            try {
                if (statusRespFuture != null) {
                    QueryChannelContractStatusResp queryChannelContractStatusResp = statusRespFuture.get();
                    if (queryChannelContractStatusResp != null
                            && CollectionUtils.isNotEmpty(queryChannelContractStatusResp.getChannelSignContractStatusList())
                            && queryChannelContractStatusResp.getChannelSignContractStatusList().stream()
                            .allMatch(channelSignContractStatus -> BooleanUtils.isFalse(channelSignContractStatus.isStatus()))) {
                        signCardMap.put(cardNo, Boolean.TRUE);
                    }
                }
            } catch (Exception e) {
                // do nothing
                log.warn("查询协议支付状态异常, uid:{}", uid, e);
            }
        });
        return signCardMap;
    }

    /**
     * 处理还款结果状态工作线程
     */
    public class ContractStatusWorker implements Callable<QueryChannelContractStatusResp> {

        private String uid;

        // 超时时间（单位：秒）
        private String cardNo;

        ContractStatusWorker(String uid, String cardNo) {
            this.uid = uid;
            this.cardNo = cardNo;
        }

        @Override
        public QueryChannelContractStatusResp call() {
            CommonReqParams.newInstanceCurrentThread().applyToCurrentThread();
            return paymentFeignClient.queryChannelContractStatus(QueryChannelContractStatusReq.builder()
                    .cardNo(cardNo)
                    .uid(uid)
                    .build());
        }
    }
}
