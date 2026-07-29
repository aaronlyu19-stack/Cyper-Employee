package cn.caijiajia.hbloandeal.service.impl;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.hbloandeal.bo.earlysettle.EarlySettleRuleConfig;
import cn.caijiajia.hbloandeal.common.bo.LendInfoBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.lend.req.EarlySettleRuleReq;
import cn.caijiajia.hbloandeal.lend.resp.EarlySettleRuleResp;
import cn.caijiajia.hbloandeal.service.lend.LendInfoService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.ThreadPoolUtil;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.*;

/**
 * 提前结清规则
 *
 * @author cyt
 * @date 2023/6/29
 */

@Service
@Slf4j
public class EarlySettleRuleService {

    @Autowired
    private LendSchemeConfigs lendSchemeConfigs;

    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;
    @Resource
    private LendInfoService lendInfoService;

    @Resource
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private Configs configs;

    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(100);

    /**
     * 根据还款方式获取提前结清规则
     *
     * @param earlySettleRuleReq
     * @return
     */
    public EarlySettleRuleResp earlySettleRule(EarlySettleRuleReq earlySettleRuleReq) {
        EarlySettleRuleConfig earlySettleRuleConfig = lendSchemeConfigs.getEarlySettleRuleConfig();
        if (Objects.isNull(earlySettleRuleConfig) || !earlySettleRuleConfig.isOpenSwitch()) {
            return EarlySettleRuleResp.builder().build();
        }
        //调用经营计划1.5
        SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
        systemPlanExecBo.setBizSerial(UUID.randomUUID().toString());
        systemPlanExecBo.setBizKey(earlySettleRuleConfig.getBizFlowKey());
        Map<String, Object> facts = Maps.newHashMap();
        // 根据loanlifetoken获取当前流程的借款信息
        LendInfoBo lendInfo = lendInfoService.getLendInfo(earlySettleRuleReq.getLoanLifeToken());
        facts.put("uid", earlySettleRuleReq.getUid());
        facts.put("repaymentWayType", earlySettleRuleReq.getRepaymentWayType());
        facts.put("assetBank", lendInfo.getAssetBank());
        facts.put("assetId", lendInfo.getAssetId());
        facts.put("loanLifeToken", earlySettleRuleReq.getLoanLifeToken());
        // 缓存获取最近一次试算的结果信息
        LendSchemeTrailResp resp = lendV2CacheService.getLatestSchemeResp(earlySettleRuleReq.getLoanLifeToken());
        if (Objects.nonNull(resp) && 1 != configs.getOtherFeeShowStyle()) {
            // 为了在提前结清的策略里加总计算要展示的AMC费用，详见：https://wiki.caijj.net/pages/viewpage.action?pageId=388035135
            facts.put("repayPlans", resp.getRepayPlans());
            facts.put("twentyFourTrialGray", resp.getTwentyFourTrialGray());
        }
        systemPlanExecBo.setFacts(facts);
        Callable<BizSystemBo> respCallable = () -> planBizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo);
        try {
            Future<BizSystemBo> future = executorService.submit(respCallable);
            BizSystemBo bizSystemBo = future.get(earlySettleRuleConfig.getFeatureTimeOut(), TimeUnit.MILLISECONDS);
            if (null != bizSystemBo) {
                BizflowResp bizflowResp = bizSystemBo.getBizflowResp();
                log.info("提前结清规则的经营计划执行返回:loanLifeToken-{},返回-{}", earlySettleRuleReq.getLoanLifeToken(), JSON.toJSONString(bizflowResp));
                if (Objects.isNull(bizflowResp) || MapUtils.isEmpty(bizflowResp.getFacts()) || bizflowResp.getResult() == BizFlowStatus.ERROR) {
                    log.error("提前结清规则的经营计划执行返回空，bizkey:{}", earlySettleRuleConfig.getBizFlowKey());
                    return EarlySettleRuleResp.builder().build();
                }
                return JSON.parseObject(JSON.toJSONString(bizflowResp.getFacts().get("OUTPUT"), SerializerFeature.DisableCircularReferenceDetect), EarlySettleRuleResp.class);
            }
        } catch (TimeoutException e) {
            // 超时和一般异常区分处理
            log.error("提前结清规则获取超时", e);
        } catch (Exception e) {
            log.error("提前结清规则获取异常", e);
        }
        return EarlySettleRuleResp.builder().build();
    }

}
