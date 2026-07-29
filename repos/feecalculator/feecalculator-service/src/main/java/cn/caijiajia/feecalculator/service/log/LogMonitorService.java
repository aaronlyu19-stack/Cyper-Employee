package cn.caijiajia.feecalculator.service.log;

import cn.caijiajia.feecalculator.common.bo.config.LogMonitorConfigBo;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.LogMonitorBo;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.constant.MonitorModeEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author 1+7
 * @date 2023/12/14 上午11:46
 */
@Service
@Slf4j
public class LogMonitorService {

    @Autowired
    private Configs configs;

    /**
     * 执行超时日志打印阈值
     */
    public static final int DEFAULT_CONSUME_LIMIT_LIMIT = 100;

    /**
     * 收集日志告警(字段不脱敏)
     *
     * @param logMonitorKeyEnum
     */
    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum) {
        logMonitor(logMonitorKeyEnum, logMonitorKeyEnum.getDesc(), null, null);
    }

    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext) {
        logMonitor(logMonitorKeyEnum, ext, null, null);
    }

    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext, String bank, String assetId) {
        LogMonitorBo logMonitorBo = LogMonitorBo.builder()
                .bizKey(logMonitorKeyEnum.getKey())
                .desc(logMonitorKeyEnum.getDesc())
                .ext(ext)
                .bank(bank)
                .assetId(assetId)
                .build();
        logMonitor(logMonitorBo);
    }

    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext, LoanTrialBo loanTrialBo) {
        LogMonitorBo logMonitorBo = transferLogMonitorBo(logMonitorKeyEnum, ext, loanTrialBo);
        logMonitor(logMonitorBo);
    }

    private LogMonitorBo transferLogMonitorBo(LogMonitorKeyEnum logMonitorKeyEnum, String ext, LoanTrialBo loanTrialBo) {
        return LogMonitorBo.builder()
                .bizKey(logMonitorKeyEnum.getKey())
                .uid(loanTrialBo.getUid())
                .desc(logMonitorKeyEnum.getDesc())
                .ext(ext)
                .bank(loanTrialBo.getBank())
                .assetId(loanTrialBo.getAssetId())
                .productCd(loanTrialBo.getProductCd())
                .lendTrialScene(loanTrialBo.getLendTrialScene())
                .couponType(loanTrialBo.getCoupon() == null ? null : loanTrialBo.getCoupon().getCouponTypeEnum().name())
                .build();
    }

    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, LoanTrialBo loanTrialBo) {
        logMonitor(logMonitorKeyEnum, logMonitorKeyEnum.getDesc(), loanTrialBo);
    }

    /**
     * 日志监控通用方法
     *
     * @param logMonitorKeyEnum 监控类型
     * @param logMonitorBo      详细信息
     */
    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, LogMonitorBo logMonitorBo) {
        logMonitorBo.setBizKey(logMonitorKeyEnum.getKey());
        logMonitorBo.setDesc(logMonitorKeyEnum.getDesc());
        if (StringUtils.isBlank(logMonitorBo.getExt())) {
            logMonitorBo.setExt(logMonitorKeyEnum.getDesc());
        }
        logMonitor(logMonitorBo);
    }

    /**
     * 日志监控通用方法
     *
     * @param logMonitorBo 详细信息
     */
    public void logMonitor(LogMonitorBo logMonitorBo) {
        try {
            boolean throwException = isThrowException(logMonitorBo);
            logMonitorBo.setCaller(ParameterThreadLocal.getRequester());
            logMonitorBo.setRequestId(ParameterThreadLocal.getRequestId());
            logMonitorBo.setThrowException(throwException);
            if (StringUtils.isBlank(logMonitorBo.getExt())) {
                logMonitorBo.setExt(logMonitorBo.getDesc());
            }
            MetricsLogger.logJson(logMonitorBo.getBizKey(), logMonitorBo);
        } catch (Exception e) {
            log.warn("监控日志打印失败");
        }
        if (logMonitorBo.isThrowException()) {
            throw new CjjClientException(99, logMonitorBo.getExt());
        }
    }

    private boolean isThrowException(LogMonitorBo logMonitorBo) {
        boolean throwException = false;
        LogMonitorConfigBo logMonitorConfigBo = configs.getLogMonitorConfig();
        Map<String, String> monitorModeMap = logMonitorConfigBo.getMonitorModeMap();
        if (monitorModeMap != null && monitorModeMap.containsKey(logMonitorBo.getBizKey())) {
            String monitorMode = monitorModeMap.get(logMonitorBo.getBizKey());
            if (MonitorModeEnum.CHECK.name().equals(monitorMode)) {
                throwException = true;

            }
        }
        return throwException;
    }

    /**
     * 耗时类监控日志打印
     *
     * @param logMonitorKeyEnum
     * @param productCd
     * @param startTim
     */
    public void bizflowLogMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String productCd, long startTim) {
        LogMonitorBo bizflowMonitorBo = null;
        try {
            long consumeTime = System.currentTimeMillis() - startTim;
            if (consumeTime > getConsumeTimeLimit(logMonitorKeyEnum)) {
                bizflowMonitorBo = LogMonitorBo.builder()
                        .productCd(productCd)
                        .bizKey(logMonitorKeyEnum.getKey())
                        .desc(logMonitorKeyEnum.getDesc())
                        .sparklingConsumeTime(consumeTime)
                        .build();
            }
        } catch (Exception e) {
            log.warn("耗时日志处理失败", e);
        }
        if (bizflowMonitorBo != null) {
            logMonitor(bizflowMonitorBo);
        }
    }

    /**
     * 耗时类监控日志打印
     *
     * @param logMonitorKeyEnum 监控key
     * @param loanTrialBo       借款试算参数
     * @param startTim          开始执行时间
     */

    public void bizflowLogMonitor(LogMonitorKeyEnum logMonitorKeyEnum, LoanTrialBo loanTrialBo, long startTim) {
        LogMonitorBo logMonitorBo = null;
        try {
            long consumeTime = System.currentTimeMillis() - startTim;

            int consumeTimeLimit = getConsumeTimeLimit(logMonitorKeyEnum);
            if (consumeTime > consumeTimeLimit) {
                boolean capitalLendTrial = loanTrialBo.getLendRule() != null ? loanTrialBo.getLendRule().getCapitalLendTrial() : false;
                logMonitorBo = LogMonitorBo.builder()
                        .bank(loanTrialBo.getBank())
                        .assetId(loanTrialBo.getAssetId())
                        .productCd(loanTrialBo.getProductCd())
                        .bizKey(logMonitorKeyEnum.getKey())
                        .desc(logMonitorKeyEnum.getDesc())
                        .lendTrialScene(loanTrialBo.getLendTrialScene())
                        .couponType(loanTrialBo.getCoupon() == null ? null : loanTrialBo.getCoupon().getCouponTypeEnum().name())
                        .sparklingConsumeTime(consumeTime)
                        .fundCoreTrial(capitalLendTrial)
                        .build();
            }
        } catch (Exception e) {
            log.warn("耗时日志处理失败", e);
        }
        if (logMonitorBo != null) {
            logMonitor(logMonitorBo);
        }
    }

    private int getConsumeTimeLimit(LogMonitorKeyEnum logMonitorKeyEnum) {
        Map<String, Integer> consumeTimeLimitMap = configs.getLogMonitorConfig().getConsumeTimeLimitMap();
        if (consumeTimeLimitMap == null || !consumeTimeLimitMap.containsKey(logMonitorKeyEnum.getKey())) {
            return DEFAULT_CONSUME_LIMIT_LIMIT;
        }
        return consumeTimeLimitMap.get(logMonitorKeyEnum.getKey());
    }

}
