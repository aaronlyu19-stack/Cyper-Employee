package cn.caijiajia.feecalculator.service.v2.loantrial.bizflow;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.BizFlowConfig;
import cn.caijiajia.feecalculator.service.BizflowGrayService;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.BizFlowKeyEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
public class LoanTrialBizFlowSparklingService {

    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    private Configs configs;
    @Autowired
    private BizflowGrayService bizflowGrayService;

    /**
     * 新建无状态业务流执行
     *
     * @param loanTrialBo
     * @return
     */
    public BizflowResp<LoanTrialContext> runBizFlow(String bizSerial, LoanTrialBo loanTrialBo) {
        LoanTrialContext loanTrialContext = LoanTrialContext.builder()
                .loanTrialBo(loanTrialBo)
                .build();

        BizflowResp<LoanTrialContext> bizflowResp;
        BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.LEND_TRIAL_HEAVY_ASSETS_SPARKLING;
        if (bizflowGrayService.isGrayUid(loanTrialBo.getUid(), bizFlowKeyEnum)) {
            bizflowResp = bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), bizSerial, () -> loanTrialContext);
        } else {
            BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.LEND_TRIAL_SPARKLING);
            BizFlowReq<LoanTrialContext> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bizFlowConfig.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setRequestParam(loanTrialContext);
            log.info("lendTrialSparkling:bizSerial:{}", bizSerial);
            bizflowResp = bizFlowStatelessClient.runBizFlow(executeReq);
        }
        try {
            checkSparklingResp(loanTrialBo, bizflowResp.getRequestParam().getLoanTrialResp().getTrialStagePlans());
        } catch (Exception e) {
            log.warn("sparkling响应：{},r_i:{}", JSONObject.toJSONString(bizflowResp.getRequestParam().getLoanTrialResp()),
                    ParameterThreadLocal.getRequestId());
            log.warn("sparkling响应结果异常，msg : 「 {} 」，r_i:{}", e.getMessage(), ParameterThreadLocal.getRequestId());
        }

        return bizflowResp;
    }

    private void checkSparklingResp(LoanTrialBo loanTrialBo, List<TrialStagePlan> result) {
        result.forEach(stagePlan -> {
            Field[] fields = stagePlan.getClass().getDeclaredFields();
            Arrays.stream(fields).forEach(e -> {
                if (e.getType().equals(Integer.class)) {
                    Field s = ReflectionUtils.findField(stagePlan.getClass(), e.getName());
                    assert s != null;
                    ReflectionUtils.makeAccessible(s);
                    int sInteger = IntegerUtil.nullToZeroInt((Integer) ReflectionUtils.getField(s, stagePlan));
                    CjjClientPreconditions.checkArgument(sInteger >= 0, String.format("%s 计算结果为负，val: %s", e.getName(), sInteger));
                } else if (e.getType().equals(BigDecimal.class)) {
                    Field t = ReflectionUtils.findField(stagePlan.getClass(), e.getName());
                    assert t != null;
                    ReflectionUtils.makeAccessible(t);
                    BigDecimal tBigDecimal = (BigDecimal) ReflectionUtils.getField(t, stagePlan);
                    CjjClientPreconditions.checkArgument(BigDecimal.ZERO.compareTo(tBigDecimal) <= 0,
                            String.format("%s 计算结果为负，val: %s", e.getName(), tBigDecimal));
                } else if (e.getType().equals(Date.class)) {
                    Field t = ReflectionUtils.findField(stagePlan.getClass(), e.getName());
                    assert t != null;
                    ReflectionUtils.makeAccessible(t);
                    Date tDate = (Date) ReflectionUtils.getField(t, stagePlan);
                    assert tDate != null;
                    CjjClientPreconditions.checkArgument(tDate.after(loanTrialBo.getLendDate()),
                            String.format("%s Sparkling日期计算异常，val: %s", e.getName(), tDate));
                }
            });
        });

    }
}
