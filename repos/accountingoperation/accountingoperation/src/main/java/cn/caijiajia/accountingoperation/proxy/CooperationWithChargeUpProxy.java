package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountentry.common.constant.accounting.EventEnum;
import cn.caijiajia.accountingoperation.common.bo.ChargeOffDetailBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.req.IncomeTradeQueryReq;
import cn.caijiajia.accountingoperation.common.resp.repayreverse.RepayReverseAccountTradResp;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayChargeRelation;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverse;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.repository.OfflineRepayChargeRelationRepository;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffDetailService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffTransLogService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.repayreverse.AoRepayReverseAccountTradeService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.loan.feignclient.proxy.InnerQueryProxy;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.standingbook.common.req.DeductEventReq;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * date 2019/10/24
 * time 上午11:35
 *
 * @author lilongsheng
 */
@Service
@Slf4j
@Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
public class CooperationWithChargeUpProxy {

    @Autowired
    private InnerQueryProxy innerQueryProxy;

    @Autowired
    private ChargeOffTransLogService chargeOffTransLogService;

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private ChargeOffDetailService chargeOffDetailService;

    @Autowired
    private AoRepayReverseAccountTradeService aoRepayReverseAccountTradeService;

    @Autowired
    private RepayReverseService repayReverseService;

    @Autowired
    private OfflineRepayChargeRelationRepository offlineRepayChargeRelationRepository;


    @Autowired
    private StandingBookFeignClient standingBookFeignClient;


    @Autowired
    private ChargeUpService chargeUpService;

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    /**
     * 有以下操作：
     * 更新溢缴款表、插入销账记录
     * <p>
     * 温馨提示：此时更新不关注溢缴款表状态，可能会导致线下还款报错
     * @param workOrderRepayReverseWithBLOBs 冲销工单信息
     * @param enterprise enterprise
     * @param chargeSubTypeEnum chargeSubTypeEnum
     */
    public void updateChargeUpOld(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs, String enterprise, ChargeSubTypeEnum chargeSubTypeEnum) {
        WorkOrderRepayReverseWithBLOBs repayReverseWorkOrder = workOrderRepayReverseWithBLOBs.get(0);
        String operator = workOrderRepayReverseWithBLOBs.get(0).getOperator();
        Map<String, List<WorkOrderRepayReverseWithBLOBs>> map = workOrderRepayReverseWithBLOBs.stream().collect(Collectors.groupingBy(WorkOrderRepayReverse::getStagePlanNo));
        for (Map.Entry<String, List<WorkOrderRepayReverseWithBLOBs>> entry : map.entrySet()) {
            List<String> workNos = entry.getValue().stream().map(WorkOrderRepayReverse::getIncomeSerial).collect(Collectors.toList());
            List<ChargeOffDetailBo> chargeOffDetailBos = chargeOffDetailService.getChargeOffDetailByOfflineRepayWorkOrderNoWith(entry.getKey(), workNos);
            if (CollectionUtils.isEmpty(chargeOffDetailBos)) {
                log.warn("冲销联动挂销账不能联动之前的销账记录，bankSerial{}", entry.getKey());
                return;
            }

            chargeOffDetailService.insertRecordWithRepayReverseByOfflineRepay(chargeOffDetailBos, repayReverseWorkOrder);
            Map<String, List<ChargeOffDetailBo>> bankSerialMap = chargeOffDetailBos.stream().collect(Collectors.groupingBy(ChargeOffDetailBo::getBankSerial));

            for (Map.Entry<String, List<ChargeOffDetailBo>> tempEntry : bankSerialMap.entrySet()) {
                int enterAmount = tempEntry.getValue().stream().mapToInt(ChargeOffDetailBo::getAmount).sum();
                String bankSerial = tempEntry.getKey();
                chargeOffTransLogService.insertRecordWithRepayReverseByOfflineRepay(enterAmount, bankSerial, repayReverseWorkOrder, operator);
                overFlowPaymentService.updateOverFlowPaymentWithRepayReverse(repayReverseWorkOrder, bankSerial, enterAmount, enterprise, chargeSubTypeEnum);
            }
        }
    }


