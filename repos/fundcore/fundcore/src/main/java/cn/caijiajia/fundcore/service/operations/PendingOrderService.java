package cn.caijiajia.fundcore.service.operations;

import cn.caijiajia.bankgateway.common.bo.PageResult;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.req.operations.PendingRepayOrderReq;
import cn.caijiajia.bankgateway.common.req.operations.PendingStageOrderReq;
import cn.caijiajia.bankgateway.common.resp.operations.PendingRepayOrderResp;
import cn.caijiajia.bankgateway.common.resp.operations.PendingStageOrderResp;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfExecution;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.infrustracture.mq.info.StageOrderLifeCycleNodeConfigBo;
import cn.caijiajia.fundcore.job.repay.dto.FundcoreBankRepayPausedRepairDto;
import cn.caijiajia.fundcore.mapper.RepayPlanMapper;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.OrderManualHandlerService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.standard.BizFlowProcessStatusService;
import cn.caijiajia.fundwall.common.enums.TransResultStatusEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 卡单查寻Service
 * @author bazhandao
 * @date 2023-06-17
 */
@Service
@Slf4j
public class PendingOrderService {

    @Resource
    private TransLogService transLogService;
    
    @Resource
    private StageOrderService stageOrderService;
    
    @Resource
    private BfFlowService bfFlowService;

    @Resource
    private FundConfigService fundConfigService;

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private BizFlowProcessStatusService bizFlowProcessStatusService;

    @Resource
    private RepayPlanMapper repayPlanMapper;

    @Autowired
    private OrderManualHandlerService orderManualHandlerService;

    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 分页查寻付款卡单列表
     * @author bazhandao
     * @date 2023-06-17
     * @param req
     * @return
     */
    public PageResult<PendingRepayOrderResp> queryRepayPendingOrder(PendingRepayOrderReq req) {
        TransLogExample example = new TransLogExample();
        example.createCriteria().andBankEqualTo(req.getBank())
                .andCreatedAtGreaterThanOrEqualTo(req.getStartTime())
                .andCreatedAtLessThanOrEqualTo(req.getEndTime())
                .andResultEqualTo(TransResultStatusEnum.UNKNOWN.name())
                .andTransTypeIn(Arrays.asList(TransType.INCOME.name(), TransType.REPAY.name(), TransType.BATCH_DEDUCT.name()));
        com.github.pagehelper.Page<TransLog> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<TransLog> transLogList = transLogService.selectTransLogs(example);
        PageResult<PendingRepayOrderResp> resultPage = new PageResult<>();
        resultPage.setPageNum(req.getPageNum());
        resultPage.setPageSize(req.getPageSize());
        resultPage.setTotals((int) page.getTotal());
        resultPage.setTotalPages(page.getPages());
        PageHelper.clearPage();
        resultPage.setList(transLogList.stream().map(this::getRepayPendingOrder).filter(x -> Objects.equals(x.getResult(), TransResultStatusEnum.UNKNOWN.name())).collect(Collectors.toList()));
        return resultPage;
    }

    /**
     * 根据还款流水号查寻卡单信息
     * @author bazhandao
     * @date 2023-06-17
     * @param bizSerial
     * @return
     */
    public PendingRepayOrderResp getRepayPendingOrder(String bizSerial) {
        return getRepayPendingOrder(transLogService.findTransLogByBizSerial(bizSerial));
    }

