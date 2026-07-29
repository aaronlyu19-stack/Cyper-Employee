package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceHandler;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.BfLendApplyFlowSelector;
import cn.caijiajia.lendengine.service.job.bo.LendApplyCommitInputForManualRebuildOrder;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * 适用场景：lendengine放款失败，但是实际放款成功。根据重建订单场景模拟重新发起放款交易，以将订单补全。
 *
 * @author limingliang
 */
@Slf4j
@JobInfo(jobName = "manualRebuildOrderJob")
public class ManualRebuildOrderJob extends JobExecutor {

    @Autowired
    private LendPropertyValidator lendPropertyValidator;

    @Autowired
    private ILendBizFlowClient lendBizFlowClient;

    @Autowired
    private LendApplyEntranceHandler lendApplyEntranceHandler;

    @Override
    public JobResult execute(String externalData) {
        LendApplyCommitInputForManualRebuildOrder input = JSON.parseObject(externalData, LendApplyCommitInputForManualRebuildOrder.class);
        doCommit(input);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    private void doCommit(LendApplyCommitInputForManualRebuildOrder input) {
        lendApplyEntranceHandler.arrangeLendApplyCommitInput(input);

        LendApplyCommitContext context = LendApplyEntranceBuilder.buildLendApplyCommitContext(input);
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        lendApplyBo.setParentBizSerial(input.getParentBizSerial());
        lendApplyBo.fetchTime().setApplyTime(input.getOriginApplyTime());
        lendApplyBo.fetchLendRecordDataBo().fetchDockingResult().setBizDate(input.getDockingLendDate());
        lendApplyBo.setPollingHold(Boolean.TRUE);
        lendApplyBo.setManualRebuildOrder(Boolean.TRUE);

        lendPropertyValidator.validate(context);
        BizFlowKeyEnum bizFlowKey = BfLendApplyFlowSelector.selectBizFlowEntranceKey(input.getBfLendApplyFlowEntranceEnum());
        lendBizFlowClient.simpleRun(bizFlowKey, input.getUid(), input.getBizSerial(), context, buildFactsForManualRebuildOrder());
    }

    private Map<String, Object> buildFactsForManualRebuildOrder() {
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFlowFactEnum.MANUAL_REBUILD_ORDER_DANGEROUS.getKey(), Boolean.TRUE);
        return facts;
    }
}
