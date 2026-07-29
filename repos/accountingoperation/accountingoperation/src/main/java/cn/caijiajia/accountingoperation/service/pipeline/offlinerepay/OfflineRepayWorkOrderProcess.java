package cn.caijiajia.accountingoperation.service.pipeline.offlinerepay;


import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStageOderResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.StagePlanStatusEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrder;
import cn.caijiajia.accountingoperation.service.StageService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.offlinerepay.TransferService;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayConfig;

/**
 * @author LiLinZhi
 * @date 2018-02-11 上午10:15
 */
@Slf4j
@Service
public class OfflineRepayWorkOrderProcess extends AbstractPipelineProcess {

    @Autowired
    private DefaultOfflineIncomeProcess defaultOfflineIncomeProcess;

    @Autowired
    private FoticRepayWorkOrderProcess foticRepayWorkOrderProcess;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private StageService stageService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private TransferService transferService;

    @Autowired
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        String workOrderNo = parameterMap.getPipelineTask().getSerial();
        log.info("OfflineRepayWorkOrderProcess process {}",workOrderNo);
        String[] stagePlanNoArrays;
        OfflineRepayWorkOrder workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
        if (Objects.isNull(workOrder)) {
            throw new CjjClientException(12001, "根据工单号找不到对应的工单信息");
        }
        // 1. 获取分期信息
        if (StringUtils.isNotBlank(workOrder.getStagePlanNos())) {
            stagePlanNoArrays = workOrder.getStagePlanNos().split(",");
        } else {
            List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrderNo);
            if (CollectionUtils.isEmpty(offlineRepayOrderInfoBos)) {
                throw new CjjClientException(12001, "根据工单号找不到对应的分期信息");
            }
            stagePlanNoArrays = offlineRepayOrderInfoBos.stream().map(OfflineRepayOrderInfoBo::getStagePlanNo).toArray(String[]::new);
        }

        List<OfflineStagePlanResp> stagePlans = loanRpcService.getStagePlan(stagePlanNoArrays, false);

        // 2. 校验
        checkSameUid(stagePlans, workOrderNo);

        OfflineRepayConfig config = configs.getOfflineRepayConfig();
        if(config.isProcessRecheck()) {
            if (!checkPlanStatusesOnlyContainThirdPaying(stagePlans)) {
                log.error("订单分期状态不是ThirdPaying。workOrderNo:{}", workOrderNo);
                return ProcessResult.builder().processExecStatus(PipelineExecStatus.PAUSED).build();
            }

            if (checkPlanStatusesNotContainWriteOff(stagePlans)) {
                log.error("订单分期状态已经被核销。workOrderNo:{}", workOrderNo);
                return ProcessResult.builder().processExecStatus(PipelineExecStatus.PAUSED).build();
            }
        }

        List<OfflineStageOderResp> needNoticeStageOrders = Lists.newArrayList();
        if (!commonService.checkPassNoticeBankPlanNo(stagePlans)) {
            Set<String> orderNos = stagePlans.stream().map(OfflineStagePlanResp::getOrderNo).collect(Collectors.toSet());

            List<StageOrderResp> stageOrderResps = Lists.newArrayList(orderNos).stream().map(orderNo -> loanRpcService.getStageOrder(orderNo)).collect(Collectors.toList());
            List<StageOrderResp> stageOrderRespList = stageOrderResps.stream().filter(stageOrderResp -> configs.getOfflineRepayNeedNoticeBanks().contains(stageOrderResp.getBank())).collect(Collectors.toList());
            needNoticeStageOrders = transferService.toOfflineStageOrderResp(stageOrderRespList);
        }

        if (CollectionUtils.isEmpty(needNoticeStageOrders)) {
            // no fotic or tbj
            return ProcessResult.builder()
                    .processExecStatus(PipelineExecStatus.DONE)
                    .nextProcess(defaultOfflineIncomeProcess)
                    .build();
        } else {
//            if (checkRepayAmountNotEnough(workOrder.getBalanceAmount(), stagePlans)) {
//                log.warn("工单金额小于应该入账金额不予入账，请核对工单号:{}", workOrder);
//                return ProcessResult.builder().processExecStatus(PipelineExecStatus.PAUSED).build();
//            }

            final List<String> needNoticeOrderNos = needNoticeStageOrders.stream().map(OfflineStageOderResp::getOrderNo).collect(Collectors.toList());

            List<String> foticStagePlanNos = stagePlans.stream().filter(input -> needNoticeOrderNos.contains(input.getOrderNo())).map(OfflineStagePlanResp::getStagePlanNo).collect(Collectors.toList());

            return ProcessResult.builder()
                    .processExecStatus(PipelineExecStatus.DONE)
                    .nextProcess(foticRepayWorkOrderProcess)
                    .resultParam(Lists.newArrayList(foticStagePlanNos)) //ImmutableList不能反序列,需转成ArrayList
                    .build();
        }
    }

    private void checkSameUid(List<OfflineStagePlanResp> stagePlans, String workOrderNo) {
        Set<String> uidSet = stagePlans.stream().map(OfflineStagePlanResp::getUid).collect(Collectors.toSet());
        if (uidSet.size() != 1) {
            throw new CjjClientException(12003, "分期计划不属于同一个人，请检查详情workOrderNo:", workOrderNo);
        }
    }

    @Override
    public String getName() {
        return "OfflineRepayWorkOrderProcess";
    }

    private boolean checkPlanStatusesOnlyContainThirdPaying(List<OfflineStagePlanResp> stagePlans) {
        Set<String> statusSet = stagePlans.stream().map(OfflineStagePlanResp::getStatus).collect(Collectors.toSet());

        return statusSet.size() == 1 && statusSet.contains(StagePlanStatusEnum.THIRD_PAYING.name());
    }

    private boolean checkPlanStatusesNotContainWriteOff(List<OfflineStagePlanResp> stagePlans) {
        for (OfflineStagePlanResp stagePlan : stagePlans) {
            if (stageService.isWriteOffStagePlan(stagePlan.getStatus())) {
                return true;
            }
        }
        return false;
    }

    private boolean checkRepayAmountNotEnough(Integer balanceAmount, List<OfflineStagePlanResp> stagePlanList) {
        if (balanceAmount <= 0) {
            return true;
        }
        Integer totalLeftAmount = 0;
        if (CollectionUtils.isNotEmpty(stagePlanList)) {
            totalLeftAmount = stagePlanList.stream().mapToInt(OfflineStagePlanResp::getLeftAmount).sum();
        }

        if (commonService.checkTempPassAllPayPlanNo(stagePlanList)) {
            return false;
        }

        return balanceAmount < totalLeftAmount;
    }

    /**
     * 配置临时分期号列表跳过通知资金组
     *
     * @param stagePlanList 分期列表
     * @return boolean
     */
    private boolean checkPassNoticeBankPlanNo(List<OfflineStagePlanResp> stagePlanList) {
        List<String> tempPassCheckPlanNoList = configs.getNotNoticeBankPlanNoList();

        return commonService.passCheck(stagePlanList, tempPassCheckPlanNoList);
    }
}
