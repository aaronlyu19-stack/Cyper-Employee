package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.ChangeBindCardResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ChangeBindCardProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CommonBindCardService commonBindCardService;

    @Autowired
    private ValidationLogService validationLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        ValidationLog vLog = validationLogService.queryValidationLog(lendTransBo.getLendForm().getUid(), lendTransBo.getLendForm().getDebitCardNo());
        if(vLog == null) {
            return createPausedProcessResult("还款卡未绑定");
        }
        ChangeBindCardResult result = commonBindCardService.getChangeBindCardResult(lendTransBo.getBank(), vLog);
        if(result == null || result.getStatus() != StatusEnum.SUCCESS) {
            return createPausedProcessResult("还款卡换绑申请失败");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
