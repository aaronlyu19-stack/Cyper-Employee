package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bizflow.offlinerepay.OfflineRepayChargeOffProcess;
import cn.caijiajia.accountingoperation.common.bo.ChargeOffDetailBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeOffTransLogBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeUpInfoBo;
import cn.caijiajia.accountingoperation.common.bo.OverFlowPaymentBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.ConfirmChargeOffReq;
import cn.caijiajia.accountingoperation.common.req.IncomeTradeQueryReq;
import cn.caijiajia.accountingoperation.common.resp.IncomeTradeResp;
import cn.caijiajia.accountingoperation.common.resp.chargeoff.ChargeOffWorkOrderDetailResp;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.mapper.ChargeOffWorkOrderMapper;
import cn.caijiajia.accountingoperation.proxy.ChargeUpProxy;
import cn.caijiajia.accountingoperation.repository.OfflineRepayChargeRelationRepository;
import cn.caijiajia.accountingoperation.service.PostLoanService;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayPlanDeductStatusService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.remittance.OrderInfoService;
import cn.caijiajia.accountingoperation.service.repayreserve.ChargeOffProcessService;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.util.DateUtil.HMS;

/**
 * @Date 2019/2/19
 * @Time 下午7:41
 * @Author LiLongsheng
 */
@Service
@Slf4j
public class ChargeOffService {

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private OfflineRepayPlanDeductStatusService offlineRepayPlanDeductStatusService;

    @Autowired
    private ChargeUpProxy chargeUpProxy;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private ChargeOffWorkOrderSercice chargeOffWorkOrderSercice;

    @Autowired
    private ChargeOffDetailService chargeOffDetailService;

    @Autowired
    private ChargeOffWorkOrderMapper chargeOffWorkOrderMapper;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private ChargeOffTransLogService chargeOffTransLogService;

    @Autowired
    private OfflineRepayService offlineRepayService;

    @Autowired
    private PostLoanService postLoanService;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private RepayReverseService repayReverseService;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private OfflineRepayChargeRelationRepository offlineRepayChargeRelationRepository;

    @Autowired
    private ChargeOffProcessService offlineRepayChargeOffProcess;

    private static List<String> CHARGE_OFF_BPM_FINISHED_STATUS =
            Lists.newArrayList(WorkOrderStatusEnum.FINISHED.name(), WorkOrderStatusEnum.EXCEPTION.name());

