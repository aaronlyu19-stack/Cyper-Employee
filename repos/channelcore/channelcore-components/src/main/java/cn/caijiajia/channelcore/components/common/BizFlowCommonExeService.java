package cn.caijiajia.channelcore.components.common;


import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfExecutionMapper;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.channelcore.components.config.CommonConfigs;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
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
@Service
public class BizFlowCommonExeService {


    @Resource
    private CommonConfigs commonConfigs;
    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;

    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    @Autowired
    private BfExecutionMapper bfExecutionMapper;


    /**
     * 启动业务流程1.5
     *
     * @param bizKey    bizKey
     * @param bizSerial bizSerial
     * @param bizData   bizData
     * @param facts     facts
     * @param <T>       泛型
     * @return BizflowResp
     */
    public <T> BizflowResp<T> runBizFlowV5(String bizKey, String bizSerial, T bizData, Map<String, Object> facts) {
        SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
        systemPlanExecBo.setBizSerial(bizSerial);
        systemPlanExecBo.setBizKey(bizKey);
        systemPlanExecBo.setFacts(facts);
        final BizSystemBo bizSystemBo = planBizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> bizData);
        return Optional.ofNullable(bizSystemBo).map(BizSystemBo::getBizflowResp).orElse(null);
    }

    /**
     * 启动业务流程1.5
     *
     * @param bizSceneEnum bizSceneEnum
     * @param bizSerial    bizSerial
     * @param bizData      bizData
     * @param facts        facts
     * @param <T>          泛型
     * @return BizflowResp
     */
    public <T> BizflowResp<T> runBizFlowV5(BizSceneEnum bizSceneEnum, String bizSerial, T bizData, Map<String, Object> facts) {
        String bizKey = getBizKey(bizSceneEnum);
        return runBizFlowV5(bizKey, bizSerial, bizData, facts);
    }

    /**
     * 获取bizKey
     *
     * @param bizSceneEnum bizSceneEnum
     * @return String
     */
    public String getBizKey(BizSceneEnum bizSceneEnum) {
        Map<String, String> channelFrontBizKeyMap = commonConfigs.getChannelFrontBizKeyMap();
        String bizKey = null;
        if (channelFrontBizKeyMap.containsKey(bizSceneEnum.name())) {
            bizKey = channelFrontBizKeyMap.get(bizSceneEnum.name());
        }
        return bizKey;
    }

    /**
     * 回调callback节点
     *
     * @param bizSerial bizSerial
     * @param facts     facts
     * @return BizflowResp
     */
    public BizflowResp callBackBizFlow(String bizSerial, Map<String, Object> facts) {
        final BizflowResp bizflowResp = this.callBackBizFlowV2(bizSerial, facts);
        if (bizflowResp != null) {
            return bizflowResp;
        }
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo("CALLBACK");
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
     * @param bizSerial bizSerial
     * @param facts     facts
     * @return BizflowResp
     */
    public BizflowResp callBackBizFlowV2(String bizSerial, Map<String, Object> facts) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo("PAUSED");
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
     * 处理bizflow异常结束但流程没结束的场景
     *
     * @param bizSerial
     */
    private void dealBizRecord(String bizSerial) {
        // TODO: 2022/10/27  处理bizflow异常结束但流程没结束的场景
    }

    /**
     * 处理bizflow异常结束但流程没结束的场景
     *
     * @param bizflowResp bizflowResp
     */
    public void dealBizFlowResp(BizflowResp bizflowResp) {
        // TODO: 2022/10/27 处理bizflow异常结束但流程没结束的场景
    }


    /**
     * rerunSystemPlanV2
     *
     * @param bizSceneEnum bizSceneEnum
     * @param lawId        lawId
     * @param b            是否忽略下次执行时间
     * @return BizSystemBo
     */
    public BizSystemBo rerunSystemPlanV2(BizSceneEnum bizSceneEnum, String lawId, boolean b) {
        String bizKey = getBizKey(bizSceneEnum);
        return planBizSystemTriggerService.rerunSystemPlanV2(bizKey, lawId, b);
    }


    /**
     * 判断是否暂停状态
     *
     * @param bizSerial bizSerial
     * @return boolean
     */
    public boolean checkPausedStatus(String bizSerial) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo("PAUSED");
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
        return CollectionUtils.isNotEmpty(bfFlowInfos);
    }
}
