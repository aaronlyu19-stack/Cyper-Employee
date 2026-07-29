package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.SplitAmountV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StageOrderV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StagePlanV3Resp;
import cn.caijiajia.repayengine.client.feign.StandingBookClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.clearing.repository.dto.billextend.ClearingBillExtend;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.standingbook.common.req.banksplitprofits.BankSplitProfitsReq;
import cn.caijiajia.standingbook.common.req.banksplitprofits.OrderInfoReq;
import cn.caijiajia.standingbook.common.req.banksplitprofits.SplitAmountReq;
import cn.caijiajia.standingbook.common.req.banksplitprofits.StageReq;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 入账结果推送台账
 * @author: wuqingwu
 * @create: 2023/09/12 15:16
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170045)
public class RepayApplyBizFlowPH170045ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private StandingBookClient standingBookClient;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IClearingService clearingService;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170045;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            notifyClearingResult(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "入账结果推送台账「PH170045」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void notifyClearingResult(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo());
        deductBillList = deductBillList.stream()
                .filter(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS)
                .filter(deductBill -> BooleanUtils.isTrue(deductBill.fetchExtInfo().getMultiShare()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(deductBillList)) {
            return ;
        }

        List<ClearingBill> clearingBillList = clearingService.selectByRepaymentBillList(deductBillList.stream()
                .map(DeductBill::getRepaymentBillNo).distinct().collect(Collectors.toList()));
        //为空的场景不进行推送
        if (CollectionUtils.isEmpty(clearingBillList)
                || clearingBillList.stream().anyMatch(item -> item.getExtend() == null || item.getExtend().getStageOrderV3Resp() == null)) {
            return ;
        }

        BankSplitProfitsReq req = buildBankSplitProfitsReq(clearingBillList, repayApplyBo.getStagePlanItemList());
        standingBookClient.pushClearingResult(req);
    }

    private BankSplitProfitsReq buildBankSplitProfitsReq(List<ClearingBill> clearingBillList, List<StagePlanItem> stagePlanItemList) {
        Map<String, List<StagePlanItem>> stagePlanItemMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        List<StageOrderV3Resp> stageOrderV3Resp = clearingBillList.stream()
                .map(ClearingBill::getExtend)
                .map(ClearingBillExtend::getStageOrderV3Resp)
                .collect(Collectors.toList());
        return BankSplitProfitsReq.builder()
                .orderInfoReqList(stageOrderV3Resp.stream()
                        .map(v3Resp -> buildOrderInfoReq(v3Resp, stagePlanItemMap.get(v3Resp.getOrderNo()).get(0)))
                        .collect(Collectors.toList()))
                .build();

    }

    private OrderInfoReq buildOrderInfoReq(StageOrderV3Resp stageOrderV3Resp, StagePlanItem stagePlanItem) {
        return OrderInfoReq.builder()
                .orderNo(stagePlanItem.getStageOrderNo())
                .bank(stagePlanItem.getAssetBank().name())
                .assetId(stagePlanItem.getAssetId())
                .stageList(stageOrderV3Resp.getStagePlanV3Resps().stream().map(this::buildStageReq).collect(Collectors.toList()))
                .build();
    }

    private StageReq buildStageReq(StagePlanV3Resp stagePlanV3Resp) {
        return StageReq.builder()
                .stage(stagePlanV3Resp.getStage())
                .splitAmountDtoList(stagePlanV3Resp.getSplitAmounts().stream().map(this::buildSplitAmountReq).collect(Collectors.toList()))
                .build();
    }
    /**
     * 分账数据为feeclearing生成，repayengine仅进行透传
     */
    private SplitAmountReq buildSplitAmountReq(SplitAmountV3Resp splitAmountV3Resp) {
        return SplitAmountReq.builder()
                .shareCode(splitAmountV3Resp.getShareCode())
                .actualAmount(splitAmountV3Resp.getActualAmount())
                .dueAmount(splitAmountV3Resp.getDueAmount())
                .build();
    }

}
