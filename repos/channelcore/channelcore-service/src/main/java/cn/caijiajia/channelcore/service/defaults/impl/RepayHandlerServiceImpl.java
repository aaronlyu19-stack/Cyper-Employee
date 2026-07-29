package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.BizFlowKey;
import cn.caijiajia.channelcore.service.defaults.IRepayHandlerService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 15:33
 */
@Slf4j
@Service
public class RepayHandlerServiceImpl implements IRepayHandlerService {

    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private DistributedLock distributedLock;

    @Override
    public DefaultResponseBody repaySubmit(RepaySubmitRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        String key = "CC:BF:repaySubmit:" + request.getRepaymentId() + channel;
        try {
            distributedLock.lock(key);
            log.info("######还款提交:" + key);
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.CHANNEL.getCode(), HttpReqContextLocal.getChannel());
            BizflowResp<BizContext> bizFlowResp = bizFlowExeService.runBizFlow(BizFlowKey.REPAY_SUBMIT_PROCESS.getBizKey(),
                    UuidUtil.randomUUID(), BizContext.builder().repaySubmitRequest(request).build(), facts);
            String seqNo = FactsUtils.getFactsString(bizFlowResp.getFacts(), "seqNo");
            HttpReqContextLocal.get().getArguments().put("seqNo", seqNo);
            if (!BizFlowStatus.SUCCESS.equals(bizFlowResp.getResult())
                    && !BizFlowStatus.CALLBACK.equals(bizFlowResp.getResult())
                    && !BizFlowStatus.PAUSED.equals(bizFlowResp.getResult())) {
                //需要特殊处理 bizflow 中执行异常
                bizFlowExeService.handleBizFlowProcessException(bizFlowResp);
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getMsg());
            }
            return DefaultResponseBody.builder().result(RespChannelCoreCode.STATUS_P.getCode()).build();
        } catch (Exception e) {
            log.error("处理发生错误:repaySubmit:" + key, e);
            throw e;
        } finally {
            distributedLock.unlock(key);
        }
    }
}
