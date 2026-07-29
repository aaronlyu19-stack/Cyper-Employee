package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.ChangeBindCardResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RepayChangeCardProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private CommonBindCardService commonBindCardService;

    @Autowired
    private ValidationLogService validationLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        ValidationLog vLog = validationLogService.querySuccessValidationLog(repayTransBo.getRepayReq().getUid(), repayTransBo.getRepayReq().getCardNo());
        if(vLog != null) {
            ChangeBindCardResult result = commonBindCardService.getChangeBindCardResult(repayTransBo.getBank(), vLog);
            if(result == null || result.getStatus() != StatusEnum.SUCCESS) {
                return createPausedProcessResult("还款卡换绑申请失败");
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
