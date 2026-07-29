package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.BizFlowKey;
import cn.caijiajia.channelcore.service.defaults.ILendHandlerService;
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
 * @date 2022/11/6 15:20
 */
@Slf4j
@Service
public class LendHandlerServiceImpl implements ILendHandlerService {

    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private DistributedLock distributedLock;

    @Override
    public DefaultResponseBody lendSubmit(LendSubmitRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        String key = "CC:BF:lendSubmit:" + request.getThirdOrderNo() + channel;
        try {
            distributedLock.lock(key);
            log.info("######借款提交:" + key);
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.CHANNEL.getCode(), HttpReqContextLocal.getChannel());
            BizflowResp<BizContext> bizFlowResp = bizFlowExeService.runBizFlow(BizFlowKey.LEND_SUBMIT_PROCESS.getBizKey(),
                    UuidUtil.randomUUID(), BizContext.builder().lendSubmitRequest(request).build(), facts);
            String seqNo = FactsUtils.getFactsString(bizFlowResp.getFacts(), "seqNo");
            HttpReqContextLocal.get().getArguments().put("seqNo", seqNo);
            if (!BizFlowStatus.SUCCESS.equals(bizFlowResp.getResult())
                    && !BizFlowStatus.CALLBACK.equals(bizFlowResp.getResult())
                    && !BizFlowStatus.PAUSED.equals(bizFlowResp.getResult())) {
                //需要特殊处理 bizflow 中执行异常
                bizFlowExeService.handleBizFlowProcessException(bizFlowResp);
                throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(), ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getMsg());
            }
            return DefaultResponseBody.builder().result(RespChannelCoreCode.STATUS_S.getCode()).reasonMsg(RespChannelCoreCode.STATUS_S.getMsg()).build();
        } catch (Exception e) {
            log.error("处理发生错误:lendSubmit:" + key, e);
            throw e;
        } finally {
            distributedLock.unlock(key);
        }

    }

    @Override
    public LendTrialResponse lendTrial(LendTrialRequest request) {
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFact.CHANNEL.getCode(), HttpReqContextLocal.getChannel());
        BizflowResp<BizContext> bizFlowResp = bizFlowExeService.runBizFlow(BizFlowKey.LEND_TRIAL_PROCESS.getBizKey(),
                UuidUtil.randomUUID(), BizContext.builder().lendTrialRequest(request).build(), facts);
        if (bizFlowResp == null || !BizFlowStatus.SUCCESS.equals(bizFlowResp.getResult())) {
            String errorMsg = ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getMsg();
            if (bizFlowResp != null) {
                errorMsg = FactsUtils.getFactsString(bizFlowResp.getFacts(), BizFact.ERROR_MSG.getCode(), ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getMsg());
            }
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getCode(), errorMsg);
        }
        HttpReqContextLocal.get().getArguments().put("serviceData", bizFlowResp.getRequestParam().getLendTrialResp());
        return bizFlowResp.getRequestParam().getLendTrialResponse();
    }

}
