package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070030ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductService deductService;
    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070030;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        DeductBill currentDeductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);

        //获取当前流程需要扣款入账的 DeductBill 信息currentDeductBill [0]
        if (!currentDeductBill.getDeductStatus().isFinishedStatus()) {
            currentDeductBill.fetchExtInfo().setStageOrderWrapperList(repayContext.getStageOrderWrapperList());
            deductService.doQueryDeductResult(currentDeductBill);
        }

        if (!currentDeductBill.getDeductStatus().isFinishedStatus()) {
            return createPausedProcessResult("扣款结果确认中");
        }
        //扣款后处理，激活或者冻结后续扣款单（只有非还享花的后续订单需要激活）
        if (!RepayCategory.isBill(repayContext.getBo().getRepayCategory())) {
            postDeductBillHandler(repayContext, currentDeductBillNo, currentDeductBill);
        }
        return createSuccessProcessResult();
    }

    private void postDeductBillHandler(RepayApplyContext repayContext, String currentDeductBillNo, DeductBill currentDeductBill) {
        //更相信剩余扣款单状态为失败
        refreshRemainDeducts(repayContext, currentDeductBillNo, currentDeductBill);
        //如果是本息单失败，则需要合成新的扣款单
    }

    private void refreshRemainDeducts(RepayApplyContext repayContext, String currentDeductBillNo, DeductBill currentDeductBill) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        //如果当前扣款单扣款失败，则后续扣款不再进行
        if (DeductStatus.DEDUCT_FAILED.equals(currentDeductBill.getDeductStatus())) {
            //查询该用户所有的 deductBill,所有尚未扣款的订单全部置为废弃状态
            deductBillList.stream().filter(
                    item -> DeductStatus.INIT.equals(item.getDeductStatus()))
                    .filter(item -> !item.getDeductBillNo().equals(currentDeductBillNo))
                    //TODO 更新与当前扣款单还款单号一致的扣款单为扣款失败
                    .filter(item -> item.getRepaymentBillNo().equals(currentDeductBill.getRepaymentBillNo()))
                    .forEach(item -> {
                        deductBillService.updateStatus(item.getDeductBillNo()
                                , DeductStatus.ABORTED,
                                "前序扣款单扣款失败:" + currentDeductBill,
                                CommonConst.REPAY_ENGINE);
                    });
        }
        if (DeductStatus.DEDUCT_SUCCESS.equals(currentDeductBill.getDeductStatus())) {
            //查询该用户所有的 deductBill,所有尚未扣款的订单全部置为废弃状态
            List<DeductBill> unDeductedList = deductBillList.
                    stream().filter(item -> DeductStatus.INIT.equals(item.getDeductStatus()))
                    .filter(item -> item.getRepaymentBillNo().equals(currentDeductBill.getRepaymentBillNo()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(unDeductedList)) {
                return;
            }
            unDeductedList.sort(Comparator.comparing(DeductBill::getDeductSeqNo));
            if (ObjectUtils.allNotNull(unDeductedList, unDeductedList.get(0))) {
                deductBillService.updateStatus(unDeductedList.get(0).getDeductBillNo()
                        , DeductStatus.PRE_DEDUCT,
                        "前序扣款单扣款成功:" + currentDeductBill,
                        CommonConst.REPAY_ENGINE);
            }

        }
    }
}
