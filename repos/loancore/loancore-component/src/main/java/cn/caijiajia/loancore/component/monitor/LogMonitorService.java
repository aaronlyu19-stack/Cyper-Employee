package cn.caijiajia.loancore.component.monitor;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loancore.common.type.LogMonitorKeyEnum;
import cn.caijiajia.loancore.common.type.MonitorModeEnum;
import cn.caijiajia.loancore.component.bo.common.LogMonitorBo;
import cn.caijiajia.loancore.component.bo.common.LogMonitorConfigBo;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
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
    private ConfigsProxy configs;

    /**
     * 收集日志告警(字段不脱敏)
     * @param logMonitorKeyEnum 具体监控枚举
     */
    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum) {
        logMonitor(logMonitorKeyEnum, logMonitorKeyEnum.getDesc(), "", "");
    }

    /**
     * 收集日志告警(字段脱敏)
     * @param logMonitorKeyEnum 具体监控枚举
     * @param ext               扩展字段
     */
    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext) {
        logMonitor(logMonitorKeyEnum, ext, "", "");
    }

    /**
     * 收集日志告警(字段脱敏)
     * @param logMonitorKeyEnum 具体监控枚举
     * @param ext               扩展字段
     * @param bank              银行
     * @param assetId           资产id
     */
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

    /**
     * 收集日志告警(字段脱敏)
     * @param logMonitorKeyEnum 具体监控枚举
     * @param ext               扩展字段
     * @param loanDO            业务对象
     */
    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext, LoanDO loanDO) {
        LogMonitorBo logMonitorBo = LogMonitorBo.builder()
                .bizKey(logMonitorKeyEnum.getKey())
                .desc(logMonitorKeyEnum.getDesc())
                .billNo(loanDO.getBillNo())
                .ext(ext)
                .bank(loanDO.getBank())
                .assetId(loanDO.getAssetId())
                .productCd(loanDO.getProductCd())
//                .couponType(loanDO.getCoupon() == null ? null : loanDO.getCoupon().getCouponTypeEnum().name())
                .build();
        logMonitor(logMonitorBo);
    }

    /**
     * 收集日志告警(字段脱敏)
     * @param logMonitorKeyEnum 具体监控枚举
     * @param ext               扩展字段
     * @param loanFundDO        业务对象
     */
    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext, LoanFundDO loanFundDO) {
        LogMonitorBo logMonitorBo = LogMonitorBo.builder()
                .bizKey(logMonitorKeyEnum.getKey())
                .desc(logMonitorKeyEnum.getDesc())
                .billNo(loanFundDO.getBillNo())
                .ext(ext)
                .bank(loanFundDO.getBank())
                .assetId(loanFundDO.getAssetId())
                .productCd(loanFundDO.getProductCd())
//                .couponType(loanDO.getCoupon() == null ? null : loanDO.getCoupon().getCouponTypeEnum().name())
                .build();
        logMonitor(logMonitorBo);
    }


    /**
     * 收集日志告警(字段脱敏)
     * @param logMonitorKeyEnum 具体监控枚举
     * @param ext               扩展字段
     * @param loanDO            业务对象
     * @param termDO            业务对象
     */
    public void logMonitor(LogMonitorKeyEnum logMonitorKeyEnum, String ext, LoanDO loanDO, TermDO termDO) {
        LogMonitorBo logMonitorBo = LogMonitorBo.builder()
                .bizKey(logMonitorKeyEnum.getKey())
                .desc(logMonitorKeyEnum.getDesc())
                .billNo(loanDO.getBillNo())
                .termId(termDO.getTermId())
                .ext(ext)
                .bank(loanDO.getBank())
                .assetId(loanDO.getAssetId())
                .productCd(loanDO.getProductCd())
                .build();
        logMonitor(logMonitorBo);
    }

    /**
     * 日志监控通用方法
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
     * @param logMonitorBo  详细信息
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
            log.warn("监控日志打印失败", e);
        }
        if (logMonitorBo.isThrowException()) {
            throw new CjjClientException(99, logMonitorBo.getExt());
        }
    }

    /**
     * 判断是否需要抛出异常
     * @param logMonitorBo 监控对象
     * @return 是否需要抛出异常
     */
    private boolean isThrowException(LogMonitorBo logMonitorBo) {
        boolean throwException = false;
        LogMonitorConfigBo logMonitorConfigBo = configs.getLogMonitorConfigBo();
        Map<String, String> monitorModeMap = logMonitorConfigBo.getMonitorModeMap();
        if (monitorModeMap != null && monitorModeMap.containsKey(logMonitorBo.getBizKey())) {
            String monitorMode = monitorModeMap.get(logMonitorBo.getBizKey());
            if (MonitorModeEnum.CHECK.name().equals(monitorMode)) {
                throwException = true;

            }
        }
        return throwException;
    }

}
