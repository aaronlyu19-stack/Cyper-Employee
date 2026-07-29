package cn.caijiajia.fundcore.service.pipeline.promote;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.PromoteLimitLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by huangshimin on 2020-05-15.
 */
@Slf4j
@Component
public class PromoteFailProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private PromoteLimitLogService promoteLimitLogService;


    /**
     * 授信结果处理
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if (creditResult == null) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-提额非失败状态");
        } else if (StatusEnum.FAIL == creditResult.getStatus()) {
            // 添加提额日志
            promoteLimitLogService.updatePromoteLogFail(creditResult);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } else {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-提额非失败状态");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