    /**
     * 有以下操作：
     * 更新溢缴款表、插入销账记录
     * <p>
     * 温馨提示：此时更新不关注溢缴款表状态，可能会导致线下还款报错
     * @param workOrderRepayReverseWithBLOBs 冲销工单信息
     * @param enterprise enterprise
     * @param chargeSubTypeEnum chargeSubTypeEnum
     */
    public void updateChargeUp(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs, String enterprise, ChargeSubTypeEnum chargeSubTypeEnum) {
        WorkOrderRepayReverseWithBLOBs repayReverseWorkOrder = workOrderRepayReverseWithBLOBs.get(0);
        String incomeSerial = repayReverseWorkOrder.getIncomeSerial();
        boolean grayFlag = isGrayFlag(repayReverseWorkOrder);
        OfflineRepayChargeRelation offlineRepayChargeRelation = offlineRepayChargeRelationRepository.findOneByDeductNo(incomeSerial);
        // 走过新流程线下还款的和灰度内的uid,都走新流程
        if (Objects.nonNull(offlineRepayChargeRelation) || grayFlag) {
            List<WorkOrderRepayReverseWithBLOBs> collectWorkOrderRepayReverseWithBLOBs = workOrderRepayReverseWithBLOBs.stream().filter(
                    e -> TradeTypeEnum.REPAYMENT.getTcCode().equals(e.getTcCode())).collect(Collectors.toList());
            updateChargeUpNew(collectWorkOrderRepayReverseWithBLOBs, enterprise, chargeSubTypeEnum);
            // 推送台账
            if (Objects.nonNull(offlineRepayChargeRelation)) {
                pushRepayReverseInfoToStandBook(collectWorkOrderRepayReverseWithBLOBs, offlineRepayChargeRelation);
            } else {
                pushRepayReverseInfoToStandBookOldReserveProcess(collectWorkOrderRepayReverseWithBLOBs);
            }

        } else {
            updateChargeUpOld(workOrderRepayReverseWithBLOBs, enterprise, chargeSubTypeEnum);
        }
    }

    private void pushRepayReverseInfoToStandBookOldReserveProcess(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs) {
        List<String> stageList = workOrderRepayReverseWithBLOBs.stream().map(WorkOrderRepayReverseWithBLOBs::getStagePlanNo).collect(Collectors.toList());
        String incomeSerial = workOrderRepayReverseWithBLOBs.get(0).getIncomeSerial();
        List<ChargeOffDetailBo> chargeOffDetailBos = chargeOffDetailService.getChargeOffDetailByOfflineRepayWorkOrderNoWith(stageList, incomeSerial);
        Map<String, Integer> bankSerialAmountMap = chargeOffDetailBos.stream().collect(Collectors.groupingBy(ChargeOffDetailBo::getBankSerial, Collectors.summingInt(ChargeOffDetailBo::getAmount)));
        List<String> bankSerialList = new ArrayList<>(bankSerialAmountMap.keySet());
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryOverFlowPaymentByBankSerialList(bankSerialList);
        Map<String, OverFlowPayment> overFlowPaymentMap = overFlowPayments.stream().collect(Collectors.toMap(OverFlowPayment::getBankSerial, Function.identity()));
        bankSerialList.forEach(e -> pushRepayReverseInfoToStandBook(e, overFlowPaymentMap.get(e), bankSerialAmountMap.get(e), workOrderRepayReverseWithBLOBs.get(0)));
    }

    private void pushRepayReverseInfoToStandBook(String bankSerial, OverFlowPayment overFlowPayment, Integer totalAmount, WorkOrderRepayReverseWithBLOBs workOrderRepayReverse) {
        try {
            String deductNo = workOrderRepayReverse.getIncomeSerial();
            DeductEventReq deductEventReq = new DeductEventReq();
            String deductSerial = getDeductSerial(workOrderRepayReverse, bankSerial);
            deductEventReq.setDeductSerial(deductSerial);
            String customerNo = workOrderRepayReverse.getCustomerNo();
            String uid = personasFeignClientProxy.findCustomerByCustomerNo(customerNo).getUid();
            deductEventReq.setUid(uid);
            deductEventReq.setAmount(totalAmount);
            deductEventReq.setChannel(RepayWay.AO_OFFLINE.name());
            deductEventReq.setRepayChannel(WorkOrderTypeEnum.OFFLINE_REPAY.name());
            deductEventReq.setDeductTime(DateUtil.getCurrentByFormat());
            deductEventReq.setSource("accountingoperation");
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("workOrderNo", workOrderRepayReverse.getWorkOrderNo());
            jsonObject.put("event", EventEnum.REVERSE_DEDUCTION.name());
            jsonObject.put("originalDeductSerial", deductNo);
            String chargeUpChannelType = chargeUpService.geChargeUpChannelType(overFlowPayment.getChannel());
            jsonObject.put("chargeUpChannel", overFlowPayment.getChannel());
            jsonObject.put("chargeUpChannelType", chargeUpChannelType);
            deductEventReq.setExtraInfo(jsonObject.toJSONString());
            standingBookFeignClient.receiveDeductionRecord(deductEventReq);
        } catch (Exception e) {
            log.error("台账推送失败 deductNo{}", workOrderRepayReverse.getIncomeSerial(), e);
            throw new CjjClientException(12001, "台账推送失败,请联系相关开发人员", e);
        }
    }

