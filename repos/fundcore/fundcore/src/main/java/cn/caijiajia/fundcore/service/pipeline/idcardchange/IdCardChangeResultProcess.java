package cn.caijiajia.fundcore.service.pipeline.idcardchange;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.idcardchange.IdCardChangeResult;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 用户证件变更结果process组件
 */
@Slf4j
@Component
public class IdCardChangeResultProcess extends AutoNameProcess<LendTransBo> {
    @Resource
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            IdCardChangeResult changeResult = lendTransBo.getIdCardChangeResult();

            TransLog updateLog = new TransLog();
            updateLog.setBizSerial(lendForm.getBizSerial());
            if (StringUtils.equalsAny(changeResult.getStatus().name(), StatusEnum.SUCCESS.name(), StatusEnum.FAIL.name())) {
                updateLog.setResult(StatusEnum.SUCCESS.equals(changeResult.getStatus()) ? TransResultStatus.SUCCESS.name() : TransResultStatus.FAILED.name());
            }
            updateLog.setMessage(changeResult.getRetMsg());
            transLogService.updateTransLogByBizSerial(updateLog, lendForm.getBizSerial());
            return next();
        } catch (Exception ex) {
            log.warn("用户证件变更结果处理发生异常，稍后重试", ex);
            return pause("用户证件变更结果处理发生异常，稍后重试");
        }
    }
}