    /**
     * 根据交易记录查寻放款卡单
     * @author bazhandao
     * @date 2023-06-17
     * @param transLog
     * @return
     */
    public PendingRepayOrderResp getRepayPendingOrder(TransLog transLog) {
        if (transLog == null || StringUtils.isBlank(transLog.getBizSerial())) {
            return PendingRepayOrderResp.builder()
                    .result("NOT_EXIST")
                    .build();
        }
        PendingRepayOrderResp resp = PendingRepayOrderResp.builder()
                .uid(transLog.getUid())
                .stageOrderNo(transLog.getStageOrderNo())
                .assertId(transLog.getAssetId())
                .assetAttribute(fundConfigService.ifLightAsset(transLog.getBank(), transLog.getAssetId()) ? "轻资产" : "重资产")
                .bank(transLog.getBank())
                .bankName(fundConfigService.getFundsPartner(transLog.getBank()).getBankName())
                .amount(transLog.getAmount() == null ? BigDecimal.ZERO : new BigDecimal(transLog.getAmount()).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP))
                .batchNo(transLog.getBatchNo())
                .beginStage(transLog.getBeginStage())
                .endStage(transLog.getEndStage())
                .deductChannel(transLog.getDeductChannel())
                .transType(transLog.getTransType())
                .subTransType(transLog.getSubTransType())
                .serialNo(transLog.getSerialNo())
                .merchDate(transLog.getMerchDate())
                .createdAt(transLog.getCreatedAt())
                .updateAt(transLog.getUpdatedAt())
                .message(transLog.getMessage())
                .result(transLog.getResult())
                .bizSerial(transLog.getBizSerial())
                .pendingAt("lending")
                .pendingAtDesc("资金")
                .build();
        if (Objects.equals(TransResultStatusEnum.UNKNOWN.name(), transLog.getResult())) {
            // 判断还款计划是否已还清
            RepayPlanExample example = new RepayPlanExample();
            example.createCriteria()
                    .andStageOrderNoEqualTo(transLog.getStageOrderNo())
                    .andStageNoEqualTo(transLog.getEndStage());
            List<RepayPlan> replayPlans = repayPlanMapper.selectByExample(example);
            RepayPlan plan = replayPlans.isEmpty() ? null : replayPlans.get(0);
            if (plan == null || (plan.getHbStatus() == 3 && plan.getFundStatus() == 3)) {
                // 还款计划已还清，直接返回SUCCESS
                resp.setResult(TransResultStatusEnum.SUCCESS.name());
                return resp;
            }
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByOrderAndFund(transLog.getStageOrderNo(), transLog.getBank());
        if (stageOrder != null) {
            resp.setLoanReceiptNo(stageOrder.getLoanReceiptNo());
        }
        BfFlowInfo flowInfo = bfFlowService.queryBfFlow(transLog.getBizSerial(), null);
        if (flowInfo != null) {
            resp.setBizFlowStatus(flowInfo.getExecStatus());
            resp.setBizFlowUpdatedAt(flowInfo.getUpdatedAt());
            BfProcessInfo processInfo = bfFlowService.queryProcessByBizSerialAndExecStatusNotEqual(transLog.getBizSerial(), BizFlowStatus.SUCCESS.name());
            if (processInfo != null) {
                resp.setProcessNode(processInfo.getBeanName());
                resp.setProcessMessage(processInfo.getLastHandleMsg());
            } else {
                BfExecution bfExecution = bfFlowService.findTop1ByBizSerialOrderByIdDesc(flowInfo.getBizSerial());
                if (bfExecution != null) {
                    String processNode = bizFlowProcessStatusService.getLastProcessNodeName(bfExecution.getFacts());
                    resp.setProcessNode(processNode);
                }
            }
        }
        return resp;
    }

