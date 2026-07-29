package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.tradeorder.common.constant.trade.TradeStatus;
import cn.caijiajia.tradeorder.common.req.trade.TradeResultReq;
import cn.caijiajia.tradeorder.common.resp.trade.TradeResultResp;
import cn.caijiajia.tradeorder.common.resp.trade.TradeSubmitResp;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

@Service
@Slf4j
public class RepayResultStatusService {

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private Configs configs;

    /**
     * 更新还款处理结果
     *
     * @param tradeSubmitRespList 还款提交返回结果列表
     * @param tradeStatusMap      还款流水结果
     */
    public void process(final List<TradeSubmitResp> tradeSubmitRespList, final Map<String, String> tradeStatusMap) {
        // 校验超时限制
        int resultHoldTimeOut = Optional.ofNullable(configs.getEarlySettleResultHoldtime()).orElse(0);

        if (resultHoldTimeOut <= 0) {
            return;
        }

        Map<String, Future<TradeResultResp>> tradeSubmitNoResultMap = Maps.newHashMap();
        for (TradeSubmitResp tradeSubmitResp : tradeSubmitRespList) {
            Future<TradeResultResp> tradeResultRespFuture = taskExecutor.submit(new RepayResultStatusWorker(tradeSubmitResp, CommonReqParams.newInstanceCurrentThread(), resultHoldTimeOut));
            tradeSubmitNoResultMap.put(tradeSubmitResp.getSubmitTradeNo(), tradeResultRespFuture);
        }

        for (Map.Entry<String, String> tradeStatus : tradeStatusMap.entrySet()) {
            String submitTradeNo = tradeStatus.getKey();
            Future<TradeResultResp> tradeResultRespFuture = tradeSubmitNoResultMap.get(submitTradeNo);
            try {
                if (tradeResultRespFuture != null) {
                    TradeResultResp tradeResultResp = tradeResultRespFuture.get();
                    if (tradeResultResp != null) {
                        tradeStatusMap.put(submitTradeNo, tradeResultResp.getHandleStatus().toString());
                    }
                }
            } catch (Exception e) {
                // do nothing
                log.warn("查询还款结果失败, submitTradeNo:{}", submitTradeNo, e);
            }
        }
    }

    /**
     * 处理还款结果状态工作线程
     */
    public class RepayResultStatusWorker implements Callable<TradeResultResp> {

        private TradeSubmitResp tradeSubmitResp;

        private CommonReqParams commonReqParams;

        // 超时时间（单位：秒）
        private int resultHoldTimeOut;

        RepayResultStatusWorker(TradeSubmitResp tradeSubmitResp, CommonReqParams commonReqParams, int resultHoldTimeOut) {
            this.tradeSubmitResp = tradeSubmitResp;
            this.commonReqParams = commonReqParams;
            this.resultHoldTimeOut = resultHoldTimeOut;
        }

        @Override
        public TradeResultResp call() {
            commonReqParams.applyToCurrentThread();
            long startTime = System.currentTimeMillis();
            for (; ; ) {
                TradeResultResp tradeResultResp = tradeOrderFeignClient.tradeResult(TradeResultReq.builder()
                        .submitTradeNo(tradeSubmitResp.getSubmitTradeNo())
                        .build());

                if (tradeResultResp != null && (TradeStatus.FAILURE.equals(tradeResultResp.getHandleStatus())
                        || TradeStatus.PART_SUCCESS.equals(tradeResultResp.getHandleStatus())
                        || TradeStatus.SUCCESS.equals(tradeResultResp.getHandleStatus()))) {
                    return tradeResultResp;
                }

                // 超时直接返回null
                long duration = (System.currentTimeMillis() - startTime) / 1000;
                if (duration > resultHoldTimeOut) {
                    return null;
                }
            }
        }
    }
}
