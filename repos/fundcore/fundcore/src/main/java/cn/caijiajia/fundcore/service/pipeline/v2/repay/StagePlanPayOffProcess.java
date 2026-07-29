package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static java.util.stream.Collectors.toList;

/**
 * 还款计划更新
 *
 * @Author wangjingyuan
 * @Date 2020/6/12 3:05 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class StagePlanPayOffProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            stagePlanService.updateStagePlanStatus(repayTransBo.getRepayResult(),
                    repayTransBo.getSplitAmount(),
                    repayTransBo.getRepayReq().getStagePlans().stream()
                            .map(RepayReq.StagePlanBo::getStage)
                            .collect(toList())
            );

            // 二清还款计划 还款成功更新应还
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());
            return next();
        } catch (Exception e) {
            log.warn("更新还款计划失败", e);
            return pause("更新还款计划失败");
        }
    }
}
