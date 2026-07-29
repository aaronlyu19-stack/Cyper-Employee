package cn.caijiajia.accountingoperation.service.pipeline.offlinerepay;

import cn.caijiajia.accountingoperation.bo.offlinerepay.RepayResultBo;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStageOderResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.offlinerepay.TransferService;
import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author LiLinZhi
 * @date 2018-02-11 下午4:14
 */
@Slf4j
@Component
public class QueryFoticOfflineRepayProcess extends AbstractPipelineProcess {

    @Autowired
    private FoticRepayWorkOrderProcess foticRepayWorkOrderProcess;

    @Autowired
    private DefaultOfflineIncomeProcess defaultOfflineIncomeProcess;

    @Autowired
    private PipelineService pipelineService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private TransferService transferService;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        String workOrderNo = parameterMap.getPipelineTask().getSerial();
        OfflineRepayWorkOrderWithBLOBs order = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
        log.info("QueryFoticOfflineRepayProcess process {}",workOrderNo);
        if(offlineRepayWorkOrderService.isCallReAndEarlyRepay(order)){
            return processNew(workOrderNo,parameterMap);
        }else{
            return processOld(parameterMap);
        }

    }

    private  ProcessResult processNew(String workOrderNo,ProcessParameter parameterMap){
        JSONObject resultParam = (JSONObject) parameterMap.getResultParam();

        String bizSerial = resultParam.getString("bizSerial");

        String stageOrderNo = resultParam.getString("stageOrderNo");
        JSONArray jsonArrayfoticStagePlanNos = resultParam.getJSONArray("foticStagePlanNos");
        List<String> foticStagePlanNos = jsonArrayfoticStagePlanNos.toJavaList(String.class);

        final String currentPlanNo = foticStagePlanNos.get(0);
        /*
         * 跳过通知bank步骤
         */
        OfflineStagePlanResp offlineStagePlanResp = new OfflineStagePlanResp();
        offlineStagePlanResp.setStagePlanNo(currentPlanNo);
        if (commonService.checkPassNoticeBankPlanNo(Lists.newArrayList(offlineStagePlanResp))) {
            return ProcessResult.builder()
                    .nextProcess(defaultOfflineIncomeProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .build();
        }

        StageOrderResp stageOrderResp = loanRpcService.getStageOrder(stageOrderNo);
        OfflineStageOderResp offlineStageOderResps = transferService.toOfflineStageOrderResp(Lists.newArrayList(stageOrderResp)).get(0);

        QueryTradeReq queryTradeReq = buildQueryTradeReq(offlineStageOderResps, bizSerial);

        RepayResultBo repayResultBo = commonService.queryRepayStatus(queryTradeReq);
        log.info("QueryFoticOfflineRepayProcess process {} status={}",workOrderNo,repayResultBo.getResult());
        if (TransResultStatus.SUCCESS.toString().equals(repayResultBo.getResult())) {
                return ProcessResult.builder()
                        .nextProcess(defaultOfflineIncomeProcess)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .build();
        } else if (TransResultStatus.FAILED.toString().equals(repayResultBo.getResult())) {
            pipelineService.checkFoticOfflineRepayExp(parameterMap);
            return ProcessResult.builder()
                    .nextProcess(foticRepayWorkOrderProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .resultParam(foticStagePlanNos)
                    .build();
        } else if (TransResultStatus.NOT_FOUND.toString().equals(repayResultBo.getResult())) {
            pipelineService.checkFoticOfflineRepayExp(parameterMap);
            Integer order = parameterMap.getOrder();
            if (Objects.nonNull(order) && order > configs.getOfflineRepayProcessExceptionLimit()) {
                return ProcessResult.builder()
                        .nextProcess(foticRepayWorkOrderProcess)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .resultParam(foticStagePlanNos)
                        .build();
            } else {
                pipelineService.checkFoticOfflineRepayExp(parameterMap);
                return ProcessResult.builder()
                        .processExecStatus(PipelineExecStatus.PAUSED)
                        .build();
            }
        } else {
            pipelineService.checkFoticOfflineRepayExp(parameterMap);
            return ProcessResult.builder()
                    .processExecStatus(PipelineExecStatus.PAUSED)
                    .build();
        }
    }

    private  ProcessResult processOld(ProcessParameter parameterMap){
        JSONObject resultParam = (JSONObject) parameterMap.getResultParam();

        String bizSerial = resultParam.getString("bizSerial");

        String stageOrderNo = resultParam.getString("stageOrderNo");
        JSONArray jsonArrayfoticStagePlanNos = resultParam.getJSONArray("foticStagePlanNos");
        List<String> foticStagePlanNos = jsonArrayfoticStagePlanNos.toJavaList(String.class);

        final String currentPlanNo = foticStagePlanNos.get(0);
        /*
         * 跳过通知bank步骤
         */
        OfflineStagePlanResp offlineStagePlanResp = new OfflineStagePlanResp();
        offlineStagePlanResp.setStagePlanNo(currentPlanNo);
        if (commonService.checkPassNoticeBankPlanNo(Lists.newArrayList(offlineStagePlanResp))) {
            return ProcessResult.builder()
                    .nextProcess(defaultOfflineIncomeProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .build();
        }

        StageOrderResp stageOrderResp = loanRpcService.getStageOrder(stageOrderNo);
        OfflineStageOderResp offlineStageOderResps = transferService.toOfflineStageOrderResp(Lists.newArrayList(stageOrderResp)).get(0);

        QueryTradeReq queryTradeReq = buildQueryTradeReq(offlineStageOderResps, bizSerial);

        RepayResultBo repayResultBo = commonService.queryRepayStatus(queryTradeReq);


        if (TransResultStatus.SUCCESS.toString().equals(repayResultBo.getResult())) {
            List<String> leftStagePlanNos = foticStagePlanNos.stream().filter(input -> !input.equals(currentPlanNo)).collect(Collectors.toList());

            if (CollectionUtils.isEmpty(leftStagePlanNos)) {
                return ProcessResult.builder()
                        .nextProcess(defaultOfflineIncomeProcess)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .build();
            } else {
                return ProcessResult.builder()
                        .nextProcess(foticRepayWorkOrderProcess)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .resultParam(Lists.newArrayList(leftStagePlanNos))
                        .build();
            }
        } else if (TransResultStatus.FAILED.toString().equals(repayResultBo.getResult())) {
            pipelineService.checkFoticOfflineRepayExp(parameterMap);
            return ProcessResult.builder()
                    .nextProcess(foticRepayWorkOrderProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .resultParam(foticStagePlanNos)
                    .build();
        } else if (TransResultStatus.NOT_FOUND.toString().equals(repayResultBo.getResult())) {
            pipelineService.checkFoticOfflineRepayExp(parameterMap);
            Integer order = parameterMap.getOrder();
            if (Objects.nonNull(order) && order > configs.getOfflineRepayProcessExceptionLimit()) {
                return ProcessResult.builder()
                        .nextProcess(foticRepayWorkOrderProcess)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .resultParam(foticStagePlanNos)
                        .build();
            } else {
                pipelineService.checkFoticOfflineRepayExp(parameterMap);
                return ProcessResult.builder()
                        .processExecStatus(PipelineExecStatus.PAUSED)
                        .build();
            }
        } else {
            pipelineService.checkFoticOfflineRepayExp(parameterMap);
            return ProcessResult.builder()
                    .processExecStatus(PipelineExecStatus.PAUSED)
                    .build();
        }
    }

    @Override
    public String getName() {
        return "QueryFoticOfflineRepayProcess";
    }

    private QueryTradeReq buildQueryTradeReq(OfflineStageOderResp stageOrder, String bizSerial) {
        QueryTradeReq req = new QueryTradeReq();
        req.setBank(stageOrder.getBank());
        req.setBizSerial(bizSerial);
        req.setForceQuery(false);
        req.setStageOrderNo(stageOrder.getOrderNo());
        req.setAccountNo(stageOrder.getAccountNo());
        req.setUid(stageOrder.getUid());
        return req;
    }


}
