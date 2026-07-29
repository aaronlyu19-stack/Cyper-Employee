package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.PreRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.preRepay.IPreRepayApplyCustomService;
import cn.caijiajia.fundcore.service.fundcore.repay.preRepay.factory.PreRepayApplyCustomFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 还款申请前资方个性化流程处理
 * @author machi
 */
@Slf4j
@Service
public class FundStandardPreRepayApplyProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private PreRepayApplyCustomFactory preRepayApplyCustomFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        try {
            IPreRepayApplyCustomService preRepayApplyCustomService = preRepayApplyCustomFactory.findPreRepayApplyService(repayTransBo.getBank());

            PreRepayResult preRepayResult = preRepayApplyCustomService.preRepayApply(repayTransBo);

            if (Objects.isNull(preRepayResult)){
                return createPausedProcessResult("还款申请前置流程资方处理异常");
            }

            repayTransBo.setPreRepayResult(preRepayResult);
            if (preRepayResult.getStatus().equals(StatusEnum.SUCCESS)){
                return createSuccessProcessResult();
            }

            return createPausedProcessResult("还款申请前置流程资方处理失败");

        }catch (Exception e){
            log.warn("还款申请前置流程资方处理异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款申请前流程资方处理失败");
        }

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
