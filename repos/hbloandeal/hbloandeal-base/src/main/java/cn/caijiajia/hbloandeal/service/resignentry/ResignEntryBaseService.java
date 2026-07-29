package cn.caijiajia.hbloandeal.service.resignentry;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.req.ResignEntryHandleReq;
import cn.caijiajia.hbloandeal.common.resp.ResignEntryHandleResp;
import cn.caijiajia.hbloandeal.common.resp.ResignHandleContext;
import cn.caijiajia.hbloandeal.common.resp.h5.H5LendContext;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.util.ParameterThreadLocalUtils;
import cn.caijiajia.hbloandeal.util.ThreadPoolUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.*;

/**
 * 协议签约 重签约bizflow流程入口
 *
 * @author hh～～
 * @date 2022/6/30 1:53 PM
 */
@Service
@Slf4j
public class ResignEntryBaseService {

    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private PlanBizSystemTriggerService bizSystemTriggerService;

    private static final String RESIGN_ENTRY_BIZ_FLOW_KEY = "RESIGN_ENTRY_BIZ_FLOW_KEY";

    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(100);

    /**
     * 协议签约 重签约bizflow流程入口处理
     *
     * @param resignEntryHandleRespFuture
     * @return
     */
    public ResignEntryHandleResp resignEntryHandle(Future<ResignEntryHandleResp> resignEntryHandleRespFuture) {
        ResignEntryHandleResp resignEntryHandleResp = new ResignEntryHandleResp();
        if (Objects.isNull(resignEntryHandleRespFuture)) {
            resignEntryHandleResp.setShowEntry(false);
            return resignEntryHandleResp;
        }
        try {
            resignEntryHandleResp = resignEntryHandleRespFuture.get(configs.getResignFlowExecuteParamBo().getExecuteTimeOut(), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            resignEntryHandleResp.setShowEntry(false);
            log.warn("协议签约 重签约bizflow流程入口处理异常,{}", ParameterThreadLocal.getUid(), e);
        }
        if (Objects.isNull(resignEntryHandleResp)) {
            resignEntryHandleResp.setShowEntry(false);
        }
        log.info("重签约流程最终结果:uid:{},{}", ParameterThreadLocal.getUid(), JSON.toJSONString(resignEntryHandleResp));
        return resignEntryHandleResp;
    }

    /**
     * 异步开启获取结果
     *
     * @param resignEntryHandleReq
     * @return
     */
    public Future<ResignEntryHandleResp> exeResignEntryHandle(ResignEntryHandleReq resignEntryHandleReq) {
        try {
            final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
            return executorService.submit(() -> {
                ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
                // 开启协议签约 重签约bizflow流程 如果异常，则不展示重签约入口，因为嵌套在主流程，切记
                ResignEntryHandleResp resignEntryHandleResp = new ResignEntryHandleResp();
                BizflowResp<ResignHandleContext> bizFlowResp = runBizFlow(resignEntryHandleReq, resignEntryHandleResp);
                return JSON.parseObject(JSON.toJSONString(bizFlowResp.getRequestParam().getResignEntryHandleResp()), ResignEntryHandleResp.class);
            });
        } catch (Exception e) {
            log.warn("exeResignEntryHandle Error,{}", JSON.toJSONString(resignEntryHandleReq), e);
            return null;
        }
    }

    public ResignEntryHandleResp testExeResignEntryHandle(ResignEntryHandleReq resignEntryHandleReq) {
        try {
            // 开启协议签约 重签约bizflow流程 如果异常，则不展示重签约入口，因为嵌套在主流程，切记
            ResignEntryHandleResp resignEntryHandleResp = new ResignEntryHandleResp();
            BizflowResp<ResignHandleContext> bizFlowResp = runBizFlow(resignEntryHandleReq, resignEntryHandleResp);
            return JSON.parseObject(JSON.toJSONString(bizFlowResp.getRequestParam().getResignEntryHandleResp()), ResignEntryHandleResp.class);
        } catch (Exception e) {
            log.warn("exeResignEntryHandle Error,{}", JSON.toJSONString(resignEntryHandleReq), e);
            return null;
        }
    }


    /**
     * 无状态业务流执行
     *
     * @param req,resp
     * @return
     */
    public BizflowResp<ResignHandleContext> runBizFlow(ResignEntryHandleReq req, ResignEntryHandleResp resp) {
        BizFlowReq<ResignHandleContext> executeReq = new BizFlowReq<>();
        ResignHandleContext resignHandleContext = ResignHandleContext.builder()
                .resignEntryHandleReq(req)
                .resignEntryHandleResp(resp)
                .build();
        String bizKey = configs.getLendProcessBizFlow().get(RESIGN_ENTRY_BIZ_FLOW_KEY);
        executeReq.setBizKey(bizKey);
        executeReq.setBizSerial(UUID.randomUUID().toString());
        executeReq.setRequestParam(resignHandleContext);
        Map<String, Object> facts = Maps.newHashMap();
        facts.put("os", ParameterThreadLocal.getOs());
        executeReq.setFacts(facts);
        SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
        systemPlanExecBo.setBizSerial(executeReq.getBizSerial());
        systemPlanExecBo.setBizKey(configs.getLendProcessBizFlowV2().get(RESIGN_ENTRY_BIZ_FLOW_KEY));
        systemPlanExecBo.setFacts(executeReq.getFacts());
        BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> resignHandleContext);
        return bizSystemBo.getBizflowResp();
    }

}