    /**
     * 获取放款单状态
     * @author bazhandao
     * @date 2023-07-12
     * @param req
     * @return
     */
    public PendingStageOrderResp getStagePendingOrder(PendingStageOrderReq req) {
        StageOrder stageOrder = stageOrderService.getStageOrderByOrderAndFund(req.getStageOrderNo(), req.getBank());
        if (stageOrder == null) {
            // 可能是轻资产仅有授信记录,尝试加载授信记录
            return tryFetchCreditInfo(req);
        }
        PendingStageOrderResp resp = PendingStageOrderResp.builder()
                .uid(stageOrder.getUid())
                .accountNo(stageOrder.getAccountNo())
                .assetId(stageOrder.getAssetId())
                .assetAttribute(fundConfigService.ifLightAsset(req.getBank(), stageOrder.getAssetId()) ? "轻资产" : "重资产")
                .bank(stageOrder.getFund())
                .bizSerial(stageOrder.getBizSerial())
                .bizDate(stageOrder.getBizDate())
                .amount(stageOrder.getAmount())
                .fundStatus(stageOrder.getFundStatus())
                .hbStatus(stageOrder.getHbStatus())
                .lendCardNo(stageOrder.getLendCardNo())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .orderCreatedAt(stageOrder.getCreatedAt())
                .orderUpdatedAt(stageOrder.getUpdatedAt())
                .stageOrderNo(stageOrder.getStageOrderNo())
                .transSerial(stageOrder.getTransSerial())
                .totalStage(stageOrder.getTotalStage())
                .build();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        if (creditInfo != null) {
            resp.setCreditAt(creditInfo.getCreditAt());
            resp.setCreditAvaliableLimit(creditInfo.getCreditAvailableLimit());
            resp.setCreditBankAccountNo(creditInfo.getBankAccountNo());
            resp.setCreditCertNo(creditInfo.getCertNo());
            resp.setCreditCreatedAt(creditInfo.getCreatedAt());
            resp.setCreditUpdatedAt(creditInfo.getUpdatedAt());
            resp.setCreditLimit(creditInfo.getCreditLimit());
            resp.setCreditNo(creditInfo.getCreditNo());
            resp.setCreditRsv1(creditInfo.getRsv1());
            resp.setCreditRsv2(creditInfo.getRsv2());
            resp.setCreditRsv3(creditInfo.getRsv3());
            resp.setCreditStatus(creditInfo.getCreditStatus());
        }
        BfFlowInfo flowInfo = bfFlowService.queryBfFlow(stageOrder.getBizSerial(), null);
        if (flowInfo != null) {
            resp.setFlowCreatedAt(flowInfo.getCreatedAt());
            resp.setFlowUpdatedAt(flowInfo.getUpdatedAt());
            resp.setFlowStatus(flowInfo.getExecStatus());
            resp.setFlowBizKey(flowInfo.getBizKey());
            List<BfProcessInfo> processList = bfFlowService.queryProcessList(flowInfo.getBizSerial());
            if (!processList.isEmpty()) {
                BfProcessInfo info = processList.get(0);
                resp.setProcessCreatedAt(info.getCreatedAt());
                resp.setProcessUpdatedAt(info.getUpdatedAt());
                resp.setProcessMessage(info.getLastHandleMsg());
                resp.setProcessNode(info.getBeanName());
                resp.setProcessStatus(info.getExecStatus());
            } else {
                BfExecution bfExecution = bfFlowService.findTop1ByBizSerialOrderByIdDesc(flowInfo.getBizSerial());
                if (bfExecution != null) {
                    // 1.5流程
                    StageOrderLifeCycleNodeConfigBo confBo = bizFlowProcessStatusService.buildConfigBo(bfExecution.getFacts());
                    if (confBo != null) {
                        resp.setProcessCreatedAt(confBo.getCreatedAt());
                        resp.setProcessUpdatedAt(flowInfo.getUpdatedAt());
                        resp.setProcessNode(confBo.getNodeKey());
                        resp.setProcessStatus(confBo.getLifeCycleStatus());
                    }
                }
            }
        }
        TransLog transLog = transLogService.findTransLogByBizSerial(stageOrder.getBizSerial());
        if (transLog != null && StringUtils.isNotBlank(transLog.getMessage())) {
            resp.setProcessMessage(transLog.getMessage());
        }
        return resp;
    }

