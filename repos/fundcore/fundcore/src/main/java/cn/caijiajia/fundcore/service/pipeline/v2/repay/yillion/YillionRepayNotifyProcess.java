package cn.caijiajia.fundcore.service.pipeline.v2.repay.yillion;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author machi
 */
@Slf4j
@Service
public class YillionRepayNotifyProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private IRepayService repayService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult repayResult = repayService.repayNotify(repayTransBo);
            if (repayResult != null && repayResult.getStatus().name().equals(StatusEnum.SUCCESS.name())){
                return createSuccessProcessResult();
            }else {
                return createPausedProcessResult("yillion还款通知异常重试");
            }

        } catch (Exception e) {
            log.warn(String.format("yillion还款通知%s异常", repayTransBo.getRepayApplyNo()), e);
            return createPausedProcessResult("yillion还款通知异常重试");
        }
    }

    @Override
    public String getName()  {
        return this.getClass().getSimpleName();
    }
}