    /**
     * 销账
     * @param workOrderNo 工单号
     * @param chargeSubTypeEnum 销账子类型
     * @param newMatchChargeUpLogSwitch 开关
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void chargeOffBySystem(String workOrderNo, ChargeSubTypeEnum chargeSubTypeEnum, boolean newMatchChargeUpLogSwitch) {
        List<OfflineRepayWorkOrderWithBLOBs> workOrders = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo);
        if (CollectionUtils.isNotEmpty(workOrders)) {
            chargeOffUpdateRecord(workOrders, chargeSubTypeEnum, newMatchChargeUpLogSwitch);

        } else {
            log.warn("不存在该工单号信息，请查看workOrderNo:{}", workOrderNo);
            throw new CjjClientException(10101, "不存在该工单号信息，请查看");
        }
    }

    private void chargeOffUpdateRecord(List<OfflineRepayWorkOrderWithBLOBs> workOrders, ChargeSubTypeEnum chargeSubTypeEnum, boolean newMatchChargeUpLogSwitch) {
        OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = workOrders.get(0);
        String transferInformation = offlineRepayWorkOrderWithBLOBs.getTransferInformation();
        ArrayList<ChargeUpInfoBo> chargeUpInfoBos = JSON.parseObject(transferInformation, new TypeReference<ArrayList<ChargeUpInfoBo>>() {
        });
        if (newMatchChargeUpLogSwitch) {
            chargeOffNew(offlineRepayWorkOrderWithBLOBs, chargeUpInfoBos, chargeSubTypeEnum);
        } else {
            chargeOff(offlineRepayWorkOrderWithBLOBs, chargeUpInfoBos, chargeSubTypeEnum);
        }
    }

    /**
     * 销账
     * @param offlineRepayWorkOrderWithBLOBs 工单
     * @param chargeUpInfoBos 销账信息
     * @param chargeSubTypeEnum 销账子类型
     */
    public void chargeOffNew(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs, List<ChargeUpInfoBo> chargeUpInfoBos, ChargeSubTypeEnum chargeSubTypeEnum) {
        String workOrderNo = offlineRepayWorkOrderWithBLOBs.getWorkOrderNo();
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
        // 查询所有的扣款流水
        List<String> incomeSerialsByWorkOrderNo = offlineRepayService.getIncomeSerialsByWorkOrderNo(workOrderNo);
        if (CollectionUtils.isEmpty(incomeSerialsByWorkOrderNo)) {
            log.error("该工单下没有扣款流水，请核对数据,workOrderNo:{}", workOrderNo);
            throw new CjjClientException(1234, "该工单下没有扣款流水，请核对数据");
        }
        // 调用loancore查询入账明细
        List<IncomeTradeResp> incomeTradeInfo = getIncomeTradeInfo(incomeSerialsByWorkOrderNo);
        // 更新扣款-银行流水关系表入账金额
        updateOfflineRepayChargeRelation(incomeTradeInfo, workOrderNo);
        // 获取分期维度销账明细
        List<ChargeOffDetailBo> chargeOffDetailBos = getChargeOffDetailBos(offlineRepayWorkOrderWithBLOBs, chargeUpInfoBos, incomeTradeInfo);

        // 获取流水维度销账记录
        List<ChargeOffTransLogBo> chargeOffTransLogBos = Lists.newArrayList();
        List<OverFlowPaymentBo> overFlowPaymentBos = Lists.newArrayList();
        Map<String, List<ChargeOffDetailBo>> map = chargeOffDetailBos.stream().collect(Collectors.groupingBy(ChargeOffDetailBo::getBankSerial));
        // 按照流水号，对挂账进行合并：新建chargeOffTransLog数据，记录还款信息；查询原overFlowPayment数据，更改overFlowAmount信息
        for (Map.Entry<String, List<ChargeOffDetailBo>> entry : map.entrySet()) {
            List<ChargeOffDetailBo> chargeOffDetailBoList = entry.getValue();
            int stagePlanAmont = chargeOffDetailBoList.stream().mapToInt(ChargeOffDetailBo::getAmount).sum();
            buildChargeOffTransLogBos(chargeOffTransLogBos, chargeOffDetailBoList, stagePlanAmont);

            buildOverFlowPaymentBos(workOrderNo, overFlowPaymentBos, entry.getKey(), stagePlanAmont);

        }

        // 获取金额未变化流水
        List<String> unchangedBankSerials = filterUnchangedBankserials(chargeUpInfoBos, map);
        log.info("overFlowPaymentBos = {}, chargeOffDetailBos = {}, chargeOffTransLogBos = {}, unchangedBankSerials = {}",
                JSON.toJSONString(overFlowPaymentBos), JSON.toJSONString(chargeOffDetailBos),
                JSON.toJSONString(chargeOffTransLogBos), JSON.toJSONString(unchangedBankSerials));
        // 销账
        chargeUpProxy.updateChargeOff(overFlowPaymentBos, chargeOffDetailBos, chargeOffTransLogBos, unchangedBankSerials, chargeSubTypeEnum);
        // 打管制标签
        tagLitigation(incomeTradeInfo);
    }

    private void updateOfflineRepayChargeRelation(List<IncomeTradeResp> incomeTradeInfo, String workOrderNo) {
        Map<String, Integer> incomeSerialAndAmountMap = incomeTradeInfo.stream()
                .collect(Collectors.groupingBy(
                        IncomeTradeResp::getIncomeSerial,
                        Collectors.summingInt(IncomeTradeResp::getAmount)
                ));
        incomeSerialAndAmountMap.entrySet().forEach(entry -> {
            String incomeSerial = entry.getKey();
            Integer amount = entry.getValue();
            OfflineRepayChargeRelation offlineRepayChargeRelation = new OfflineRepayChargeRelation();
            offlineRepayChargeRelation.setRepayAmount(amount);
            offlineRepayChargeRelationRepository.updateRelationInfo(workOrderNo, incomeSerial, offlineRepayChargeRelation);
        });
    }

