package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 轻资产生成扣款单，docking一笔扣
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030816ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030816;
    }

    @Override
    public void destroy() {

    }

    /**
     * docking 轻资产资方
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            BaseRepaymentBill baseRepaymentBill = repayContext.getBo().getCurrentRepayemntBill();
            List<BaseDeductBill> deductBillList = Lists.newArrayList();
            baseRepaymentBill.getDeductBillList().forEach(deductBill -> {
                // docking 一笔扣
                BaseDeductBill normalDeductBill = createNewNormalDeductBill(deductBill, DeductBillType.NORMAL);
                deductBillList.add(normalDeductBill);

                // 生成新的扣款单后 原始扣款单作废
                deductBill.setDeductStatus(DeductStatus.ABORTED);
            });
            List<BaseDeductBill> deductBills = deductBillList.stream()
                    .filter(Objects::nonNull)
                    .filter(deductBill -> deductBill.getDeductStatus() != DeductStatus.ABORTED)
                    .collect(Collectors.toList());
            baseRepaymentBill.setDeductBillList(deductBills);
            baseRepaymentBill.setSplitDeduct(Boolean.TRUE);
        } catch (Exception e) {
            return createPausedProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }

    private DeductBill createNewNormalDeductBill(BaseDeductBill deductBill, DeductBillType deductBillType) {
        if (deductBill.getDeductAmount() <= 0) {
            return null;
        }
        DeductBill deductBillNew = new DeductBill();
        modelMapper.map(deductBill, deductBillNew);
        DeductBillExtInfo extInfo = DeductBillExtInfo.deepClone(deductBill.fetchExtInfo());
        deductBillNew.setExtInfo(extInfo);
        deductBillNew.setPayChannel(deductBill.getPayChannel());
        deductBillNew.setDeductAmount(deductBill.getDeductAmount());
        deductBillNew.setDeductBillType(deductBillType);
        deductBillNew.setDeductSeqNo((DeductBillType.PRINCIPAL_INTEREST == deductBillType) ? 1 : 5);
        return deductBillNew;
    }

}
