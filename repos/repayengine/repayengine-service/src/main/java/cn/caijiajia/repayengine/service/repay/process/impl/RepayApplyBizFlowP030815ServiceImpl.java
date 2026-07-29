package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 轻资产拆分扣款单循环节点
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030815ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigFunctions functions;

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030815;
    }

    @Override
    public void destroy() {

    }



    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if(repayContext instanceof RepayApplyContext){
            List<BaseRepaymentBill> repaymentBillList = ((RepayApplyContext) repayContext).getBo().getRepaymentBillList();
            List<BaseRepaymentBill> billList = repaymentBillList.stream()
                    .filter(repaymentBill -> BooleanUtils.isFalse(repaymentBill.getSplitDeduct()))
                    .collect(Collectors.toList());
            BaseRepaymentBill currentRepayemntBill = billList.isEmpty() ? null : billList.get(0);
            ((RepayApplyContext) repayContext).getBo().setCurrentRepayemntBill(currentRepayemntBill);
            if(currentRepayemntBill == null){
                processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAYMENT_FINISHED, Boolean.TRUE);
            }else{
                processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAYMENT_FINISHED, Boolean.FALSE);
            }
        }
    }
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

}