    /**
     * 获取销账记录
     * @param offlineRepayWorkOrderWithBLOBs 工单
     * @param chargeUpInfoBos
     * @param incomeTradeInfo
     * @return
     */
    private List<ChargeOffDetailBo> getChargeOffDetailBos(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs, List<ChargeUpInfoBo> chargeUpInfoBos, List<IncomeTradeResp> incomeTradeInfo) {
        List<ChargeOffDetailBo> chargeOffDetailBos = Lists.newArrayList();
        Map<String, ChargeUpInfoBo> bankSerialAndChargeUpInfoBoMap = chargeUpInfoBos.stream()
                .collect(Collectors.toMap(ChargeUpInfoBo::getBankSerial, Function.identity()));

        Map<String, List<IncomeTradeResp>> stageAndIncomeTradeRespMap = incomeTradeInfo.stream()
                .collect(Collectors.groupingBy(IncomeTradeResp::getStagePlanNo));
        for (Map.Entry<String, List<IncomeTradeResp>> entry : stageAndIncomeTradeRespMap.entrySet()) {
            String stagePlanNo = entry.getKey();
            List<IncomeTradeResp> incomeTradeRespList = entry.getValue();
            List<ChargeOffDetailBo> currentChargeOffDetailBos = incomeTradeRespList.stream()
                    .map(e -> getChargeOffDetailBo(e, stagePlanNo, bankSerialAndChargeUpInfoBoMap, offlineRepayWorkOrderWithBLOBs))
                    .collect(Collectors.toList());
            chargeOffDetailBos.addAll(currentChargeOffDetailBos);
        }
        return chargeOffDetailBos;
    }