    /**
     * 兼容轻资产授信单,req.stageOrderNoc传的其实是uid
     * @author bazhandao
     * @date 2023-07-12
     * @param req
     * @return
     */
    private PendingStageOrderResp tryFetchCreditInfo(PendingStageOrderReq req) {
        PendingStageOrderResp resp = PendingStageOrderResp.builder()
                .uid(req.getStageOrderNo())
                .stageOrderNo(req.getStageOrderNo())
                .loanReceiptNo("轻资产授信")
                .assetAttribute(fundConfigService.ifLightAsset(req.getBank()) ? "轻资产" : "重资产")
                .bank(req.getBank())
                .build();
        // 兼容轻资产授信单,此时传入的req.stageOrderNoc传的其实是uid
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(req.getStageOrderNo(), req.getBank());
        if (creditInfo != null) {
            resp.setCreditAt(creditInfo.getCreditAt());
            resp.setCreditAvaliableLimit(creditInfo.getCreditAvailableLimit());
            resp.setCreditBankAccountNo(creditInfo.getBankAccountNo());
            resp.setCreditCertNo(creditInfo.getCertNo());
            resp.setCreditCreatedAt(creditInfo.getCreatedAt());
            resp.setCreditUpdatedAt(creditInfo.getUpdatedAt());
            resp.setCreditLimit(creditInfo.getCreditLimit());
            resp.setCreditNo(creditInfo.getCreditNo());
            resp.setCreditRsv1(creditInfo.getRsv1());
            resp.setCreditRsv2(creditInfo.getRsv2());
            resp.setCreditRsv3(creditInfo.getRsv3());
            resp.setCreditStatus(creditInfo.getCreditStatus());
            if (CreditStatusEnum.DENIED.name().equals(creditInfo.getCreditStatus())
                    || CreditStatusEnum.FAILURE.name().equals(creditInfo.getCreditStatus())
                    || "FAILED".equals(creditInfo.getCreditStatus())) {
                // 已明确的授信失败,订单置失败
                resp.setFundStatus(StageOrderStatus.FAILED.name());
                resp.setHbStatus(StageOrderStatus.FAILED.name());
            }
        }
        return resp;
    }

    /**
     * 根据入参数，查询一定时间范围的入账卡单设置失败
     * @author sea
     * @date 2024-05-17
     * @param
     * @return
     */
    public void incomeUnknownSetFailed(FundcoreBankRepayPausedRepairDto fundcoreBankRepayPausedRepairDto){
        log.info("入账卡单接口收到请求,执行参数为" + fundcoreBankRepayPausedRepairDto.toString());
        try {
            List<TransLog> transLogList = transLogService.getOverTimeRepayTransLog(fundcoreBankRepayPausedRepairDto.getBank(), fundcoreBankRepayPausedRepairDto.getHour());
            if (transLogList != null && transLogList.size() > 0) {
                List<TransLog> transLogsListPayOff = transLogList.stream().filter(this::ifFundPayOff).collect(Collectors.toList());
                log.info(fundcoreBankRepayPausedRepairDto.getBank() + "资方已结清但还款卡单的条数为: " + transLogsListPayOff.size());
                if (!CollectionUtils.isEmpty(transLogsListPayOff)) {
                    transLogsListPayOff.forEach(e -> orderManualHandlerService.setRepayResultFailed(e.getBizSerial(), "已对资结清分期入账卡单设置失败"));
                }
            }
        } catch (Exception e) {
            log.info("已结清还款卡单处理失败" + e.getMessage());
        }
    }

    Boolean ifFundPayOff(TransLog transLog) {
        try {
            List<StagePlan> stagePlanList = stagePlanService.listByStageScopeOrdered(transLog.getStageOrderNo(), transLog.getBeginStage(), transLog.getEndStage());
            return stagePlanList != null && stagePlanList.stream().allMatch(e -> StageOrderStatus.PAY_OFF.name().equals(e.getFundStatus()));
        } catch (Exception e) {
            return false;
        }
    }

}

