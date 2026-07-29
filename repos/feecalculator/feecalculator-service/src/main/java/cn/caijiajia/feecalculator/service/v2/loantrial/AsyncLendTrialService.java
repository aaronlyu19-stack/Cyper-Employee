package cn.caijiajia.feecalculator.service.v2.loantrial;

import cn.caijiajia.feecalculator.common.bo.config.LendBizFlowGrayConfig;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.v2.loantrial.bizflow.LoanTrialBizFlowSparklingService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

@Slf4j
@Service
public class AsyncLendTrialService {

    @Autowired
    private LoanTrialBizFlowSparklingService loanTrialBizFlowSparklingService;


    @Async("taskExecutor")
    public void asyncLendTrialSparkling(LendBizFlowGrayConfig grayConfig, String bizSerial, LoanTrialBo loanTrialBo, LoanTrialResp target) {

        LoanTrialResp sparklingResp = loanTrialBizFlowSparklingService.runBizFlow(bizSerial, loanTrialBo).getRequestParam().getLoanTrialResp();

        try {
            check(target, sparklingResp, grayConfig);
        } catch (Exception e) {
            log.warn("sparkling响应：{},r_i:{}", JSONObject.toJSONString(sparklingResp), ParameterThreadLocal.getRequestId());
            log.warn("sparkling双写异常，bank:{},msg : 「 {} 」，r_i:{}", loanTrialBo.getBank(), e.getMessage(), ParameterThreadLocal.getRequestId());
        }

        target.getTrialStagePlans().forEach(t -> {
            TrialStagePlan trialStagePlan = sparklingResp.getTrialStagePlans().stream()
                    .filter(e1 -> t.getStageNo().equals(e1.getStageNo()))
                    .findFirst().orElseThrow(CjjClientException::new);
            try {
                check(t, trialStagePlan, grayConfig);
            } catch (Exception e) {
                log.warn("sparkling响应：{},r_i:{}", JSONObject.toJSONString(sparklingResp), ParameterThreadLocal.getRequestId());
                log.warn("sparkling双写异常，bank:{},stageNo:{},msg : 「 {} 」，r_i:{}", loanTrialBo.getBank(), trialStagePlan.getStageNo(),
                        e.getMessage(), ParameterThreadLocal.getRequestId());
            }
        });
    }

    private void check(Object codeResult, Object sparkResult, LendBizFlowGrayConfig grayConfig) {
        Field[] fields = codeResult.getClass().getDeclaredFields();
        Arrays.stream(fields).forEach(e -> {
            if (!"totalAmount".equals(e.getName()) && !"originalTotalAmount".equals(e.getName())) {
                if (e.getType().equals(Integer.class)) {
                    Field s = ReflectionUtils.findField(codeResult.getClass(), e.getName());
                    assert s != null;
                    ReflectionUtils.makeAccessible(s);
                    Integer tInteger = IntegerUtil.nullToZeroInt((Integer) ReflectionUtils.getField(s, codeResult));

                    Field t = ReflectionUtils.findField(sparkResult.getClass(), e.getName());
                    assert t != null;
                    ReflectionUtils.makeAccessible(t);
                    Integer sInteger = IntegerUtil.nullToZeroInt((Integer) ReflectionUtils.getField(t, sparkResult));

                    CjjClientPreconditions.checkArgument(Math.abs(tInteger - sInteger) <= grayConfig.getAmountDiff(),
                            getErrorMessage(e, tInteger, sInteger));
                } else if (e.getType().equals(BigDecimal.class)) {
                    Field s = ReflectionUtils.findField(codeResult.getClass(), e.getName());
                    assert s != null;
                    ReflectionUtils.makeAccessible(s);
                    BigDecimal tBigDecimal = ObjectUtils.defaultIfNull(
                            (BigDecimal) ReflectionUtils.getField(s, codeResult), BigDecimal.ZERO);


                    Field t = ReflectionUtils.findField(sparkResult.getClass(), e.getName());
                    assert t != null;
                    ReflectionUtils.makeAccessible(t);
                    BigDecimal sBigDecimal = ObjectUtils.defaultIfNull(
                            (BigDecimal) ReflectionUtils.getField(t, sparkResult), BigDecimal.ZERO);

                    assert sBigDecimal != null;
                    CjjClientPreconditions.checkArgument(grayConfig.getFeeRateDiff().compareTo(sBigDecimal.subtract(tBigDecimal).abs()) >= 0,
                            getErrorMessage(e, tBigDecimal, sBigDecimal));
                } else if (e.getType().equals(Date.class)) {
                    Field s = ReflectionUtils.findField(codeResult.getClass(), e.getName());
                    assert s != null;
                    ReflectionUtils.makeAccessible(s);
                    Date tDate = (Date) ReflectionUtils.getField(s, codeResult);

                    Field t = ReflectionUtils.findField(sparkResult.getClass(), e.getName());
                    assert t != null;
                    ReflectionUtils.makeAccessible(t);
                    Date sDate = (Date) ReflectionUtils.getField(t, sparkResult);

                    CjjClientPreconditions.checkArgument(Math.abs(DateUtil.getDaysBetween(tDate, sDate)) <= 0,
                            getErrorMessage(e, DateUtil.conver2Str(tDate), DateUtil.conver2Str(sDate)));
                }
            }
        });
    }

    private String getErrorMessage(Field e, Object target, Object result) {
        return e.getName() + "，target：" + target + "，result：" + result;
    }

}
