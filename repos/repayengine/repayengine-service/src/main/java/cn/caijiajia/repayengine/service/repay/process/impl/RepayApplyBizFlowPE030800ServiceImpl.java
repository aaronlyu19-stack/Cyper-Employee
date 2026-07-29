package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.UUID;

/**
 * @description: 还享花拆分还款单
 * @author: wuqingwu
 * @create: 2021/08/16 11:40
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE030800ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030800;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<BaseRepaymentBill> baseRepaymentBillList = Lists.newArrayList();
        for (RepaymentBillHandleForDcp repaymentBillHandleForDcp : repayContext.getBo().getRepaymentBillHandleForDcpList()) {
            ByAmountRepaymentBill byAmountRepaymentBill = buildRepaymentBillList(repaymentBillHandleForDcp, repayContext.getBo());
            baseRepaymentBillList.add(byAmountRepaymentBill);
            repaymentBillHandleForDcp.setRepaymentBillNo(byAmountRepaymentBill.getRepaymentBillNo());
        }
        repayContext.getBo().setRepaymentBillList(baseRepaymentBillList);
        return createSuccessProcessResult();
    }

    private ByAmountRepaymentBill buildRepaymentBillList(RepaymentBillHandleForDcp repaymentBillHandleForDcp, RepayApplyBo bo) {
        RepayTrialPlanListComponent repayTrialResult = repaymentBillHandleForDcp.getRepayTrialPlanListComponent();
        ByAmountRepaymentBill repaymentBill = ByAmountRepaymentBill.create();
        repaymentBill.setSplitAmount(0);
        repaymentBill.setUnSplitAmount(repayTrialResult.getRepayAmount());
        repaymentBill.setRepayAmount(repayTrialResult.getRepayAmount());
        repaymentBill.setUnDeductAmount(repayTrialResult.getRepayAmount());
        repaymentBill.setRepaymentBillNo(UUID.randomUUID().toString());
        repaymentBill.setRepayApplyNo(bo.getRepayApplyNo());
        repaymentBill.setUid(bo.getUid());
        repaymentBill.setRepayStatus(RepayStatus.INIT);
        repaymentBill.setRepayType(RepayCategory.BILL);
        repaymentBill.setRepaymentBillType(RepaymentBillType.NORMAL);
        repaymentBill.setAssetBank(repayTrialResult.getAssetBank());

        repaymentBill.fetchExtInfo().setDcpFlag("V2");
        repaymentBill.fetchExtInfo().setFundTag(repayTrialResult.getFundTag());
        repaymentBill.fetchExtInfo().setAssetId(repayTrialResult.getAssetId());

        /* 以下两个字段已去除
         获取资金配置中心提前结清规则
         获取资金配置中心费率挡板配置*/
        return repaymentBill;
    }
}
