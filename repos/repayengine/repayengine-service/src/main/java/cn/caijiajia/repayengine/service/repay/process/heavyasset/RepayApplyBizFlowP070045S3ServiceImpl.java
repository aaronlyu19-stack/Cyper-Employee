package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.SplitAmountV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StageOrderV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StagePlanV3Resp;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.repayengine.client.feign.StandingBookClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.clearing.repository.dto.billextend.ClearingBillExtend;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.standingbook.common.req.banksplitprofits.BankSplitProfitsReq;
import cn.caijiajia.standingbook.common.req.banksplitprofits.OrderInfoReq;
import cn.caijiajia.standingbook.common.req.banksplitprofits.SplitAmountReq;
import cn.caijiajia.standingbook.common.req.banksplitprofits.StageReq;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 客户账入账后，清分结果推送台账
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070045S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private StandingBookClient standingBookClient;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IClearingService clearingService;

    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;

    @Autowired
    private ConfigFunctions configFunction;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070045S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        if (repayContext.getSubBizSerial() != null) {
            deductBillList = deductBillList.stream().filter(deductBill -> deductBill.getRepaymentBillNo().equals(repayContext.getSubBizSerial())).collect(Collectors.toList());
        }
        deductBillList = deductBillList.stream()
                .filter(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS)
                .filter(deductBill -> BooleanUtils.isTrue(deductBill.fetchExtInfo().getMultiShare()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(deductBillList)) {
            return createSuccessProcessResult();
        }

        // 微信支付、线下还款等线下业务不需要分账。线上还款场景，DeductBill中均会记录真实资方
        deductBillList = deductBillList.stream()
                .filter(deductBill -> configFunction.pushClearingResultToSb(deductBill.getAssetBank(), deductBill.fetchExtInfo().getAssetId()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(deductBillList)) {
            return createSuccessProcessResult();
        }

        List<ClearingBill> clearingBillList = clearingService.selectByRepaymentBillList(deductBillList.stream()
                .map(DeductBill::getRepaymentBillNo).distinct().collect(Collectors.toList()));

        checkPrePushToSb(repayApplyBo, clearingBillList);
        //兼容vh300流程，2021年03月15日18:20:26 by wqw
        List<StageOrderWrapper> stageOrderWrapperList = repayContext.getStageOrderWrapperList();
        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            List<String> stageOrderNoList = repayContext.getBo().getStagePlanItemList().stream().map(StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
            stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayContext.getUid(), stageOrderNoList,
                    null, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        }
        BankSplitProfitsReq req = buildBankSplitProfitsReq(clearingBillList, stageOrderWrapperList);
        standingBookClient.pushClearingResult(req);
        return createSuccessProcessResult();
    }

    private BankSplitProfitsReq buildBankSplitProfitsReq(List<ClearingBill> clearingBillList, List<StageOrderWrapper> stageOrderWrapperList) {
        Map<String, StageOrderWrapper> stageOrderWrapperMap = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        List<StageOrderV3Resp> stageOrderV3Resp = clearingBillList.stream()
                .map(ClearingBill::getExtend)
                .map(ClearingBillExtend::getStageOrderV3Resp)
                .collect(Collectors.toList());
        return BankSplitProfitsReq.builder()
                .orderInfoReqList(stageOrderV3Resp.stream()
                        .map(v3Resp -> buildOrderInfoReq(v3Resp, stageOrderWrapperMap.get(v3Resp.getOrderNo())))
                        .collect(Collectors.toList()))
                .build();
    }

    private OrderInfoReq buildOrderInfoReq(StageOrderV3Resp stageOrderV3Resp, StageOrderWrapper stageOrderWrapper) {
        return OrderInfoReq.builder()
                .orderNo(stageOrderWrapper.getStageOrderNo())
                .bank(stageOrderWrapper.getBank().name())
                .assetId(stageOrderWrapper.getAssetId())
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

    /**
     * 推送台账前校验
     */
    private void checkPrePushToSb(RepayApplyBo repayApplyBo, List<ClearingBill> clearingBillList) {
        if (CollectionUtils.isEmpty(clearingBillList)) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg(), repayApplyBo.getRepayApplyNo()));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }
    }
}