    /**
     * 根据入账明细给挂账流水打诉讼标签
     * 如果订单是诉讼中，则打"诉讼中"标签
     * @param incomeTradeInfo
     */
    private void tagLitigation(List<IncomeTradeResp> incomeTradeInfo) {
        Map<String, List<IncomeTradeResp>> orderIncomeTradeMap = incomeTradeInfo.stream()
                .collect(Collectors.groupingBy(IncomeTradeResp::getStageOrderNo));
        List<String> orderNos = new ArrayList<>(orderIncomeTradeMap.keySet());
        // 获取订单是否是诉讼中
        List<LoanInfoNewItemFeignV2> loanList = orderInfoService.tnqBillByBillNos(orderNos, RangeType.T.name());
        List<String> litigationOrders = loanList.stream()
                .filter(loan -> TagTypeEnum.LITIGATION.name().equals(loan.getProcessTagType()))
                .map(LoanInfoNewItemFeignV2::getBillNo)
                .distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(litigationOrders)) {
            litigationOrders.forEach(orderNo -> {tagLitigation(orderNo, orderIncomeTradeMap);});
        }
    }

    private void tagLitigation(String orderNo, Map<String, List<IncomeTradeResp>> orderIncomeTradeMap) {
        List<IncomeTradeResp> incomeTradeResps = orderIncomeTradeMap.get(orderNo);
        if (CollectionUtils.isNotEmpty(incomeTradeResps)) {
            List<String> bankSerials = incomeTradeResps.stream().
                    map(IncomeTradeResp::getBankSerial).distinct().collect(Collectors.toList());
            overFlowPaymentService.updateFlowStatus(bankSerials, Constants.CONTROL_TYPE_SSGZ);
        }


    }

    private ChargeOffDetailBo getChargeOffDetailBo(IncomeTradeResp incomeTradeResp, String stagePlanNo, Map<String, ChargeUpInfoBo> bankSerialAndChargeUpInfoBoMap, OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs) {
        ChargeOffDetailBo chargeOffDetailBo = new ChargeOffDetailBo();
        ChargeUpInfoBo chargeUpInfoBo = bankSerialAndChargeUpInfoBoMap.get(incomeTradeResp.getBankSerial());
        // 每一次支付金额都做一个挂账
        chargeOffDetailBo.setTransSerial(UUID.randomUUID().toString());
        chargeOffDetailBo.setWorkNo(offlineRepayWorkOrderWithBLOBs.getWorkOrderNo());
        chargeOffDetailBo.setChargeOffId(StringUtils.isBlank(ParameterThreadLocal.getName())
                ? offlineRepayWorkOrderWithBLOBs.getOperator() : ParameterThreadLocal.getName());
        chargeOffDetailBo.setChargeOffType(ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name());
        chargeOffDetailBo.setStatus(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
        chargeOffDetailBo.setChargeOffDate(new Date());
        chargeOffDetailBo.setStagePlanNo(stagePlanNo);
        chargeOffDetailBo.setBankSerial(chargeUpInfoBo.getBankSerial());
        chargeOffDetailBo.setScene(getScene(chargeUpInfoBo.getSelfPay()));
        chargeOffDetailBo.setAmount(incomeTradeResp.getAmount());
        chargeOffDetailBo.setCreatedAt(offlineRepayWorkOrderWithBLOBs.getCreatedAt());
        return chargeOffDetailBo;
    }

    private List<IncomeTradeResp> getIncomeTradeInfo(List<String> incomeSerialsByWorkOrderNo) {
        return incomeSerialsByWorkOrderNo.stream()
                .map(this::getIncomeTradeInfo)
                .flatMap(Collection::stream).collect(Collectors.toList());
    }

    private List<IncomeTradeResp> getIncomeTradeInfo(String incomeSerial) {
        IncomeTradeQueryReq req = IncomeTradeQueryReq.builder().incomeSerial(incomeSerial).build();
        return repayReverseService.getIncomeTradeInfo(req, false);
    }


    public void chargeOff(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs, List<ChargeUpInfoBo> chargeUpInfoBos, ChargeSubTypeEnum chargeSubTypeEnum) {
        String workOrderNo = offlineRepayWorkOrderWithBLOBs.getWorkOrderNo();
        // 实际入账金额
        Integer repaymentTotal = offlineRepayPlanDeductStatusService.getRepaymentTotal(workOrderNo, Lists.newArrayList(WorkOrderStatusEnum.FINISHED.name()));
        if (Objects.isNull(repaymentTotal)) {
            throw new CjjClientException(12001, "入账失败，请核对");
        }
        // 系统销账
//        chargeUpProxy.updateOverFlowPayment(chargeUpInfoBos, repaymentTotal, workOrderNo);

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
        List<ChargeOffTransLogBo> chargeOffTransLogBos = Lists.newArrayList();
        List<OverFlowPaymentBo> overFlowPaymentBos = Lists.newArrayList();
        for (ChargeUpInfoBo chargeUpInfoBo : chargeUpInfoBos) {
            Integer overFlowAmount = chargeUpInfoBo.getOverFlowAmount();

            for (Map.Entry<String, Integer> entry : planAmountMap.entrySet()) {
                if (overFlowAmount <= 0) {
                    break;
                }
                String stagePlanNo = entry.getKey();
                // 整个分期需要支付的金额
                Integer amount = entry.getValue();
                // 此分期已经支付的金额（多个挂账支付一期计划时需要用到）
                Integer repaidAmount = repaidAmountMap.get(stagePlanNo) == null ? 0 : repaidAmountMap.get(stagePlanNo);
                Integer leftAmount = amount - repaidAmount;
                if (leftAmount > 0) {
                    ChargeOffDetailBo chargeOffDetailBo = new ChargeOffDetailBo();
                    // 分期还需要支付的实际金额
                    Integer repayAmount;
                    if (overFlowAmount > leftAmount) {
                        repayAmount = leftAmount;
                    } else {
                        repayAmount = overFlowAmount;
                    }
                    // 其实应该 -repayAmount
                    overFlowAmount -= leftAmount;
                    repaidAmountMap.put(stagePlanNo, repaidAmount + repayAmount);

                    // 每一次支付金额都做一个挂账
                    chargeOffDetailBo.setTransSerial(UUID.randomUUID().toString());
                    chargeOffDetailBo.setWorkNo(workOrderNo);
                    chargeOffDetailBo.setChargeOffId(StringUtils.isBlank(ParameterThreadLocal.getName())
                                                             ? offlineRepayWorkOrderWithBLOBs.getOperator() : ParameterThreadLocal.getName());
                    chargeOffDetailBo.setChargeOffType(ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name());
                    chargeOffDetailBo.setStatus(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
                    chargeOffDetailBo.setChargeOffDate(new Date());
                    chargeOffDetailBo.setStagePlanNo(stagePlanNo);
                    chargeOffDetailBo.setBankSerial(chargeUpInfoBo.getBankSerial());
                    chargeOffDetailBo.setScene(getScene(chargeUpInfoBo.getSelfPay()));
                    chargeOffDetailBo.setAmount(repayAmount);
                    chargeOffDetailBo.setCreatedAt(offlineRepayWorkOrderWithBLOBs.getCreatedAt());
                    chargeOffDetailBos.add(chargeOffDetailBo);
                }
            }
        }

        Map<String, List<ChargeOffDetailBo>> map = chargeOffDetailBos.stream().collect(Collectors.groupingBy(ChargeOffDetailBo::getBankSerial));
        // 按照流水号，对挂账进行合并：新建chargeOffTransLog数据，记录还款信息；查询原overFlowPayment数据，更改overFlowAmount信息
        for (Map.Entry<String, List<ChargeOffDetailBo>> entry : map.entrySet()) {
            List<ChargeOffDetailBo> chargeOffDetailBoList = entry.getValue();
            int stagePlanAmont = chargeOffDetailBoList.stream().mapToInt(ChargeOffDetailBo::getAmount).sum();
            buildChargeOffTransLogBos(chargeOffTransLogBos, chargeOffDetailBoList, stagePlanAmont);

            buildOverFlowPaymentBos(workOrderNo, overFlowPaymentBos, entry.getKey(), stagePlanAmont);

        }
        List<String> unchangedBankSerials = filterUnchangedBankserials(chargeUpInfoBos, map);
        log.info("overFlowPaymentBos = {}, chargeOffDetailBos = {}, chargeOffTransLogBos = {}, unchangedBankSerials = {}",
                JSON.toJSONString(overFlowPaymentBos), JSON.toJSONString(chargeOffDetailBos),
                JSON.toJSONString(chargeOffTransLogBos), JSON.toJSONString(unchangedBankSerials));
        // -
        chargeUpProxy.updateChargeOff(overFlowPaymentBos, chargeOffDetailBos, chargeOffTransLogBos, unchangedBankSerials, chargeSubTypeEnum);
    }

    /**
     * 获取他人代还入账场景
     * @param selfPayFlag
     * @return
     */
    private String getScene(Boolean selfPayFlag) {
        if(selfPayFlag != null && !selfPayFlag) {
            return Constants.SCENE_OTHER_PAY;
        }
        return null;
    }

    private List<String> filterUnchangedBankserials(List<ChargeUpInfoBo> chargeUpInfoBos, Map<String, List<ChargeOffDetailBo>> map) {
        Set<String> changedBankSerials = map.keySet();
        List<String> allBankSerials = chargeUpInfoBos.stream().map(ChargeUpInfoBo::getBankSerial).collect(Collectors.toList());
        allBankSerials.removeAll(changedBankSerials);
        return allBankSerials;
    }

    public void buildChargeOffTransLogBos(List<ChargeOffTransLogBo> chargeOffTransLogBos, List<ChargeOffDetailBo> chargeOffDetailBoList, int stagePlanAmont) {
        ChargeOffTransLogBo chargeOffTransLogBo = new ChargeOffTransLogBo();
        ChargeOffDetailBo chargeOffDetailBo = chargeOffDetailBoList.get(0);
        BeanCopyUtil.copy(chargeOffDetailBo, chargeOffTransLogBo);
        chargeOffTransLogBo.setAmount(stagePlanAmont);
        chargeOffTransLogBos.add(chargeOffTransLogBo);
    }

    private void buildOverFlowPaymentBos(String workOrderNo, List<OverFlowPaymentBo> overFlowPaymentBos, String bankSerial, int stagePlanAmont) {
        OverFlowPaymentBo overFlowPaymentBo = new OverFlowPaymentBo();
        OverFlowPayment overFlowPayment = overFlowPaymentService.queryOverFlowPaymentBybankSerial(bankSerial);
        Integer tempEnterAmount = Objects.isNull(overFlowPayment.getEnterAmount()) ? 0 : overFlowPayment.getEnterAmount();
        int enterAmount = tempEnterAmount + stagePlanAmont;
        int overFlowAmount = overFlowPayment.getOverFlowAmount() - stagePlanAmont;
        overFlowPaymentBo.setId(overFlowPayment.getId());
        overFlowPaymentBo.setEnterAmount(enterAmount);
        overFlowPaymentBo.setOverFlowAmount(overFlowAmount);
        overFlowPaymentBo.setChargeOffDate(new Date());
        overFlowPaymentBo.setChargeOffId("system");
        overFlowPaymentBo.setWorkNo(workOrderNo);
        if (overFlowAmount == 0) {
            overFlowPaymentBo.setStatus(ChargeOffStatusEnum.SYSTEM_CHARGE_OFF.name());
        } else {
            overFlowPaymentBo.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
        }
        overFlowPaymentBo.setChannel(overFlowPayment.getChannel());
        overFlowPaymentBo.setReincomeFlag(overFlowPayment.getReincomeFlag());
        overFlowPaymentBo.setReincomeAmount(stagePlanAmont);
        overFlowPaymentBo.setTransAmount(overFlowPayment.getTransAmount());
        overFlowPaymentBo.setBankSerial(overFlowPayment.getBankSerial());
        overFlowPaymentBo.setTransDate(overFlowPayment.getTransDate());
        overFlowPaymentBo.setPaymentAccount(overFlowPayment.getPaymentAccount());
        overFlowPaymentBo.setPaymentName(overFlowPayment.getPaymentName());
        overFlowPaymentBos.add(overFlowPaymentBo);
    }




    public void offlineRepayAbnormalWorkOrderSupplementData(OfflineRepayWorkOrderWithBLOBs workOrders,boolean processChargeUp, ChargeSubTypeEnum chargeSubTypeEnum) {
        String transferInformation = workOrders.getTransferInformation();
        String workOrderNo = workOrders.getWorkOrderNo();
        // 获取挂账信息
        ArrayList<ChargeUpInfoBo> chargeUpInfoBos = JSON.parseObject(transferInformation, new TypeReference<ArrayList<ChargeUpInfoBo>>() {
        });
        // 实际入账金额
        Integer repaymentTotal = offlineRepayPlanDeductStatusService.getRepaymentTotal(workOrderNo, Lists.newArrayList(WorkOrderStatusEnum.FINISHED.name()));
        if (Objects.isNull(repaymentTotal)) {
            throw new CjjClientException(12001, "入账失败，请核对");
        }
        // 系统销账
//        chargeUpProxy.updateOverFlowPayment(chargeUpInfoBos, repaymentTotal, workOrderNo);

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
        List<ChargeOffTransLogBo> chargeOffTransLogBos = Lists.newArrayList();
        List<OverFlowPaymentBo> overFlowPaymentBos = Lists.newArrayList();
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
                    chargeOffDetailBo.setChargeOffId(StringUtils.isBlank(ParameterThreadLocal.getUid()) ? "system" : ParameterThreadLocal.getUid());
                    chargeOffDetailBo.setChargeOffType(ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name());
                    chargeOffDetailBo.setStatus(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
                    chargeOffDetailBo.setChargeOffDate(new Date());
                    chargeOffDetailBo.setStagePlanNo(stagePlanNo);
                    chargeOffDetailBo.setBankSerial(chargeUpInfoBo.getBankSerial());
                    chargeOffDetailBo.setAmount(repayAmount);
                    chargeOffDetailBos.add(chargeOffDetailBo);
                }
            }
        }

        Map<String, List<ChargeOffDetailBo>> map = chargeOffDetailBos.stream().collect(Collectors.groupingBy(ChargeOffDetailBo::getBankSerial));
        for (Map.Entry<String, List<ChargeOffDetailBo>> entry : map.entrySet()) {
            List<ChargeOffDetailBo> chargeOffDetailBoList = entry.getValue();
            int stagePlanAmont = chargeOffDetailBoList.stream().mapToInt(ChargeOffDetailBo::getAmount).sum();
            buildChargeOffTransLogBos(chargeOffTransLogBos, chargeOffDetailBoList, stagePlanAmont);
            offlineRepayDataFixBuildOverFlowPaymentBos(workOrders, overFlowPaymentBos, entry.getKey(), stagePlanAmont,processChargeUp);
        }
        List<String> unchangedBankSerials = filterUnchangedBankserials(chargeUpInfoBos, map);
        chargeUpProxy.updateChargeOff(overFlowPaymentBos, chargeOffDetailBos, chargeOffTransLogBos, unchangedBankSerials, chargeSubTypeEnum);
        offlineRepayService.deletePostLoanQueryCache(workOrderNo);
    }

    /**
     * 线下还款异常工单补录
     *
     * @param workOrder                    工单
     * @param offlineRepayReserveProcesses
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void offlineRepayAbnormalWorkOrderSupplementDataNew(OfflineRepayWorkOrderWithBLOBs workOrder, OfflineRepayReserveProcess offlineRepayReserveProcesses) {
        String workOrderNo = workOrder.getWorkOrderNo();
        boolean flag = offlineRepayService.getNewMatchChargeUpLogSwitch(workOrderNo);
        ChargeSubTypeEnum chargeSubTypeEnum = offlineRepayReserveProcesses != null ? ChargeSubTypeEnum.OFFLINE_REPAY_ORDER : ChargeSubTypeEnum.OFFLINE_REPAY_WORK;
        if (chargeSubTypeEnum == ChargeSubTypeEnum.OFFLINE_REPAY_ORDER) {
            OfflineRepayReserveContext offlineRepayReserveContext = new OfflineRepayReserveContext(offlineRepayReserveProcesses, null, flag);
            offlineRepayChargeOffProcess.process(null, offlineRepayReserveContext, chargeSubTypeEnum);
        } else {
            chargeOffBySystem(workOrderNo, chargeSubTypeEnum, flag);
            offlineRepayService.deletePostLoanQueryCache(workOrderNo);
        }
    }

    public void offlineRepayDataFixBuildOverFlowPaymentBos(OfflineRepayWorkOrderWithBLOBs workOrders, List<OverFlowPaymentBo> overFlowPaymentBos,
                                                            String bankSerial, int stagePlanAmont,boolean processChargeUp) {
        OverFlowPaymentBo overFlowPaymentBo = new OverFlowPaymentBo();
        OverFlowPayment overFlowPayment = overFlowPaymentService.queryOverFlowPaymentBybankSerial(bankSerial);
        BeanCopyUtil.copy(overFlowPayment, overFlowPaymentBo);
        if (processChargeUp) {
        Integer tempEnterAmount = Objects.isNull(overFlowPayment.getEnterAmount()) ? 0 : overFlowPayment.getEnterAmount();
        int enterAmount = tempEnterAmount + stagePlanAmont;
        int overFlowAmount = overFlowPayment.getOverFlowAmount() - stagePlanAmont;
        overFlowPaymentBo.setId(overFlowPayment.getId());
        overFlowPaymentBo.setEnterAmount(enterAmount);
        overFlowPaymentBo.setOverFlowAmount(overFlowAmount);
        overFlowPaymentBo.setChargeOffDate(workOrders.getAuditDate());
        overFlowPaymentBo.setChargeOffId("system");
        overFlowPaymentBo.setWorkNo(workOrders.getWorkOrderNo());
        if (overFlowAmount == 0) {
            overFlowPaymentBo.setStatus(ChargeOffStatusEnum.SYSTEM_CHARGE_OFF.name());
        } else {
            overFlowPaymentBo.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
        }
    } else {
        overFlowPaymentBo.setId(overFlowPayment.getId());
        overFlowPaymentBo.setWorkNo(workOrders.getWorkOrderNo());
        overFlowPaymentBo.setChargeOffDate(workOrders.getAuditDate());
    }
        overFlowPaymentBos.add(overFlowPaymentBo);
    }

    /**
     * 销账工单，获取销账详情接口
     * @param workOrderNo
     * @return
     */
    public ChargeOffWorkOrderDetailResp queryChargeOffWorkOrderDetail(String workOrderNo) {
        List<ChargeOffWorkOrder> chargeOffDetailList = chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo(workOrderNo);
        if (CollectionUtils.isEmpty(chargeOffDetailList)) {
            throw new CjjClientException(10001, "销账工单号不存在");
        }

        ChargeOffWorkOrder chargeOff = chargeOffDetailList.get(0);
        JSONObject jsonObject = JSON.parseObject(chargeOff.getExtend());
        OverFlowPayment overFlowPayment = overFlowPaymentService.queryOverFlowPaymentBybankSerial(chargeOff.getBankSerial());
        ChargeOffWorkOrderDetailResp resp = ChargeOffWorkOrderDetailResp.builder()
                .transDate(DateUtil.conver2Str(overFlowPayment.getTransDate()))
                .transTime(DateUtil.convert2Str(overFlowPayment.getTransDate(), HMS))
                .transAmount(overFlowPayment.getTransAmount())
                .summary(overFlowPayment.getAbstr())
                .bankSerial(overFlowPayment.getBankSerial())
                .paymentName(overFlowPayment.getPaymentName())
                .paymentAccount(overFlowPayment.getPaymentAccount())
                .openAccountBank(overFlowPayment.getAccountBank())
                .repayChannel(overFlowPayment.getChannel())
                .status(overFlowPayment.getStatus())
                .chargeUpDate(DateUtil.conver2Str(overFlowPayment.getChargeUpDate()))
                .chargeUpId(overFlowPayment.getChargeUpId())
                .incomeAmount(overFlowPayment.getEnterAmount())
                .refundAmount(overFlowPayment.getRefundAmount())
                .overflowAmount(overFlowPayment.getOverFlowAmount())
                .chargeUpRemark(overFlowPayment.getRemark())
                .chargeOffType(chargeOff.getChargeOffType())
                .chargeOffAmount(chargeOff.getAmount())
                .operateDate(DateUtil.conver2Str(chargeOff.getCreatedAt()))
                .chargeOffRemark(chargeOff.getRemark())
                .build();
        //摘要手机号脱敏
        if(overFlowPayment.getTransAmount().compareTo(overFlowPayment.getOverFlowAmount()) > 0){
            resp.setSummary(workOrderCommonService.maskPhone(overFlowPayment.getAbstr()));
        }
        if (Objects.nonNull(jsonObject.get("attachmentNos"))){
            List<String> fileIds = (List<String>) jsonObject.get("attachmentNos");
            resp.setFileList(workOrderService.getFileBo(fileIds));
        }
        return resp;
    }

    public void onReceiveFlowPlusMessage(FlowplusWorkOrderMsg message, ChargeSubTypeEnum chargeSubTypeEnum) {
        String workOrderNo = message.getOrderNo();
        distributedLock.lock(Constants.CHARGE_OFF_LOCK_PRE + workOrderNo);
        List<ChargeOffWorkOrder> chargeOffWorkOrderList = chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo(workOrderNo);
        if (Objects.isNull(chargeOffWorkOrderList)) {
            log.warn("WorkOrderChargeOff【{}】不存在，请核对", workOrderNo);
            return;
        }

        ChargeOffWorkOrder chargeOffWorkOrder = chargeOffWorkOrderList.get(0);
        if (CHARGE_OFF_BPM_FINISHED_STATUS.contains(chargeOffWorkOrder.getStatus())) {
            log.warn("charge_off_detail【{}】已经被处理，请核对", workOrderNo);
            return;
        }

        ConfirmChargeOffReq req = new ConfirmChargeOffReq();
        chargeOffWorkOrder.setAuditor(message.getOperator());

        try {
            WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(message.getStatus());
            overFlowPaymentService.updateStatus(chargeOffWorkOrder.getBankSerial(), ChargeUpStatusEnum.CHARGE_OFF_DOING.name(), ChargeUpStatusEnum.CHARGING_UP.name());
            switch (workOrderStatusEnum) {
                case APPROVING:
                    log.info("charge_off_detail[{}]审核中，审核人[{}]", workOrderNo, message.getOperator());
                    break;
                case EXPIRED:
                    updateChargeOffWorkOrderStatus(chargeOffWorkOrder, workOrderStatusEnum.name());
                    log.info("charge_off_detail[{}]审核已过期", workOrderNo);
                    break;
                case REJECTED:
                    updateChargeOffWorkOrderStatus(chargeOffWorkOrder, workOrderStatusEnum.name());
                    log.info("charge_off_detail[{}]被踢退，审核人[{}]，踢退原因[{}]", workOrderNo, message.getOperator(), message.getRejectReason());
                    break;
                case SUCCESS:
                    chargeOffWorkOrder.setChargeOffDate(new Date());
                    updateChargeOffWorkOrderStatus(chargeOffWorkOrder, workOrderStatusEnum.name());

                    BeanUtils.copyProperties(chargeOffWorkOrder, req);
                    req.setTransSerial(UUID.randomUUID().toString());
                    req.setChargeOffDate(DateUtil.convert2Str(chargeOffWorkOrder.getChargeOffDate(), DateUtil.NYR));
                    req.setChargeOffAmount(chargeOffWorkOrder.getAmount());
                    req.setChargeOffId(chargeOffWorkOrder.getOperator());

                    OverFlowPayment overFlowPayment = overFlowPaymentService.saveRefundChargeOff(req, chargeSubTypeEnum);
                    chargeOffTransLogService.saveRefundChargeOff(req, chargeOffWorkOrder);
                    chargeOffDetailService.saveChargeOffDetail(req, chargeOffWorkOrder);

                    updateChargeOffWorkOrderStatus(chargeOffWorkOrder, WorkOrderStatusEnum.FINISHED.name());
                    postLoanService.deletePostLoanQueryCache(Collections.singletonList(overFlowPayment.getRepayUid()));
                    break;
                default:
                    log.error("charge_off_detail[{}]状态非法", workOrderNo);
                    break;
            }
        } catch (Exception ex) {
            log.error("Handle charge off message error", ex);

            updateChargeOffWorkOrderStatus(chargeOffWorkOrder, WorkOrderStatusEnum.EXCEPTION.name());
            overFlowPaymentService.updateStatus(chargeOffWorkOrder.getBankSerial(), ChargeUpStatusEnum.CHARGING_UP.name(), ChargeUpStatusEnum.CHARGE_OFF_DOING.name());
            chargeOffTransLogService.updateStatus(req.getTransSerial(), ChargeUpStatusEnum.CHARGRE_UP_FAIL.name());
            chargeOffDetailService.updateStatus(req.getTransSerial(), ChargeUpStatusEnum.CHARGRE_UP_FAIL.name());
        } finally {
            distributedLock.unlock(Constants.CHARGE_OFF_LOCK_PRE + workOrderNo);
        }
    }

    public void updateChargeOffWorkOrderStatus(ChargeOffWorkOrder chargeOffWorkOrder,  String status) {
        chargeOffWorkOrder.setUpdatedAt(new Date());
        chargeOffWorkOrder.setStatus(status);
        chargeOffWorkOrderMapper.updateByPrimaryKeySelective(chargeOffWorkOrder);
    }
}
