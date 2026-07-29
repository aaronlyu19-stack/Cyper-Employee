package cn.caijiajia.feecalculator.service.log;

import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.LogMonitorBo;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 *
 * 不建议继续使用，后续用LogMonitorService中同名方法代替，
 * 新方法可通过confPlus统一控制问题场景处理方式（打印监控日志 or 强校验抛异常）2023-12-14
 *
 * @author yinjiaqi
 * @Date 2020/11/2 17:05
 */
@Slf4j
@Deprecated
public class LogMonitorUtils {

    /**
     * 收集日志告警(字段不脱敏)
     * @param logMonitorKeyEnum
     */
    public static void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum) {
        logMonitor(logMonitorKeyEnum, logMonitorKeyEnum.getDesc(), null, null);
    }

    public static void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext) {
        logMonitor(logMonitorKeyEnum, ext, null, null);
    }

    public static void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext, String bank, String assetId) {
        LogMonitorBo logMonitorBo = LogMonitorBo.builder()
                .bizKey(logMonitorKeyEnum.getKey())
                .desc(logMonitorKeyEnum.getDesc())
                .ext(ext)
                .bank(bank)
                .assetId(assetId)
                .build();
        logMonitor(logMonitorBo);
    }

    public static void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext, LoanTrialBo loanTrialBo) {
        LogMonitorBo logMonitorBo = transferLogMonitorBo(logMonitorKeyEnum, ext, loanTrialBo);
        logMonitor(logMonitorBo);
    }

    private static LogMonitorBo transferLogMonitorBo(LogMonitorKeyEnum logMonitorKeyEnum, String ext, LoanTrialBo loanTrialBo) {
        return LogMonitorBo.builder()
                .bizKey(logMonitorKeyEnum.getKey())
                .desc(logMonitorKeyEnum.getDesc())
                .ext(ext)
                .bank(loanTrialBo.getBank())
                .assetId(loanTrialBo.getAssetId())
                .productCd(loanTrialBo.getProductCd())
                .lendTrialScene(loanTrialBo.getLendTrialScene())
                .couponType(loanTrialBo.getCoupon() == null ? null : loanTrialBo.getCoupon().getCouponTypeEnum().name())
                .build();
    }

    public static void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, LoanTrialBo loanTrialBo) {
        logMonitor(logMonitorKeyEnum, logMonitorKeyEnum.getDesc(), loanTrialBo);
    }

    public static void logMonitor(LogMonitorBo logMonitorBo) {
        try {
            logMonitorBo.setCaller(ParameterThreadLocal.getRequester());
            logMonitorBo.setRequestId(ParameterThreadLocal.getRequestId());
            if (StringUtils.isBlank(logMonitorBo.getExt())) {
                logMonitorBo.setExt(logMonitorBo.getDesc());
            }
            MetricsLogger.logJson(logMonitorBo.getBizKey(), logMonitorBo);
        } catch (Exception e) {
            log.warn("监控日志打印失败");
        }
    }

    /**
     * bizflow耗时监控日志
     * @param logMonitorKeyEnum 监控key
     * @param productCd         产品code
     * @param startTim          开始执行时间
     */
    public static void bizflowLogMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String productCd, long startTim) {
        LogMonitorBo bizflowMonitorBo = LogMonitorBo.builder()
                .productCd(productCd)
                .bizKey(logMonitorKeyEnum.getKey())
                .desc(logMonitorKeyEnum.getDesc())
                .sparklingConsumeTime(System.currentTimeMillis() - startTim)
                .build();
        logMonitor(bizflowMonitorBo);
    }

}
