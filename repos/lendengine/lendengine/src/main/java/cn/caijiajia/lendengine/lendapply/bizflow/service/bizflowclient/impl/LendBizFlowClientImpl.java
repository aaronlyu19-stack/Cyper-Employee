package cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.impl;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.BizFlowFactory;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
@Slf4j
@Service
public class LendBizFlowClientImpl implements ILendBizFlowClient {

    private static final String UID_KEY = "uid";

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    private Configs configs;

    /**
     * 业务流工厂
     */
    @Autowired
    @Qualifier("dbBizFlowFactory")
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    /**
     * 新建业务流程并拉起执行
     * 使用重复的业务流号时，如果前面的业务流处于PAUSED会重试拉起，如果处于RUNNING会抛送异常，否则返回上一次的结果
     */
    @Override
    public <T> BizflowResp<T> simpleRun(BizFlowKeyEnum bizFlowKeyEnum, String uid, String bizSerial, T context) {
        return simpleRun(bizFlowKeyEnum, uid, bizSerial, context, Maps.newHashMap());
    }

    /**
     * 新建业务流程并拉起执行
     * 使用重复的业务流号时，如果前面的业务流处于PAUSED会重试拉起，如果处于RUNNING会抛送异常，否则返回上一次的结果
     */
    @Override
    public <T> BizflowResp<T> simpleRun(BizFlowKeyEnum bizFlowKeyEnum, String uid, String bizSerial, T context, Map<String, Object> facts) {
        BizFlowReq<T> bizFlowReq = new BizFlowReq<>();
        facts = facts != null ? facts : Maps.newHashMap();
        facts.put(UID_KEY, uid);
        // bizflow key 转换为 1.5的key
        bizFlowReq.setBizKey(getBizKeyNew(bizFlowKeyEnum.getBizKey()));
        bizFlowReq.setBizSerial(bizSerial);
        bizFlowReq.setFacts(facts);
        bizFlowReq.setRequestParam(context);
        return runBizFlow(bizFlowReq);
    }

    /**
     * 恢复执行指定的bizFlow流程
     */
    @Override
    public <T> BizflowResp<T> resumeRun(BizFlowKeyEnum bizFlowKeyEnum, String bizSerial, Map<String, Object> facts) {
        BizFlowReq bizFlowReq = bizFlowFactory.resumeBizFlowReq(bizSerial);
        bizFlowReq.setFacts(facts);
        bizFlowReq.setRequestParam(null);
        BizflowResp<?> bizflowResp = bizFlowClient.queryBizFlow(bizFlowReq.getBizKey(), bizFlowReq.getBizSerial());
        if (bizflowResp.getResult() == BizFlowStatus.SUCCESS || bizflowResp.getResult() == BizFlowStatus.ERROR) {
            LELog.info(log, () -> LogPayLoad.of("bizflow已经终态，无需拉起", bizSerial));
            return (BizflowResp<T>) bizflowResp;
        }
        if (bizflowResp.getResult() != BizFlowStatus.PAUSED) {
            LELog.warn(log, null, () -> LogPayLoad.of("bizflow不在暂停中状态，无法拉起", bizSerial));
            throw ExceptionUtils.newClientException(ErrorRspCode.BIZ_FLOW_CALL_BACK_EXCEPTION);
        }
        return bizFlowClient.callbackBizFlow(bizFlowReq, null, "MERGE");
    }

    /**
     * 新建业务流程并拉起执行
     */
    @Override
    public <T> BizflowResp<T> simpleRunStateless(BizFlowKeyEnum bizFlowKeyEnum, String bizSerial, T context, Map<String, Object> facts) {
        BizFlowReq<T> bizFlowReq = new BizFlowReq<>();
        facts = facts != null ? facts : Maps.newHashMap();
        // 获取 bizflow1.5 的key
        bizFlowReq.setBizKey(getBizKeyNew(bizFlowKeyEnum.getBizKey()));
        bizFlowReq.setBizSerial(bizSerial);
        bizFlowReq.setFacts(facts);
        bizFlowReq.setRequestParam(context);
        bizFlowReq.setIgnoreNextHandleTime(true);
        return runStatelessBizFlow(bizFlowReq);
    }

    @SuppressWarnings("unchecked")
    private <T> BizflowResp<T> runBizFlow(BizFlowReq<T> bizFlowReq) {
        Map<String, Object> facts = bizFlowReq.getFacts();
        if (facts == null) {
            facts = new HashMap<>();
            bizFlowReq.setFacts(facts);
        }
        SystemPlanExecBo systemPlanExecBo = getSystemPlanExecBo(bizFlowReq);
        BizSystemBo bizSystemBo = planBizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, bizFlowReq::getRequestParam);
        return bizSystemBo.getBizflowResp();
    }

    @Override
    public <T> BizflowResp<T> runStatelessBizFlow(BizFlowReq<T> bizFlowReq) {
        return runBizFlow(bizFlowReq);
    }

    public static <T> SystemPlanExecBo getSystemPlanExecBo(BizFlowReq<T> bizFlowReq) {
        return SystemPlanExecBo.builder().bizSerial(bizFlowReq.getBizSerial())
                .facts(bizFlowReq.getFacts())
                .bizVersion(bizFlowReq.getVersionNo())
                .bizKey(bizFlowReq.getBizKey()).build();
    }

    /**
     * 获取 bizflow 1.5 的key
     * @param bizKey        原bizflow key
     * @return  bizflow 1.5 的key
     */
    private String getBizKeyNew(String bizKey) {
        Map<String, String> lendProcessBizFlow = configs.getLendProcessBizFlow();
        return lendProcessBizFlow.get(bizKey);
    }
}
