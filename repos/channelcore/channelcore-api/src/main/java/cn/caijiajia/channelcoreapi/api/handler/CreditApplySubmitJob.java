package cn.caijiajia.channelcoreapi.api.handler;

import cn.caijiajia.channelcoreapi.api.job.BaseJob;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * <pre>
 * 加载授信提交中的记录发起授信
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/23
 */
@Slf4j
@JobInfo
public class CreditApplySubmitJob extends BaseJob<CreditApplyRecord> {

    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private CreditQueryService creditQueryService;


    @Override
    protected List<CreditApplyRecord> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit, String externalData) {
        return creditQueryService.getPreProcessData(shardingTotal, shardingItem, limit);
    }

    @Override
    protected String distributedLockKey(CreditApplyRecord bo) {
        return "CC:api:applySubmit:" + bo.getId();
    }

    @Override
    protected void process(CreditApplyRecord bo) {
        String bizKeyFlow = channelApiConfigs.getBizFlowKeyMapping().get(Method.CREDIT_SUBMIT.getMethod());
        CreditApplyContext creditApplyContext = new CreditApplyContext();
        creditApplyContext.setApplySerial(bo.getRequestSerial());
        creditApplyContext.setChannel(bo.getChannel());
        ParameterThreadLocal.setRequestChannel(bo.getChannel());
        bizFlowService.runBizFlowV5(bizKeyFlow, bo.getLawId(), creditApplyContext, Maps.newHashMap());
    }

}
