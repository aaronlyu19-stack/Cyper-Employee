package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.client.feign.RiskAccountEngineClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.repaymentbill.RepaymentBillServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 轻资产额度同步
 * @author: wuqingwu
 * @create: 2021/07/30 20:25
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL070085ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private RepaymentBillServiceImpl repaymentBillService;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private RiskAccountEngineClient riskaccountengineClient;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070085;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), Boolean.FALSE);

        if (repayApply.getRepayStatus() == RepayStatus.SUCCESS || repayApply.getRepayStatus() == RepayStatus.PART_SUCCESS) {
            try {
                syncLightAssetLimits(repayApply,repayContext.getSubBizSerial());
            } catch (Exception e) {
                log.warn("轻资产额度同步异常,repayApplyNo=" + repayApply.getRepayApplyNo(), e);
                return createPausedProcessResult(e.getLocalizedMessage());
            }
        }
        return createSuccessProcessResult();
    }

    private void syncLightAssetLimits(RepayApply repayApply,String repaymentBillNo) {

        List<BaseDeductBill> deductBillList = getDeductBill(repayApply,repaymentBillNo);

        deductBillList.forEach(deductBill -> {
            BankStageOrderBo bankStageOrderBo = getBankStageOrderBo(deductBill);
            //TODO 轻资产大多数资方没有返回 assetId 信息导致额度无法同步，兼容需要，如果资方没有 assetId ，则过渡采用 loan 的 assetId （可能不准确）
            if (StringUtils.isEmpty(bankStageOrderBo.getAssetId()) || StringUtils.isEmpty(bankStageOrderBo.getBusinessType())) {
                List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailByConditions(bankStageOrderBo.getUid(), null, Lists.newArrayList(bankStageOrderBo.getOrderNo()), null);
                String assetId = ObjectUtils.defaultIfNull(bankStageOrderBo.getAssetId(), CollectionUtils.isNotEmpty(stageOrderWrapperList) ? stageOrderWrapperList.get(0).getAssetId() : bankStageOrderBo.getBank());
                String businessType = ObjectUtils.defaultIfNull(bankStageOrderBo.getBusinessType(), CollectionUtils.isNotEmpty(stageOrderWrapperList) ? stageOrderWrapperList.get(0).getBusinessType().name() : StringUtils.EMPTY);
                bankStageOrderBo.setAssetId(assetId);
                bankStageOrderBo.setBusinessType(businessType);
            }
            riskaccountengineClient.syncLightAssetsLimits(repayApply.getUid(), bankStageOrderBo.getBank(), bankStageOrderBo.getAssetId());
        });

    }

    private List<BaseDeductBill> getDeductBill(RepayApply repayApply,String repaymentBillNo) {
        List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayApply.getRepayApplyNo(),repaymentBillNo);
        if (CollectionUtils.isEmpty(deductBillList)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REPAY_APPLY_NOT_DEDUCT_BILL, ",repayApplyNo = " + repayApply.getRepayApplyNo());
        }
        return deductBillList.stream().filter(item -> DeductStatus.RECORD_SUCCESS.name().equals(item.getDeductStatus().name())).collect(Collectors.toList());
    }

    private BankStageOrderBo getBankStageOrderBo(BaseDeductBill deductBill) {
        BankStageOrderBo bankStageOrderBo = new BankStageOrderBo();
        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(deductBill.getRepaymentBillNo(), true);
        List<RepaymentStagePlanItem> stagePlanItemList = repaymentBill.getStagePlanItemList();
        if (CollectionUtils.isNotEmpty(stagePlanItemList)) {
            List<String> stageOrderList = stagePlanItemList.stream().map(RepaymentStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
            if (stageOrderList.size() != 1) {
                throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REPAY_TRANS_STAGE_ORDER_TO_LOAN_ERROR, "deductBill:" + JSON.toJSONString(deductBill) + " ,stagePlanItemList:" + JSONArray.toJSONString(stagePlanItemList));
            }
            GetStageOrderReq stageOrderReq = GetStageOrderReq.builder()
                    .bank(deductBill.getAssetBank().name())
                    .orderNo(stageOrderList.get(0))
                    .uid(deductBill.getUid())
                    .build();
            bankStageOrderBo = bankGateWayClient.getStageOrder(stageOrderReq);
        }
        if (bankStageOrderBo == null) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.LIGHT_ASSET_STAGE_ORDER_NOT_NULL, "deductBill:" + JSON.toJSONString(deductBill));
        }
        return bankStageOrderBo;
    }
}
