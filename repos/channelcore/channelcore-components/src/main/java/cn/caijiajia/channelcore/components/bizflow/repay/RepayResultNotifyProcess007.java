package cn.caijiajia.channelcore.components.bizflow.repay;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import cn.caijiajia.channelcore.components.service.repay.RepayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：还款-还款结果通知
 * @author xiayu
 */
@Service
@Slf4j
public class RepayResultNotifyProcess007 extends BaseProcess<RepayApplyContext> {

    @Autowired
    private RepayService repayService;

    @Override
    public String getName() {
        return "还款-还款结果通知";
    }

    @Override
    public ProcessResult process(ProcessContext<RepayApplyContext> processContext, RepayApplyContext repayApplyContext) {

        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();
        repayService.enhanceOrderInfo(repayApplyBo);
        repayService.repayResultNotify(repayApplyBo,repayApplyContext.getConfigBo());

        return createSuccessProcessResult();
    }

}
