package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.offlinerepay.SelectedBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeUpInfoBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayPlanDeductStatusService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 线下还款-销账节点
 * @author: xiajiyun
 * @createDate: 2021-07-05 5:29 下午
 */
@Service
@Slf4j
public class ChargeOffProcessService {

    @Autowired
    private ChargeOffService chargeOffService;

    @Autowired
    private HandleOfflineReserveRepayProcessService handleOfflineReserveRepayProcessService;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private OfflineRepayPlanDeductStatusService offlineRepayPlanDeductStatusService;

    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void process(ProcessContext<OfflineRepayReserveContext> processContext,
                        OfflineRepayReserveContext reserveProcess, ChargeSubTypeEnum chargeSubTypeEnum) {
        OfflineRepayReserveProcess process = reserveProcess.getRepayReserveProcess();
        String reserveNo = process.getReserveNo();
        String offlineRepayWorkNo = process.getOfflineRepayWorkNo();
        String status = process.getReserveStatus();
        Checker.checkBizFlow(StringUtils.isNotBlank(offlineRepayWorkNo), "预约记录的线下还款工单号异常！");
        Checker.checkBizFlow(ReserveStatusEnum.SUCCESS.name().equals(status), "预约记录的状态不正确");
        // 消除冻结金额
        List<SelectedBo> selectedBos = handleOfflineReserveRepayProcessService.updateOverFlowPaymentByFrozenAmount(process);

        // 多订单多流水，先匹配成功，却最后溢缴款金额不对--这里需要重置最新transfer_information的溢缴款金额
        // 查询工单
        OfflineRepayWorkOrderWithBLOBs workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(offlineRepayWorkNo);
        if(!Objects.isNull(workOrder)){
            String transferInformation = workOrder.getTransferInformation();
            List<JSONObject> jsonObjects = JSON.parseObject(transferInformation, new TypeReference<List<JSONObject>>() {
            });
            List<String> bankSerials = jsonObjects.stream().map(jsonObject -> jsonObject.getString("bankSerial")).collect(Collectors.toList());
            // 查询溢缴款
            List<OverFlowPayment> overFlowPayments = handleOfflineReserveRepayProcessService.selectOverFlowPayment(bankSerials);
            log.info("overFlowPayments = {}", JSON.toJSONString(overFlowPayments));
            for (JSONObject jsonObject: jsonObjects) {
                for (OverFlowPayment overFlowPayment: overFlowPayments) {
                    if(overFlowPayment.getBankSerial().equals(jsonObject.getString("bankSerial"))){
                        jsonObject.put("overFlowAmount", overFlowPayment.getOverFlowAmount() - overFlowPayment.getFrozenAmount());
                    }
                }
            }
            String transferInf = JSON.toJSONString(jsonObjects);
            log.info("重置最新transfer_information的溢缴款金额 = {}", transferInf);
            if(StringUtils.isNotBlank(transferInf)){
                offlineRepayWorkOrderService.updateTransferInformation(workOrder.getId(), transferInf);
                log.info("更新transfer_information成功");
            }
        }

        // 销账
        chargeOffService.chargeOffBySystem(offlineRepayWorkNo, chargeSubTypeEnum, reserveProcess.isNewMatchChargeUpLogSwitch());
        log.info("销账成功:{} {}", reserveNo, offlineRepayWorkNo);

        // 有冻结金额的流水，将状态再冻结
        handleOfflineReserveRepayProcessService.updateOverFlowPaymentByStatus(selectedBos, true);

    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void processV2(OfflineRepayReserveContext reserveProcess, ChargeSubTypeEnum chargeSubTypeEnum) {
        // 实际入账金额
        Integer repaymentTotal = offlineRepayPlanDeductStatusService.getRepaymentTotal(reserveProcess.getRepayReserveProcess().getOfflineRepayWorkNo(),
                Lists.newArrayList(WorkOrderStatusEnum.FINISHED.name()));

        OfflineRepayReserveProcess process = reserveProcess.getRepayReserveProcess();
        String reserveNo = process.getReserveNo();
        String offlineRepayWorkNo = process.getOfflineRepayWorkNo();
        String status = process.getReserveStatus();
        Checker.checkBizFlow(StringUtils.isNotBlank(offlineRepayWorkNo), "预约记录的线下还款工单号异常！");
        Checker.checkBizFlow(ReserveStatusEnum.SUCCESS.name().equals(status), "预约记录的状态不正确");
        // 消除冻结金额
        List<SelectedBo> selectedBos = handleOfflineReserveRepayProcessService.updateOverFlowPaymentByFrozenAmount(process);

        // 总冻结金额
        int allFrozenAmt = selectedBos.stream().mapToInt(SelectedBo::getRepayAmount).sum();
        CjjClientPreconditions.checkArgument(allFrozenAmt == repaymentTotal, String.format("%s 销账金额异常，锁定金额：%s，实入金额：%s"
                , offlineRepayWorkNo, allFrozenAmt, repaymentTotal));

        // 使用本次冻结金额销账
        List<ChargeUpInfoBo> chargeUpInfoBos = selectedBos.stream().map(selectedBo -> {
            ChargeUpInfoBo chargeUpInfoBo = new ChargeUpInfoBo();
            chargeUpInfoBo.setBankSerial(selectedBo.getBankSerial());
            chargeUpInfoBo.setChannel(selectedBo.getChannel());
            chargeUpInfoBo.setOverFlowAmount(selectedBo.getRepayAmount());
            chargeUpInfoBo.setSelfPay(selectedBo.getSelfPay());
            return chargeUpInfoBo;
        }).collect(Collectors.toList());

        // 查询工单
        OfflineRepayWorkOrderWithBLOBs workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(offlineRepayWorkNo);

        // 销账
        chargeOffService.chargeOff(workOrder, chargeUpInfoBos, chargeSubTypeEnum);
        log.info("销账成功:{} {}", reserveNo, offlineRepayWorkNo);

        // 有冻结金额的流水，将状态再冻结
        handleOfflineReserveRepayProcessService.updateOverFlowPaymentByStatus(selectedBos, true);

    }

}
