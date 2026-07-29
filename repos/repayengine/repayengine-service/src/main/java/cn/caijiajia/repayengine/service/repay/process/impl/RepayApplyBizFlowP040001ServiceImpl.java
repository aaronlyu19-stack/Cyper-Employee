package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentBillMapper;
import cn.caijiajia.repayengine.service.impl.repaymentbill.RepaymentBillServiceImpl;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040001ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepaymentBillServiceImpl repaymentBillService;

    @Autowired
    private TRepaymentBillMapper repaymentBillMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040001;
    }

    @Override
    public void destroy() {

    }

    /**
     * 获取还款单
     */
    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {
        RepayApplyBo repayApplyBo = repayApplyContext.getBo();
        RepayCategory repayCategory = repayApplyBo.getRepayCategory();
        if (RepayCategory.isBill(repayCategory)) {
            return createPausedProcessResult("拆分扣款单，目前只支持分期制, ，流水号 = " + repayApplyBo.getBizSerial());
        }

        return createSuccessProcessResult();
    }
}