    private static String getDeductSerial(WorkOrderRepayReverseWithBLOBs workOrderRepayReverse, String bankSerial) {
        String s = MD5Util.md5Hex(workOrderRepayReverse.getIncomeSerial() + bankSerial);
        String substring = s.substring(0, 10);
        return workOrderRepayReverse.getWorkOrderNo() + '_' + substring;
    }

    private void pushRepayReverseInfoToStandBook(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs, OfflineRepayChargeRelation offlineRepayChargeRelation) {
        WorkOrderRepayReverseWithBLOBs workOrderRepayReverse = workOrderRepayReverseWithBLOBs.get(0);
        int totalAmount = workOrderRepayReverseWithBLOBs.stream().mapToInt(WorkOrderRepayReverseWithBLOBs::getAmount).sum();
        OverFlowPayment overFlowPayment = overFlowPaymentService.getOverFlowPaymentByBankSerial(offlineRepayChargeRelation.getBankSerial());
        pushRepayReverseInfoToStandBook(offlineRepayChargeRelation.getBankSerial(), overFlowPayment, totalAmount, workOrderRepayReverse);

    }

    private boolean isGrayFlag(WorkOrderRepayReverseWithBLOBs repayReverseWorkOrder) {
        String stageOrderNo = repayReverseWorkOrder.getStageOrderNo();
        IncomeTradeQueryReq req = IncomeTradeQueryReq.builder().stageOrderNo(stageOrderNo).build();
        boolean grayFlag = repayReverseService.getGrayFlag(req);
        return grayFlag;
    }

    /**
     * 有以下操作：
     * 更新溢缴款表、插入销账记录
     * <p>
     * 温馨提示：此时更新不关注溢缴款表状态，可能会导致线下还款报错
     * @param workOrderRepayReverseWithBLOBs 冲销工单信息
     * @param enterprise enterprise
     * @param chargeSubTypeEnum chargeSubTypeEnum
     */
    public void updateChargeUpNew(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs, String enterprise, ChargeSubTypeEnum chargeSubTypeEnum) {
        WorkOrderRepayReverseWithBLOBs repayReverseWorkOrder = workOrderRepayReverseWithBLOBs.get(0);
        String operator = workOrderRepayReverseWithBLOBs.get(0).getOperator();
        Map<String, List<WorkOrderRepayReverseWithBLOBs>> map = workOrderRepayReverseWithBLOBs.stream().collect(Collectors.groupingBy(WorkOrderRepayReverse::getStagePlanNo));
        for (Map.Entry<String, List<WorkOrderRepayReverseWithBLOBs>> entry : map.entrySet()) {
            List<ChargeOffDetailBo> chargeOffDetailBos = Lists.newArrayList();
            String stagePlanNo = entry.getKey();
            List<String> incomeSerials = entry.getValue().stream().map(WorkOrderRepayReverse::getIncomeSerial).collect(Collectors.toList());
            List<OfflineRepayChargeRelation> offlineRepayChargeRelations = offlineRepayChargeRelationRepository.findAllByDeductNo(incomeSerials);
            List<String> incomeSerialsHaveRelation = offlineRepayChargeRelations.stream().map(OfflineRepayChargeRelation::getDeductNo).distinct().collect(Collectors.toList());
            List<String> incomeSerialsNotHaveRelation = incomeSerials.stream().filter(incomeSerial -> !incomeSerialsHaveRelation.contains(incomeSerial)).distinct().collect(Collectors.toList());
            // 老线下还款预约匹配逻辑
            List<ChargeOffDetailBo> chargeOffDetailBosNotHaveRelation = chargeOffDetailService.getChargeOffDetailByOfflineRepayWorkOrderNoWith(stagePlanNo, incomeSerialsNotHaveRelation);
            List<ChargeOffDetailBo> chargeOffDetailBosHaveRelation = chargeOffDetailService.getChargeOffDetailByIncomeSerialsHaveRelation(stagePlanNo, offlineRepayChargeRelations);
            log.info("chargeOffDetailBosNotHaveRelation:{},chargeOffDetailBosHaveRelation:{}", JSON.toJSONString(chargeOffDetailBosNotHaveRelation), JSON.toJSONString(chargeOffDetailBosHaveRelation));
            chargeOffDetailBos.addAll(chargeOffDetailBosNotHaveRelation);
            chargeOffDetailBos.addAll(chargeOffDetailBosHaveRelation);

            if (CollectionUtils.isEmpty(chargeOffDetailBos)) {
                log.warn("冲销联动挂销账不能联动之前的销账记录，bankSerial{}", entry.getKey());
                return;
            }

            chargeOffDetailService.insertRecordWithRepayReverseByOfflineRepay(chargeOffDetailBos, repayReverseWorkOrder);
            Map<String, List<ChargeOffDetailBo>> bankSerialMap = chargeOffDetailBos.stream().collect(Collectors.groupingBy(ChargeOffDetailBo::getBankSerial));

            for (Map.Entry<String, List<ChargeOffDetailBo>> tempEntry : bankSerialMap.entrySet()) {
                int enterAmount = tempEntry.getValue().stream().mapToInt(ChargeOffDetailBo::getAmount).sum();
                String bankSerial = tempEntry.getKey();
                chargeOffTransLogService.insertRecordWithRepayReverseByOfflineRepay(enterAmount, bankSerial, repayReverseWorkOrder, operator);
                overFlowPaymentService.updateOverFlowPaymentWithRepayReverse(repayReverseWorkOrder, bankSerial, enterAmount, enterprise, chargeSubTypeEnum);
            }
        }
    }


