package cn.caijiajia.channelcoreapi.service.common;


import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizflow.process.domain.BfExecution;
import cn.caijiajia.bizflow.process.domain.BfExecutionExample;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfExecutionMapper;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * <pre>
 * 业务触发,回调相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/8
 */
@Slf4j
@Service("apiBizFlowService")
public class BizFlowService {

    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private BfExecutionMapper bfExecutionMapper;
    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;


    /**
     * 启动业务流程1.5
     *
     * @param bizKey bizKey
     * @param facts  facts
     * @return BizflowResp
     */
    public <T> BizflowResp<T> runBizFlowV5(String bizKey, String bizSerial, T bizData, Map<String, Object> facts) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial).andBizKeyEqualTo(bizKey);
        SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
        systemPlanExecBo.setBizSerial(bizSerial);
        systemPlanExecBo.setBizKey(bizKey);
        systemPlanExecBo.setFacts(facts);
        final BizSystemBo bizSystemBo = planBizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> bizData);
        return Optional.ofNullable(bizSystemBo).map(BizSystemBo::getBizflowResp).orElse(null);
    }

    /**
     * 业务流1.5
     * 回调callback节点
     *
     * @param bizSerial bizSerial
     * @param facts     facts
     * @return BizflowResp
     */
    public BizflowResp callBackBizFlowV2(String bizSerial, Map<String, Object> facts) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo(BizFlowStatus.PAUSED.name());
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);

        if (CollectionUtils.isNotEmpty(bfFlowInfos)) {
            final BfFlowInfo bfFlowInfo = bfFlowInfos.get(0);
            BizFlowReq<Object> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bfFlowInfo.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setFacts(facts);
            return bizFlowClient.callbackBizFlow(executeReq, null, "MERGE");
        }
        return null;
    }


    /**
     * 业务流1.5
     * 回调callback节点
     *
     * @param bizSerial 业务流 bizSerial 流水号
     * @param bizKey    业务流 bizKey
     * @param facts     业务流 facts
     * @return 业务流执行结果
     */
    public BizflowResp callBackBizFlowV2(String bizSerial, String bizKey, Map<String, Object> facts) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andBizKeyEqualTo(bizKey)
                .andExecStatusEqualTo(BizFlowStatus.PAUSED.name());
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);

        if (CollectionUtils.isEmpty(bfFlowInfos)) {
            return null;
        }
        BizFlowReq<Object> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(bizKey);
        executeReq.setBizSerial(bizSerial);
        executeReq.setFacts(facts);
        return bizFlowClient.callbackBizFlow(executeReq, null, "MERGE");
    }

    /**
     * 判断是否暂停状态
     * @param bizSerial bizSerial
     */
    public boolean checkPausedStatus(String bizSerial) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo("PAUSED");
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
        return CollectionUtils.isNotEmpty(bfFlowInfos);
    }

    /**
     * 手动置失败暂停中业务流
     *
     * @param bizSerial bizSerial
     */
    public void setErrorStatus(String bizSerial) {
        // bf_flow_info置失败
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo(BizFlowStatus.PAUSED.name());
        List<BfFlowInfo> bfFlowInfoList = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
        if (CollectionUtils.isNotEmpty(bfFlowInfoList)) {
            for (BfFlowInfo bfFlowInfo : bfFlowInfoList) {
                bfFlowInfo.setExecStatus(BizFlowStatus.ERROR.name());
                bfFlowInfoMapper.updateByPrimaryKeySelective(bfFlowInfo);
            }
        }

        // bf_execution置失败
        BfExecutionExample bfExecutionExample = new BfExecutionExample();
        bfExecutionExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andStatusEqualTo(BizFlowStatus.PAUSED.name());
        final List<BfExecution> bfExecutionList = bfExecutionMapper.selectByExample(bfExecutionExample);
        if (CollectionUtils.isNotEmpty(bfExecutionList)) {
            for (BfExecution bfExecution : bfExecutionList) {
                bfExecution.setStatus(BizFlowStatus.ERROR.name());
                bfExecutionMapper.updateByPrimaryKeySelective(bfExecution);
            }
        }
    }
}
