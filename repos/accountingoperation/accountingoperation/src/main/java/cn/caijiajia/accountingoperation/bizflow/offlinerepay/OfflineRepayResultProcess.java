package cn.caijiajia.accountingoperation.bizflow.offlinerepay;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineProcessExt;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveErrorCodeEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.offlinerepay.ReQueryEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.repository.OfflineRepayChargeRelationRepository;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OtherRepayFeatureService;
import cn.caijiajia.accountingoperation.service.repayreserve.HandleOfflineReserveRepayProcessService;
import cn.caijiajia.accountingoperation.service.repayreserve.NoticeCoreService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveStoreService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * <pre>
 * 线下还款RE结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/30
 */
@Service("offlineRepayResultProcess")
@Slf4j
public class OfflineRepayResultProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {
    @Autowired
    private Configs configs;
    protected static final String KEY = "offlineRepayResultProcess";
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;
    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;
    @Autowired
    private OfflineRepayService offlineRepayService;
    @Autowired
    private OfflineRepayOrderInfoService repayOrderInfoService;
    @Autowired
    private OtherRepayFeatureService otherRepayFeatureService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;


    @Autowired
    private NoticeCoreService noticeCoreService;
    @Override
    public ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                 OfflineRepayReserveContext context) {
        String reserveNo = context.getReserveNo();
        log.info("offlineRepayResultProcess start {} ", reserveNo);

        OfflineRepayReserveProcess repayReserveProcess = context.getRepayReserveProcess();
        String flag = getChargeOffGray(repayReserveProcess);
        processContext.getFacts().put("chargeOffGray", flag);
        OfflineRepayWorkOrderWithBLOBs workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(context.getRepayReserveProcess().getOfflineRepayWorkNo());
        ProcessResult processResult = handleResult(processContext, repayReserveProcess, workOrder);
        if (processResult != null) {
            return processResult;
        }

        //查询RE支付结果
        boolean result = false;
        // 只有RE查询了AO才能去查询RE，或者主动查询RE结果已经还款成功
        ReQueryEnum reQueryEnum = offlineRepayService.queryDeductBillBySuccess(workOrder, context.isNewMatchChargeUpLogSwitch());
        log.info("预约单:{},workOrderNo:{},reQueryEnum = {}", reserveNo, workOrder.getWorkOrderNo(), JSON.toJSONString(reQueryEnum));
        // 入账失败处理
        if(ReQueryEnum.FAIL.matches(reQueryEnum)){
            // 修改状态和异常描述
            offlineRepayReserveStoreService.updateStatus(repayReserveProcess, ReserveStatusEnum.FAIL,
                    ReserveErrorCodeEnum.RECORD_FAILED, ReserveErrorCodeEnum.RECORD_FAILED.getDesc());
            return successWithFalseFlag(processContext, KEY);
        }

        if (configs.getRepayReserveConfigBo().getForceQueryRepayEngine().contains(repayReserveProcess.getReserveNo())
                || offlineRepayReserveStoreService.reSuccess(repayReserveProcess.getReserveNo())
                || ReQueryEnum.SUCCESS.matches(reQueryEnum)) {
            log.info("还款成功后续处理");
            result = offlineRepayService.newRepayOfflineRepayWorkOrderPlans(workOrder, context.isNewMatchChargeUpLogSwitch());
        }
        Checker.checkBizFlow(result, reserveNo+":需要重试查询RE结果");

        //再查询本地状态处理bizflow
        processResult = handleResult(processContext, repayReserveProcess,
                offlineRepayWorkOrderService.selectByWorkOrderNo(context.getRepayReserveProcess().getOfflineRepayWorkNo()));
        if (processResult != null) {
            return processResult;
        }
        throw Checker.bizFlowRetryException(reserveNo+":需要重试查询RE结果");
    }

    /**
     * 销账灰度判断
     *
     * @param repayReserveProcess
     * @return
     */
    private String getChargeOffGray(OfflineRepayReserveProcess repayReserveProcess) {
        List<String> chargeOffGrayUidList = configs.getRepayReserveConfigBo().getChargeOffGrayUidList();
        String flag = "N";
        if (CollectionUtils.isEmpty(chargeOffGrayUidList)) {
            flag = "Y";
        }
        for (String uidOPreFix : chargeOffGrayUidList) {
            if (repayReserveProcess.getUid().startsWith(uidOPreFix)) {
                flag = "Y";
                break;
            }
        }
        return flag;
    }

    private ProcessResult handleResult(ProcessContext<OfflineRepayReserveContext> processContext,
                                       OfflineRepayReserveProcess repayReserveProcess,
                                       OfflineRepayWorkOrderWithBLOBs workOrder) {

        //入账成功
        if (WorkOrderStatusEnum.FINISHED.getBizName().equals(workOrder.getStatus())) {
            OfflineProcessExt offlineProcessExt = getOfflineProcessExt(repayReserveProcess.getUid(), repayReserveProcess.getExtend(), workOrder.getWorkOrderNo());
            OfflineRepayReserveProcess process = buildNewProcess(repayReserveProcess, offlineProcessExt);
            offlineRepayReserveStoreService.updateProcessById(process);
            repayReserveProcess.setReserveStatus(ReserveStatusEnum.SUCCESS.name());
            repayReserveProcess.setExtend(JSONObject.toJSONString(offlineProcessExt));
            // 保存他人代还香瓜特征数据
            otherRepayFeatureService.saveOtherRepayFeature(repayReserveProcess);
            return successWithTrueFlag(processContext, KEY);
        }
        //失败的场景
        if (WorkOrderStatusEnum.FAIL_SET.contains(workOrder.getStatus())) {
            offlineRepayReserveStoreService.updateStatus(repayReserveProcess, ReserveStatusEnum.FAIL,
                    ReserveErrorCodeEnum.OFFLINE_FAIL, ReserveErrorCodeEnum.OFFLINE_FAIL.getDesc());
            return successWithFalseFlag(processContext, KEY);
        }
        return null;
    }

    private static OfflineRepayReserveProcess buildNewProcess(OfflineRepayReserveProcess repayReserveProcess, OfflineProcessExt offlineProcessExt) {
        OfflineRepayReserveProcess process = new OfflineRepayReserveProcess();
        process.setId(repayReserveProcess.getId());
        if (offlineProcessExt != null) {
            process.setExtend(JSONObject.toJSONString(offlineProcessExt));
        }
        process.setReserveStatus(ReserveStatusEnum.SUCCESS.name());
        return process;
    }

    private OfflineProcessExt getOfflineProcessExt(String uid,String extend, String workOrderNo) {
        try {
            List<OfflineRepayOrderInfoBo> repayOrderInfoBos = repayOrderInfoService.selectByWorkOrderNo(workOrderNo);
            List<String> orderList = repayOrderInfoBos.stream().map(OfflineRepayOrderInfoBo::getOrderNo).collect(Collectors.toList());
            TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(uid, orderList, RangeType.L);

            List<OfflineProcessExt.RepayOrderInfo> repayOrderInfos = byUidBillsV2.getLoanList().stream().map(loanInfoNewItemFeignV2 -> OfflineProcessExt.RepayOrderInfo.builder()
                    .loanStatus(loanInfoNewItemFeignV2.getLoanStatus())
                    .orderNo(loanInfoNewItemFeignV2.getBillNo())
                    .paidOutDate(loanInfoNewItemFeignV2.getPaidOutDate())
                    .withDrowDate(loanInfoNewItemFeignV2.getWithdrawDate())
                    .build()).collect(Collectors.toList());

            OfflineProcessExt offlineProcessExt = HandleOfflineReserveRepayProcessService.getOfflineProcessExt(extend);
            if (offlineProcessExt == null) {
                offlineProcessExt = new OfflineProcessExt();
            }
            offlineProcessExt.setRepayOrderLists(repayOrderInfos);
            return offlineProcessExt;
        } catch (Exception e) {
            log.warn("获取预约单还款订单信息失败，uid:{},工单号：{}", uid, workOrderNo, e);
            return null;
        }
    }

    /**
     * 处理结果
     * @param repayReserveProcess 预约单
     * @param workOrder 工单
     */
    public void handleResult(OfflineRepayReserveProcess repayReserveProcess, OfflineRepayWorkOrderWithBLOBs workOrder) {

        //入账成功
        if (WorkOrderStatusEnum.FINISHED.getBizName().equals(workOrder.getStatus())) {
            OfflineProcessExt offlineProcessExt = getOfflineProcessExt(repayReserveProcess.getUid(), repayReserveProcess.getExtend(), workOrder.getWorkOrderNo());
            OfflineRepayReserveProcess process = buildNewProcess(repayReserveProcess, offlineProcessExt);
            offlineRepayReserveStoreService.updateProcessById(process);
            repayReserveProcess.setReserveStatus(ReserveStatusEnum.SUCCESS.name());
            repayReserveProcess.setExtend(JSONObject.toJSONString(offlineProcessExt));
            // 保存他人代还香瓜特征数据
            otherRepayFeatureService.saveOtherRepayFeature(repayReserveProcess);
        }
        //失败的场景
        if (WorkOrderStatusEnum.FAIL_SET.contains(workOrder.getStatus())) {
            offlineRepayReserveStoreService.updateStatus(repayReserveProcess, ReserveStatusEnum.FAIL,
                    ReserveErrorCodeEnum.OFFLINE_FAIL, ReserveErrorCodeEnum.OFFLINE_FAIL.getDesc());
        }
        // 修改预约单状态
        noticeCoreService.noticeCore(repayReserveProcess, Constants.INNER_INVOKE);
    }


    @Override
    public String getName() {
        return "线下还款结果查询";
    }
}
