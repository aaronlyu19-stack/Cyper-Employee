package cn.caijiajia.lendengine.lendapply.service.route.decision;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.decision.constants.BizDecisionConstants;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.GeneralStrategyService;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IGeneralStrategyParamReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants.BizDecisionGeneralEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.*;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

import static cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.builder.GeneralStrategyBuilder.buildGeneralStrategyBizFlowReq;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BizDecisionGeneralPerformer {

    @Autowired
    private LendPropertyValidator validator;

    @Autowired
    private GeneralStrategyService generalStrategyService;

    @Autowired
    private ILendBizFlowClient lendBizFlowClient;

    @Autowired
    private ConfigFunctions configFunctions;

    /**
     * 启动通用业务决策
     *
     * @param req       请求参数
     * @param <T>       请求参数类型
     * @return  决策结果
     */
    public <T extends IGeneralStrategyParamReq> GeneralStrategyResp launch(GeneralStrategyReq<T> req) {
        validator.validate(req);
        GeneralStrategyBizFlowReq<T> bizFlowReq = buildGeneralStrategyBizFlowReq(req);
        Map<String, String> inputParam = generalStrategyService.fetchFactsForInput(bizFlowReq, req.getElementReqList());
        specialHandle(bizFlowReq, req, inputParam);
        bizFlowReq.getFacts().putAll(inputParam);
        validator.validate(bizFlowReq);
        BizflowResp<GeneralStrategyBizFlowContext> bizFlowResp = runBizFlow(bizFlowReq);
        GeneralStrategyResp resp = resolveGeneralStrategyResp(req, bizFlowReq, bizFlowResp);
        LELog.info(log, () -> LogPayLoad.of("通用业务决策「" + req.getBizDecisionGeneralEnum().getCaption() + "」执行结果", resp));
        return resp;
    }

    /**
     * 启动通用业务决策
     *
     * @param req       请求参数
     * @param facts     上下文
     * @param <T>       请求参数类型
     * @return  决策结果
     */
    public <T extends IGeneralStrategyParamReq> GeneralStrategyResp launch(GeneralStrategyReq<T> req, Map<String, Object> facts) {
        validator.validate(req);
        facts.remove(BizDecisionConstants.OUTPUT);
        GeneralStrategyBizFlowReq<T> bizFlowReq = buildGeneralStrategyBizFlowReq(req);
        bizFlowReq.setFacts(facts);
        Map<String, String> inputParam = generalStrategyService.fetchFactsForInput(bizFlowReq, req.getElementReqList());
        bizFlowReq.getFacts().putAll(inputParam);
        validator.validate(bizFlowReq);
        BizflowResp<GeneralStrategyBizFlowContext> bizFlowResp = runBizFlow(bizFlowReq);
        GeneralStrategyResp resp = resolveGeneralStrategyResp(req, bizFlowReq, bizFlowResp);
        LELog.info(log, () -> LogPayLoad.of("通用业务决策「" + req.getBizDecisionGeneralEnum().getCaption() + "」执行结果", resp));
        return resp;
    }

    private <T extends IGeneralStrategyParamReq> void specialHandle(GeneralStrategyBizFlowReq<T> bizFlowReq, GeneralStrategyReq<T> req, Map<String, String> inputParam) {
        if (!BizDecisionGeneralEnum.isHoldFuseAutoMatic(req.getBizDecisionGeneralEnum())) {
            return;
        }
        Map<String, Object> inputFacts = Maps.newHashMap();
        for (Object value : inputParam.values()) {
            inputFacts.putAll(JSONObject.parseObject(value.toString(), Map.class));
        }
        inputParam.clear();
        bizFlowReq.getFacts().putAll(inputFacts);
    }


    private <T extends IGeneralStrategyParamReq> GeneralStrategyResp resolveGeneralStrategyResp(GeneralStrategyReq<T> req, GeneralStrategyBizFlowReq<T> bizFlowReq, BizflowResp<GeneralStrategyBizFlowContext> bizFlowResp) {
        GeneralStrategyResp resp = new GeneralStrategyResp();
        resp.setTime(resolveTime(bizFlowResp.getRequestParam()));
        if (BizFlowStatus.SUCCESS != bizFlowResp.getResult()) {
            LELog.warn(log, null, () -> LogPayLoad.of("通用决策规则「" + req.getBizDecisionGeneralEnum().getCaption() + "」执行失败", bizFlowResp));
            resp.setParamRespMap(Maps.newHashMap());
            return resp;
        }
        Map<String, Object> paramResp = generalStrategyService.separateFactsForOutput(bizFlowResp.getFacts(), req.getElementRespList(), req.getBizDecisionGeneralEnum());
        resp.setParamRespMap(paramResp);
        return resp;
    }

    public <T> BizflowResp<GeneralStrategyBizFlowContext> runBizFlow(GeneralStrategyBizFlowReq<T> req) {
        req.getFacts().put("leSpStrategyKey", configFunctions.safetyFetchGeneralSpStrategyKey(req.getGeneralStrategyReq().getBizDecisionGeneralEnum()));
        return lendBizFlowClient.simpleRunStateless(BizFlowKeyEnum.GENERAL_DECISION, req.getBizSerial(), req.getBizFlowContext(), req.getFacts());
    }

    private GeneralStrategyResp.Time resolveTime(GeneralStrategyBizFlowContext requestParam) {
        GeneralStrategyResp.Time time = new GeneralStrategyResp.Time();
        GeneralStrategyBizFlowTime bizFlowTime = requestParam.fetchTime();
        time.setLaunchTime(bizFlowTime.getLaunchTime());
        time.setStrategyStartTime(bizFlowTime.getStrategyStartTime());
        time.setStrategyEndTime(bizFlowTime.getStrategyEndTime());
        time.setFinishTime(LocalDateTime.now());
        return time;
    }
}
