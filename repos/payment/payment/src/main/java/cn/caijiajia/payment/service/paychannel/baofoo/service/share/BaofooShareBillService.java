package cn.caijiajia.payment.service.paychannel.baofoo.service.share;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.dto.TransShareLog;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.dao.TransShareLogService;
import cn.caijiajia.payment.service.paychannel.baofoo.client.IBaoFooClient;
import cn.caijiajia.payment.service.paychannel.baofoo.client.IBaoFooContractClient;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooUserPayShareResultReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooUserPayShareResultResp;
import cn.caijiajia.payment.service.paychannel.baofoo.service.BaofooTransService;
import cn.caijiajia.payment.service.util.TransLogUtils;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * @author huchaofeng
 * @date 2017/8/4
 */
@Service
@Slf4j
public class BaofooShareBillService extends BaseService {
    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final int TIMEOUT = 5;
    private static final int PAGE_SIZE = 100;

    @Autowired
    private TransShareLogService transShareLogService;

    @Autowired
    private BaofooTransService baofooTransService;

    @Resource(name = "taskExecutor")
    private TaskExecutor taskExecutor;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private IBaoFooClient baoFooClient;
    @Autowired
    private IBaoFooContractClient baoFooContractClient;

    public void syncShareBillStatus(String dateStr) {
        int offSet = 0;
        List<TransShareLog> transShareLogList = transShareLogService.getTransShareLogByPageSize(ThirdPartyChannel.BAOFOOPAY.toString(), dateStr, TransResultStatus.UNKNOWN.toString(), PAGE_SIZE, offSet);
        while (CollectionUtils.isNotEmpty(transShareLogList)) {
            multipleThreadDeal(transShareLogList);
            offSet = transShareLogList.get(transShareLogList.size() - 1).getId();
            transShareLogList = transShareLogService.getTransShareLogByPageSize(ThirdPartyChannel.BAOFOOPAY.toString(), dateStr, TransResultStatus.UNKNOWN.toString(), PAGE_SIZE, offSet);
        }
    }

    private TransLog safetyQueryTransLog(TransShareLog transShareLog) {
        TransLogExample example = new TransLogExample();
        example.createCriteria().andTransSerialEqualTo(transShareLog.getTransSerial());
        List<TransLog> transLogList = transLogMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(transLogList)) {
            return transLogList.get(0);
        }
        throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_PAY_BAOFOO_SHARE_DB_NOT_FOUND, JSON.toJSONString(transShareLog));
    }

    private void multipleThreadDeal(List<TransShareLog> transShareLogList) {
        CountDownLatch latch = new CountDownLatch(transShareLogList.size());
        ConcurrentLinkedQueue<TransShareLog> queue = new ConcurrentLinkedQueue<>();
        queue.addAll(transShareLogList);
        for (int i = 0; i < transShareLogList.size(); i++) {
            taskExecutor.execute(new SyncBaofooShareBillWorker(queue, latch));
        }
        awaitLatchCountToZero(latch);
    }

    private void awaitLatchCountToZero(CountDownLatch countDownLatch) {
        try {
            countDownLatch.await(TIMEOUT, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            throw new CjjServerException(ErrorResponseConstants.BAOFOO_SYNC_SHARE_BILL_STATUS_JOB_ERROR_CODE, ErrorResponseConstants.BAOFOO_SYNC_SHARE_BILL_STATUS_JOB_ERROR_MSG, e);
        }
    }

    private final class SyncBaofooShareBillWorker implements Runnable {
        private ConcurrentLinkedQueue<TransShareLog> queue;
        private CountDownLatch latch;

        SyncBaofooShareBillWorker(ConcurrentLinkedQueue<TransShareLog> queue, CountDownLatch latch) {
            this.queue = queue;
            this.latch = latch;
        }

        @Override
        public void run() {
            TransShareLog shareLog;
            try {
                while ((shareLog = queue.poll()) != null) {
                    updateShareBillStatus(shareLog);
                }
            } catch (Exception ex) {
                log.error("SyncBaofooShareBillWorker error", ex);
            } finally {
                latch.countDown();
            }
        }

        private void updateShareBillStatus(TransShareLog shareLog) {
            try {
                TransLog transLog = safetyQueryTransLog(shareLog);
                ThirdPartyChannel thirdPartyChannel = TransLogUtils.realChannel(transLog)
                    .filter(channel -> channel == ThirdPartyChannel.BAOFOOPAY || channel == ThirdPartyChannel.BAOFOOCONTRACTPAY)
                    .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.TRANS_LOG_REAL_CHANNEL_NOT_FOUND, JSON.toJSONString(transLog)));

                BaoFooUserPayShareResultResp resp;
                BaoFooUserPayShareResultReq req = new BaoFooUserPayShareResultReq();
                assembleReq(transLog, req);
                if (thirdPartyChannel == ThirdPartyChannel.BAOFOOCONTRACTPAY) {
                    PAY_LOG.info(LogPayLoad.of("宝付协议「分账扣款查询」请求", shareLog.getMerchSerial()), shareLog.getTransSerial());
                    resp = baoFooContractClient.userPayShareResult(req);
                    PAY_LOG.info(LogPayLoad.of("宝付协议「分账扣款查询」响应", resp));
                } else {
                    PAY_LOG.info(LogPayLoad.of("宝付「分账扣款查询」请求", shareLog.getMerchSerial()), shareLog.getTransSerial());
                    resp = baoFooClient.userPayShareResult(req);
                    PAY_LOG.info(LogPayLoad.of("宝付「分账扣款查询」响应", resp));
                }
                if (resp.getStatus() == PayStatus.SUCCESS) {
                    transShareLogService.updateTransShareLog(shareLog.getTransSerial(), TransResultStatus.SUCCESS.toString(), resp);
                } else if (resp.getStatus() == PayStatus.FAILED) {
                    transShareLogService.updateTransShareLog(shareLog.getTransSerial(), TransResultStatus.FAILED.toString(), resp);
                }
            } catch (Exception e) {
                PAY_LOG.warn(e, LogPayLoad.of("宝付同步分账记录失败", shareLog.getTransSerial()));
            }
        }

        private void assembleReq(TransLog transLog, BaoFooUserPayShareResultReq req) {
            req.setBizCode(transLog.getBizCode());
            req.setBizSerial(baofooTransService.querySerialNoV2());
            req.setOriginBizSerial(transLog.getMerchSerial());
            req.setMerchantId(transLog.getMerchId());
            req.setLaunchTime(TradeUtils.nvl(transLog.getThirdPartyPayTime(), transLog.getCreatedAt()));
        }
    }

}
