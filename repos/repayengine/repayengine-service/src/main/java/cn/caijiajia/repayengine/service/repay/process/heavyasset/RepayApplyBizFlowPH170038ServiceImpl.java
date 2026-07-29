package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 更新订单信息
 * @author: wuqingwu
 * @create: 2023/09/11 16:55
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170038)
public class RepayApplyBizFlowPH170038ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170038;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "入账后更新订单信息异常「PH170038」");
            throw e;
        }
        return createSuccessProcessResult();

    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());

        List<StagePlanItem> oldStagePlanItemList = repaymentBill.getStageOrderItemList().stream()
                .map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream).collect(Collectors.toList());

        List<String> stageOrderNoList = repaymentBill.getStageOrderItemList().stream().map(StageOrderItem::getStageOrderNo).distinct().collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayContext.getUid(), stageOrderNoList,
                null, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        Map<String, StageOrderWrapper> stageOrderWrapperMapByStageOrderNo = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        Map<String, StageOrderWrapper.StagePlan> stagePlanMapByStagePlanNo = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));



        List<StagePlanItem> stagePlanItemList = oldStagePlanItemList.stream().map(stageRepayApply ->
                buildStagePlanItem(stageOrderWrapperMapByStageOrderNo.get(stageRepayApply.getStageOrderNo()), stagePlanMapByStagePlanNo.get(stageRepayApply.getStagePlanNo()))
        ).collect(Collectors.toList());

        // 无用数据清理，重新生成StagePlanItem
        repayApplyBo.setStagePlanItemList(stagePlanItemList);
        repayContext.setStageOrderWrapperList(null);
    }

    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlanItem) {
        return StagePlanItem.builder()
                .stageOrderNo(stageOrderWrapper.getStageOrderNo())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .stageNo(stagePlanItem.getStageNo().shortValue())
                .assetBank(stageOrderWrapper.getBank())
                .assetId(stageOrderWrapper.getAssetId())
                .billStatus(stageOrderWrapper.getBillStatus())
                .orderStatus(stageOrderWrapper.getOrderStatus())
                .lendStatus(stagePlanItem.getLendStatus())
                .exceedStatus(stagePlanItem.getExceedStatus())
                .businessType(stageOrderWrapper.getBusinessType())
                .product(stageOrderWrapper.getProduct())
                .channel(stageOrderWrapper.getChannel())
                .firstInterestDate(stageOrderWrapper.getFirstInterestDate())
                .repaymentDate(stagePlanItem.getRepaymentDate())
                .amcCode(stageOrderWrapper.getAmcCode())
                .build();
    }
}
