package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by huangshimin on 2021-02-20.
 */
@Slf4j
@Service
public class FileNotifyByRedisProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        CreditApplyResult result = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.FILE_NOTIFY, lendForm.getBizSerial(), CreditApplyResult.class);

        // 超时或者返回结果为失败，走下一步
        if (result == null) {
            return bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null) ? updateStatusToFail(lendForm) : pause();
        }

        // 成功结束
        if (StatusEnum.SUCCESS.equals(result.getStatus()) || StatusEnum.FAIL.equals(result.getStatus())) {
            TransLog updateLog = new TransLog();
            updateLog.setBizSerial(lendForm.getBizSerial());
            updateLog.setResult(StatusEnum.SUCCESS.equals(result.getStatus()) ? TransResultStatus.SUCCESS.name() : TransResultStatus.FAILED.name());
            updateLog.setMessage(result.getReason());
            transLogService.updateTransLogByBizSerial(updateLog, lendForm.getBizSerial());
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, result.getStatus());
            return next();
        }

        return pause();
    }

    private ProcessResult updateStatusToFail(LendForm lendForm) {
        TransLog updateLog = new TransLog();
        updateLog.setBizSerial(lendForm.getBizSerial());
        updateLog.setResult(TransResultStatus.FAILED.name());
        transLogService.updateTransLogByBizSerial(updateLog, lendForm.getBizSerial());
        return next();
    }
}
