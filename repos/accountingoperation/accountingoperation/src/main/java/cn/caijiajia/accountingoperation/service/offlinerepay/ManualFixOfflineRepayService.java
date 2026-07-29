package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.common.bo.ChargeOffDetailBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeOffTransLogBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeUpInfoBo;
import cn.caijiajia.accountingoperation.common.bo.OverFlowPaymentBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.ChargeOffStatusEnum;
import cn.caijiajia.accountingoperation.constant.ChargeOffTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.ChargeOffTransLogMapper;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.proxy.ChargeUpProxy;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * date 2019/12/12
 * time 上午10:01
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class ManualFixOfflineRepayService {
    @Autowired
    private ChargeOffTransLogMapper chargeOffTransLogMapper;

    @Autowired
    private OfflineRepayPlanDeductStatusService offlineRepayPlanDeductStatusService;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private ChargeUpProxy chargeUpProxy;

    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Autowired
    private ChargeOffService chargeOffService;

    public void fixOfflineRepayAmount(String workNos, ChargeSubTypeEnum chargeSubTypeEnum) {
        if (StringUtils.isBlank(workNos)) {
            return;
        }
        String[] splits = workNos.split(",");
        List<String> workOrderNoList = new ArrayList<>(Arrays.asList(splits));
        workOrderNoList.forEach(workNo->{
            this.fixAmount(workNo, chargeSubTypeEnum);
        });
    }

    /**
     * 根据销账记录把溢缴款加回去，再用正确公式销一次
     *
     * @param workNo
     */
    private void fixAmount(String workNo, ChargeSubTypeEnum chargeSubTypeEnum) {
        ChargeOffTransLogExample example = new ChargeOffTransLogExample();
        example.createCriteria().andWorkNoEqualTo(workNo);
        List<ChargeOffTransLog> chargeOffTransLogs = chargeOffTransLogMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(chargeOffTransLogs)) {
            return;
        }

        Date chargeOffDate = chargeOffTransLogs.get(0).getChargeOffDate();
        String chargeOffId = chargeOffTransLogs.get(0).getChargeOffId();
        Map<String, Integer> bankSerialAmountChargeOffMap = Maps.newHashMap();
        List<OverFlowPayment> newRecords = Lists.newArrayList();

        chargeOffTransLogs.forEach(v -> bankSerialAmountChargeOffMap.put(v.getBankSerial(), v.getAmount()));
        for (Map.Entry<String, Integer> entry : bankSerialAmountChargeOffMap.entrySet()) {
            OverFlowPaymentExample example1 = new OverFlowPaymentExample();
            example1.createCriteria().andBankSerialEqualTo(entry.getKey());
            List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example1);
            if (CollectionUtils.isEmpty(overFlowPayments)) {
                break;
            }
            OverFlowPayment overFlowPayment = overFlowPayments.get(0);
            OverFlowPayment newRecord = new OverFlowPayment();
            newRecord.setOverFlowAmount(overFlowPayment.getOverFlowAmount() + entry.getValue());
            newRecord.setEnterAmount(overFlowPayment.getEnterAmount() - entry.getValue());
            newRecord.setId(overFlowPayment.getId());
            newRecord.setBankSerial(overFlowPayment.getBankSerial());
            newRecords.add(newRecord);
        }

        List<OfflineRepayWorkOrderWithBLOBs> workOrders = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workNo);
        if (CollectionUtils.isNotEmpty(workOrders)) {
            OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = workOrders.get(0);
            String transferInformation = offlineRepayWorkOrderWithBLOBs.getTransferInformation();
            String workOrderNo = offlineRepayWorkOrderWithBLOBs.getWorkOrderNo();
            // 获取挂账信息
            ArrayList<ChargeUpInfoBo> chargeUpInfoBos = JSON.parseObject(transferInformation, new TypeReference<ArrayList<ChargeUpInfoBo>>() {
            });
            // 实际入账金额
            Integer repaymentTotal = offlineRepayPlanDeductStatusService.getRepaymentTotal(workOrderNo, Lists.newArrayList(WorkOrderStatusEnum.FINISHED.name()));
            if (Objects.isNull(repaymentTotal)) {
                throw new CjjClientException(12001, "入账失败，请核对");
            }
            // 销账记录增加分期号字段
            List<OfflineRepayPlanDeductStatus> deductRecords = chargeUpProxy.selectPlanDeductRecords(workOrderNo, WorkOrderStatusEnum.FINISHED.name());
            if (CollectionUtils.isEmpty(deductRecords)) {
                throw new CjjClientException(12001, String.format("线下还款记录异常，工单号：%s", workOrderNo));
            }
            int sumOrerFlowAmount = chargeUpInfoBos.stream().mapToInt(ChargeUpInfoBo::getOverFlowAmount).sum();
            if (repaymentTotal > sumOrerFlowAmount) {
                log.error("实际入账金额大于选取挂账记录的溢缴款之和，操作非法，请核对数据,workOrderNo:{},挂账记录:{},实际入账金额:{}", workOrderNo, JSONObject.toJSONString(chargeUpInfoBos), repaymentTotal);
                throw new CjjClientException(1234, "实际入账金额大于选取挂账记录的溢缴款之和，操作非法，请核对数据");
            }

            Map<String, Integer> planAmountMap = Maps.newHashMap();
            deductRecords.forEach(v -> planAmountMap.put(v.getStagePlanNo(), v.getAmount()));
            Map<String, Integer> repaidAmountMap = Maps.newHashMap();

            List<ChargeOffDetailBo> chargeOffDetailBos = Lists.newArrayList();
            for (ChargeUpInfoBo chargeUpInfoBo : chargeUpInfoBos) {
                Integer overFlowAmount = chargeUpInfoBo.getOverFlowAmount();

                for (Map.Entry<String, Integer> entry : planAmountMap.entrySet()) {
                    if (overFlowAmount <= 0) {
                        break;
                    }
                    String stagePlanNo = entry.getKey();
                    Integer amount = entry.getValue();
                    Integer repaidAmount = repaidAmountMap.get(stagePlanNo) == null ? 0 : repaidAmountMap.get(stagePlanNo);
                    Integer leftAmount = amount - repaidAmount;
                    if (leftAmount > 0) {
                        ChargeOffDetailBo chargeOffDetailBo = new ChargeOffDetailBo();
                        Integer repayAmount;
                        if (overFlowAmount > leftAmount) {
                            repayAmount = leftAmount;
                        } else {
                            repayAmount = overFlowAmount;
                        }
                        overFlowAmount -= leftAmount;
                        repaidAmountMap.put(stagePlanNo, repaidAmount + repayAmount);

                        chargeOffDetailBo.setTransSerial(UUID.randomUUID().toString());
                        chargeOffDetailBo.setWorkNo(workOrderNo);
                        chargeOffDetailBo.setChargeOffId(chargeOffId);
                        chargeOffDetailBo.setChargeOffType(ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name());
                        chargeOffDetailBo.setStatus(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
                        chargeOffDetailBo.setChargeOffDate(chargeOffDate);
                        chargeOffDetailBo.setStagePlanNo(stagePlanNo);
                        chargeOffDetailBo.setBankSerial(chargeUpInfoBo.getBankSerial());
                        chargeOffDetailBo.setAmount(repayAmount);
                        chargeOffDetailBos.add(chargeOffDetailBo);
                    }
                }
            }
            Map<String, List<ChargeOffDetailBo>> map = chargeOffDetailBos.stream().collect(Collectors.groupingBy(ChargeOffDetailBo::getBankSerial));
            List<ChargeOffTransLogBo> chargeOffTransLogBos = Lists.newArrayList();
            List<OverFlowPaymentBo> overFlowPaymentBos = Lists.newArrayList();
            for (Map.Entry<String, List<ChargeOffDetailBo>> entry : map.entrySet()) {
                List<ChargeOffDetailBo> chargeOffDetailBoList = entry.getValue();
                int stagePlanAmount = chargeOffDetailBoList.stream().mapToInt(ChargeOffDetailBo::getAmount).sum();
                buildOverFlowPaymentBo(workOrderNo, newRecords, entry.getKey(), stagePlanAmount, overFlowPaymentBos);
                chargeOffService.buildChargeOffTransLogBos(chargeOffTransLogBos, chargeOffDetailBoList, stagePlanAmount);
            }

            chargeUpProxy.fixRecord(chargeOffDetailBos, overFlowPaymentBos, chargeOffTransLogBos, chargeSubTypeEnum);
        }
    }

    private void buildOverFlowPaymentBo(String workOrderNo, List<OverFlowPayment> overFlowPayments, String bankSerial, int stagePlanAmount, List<OverFlowPaymentBo> overFlowPaymentBos) {
        OverFlowPaymentBo overFlowPaymentBo = new OverFlowPaymentBo();
        for (OverFlowPayment v : overFlowPayments) {
            if (StringUtils.equals(v.getBankSerial(), bankSerial)) {
                Integer tempEnterAmount = Objects.isNull(v.getEnterAmount()) ? 0 : v.getEnterAmount();
                int enterAmount = tempEnterAmount + stagePlanAmount;
                int overFlowAmount = v.getOverFlowAmount() - stagePlanAmount;
                overFlowPaymentBo.setId(v.getId());
                overFlowPaymentBo.setEnterAmount(enterAmount);
                overFlowPaymentBo.setOverFlowAmount(overFlowAmount);
                overFlowPaymentBo.setWorkNo(workOrderNo);
                if (overFlowAmount == 0) {
                    overFlowPaymentBo.setStatus(ChargeOffStatusEnum.SYSTEM_CHARGE_OFF.name());
                } else {
                    overFlowPaymentBo.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
                }
                overFlowPaymentBos.add(overFlowPaymentBo);
            }
        }
    }
}
