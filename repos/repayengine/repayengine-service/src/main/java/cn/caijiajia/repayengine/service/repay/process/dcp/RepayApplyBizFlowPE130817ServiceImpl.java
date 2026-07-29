package cn.caijiajia.repayengine.service.repay.process.dcp;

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
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @description: 拆还款单
 * @author: wuqingwu
 * @create: 2024/04/02 16:56
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130817)
public class RepayApplyBizFlowPE130817ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130817;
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
        int baseRepaymentBillNum = bo.getRepaymentBillHandleForDcpList().stream().filter(item -> item.getRepaymentBillBaseNo().equals(repaymentBillHandleForDcp.getRepaymentBillBaseNo())).collect(Collectors.toList()).size();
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
        repaymentBill.setRepayBySeq(baseRepaymentBillNum > 1);
        repaymentBill.setDeductDetailInfos(repaymentBillHandleForDcp.getDeductDetailInfoList());

        repaymentBill.fetchExtInfo().setDcpFlag("V2");
        repaymentBill.fetchExtInfo().setRepayApplyDate(bo.getRepayApplyDate());
        repaymentBill.fetchExtInfo().setRepayWay(bo.getRepayWay());
        repaymentBill.fetchExtInfo().setRequestSource(bo.getRequestSource());
        repaymentBill.fetchExtInfo().setFundTag(repayTrialResult.getFundTag());
        repaymentBill.fetchExtInfo().setAssetId(repayTrialResult.getAssetId());
        repaymentBill.fetchExtInfo().setLoanSubject(repayTrialResult.getLoanSubject());

        return repaymentBill;
    }
}
