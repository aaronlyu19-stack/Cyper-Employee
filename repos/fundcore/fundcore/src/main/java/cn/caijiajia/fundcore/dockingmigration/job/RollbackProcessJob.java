package cn.caijiajia.fundcore.dockingmigration.job;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfExecution;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.dockingmigration.bo.RollbackProcessContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * 1.5业务流操作回退，注意只能在同一个流程中回退，不允许夸流程回退
 * <p>
 * Created by huangshimin on 7/27/23.
 */
@Slf4j
@JobInfo
public class RollbackProcessJob extends JobExecutor {

    private static final String NODE_TYPE = "FLOW";

    private static final List<String> PAUSED_EXEC_STATUS = Lists.newArrayList(BizFlowStatus.INIT.name(), BizFlowStatus.PAUSED.name());

    @Autowired
    private BfFlowService bfFlowService;

    @Override
    public JobResult execute(String externalData) {
        try {
            RollbackProcessContext context = JSONObject.toJavaObject(JSONObject.parseObject(externalData), RollbackProcessContext.class);
            DbKeyThreadlocalStore.setBankThreadLocal(context.getBank());

            for (Map.Entry<String, List<String>> stringListEntry : context.getBizKeySerialMap().entrySet()) {
                String bizKey = stringListEntry.getKey();
                List<String> bizSerial = stringListEntry.getValue();
                // 如果传入的nodeKey不为空，则处理回退的逻辑
                if (StringUtils.isNotBlank(context.getNodeKey())) {
                    rollBackProcess(bizKey, bizSerial, context.getNodeKey());
                } else {
                    updateFlowStatus(bizKey, bizSerial, context.getExecStatus());
                }
            }

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

    }

    private void updateFlowStatus(String bizKey, List<String> bizSerial, String execStatus) {
        BfFlowInfo updateBfFlowInfo = new BfFlowInfo();
        updateBfFlowInfo.setExecStatus(execStatus);

        BfExecution updateExecution = new BfExecution();
        updateExecution.setStatus(execStatus);

        bfFlowService.updateFlowStatus(bizKey, bizSerial, updateBfFlowInfo, updateExecution);
    }

    private void rollBackProcess(String bizKey, List<String> bizSerialList, String nodeKey) {
        for (String bizSerial : bizSerialList) {
            BfExecution bfExecution = bfFlowService.queryBfExecutionByBizKeyAndSerial(bizKey, bizSerial);
            BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(bizSerial, null);
            if (bfExecution == null || bfFlowInfo == null) {
                log.info("未找到业务流, bizKey = {}, bizSerial = {}", bizKey, bizSerial);
                continue;
            }
            JSONObject nodeJson = JSONObject.parseObject(bfExecution.getNode());
            JSONObject processNode = JSONObject.parseObject(nodeJson.getString("value"));
            processNode.put("end", false);
            processNode.put("nodeType", NODE_TYPE);
            processNode.put("nodeKey", nodeKey);

            nodeJson.put("value", JSONObject.toJSONString(processNode));

            bfExecution.setNode(JSONObject.toJSONString(nodeJson));
            bfFlowService.updateBfExecutionById(bfExecution);
            // 主业务流不是暂停状态就无需修复
            if (!PAUSED_EXEC_STATUS.contains(bfFlowInfo.getExecStatus())) {
                BfFlowInfo updateBfFlowInfo = new BfFlowInfo();
                updateBfFlowInfo.setId(bfFlowInfo.getId());
                updateBfFlowInfo.setExecStatus(BizFlowStatus.PAUSED.name());
                bfFlowService.updateBfFlowInfoById(updateBfFlowInfo);
            }
        }
    }
}