    /**
     * 数禾扣需要查询payment表
     *
     * @param workOrderRepayReverseWithBLOBs
     * @param enterprise
     */
    public void insertChargeUpWithShuhe(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs,
                                        String enterprise, ChargeSubTypeEnum chargeSubTypeEnum) {

        workOrderRepayReverseWithBLOBs.forEach(v -> {
            if (StringUtils.equals(v.getTcCode(), TradeTypeEnum.REPAYMENT.getTcCode())) {
                chargeOffTransLogService.insertRecordWithRepayReverseByShuhe(v);
                chargeOffDetailService.insertRecordWithRepayReverseByShuhe(v);
                overFlowPaymentService.insertRecordWithRepayReverseByShuhe(v, enterprise, chargeSubTypeEnum);
            }
        });
    }

    /**
     * 冲销联动挂销账
     *
     * @param workOrderRepayReverseWithBLOBs 冲销工单数据
     * @param enterprise
     */
    public void cooperationWithChargeUp(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs, String enterprise, ChargeSubTypeEnum chargeSubTypeEnum) {
        // 只为获取还款流水号对应还款类型
        Map<String, String> deductTypeMap = getDeductTypeMap(workOrderRepayReverseWithBLOBs);
        log.info("{}入账流水对应的渠道：{}", workOrderRepayReverseWithBLOBs.get(0).getWorkOrderNo(), JSON.toJSONString(deductTypeMap));
        for (Map.Entry<String, String> entry : deductTypeMap.entrySet()) {
            DeductTypeEnum deductTypeEnum = DeductTypeEnum.valueOf(entry.getValue());
            switch (deductTypeEnum) {
                case OFFLINE_REPAY:
                    updateChargeUp(workOrderRepayReverseWithBLOBs.stream().filter(v -> StringUtils.equals(entry.getKey(), v.getIncomeSerial())).collect(Collectors.toList()), enterprise, chargeSubTypeEnum);
                    break;
                case AUTO_DEDUCT:
                case MANUAL_REPAY:
                case MANUAL_DEDUCT_ALL:
                case MANUAL_PARTIAL_DEDUCT:
                    insertChargeUpWithShuhe(workOrderRepayReverseWithBLOBs.stream().filter(v -> StringUtils.equals(entry.getKey(), v.getIncomeSerial())).collect(Collectors.toList()), enterprise, chargeSubTypeEnum);
                    break;
                default:
                    break;
            }
        }

    }

    private Map<String, String> getDeductTypeMap(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs) {
        Map<String, String> incomeSerialMap = Maps.newHashMap();
        workOrderRepayReverseWithBLOBs.forEach(v -> {
            IncomeTradeQueryReq req = IncomeTradeQueryReq
                    .builder()
                    .incomeSerial(v.getIncomeSerial())
                    .stagePlanNo(v.getStagePlanNo())
                    .build();

            List<RepayReverseAccountTradResp> accountTradeResps =
                    aoRepayReverseAccountTradeService.selectRepayAccountTrade(req, false);

            if (org.springframework.util.CollectionUtils.isEmpty(accountTradeResps)) {
                log.warn("获取不到对应的还款类型请核对，请求参数：%s", JSON.toJSONString(req));
                throw new CjjClientException(12001, "获取不到对应的还款类型请核对");
            }
            // rsv2是incomeserial
            accountTradeResps.forEach(k -> {
                if (!incomeSerialMap.containsKey(k.getRsv2())) {
                    if (Objects.isNull(k.getDeductType())) {
                        throw new CjjClientException(12001, "还款类型无获取到");
                    }
                    incomeSerialMap.put(k.getRsv2(), k.getDeductType());
                }
            });
        });
        return incomeSerialMap;
    }
}
