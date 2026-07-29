package cn.caijiajia.fundcore.service.pipeline.certapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.cert.CertFlowConfigBo;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.cert.CertPullStatus;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.constant.cert.StandCertApplyProcessFactConstant.CERT_APPLY_RESULT;

/**
 * 凭证申请流程 抽象类
 *
 * @auth ：majc
 * @date ：2025/3/12
 **/
@Slf4j
@Component
public abstract class AbstractStandCertApplyProcess extends AutoNameProcess<FundCertApplyBo> {

    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private RedisSerivce redisSerivce;

    /**
     * 用于暂停的 key 常量
     */
    private static final String PAUSED_KEY = "fundcore.cert.transfer.%s";


    @Override
    protected ProcessResult doProcess(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo fundCertApplyBo) {
        try {
            ProcessResult execute = execute(processContext, fundCertApplyBo);
            if (BizFlowStatus.PAUSED.equals(execute.getProcessExecStatus())) {
                // 检查申请时间是否超过3天
                if (checkNode() && checkOutTime(fundCertApplyBo)) {
                    // 获取证书申请结果对象，如果为空则创建一个新的实例
                    CertApplyResult result = Optional.ofNullable(fundCertApplyBo.getCertApplyResult()).orElse(new CertApplyResult());
                    // 设置申请状态为失败
                    result.setStatus(StatusEnum.FAILED);
                    // 构建返回消息，说明申请失败原因
                    StringBuilder retMsg = new StringBuilder();
                    retMsg.append("申请时间超过2天,流程置失败,流程节点:");
                    retMsg.append(this.getClass().getSimpleName());
                    // 如果结果消息已存在，则追加到返回消息中
                    if (StringUtils.isNotBlank(result.getRetMsg())) {
                        retMsg.append(",资方信息:");
                        retMsg.append(result.getRetMsg());
                    }
                    // 设置最终的返回消息
                    result.setRetMsg(retMsg.toString());
                    // 记录警告日志
                    log.warn("申请时间超过3天,流程置失败,{}", JSONObject.toJSONString(fundCertApplyBo));
                    fundCertApplyBo.setCertApplyResult(result);
                    // 更新流程上下文，标记证书申请失败
                    processContext.addFact(CERT_APPLY_RESULT, CertPullStatus.FAILED.name());
                    // 继续执行下一个流程节点
                    return next();
                }

            }
            return execute;
        } catch (Exception e) {
            log.warn("AbstractStandCertApplyProcess,执行异常:{}", JSONObject.toJSONString(fundCertApplyBo), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 判断是否为检查姐弟那
     *
     * @return
     */
    protected boolean checkNode() {
        return false;
    }

    /**
     * 执行凭证申请流程的方法
     *
     * @param processContext  流程上下文对象
     * @param fundCertApplyBo 凭证申请业务对象
     * @return ProcessResult 执行结果
     */
    protected abstract ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo fundCertApplyBo);

    /**
     * 检查是否需要暂停
     *
     * @param bo 凭证申请业务对象
     * @return boolean 如果需要暂停，则返回true，否则返回false
     */
    protected boolean ifWait(FundCertApplyBo bo) {
        // 组装暂停的key
        String pausedKey = String.format(PAUSED_KEY, bo.getBizSerial());
        // 获取缓存中的暂停开始时间
        String startTime = redisSerivce.get(pausedKey);
        // 如果缓存为空，则设置当前时间到缓存
        if (startTime == null) {
            redisSerivce.set(pausedKey, DateUtils.dateToString(new Date(), DateStyle.YYYYMMDDHHMMSS), 1, TimeUnit.DAYS);
            return true;
        }
        // 判断当前时间是否在暂停开始时间+配置等待时间（单位：分钟）之后
        Date date = DateUtils.stringToDate(startTime, DateStyle.YYYYMMDDHHMMSS);
        return DateUtils.addMinute(date, getCertFlowConfigBo().getQueryWaitMinute()).after(new Date());
    }

    protected boolean ifOverFailTime(FundCertApplyBo bo) {
        // 组装暂停的key
        String pausedKey = String.format(PAUSED_KEY, bo.getBizSerial(), this.getClass().getSimpleName());
        // 获取缓存中的暂停开始时间
        String startTime = redisSerivce.get(pausedKey);
        // 如果缓存为空，则设置当前时间到缓存
        if (startTime == null) {
            redisSerivce.set(pausedKey, DateUtils.dateToString(new Date(), DateStyle.YYYYMMDDHHMMSS), 1, TimeUnit.DAYS);
            return true;
        }
        // 判断当前时间是否在暂停开始时间+配置等待时间（单位：分钟）之后
        Date date = DateUtils.stringToDate(startTime, DateStyle.YYYYMMDDHHMMSS);
        return DateUtils.addMinute(date, getCertFlowConfigBo().getFailWaitMinute()).after(new Date());
    }

    /**
     * 检查凭证申请是否超时的方法
     *
     * @param bo 凭证申请业务对象
     * @return boolean 如果申请时间超过3天，则返回true，否则返回false
     */
    protected boolean checkOutTime(FundCertApplyBo bo) {
        if (bo.getExecStartDate() == null) {
            return false;
        }
        if (DateUtils.getDayDiff(bo.getExecStartDate(), new Date()) >= getCertFlowConfigBo().getPausedLimitDay()) {
            return true;
        }
        return false;
    }

    private CertFlowConfigBo getCertFlowConfigBo() {
        return commonConfigs.getCertFlowConfigBo();
    }

    public CertConfigBo getCertConfigBo(String bank, String certType) {
        return commonConfigs.getFund2CertType2ConfigMap().get(bank).get(certType);
    }
}
