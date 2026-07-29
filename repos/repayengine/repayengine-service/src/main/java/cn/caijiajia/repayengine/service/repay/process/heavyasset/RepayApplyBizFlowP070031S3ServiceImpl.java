package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.deduct.dto.RepaymentBillSeqStorage;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillDeductibleSelector;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import com.google.common.collect.Sets;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 入账流程初始化
 *
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070031S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final Set<RepayStatus> FINISHED_SET = Sets.newHashSet(RepayStatus.SUCCESS, RepayStatus.PART_SUCCESS, RepayStatus.FAILURE);

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070031S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<RepaymentBill> repaymentBillList = repaymentBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        RepaymentBill selectedRepaymentBill = selectRepaymentBillForIncome(repaymentBillList);
        if (selectedRepaymentBill != null) {
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_INCOME_FINISHED, false);
            repayApplyBo.setCurrentRepaymentBillNo(selectedRepaymentBill.getRepaymentBillNo());
        } else {
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_INCOME_FINISHED, true);
            repayApplyBo.setCurrentRepaymentBillNo(null);
        }
    }

    /**
     * 选择待入账的repaymentBill
     */
    private RepaymentBill selectRepaymentBillForIncome(List<RepaymentBill> repaymentBillList) {
        Map<String, RepaymentBill> mapByRepaymentBillNo = repaymentBillList.stream().collect(Collectors.toMap(RepaymentBill::getRepaymentBillNo, Function.identity()));
        List<RepaymentBillSeqStorage> repaymentBillSeqStorageList = repaymentBillList.stream()
                .map(RepaymentBill::getRepaymentBillNo)
                .map(DeductBillDeductibleSelector::splitByRepaymentBillNo)
                .sorted(Comparator.comparingInt(RepaymentBillSeqStorage::getSeq))
                .collect(Collectors.toList());

        for (RepaymentBillSeqStorage storage : repaymentBillSeqStorageList) {
            RepaymentBill repaymentBill = mapByRepaymentBillNo.get(storage.getRepaymentBillNo());
            if (!FINISHED_SET.contains(repaymentBill.getRepayStatus())) {
                return repaymentBill;
            }
        }
        return null;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
