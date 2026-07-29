package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;
import java.util.Optional;

/**
 * 选择当前待处理的还款单
 *
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP065010S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P065010S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayContext.getBo();
        if(Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V3_1_0.equals(repayApplyBo.getGrayVersion()) &&
                repayApplyBo.getPayToolItemList().stream().anyMatch(item -> item.getPayType() == PayType.ALIPAY_SDK)){
            repayApplyBo.setCurrentRepaymentBillNo(null);
            repayApplyBo.setCurrentDeductBillList(null);
            processContext.addFact(CommonConst.BIZ_FACTS_KEY_DEDUCT_BILL_SPLIT_FINISHED, true);
            return;
        }
        processContext.addFact(Constant.REPAYENGINE_GRAY_VERSION_KEY, repayApplyBo.getGrayVersion());
        Optional<BaseRepaymentBill> repaymentBillOpt = repayContext.getBo().getRepaymentBillList().stream()
                .filter(baseRepaymentBill -> BooleanUtils.isNotTrue(baseRepaymentBill.getSplitDeduct()))
                .min(Comparator.comparing(BaseRepaymentBill::getRepaymentBillNo));
        if (repaymentBillOpt.isPresent()) {
            repayApplyBo.setCurrentRepaymentBillNo(repaymentBillOpt.get().getRepaymentBillNo());
            return;
        }
        repayApplyBo.setCurrentRepaymentBillNo(null);
        repayApplyBo.setCurrentDeductBillList(null);
        processContext.addFact(CommonConst.BIZ_FACTS_KEY_DEDUCT_BILL_SPLIT_FINISHED, true);
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
