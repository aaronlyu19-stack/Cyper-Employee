package cn.caijiajia.accountingoperation.service.remittance;

import cn.caijiajia.accountingoperation.bo.remittance.RemittanceOrderInfoPending;
import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderBo;
import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderInfoAbs;
import cn.caijiajia.accountingoperation.common.constants.ErrorCodeMsgEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.StageOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.StagePlanStatusEnum;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.repayreverse.WorkOrderRepayReverseRepository;
import cn.caijiajia.bankgateway.common.bo.GetOrderInfoBo;
import cn.caijiajia.bankgateway.common.req.GetLoanReceiptReq;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * date 2019/8/22
 * time 下午4:06
 *
 * @author lilongsheng
 */
@Slf4j
@Service
public class OrderInfoService {
    @Autowired
    private WorkOrderRepayReverseRepository workOrderRepayReverseRepository;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private LoanRpcService loanRpcService;
    @Autowired
    private WorkOrderCommonService workOrderCommonService;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;
    @Autowired
    private Configs configs;
    @Autowired
    private TnqBillClientV2 tnqBillClientV2;
    @Autowired
    private StmtQueryClient stmtQueryClient;
    @Autowired
    private ContractClient contractClient;

    private static final Set<String> REMITTANCE_PLAN_LENDING_SET
            = Sets.newHashSet(StagePlanStatusEnum.LENDING.name(),
                              TagTypeEnum.PRE_SOLD.name(),
                              TagTypeEnum.SOLD.name(),
                              StageOrderStatusEnum.WRITE_OFF.name());

    private static final Set<String> DOCKING_REMITTANCE_PLAN_LENDING_SET
            = Sets.newHashSet(StagePlanStatusEnum.LENDING.name());

    private static final Set<String> REMITTANCE_ORDER_ALLOW_SET
            = Sets.newHashSet(StageOrderStatusEnum.LENDING.name(),
                              StageOrderStatusEnum.EXCEED.name(),
                              TagTypeEnum.PRE_SOLD.name(),
                              TagTypeEnum.SOLD.name(),
                              StageOrderStatusEnum.WRITE_OFF.name());

    private static final Set<String> REMITTANCE_PLAN_PAY_OFF_SET
            = Sets.newHashSet(StagePlanStatusEnum.PAY_OFF.name());

    public void buildErrorMsgByStageOrderNo(RemittanceOrderBo remittanceOrderBo, List<String> errorMessages, List<String> orderNosByIdCard) {
        if (CollectionUtils.isNotEmpty(errorMessages)) {
            return;
        }
        String stageOrderNo = remittanceOrderBo.getStageOrderNo();
        if (orderNosByIdCard.contains(stageOrderNo)) {
            errorMessages.add("订单号在Excel中已直接或间接出现");
            return;
        }
        buildOrderInfo(remittanceOrderBo, errorMessages, orderNosByIdCard);
    }

    private void buildOrderInfo(RemittanceOrderBo remittanceOrderBo, List<String> errorMessages, List<String> orderNosByIdCard) {
        StageOrdersResp stageOrdersResp = getOrderInfoWithStageOrderNo(remittanceOrderBo.getStageOrderNo());
        OrdersInfo ordersInfo;
        if (!Objects.isNull(stageOrdersResp) && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())) {
            ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
            checkStagePlanStatuWithBatch(errorMessages, ordersInfo);
            if (CollectionUtils.isEmpty(errorMessages)) {
                remittanceOrderBo.setUid(ordersInfo.getUid());
                orderNosByIdCard.add(ordersInfo.getOrderNo());
            }

        } else {
            errorMessages.add(ErrorCodeMsgEnum.REMITTANCE_DIFFERENT_DOCKING_ORDER_NO_WITH_ORDER_NO.getDesc());
        }

    }

    private void checkStagePlanStatuWithBatch(List<String> errorMessages, OrdersInfo ordersInfo) {
        this.checkStagePlanStatuWithBatch(errorMessages, ordersInfo, ordersInfo.getBank());
    }

    /**
     * 部分还款不允许退汇
     *
     * @param errorMessages
     * @param ordersInfo
     */
    private void checkStagePlanStatuWithBatch(List<String> errorMessages, OrdersInfo ordersInfo, String bank) {
        if (!REMITTANCE_ORDER_ALLOW_SET.contains(ordersInfo.getLendStatus())) {
            log.info("订单{}状态不允许退汇", ordersInfo.getOrderNo());
            errorMessages.add(String.format("订单状态不允许退汇", ordersInfo.getOrderNo()));
        } else {
            if (!StringUtils.equals(bank, ordersInfo.getBank())) {
                throw new CjjClientException(1001, "请核对资方asset信息");
            }

            for (OrdersInfo.PlanInfo v : ordersInfo.getPlanInfoList()) {
                if (REMITTANCE_PLAN_PAY_OFF_SET.contains(v.getLendStatus())) {
                    errorMessages.add("订单中存在分期已成功还款");
                    break;
                }
                if (!REMITTANCE_PLAN_LENDING_SET.contains(v.getLendStatus())) {
                    errorMessages.add("分期状态不满足退汇要求");
                    break;
                }

                if (v.getAmount().intValue() != v.getLeftAmount()) {
                    errorMessages.add("存在已经部分还款的分期");
                    log.info("「退汇工单」存在已经部分还款的分期{}", v.getStagePlanNo());
                    break;
                }
            }
        }
    }

    private StageOrdersResp getOrderInfoWithStageOrderNo(String stageOrderNo) {
        StageOrdersReq stageOrdersReq = StageOrdersReq.builder()
                .includePlan(true)
                .orderNo(Lists.newArrayList(stageOrderNo))
                .build();
        return loanRpcService.getOrdersInfo(stageOrdersReq);
    }

    private String getUid(String identificationNo) {
        UserApplyInfoReq userApplyInfoReq = new UserApplyInfoReq();
        userApplyInfoReq.setIdCard(identificationNo);
        return workOrderCommonService.getUidWithPersonas(userApplyInfoReq);
    }

    /**
     * 已冲销的总金额
     * @param stageOrderNo
     * @return
     */
    public Integer getReverseAmount(String stageOrderNo) {
        List<WorkOrderRepayReverseWithBLOBs> repayReverseList = workOrderRepayReverseRepository.selectFinishedRepayReverseList(stageOrderNo);
        return repayReverseList.stream().mapToInt(WorkOrderRepayReverseWithBLOBs::getAmount).sum();
    }

    /**
     * 构建订单信息返回参数
     *
     * @param ordersInfo
     * @param remittanceOrderBo
     */
    private void buildLoanRemittanceOrderBo(OrdersInfo ordersInfo, RemittanceOrderBo remittanceOrderBo) {
        String uid = ordersInfo.getUid();
        CustomerInfoRes customerInfoRes = personasFeignClientProxy.findCustomer(uid, true);

        remittanceOrderBo.setName(customerInfoRes.getName());
        remittanceOrderBo.setUid(uid);
        remittanceOrderBo.setBusinessType(ordersInfo.getBusinessType());
        remittanceOrderBo.setCustomerNo(customerInfoRes.getCustomerNo());
        remittanceOrderBo.setStatus(ordersInfo.getLendStatus());
        remittanceOrderBo.setCreatetAt(ordersInfo.getCreatedAt());
        remittanceOrderBo.setBank(ordersInfo.getBank());
        remittanceOrderBo.setAssetId(ordersInfo.getAssetId());
        remittanceOrderBo.setReversedAmount(getReverseAmount(ordersInfo.getOrderNo()));

        int amount = getIntByInteger(ordersInfo.getOrderAmount());
        remittanceOrderBo.setAmount(amount);
        remittanceOrderBo.setPrincipal(getIntByInteger(ordersInfo.getPrincipal()));
        remittanceOrderBo.setWarrantyFee(getIntByInteger(ordersInfo.getOrderWarrantyFee()));
        remittanceOrderBo.setFee(getIntByInteger(ordersInfo.getOrderFee()));
        remittanceOrderBo.setAmcFee(getIntByInteger(ordersInfo.getOrderAmcFee()));
        remittanceOrderBo.setPayedAmount(getIntByInteger(amount - getIntByInteger(ordersInfo.getOrderLeftAmount())));
        //
        List<RemittanceOrderInfoAbs.TcInfo> tcInfos = Lists.newArrayList();
        remittanceOrderBo.setTcInfos(tcInfos);
    }

    public static int getIntByInteger(Integer value) {
        return Objects.isNull(value) ? 0 : value;
    }

    public void buildErrorMsgByIdentificationNo(RemittanceOrderBo remittanceOrderBo, List<String> errorMessages, List<String> orderNosByIdCard, String bank) {
        if (CollectionUtils.isNotEmpty(errorMessages)) {
            return;
        }
        String identificationNo = remittanceOrderBo.getIdentificationNo();
        String uid;
        try {
            uid = getUid(identificationNo);
        } catch (Exception e) {
            log.warn(e.getMessage());
            errorMessages.add("身份信息校验不通过");
            return;
        }
        if (StringUtils.isBlank(uid)) {
            errorMessages.add("身份信息校验不通过");
            return;
        }
        StageOrdersResp stageOrdersResp = getStageOrdersResp(uid);
        if (CollectionUtils.isNotEmpty(errorMessages)) {
            return;
        }
        if (!Objects.isNull(stageOrdersResp)
                && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            ordersInfoList.removeIf(v -> !StringUtils.equals(bank, v.getBank()));
            if (CollectionUtils.isEmpty(ordersInfoList)) {
                errorMessages.add("身份信息找不到对应的订单信息");
                return;
            }
            if (Objects.isNull(remittanceOrderBo.getExcelAmount())) {
                buildOrderNosByIdCardWithIdCard(errorMessages, orderNosByIdCard, ordersInfoList);
            } else {
                List<OrdersInfo> targetOrders = getTargertOrderInfos(remittanceOrderBo, ordersInfoList);
                if (CollectionUtils.isEmpty(targetOrders)) {
                    errorMessages.add("身份信息找不到对应的订单信息");
                    return;
                }
                buildOrderNosByIdCardWithIdCard(errorMessages, orderNosByIdCard, targetOrders);
            }
        } else {
            errorMessages.add("身份信息找不到对应的订单信息");
        }
        remittanceOrderBo.setUid(uid);
    }

    private StageOrdersResp getStageOrdersResp(String uid) {
        return loanRpcService.getOrdersInfo(
                StageOrdersReq
                        .builder()
                        .uid(uid)
                        .includePlan(true)
                        .build());
    }

    private List<OrdersInfo> getTargertOrderInfos(RemittanceOrderBo remittanceOrderBo, List<OrdersInfo> ordersInfoList) {
        return ordersInfoList.stream().filter(v ->
                v.getPrincipal().intValue() == remittanceOrderBo.getExcelAmount().intValue()
        ).collect(Collectors.toList());
    }

    private void buildOrderNosByIdCardWithIdCard(List<String> errorMessages, List<String> orderNosByIdCard, List<OrdersInfo> targetOrders) {
        for (OrdersInfo v : targetOrders) {
            if (orderNosByIdCard.contains(v.getOrderNo())) {
                errorMessages.add("订单号在Excel中已直接或间接出现");
            } else {
                checkStagePlanStatuWithBatch(errorMessages, v);
                if (CollectionUtils.isEmpty(errorMessages)) {
                    orderNosByIdCard.add(v.getOrderNo());
                }
            }
        }
    }

    public void buildErrorMsgByContractNo(RemittanceOrderBo remittanceOrderBo, List<String> errorMessages, List<String> orderNosByIdCard, String bank) {
        if (StringUtils.isBlank(bank)) {
            errorMessages.add("资方为空");
            return;
        }
        remittanceOrderBo.setBank(bank);
        try {
            setDockingInfoWithBo(remittanceOrderBo);
        } catch (Exception e) {
            log.error("获取资方信息失败", e);
            errorMessages.add("获取资方信息失败");
            return;
        }
        String stageOrderNo = remittanceOrderBo.getStageOrderNo();
        if (orderNosByIdCard.contains(stageOrderNo)) {
            errorMessages.add("订单号在Excel中已直接或间接出现");
            return;
        }
        remittanceOrderBo.setStageOrderNo(stageOrderNo);
        buildOrderInfo(remittanceOrderBo, errorMessages, orderNosByIdCard);

    }

    public void buildRemittanceOrderBoWithOrderNo(RemittanceOrderBo remittanceOrderBo) {
        StageOrdersResp stageOrdersResp = getOrderInfoWithStageOrderNo(remittanceOrderBo.getStageOrderNo());
        if (!Objects.isNull(stageOrdersResp) && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())) {
            OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
            checkAllowRemittanceBank(ordersInfo.getBank());
            checkStagePlanStatusWithException(ordersInfo);
            buildLoanRemittanceOrderBo(ordersInfo, remittanceOrderBo);
        } else {
            throw new CjjClientException(12001, "请核对查询条件");
        }
    }

    private void checkStagePlanStatusWithException(OrdersInfo ordersInfo) {
        if (!REMITTANCE_ORDER_ALLOW_SET.contains(ordersInfo.getLendStatus())) {
            throw new CjjClientException(12001, String.format("订单「%s」状态不满足退汇要求，请核对", ordersInfo.getOrderNo()));
        }
        for (OrdersInfo.PlanInfo v : ordersInfo.getPlanInfoList()) {
            if (!REMITTANCE_PLAN_LENDING_SET.contains(v.getLendStatus())) {
                throw new CjjClientException(12001, String.format("分期「%s」状态不满足退汇要求，请核对", v.getStagePlanNo()));
            } else {
                if (v.getLeftAmount().intValue() != v.getAmount().intValue()) {
                    log.info("『退汇工单』部分还款的分期{}不允许退汇", v.getStagePlanNo());
                    throw new CjjClientException(12001, String.format("分期号「%s」存在部分还款，请核对", v.getStagePlanNo()));
                }
            }
        }
    }

    public List<RemittanceOrderBo> buildLoanRemittanceOrderBoWithBank(List<RemittanceOrderInfoPending> remittanceOrderInfoPendings, String bank) {
        List<RemittanceOrderBo> remittanceOrderBos = Lists.newArrayList();
        List<String> orderNosByIdCard = Lists.newArrayList();
        remittanceOrderInfoPendings.forEach(v -> {
            RemittanceOrderBo remittanceOrderBo = new RemittanceOrderBo();
            remittanceOrderBo.setContractNo(v.getContractNo());
            remittanceOrderBo.setDockingOrderNo(v.getDockingOrderNo());
            remittanceOrderBo.setStageOrderNo(v.getStageOrderNo());
            remittanceOrderBo.setIdentificationNo(v.getIdentificationNo());
            remittanceOrderBo.setExcelAmount(v.getAmount());
            remittanceOrderBo.setBank(bank);
            remittanceOrderBo.setSerial(v.getSerial());
            // 通过核心订单号查询
            if (StringUtils.isNotBlank(v.getStageOrderNo())) {
                if (orderNosByIdCard.contains(v.getStageOrderNo())) {
                    throw new CjjClientException(12001, String.format("该订单号%s多次出现，请核对", v.getStageOrderNo()));
                }
                buildRemittanceOrderBoWithOrderNo(remittanceOrderBo);
                setDockingInfoWithBo(remittanceOrderBo);
                orderNosByIdCard.add(v.getStageOrderNo());
                remittanceOrderBos.add(remittanceOrderBo);
            }

            // 通过合同号->订单号查询
            else if (StringUtils.isNotBlank(v.getDockingOrderNo())) {
                buildRemittanceOrderBoWithContractNo(orderNosByIdCard, remittanceOrderBo);
                remittanceOrderBos.add(remittanceOrderBo);
            }

            // 通过身份证号->uid->订单号查询
            // 一个uid可能找到多个订单
            if (StringUtils.isNotBlank(v.getIdentificationNo())) {
                buildRemittanceOrderBoWithIdCard(orderNosByIdCard, remittanceOrderBo, remittanceOrderBos);
            }
        });
        return remittanceOrderBos;
    }

    private void buildRemittanceOrderBoWithContractNo(List<String> orderNosByIdCard, RemittanceOrderBo remittanceOrderBo) {
        if (orderNosByIdCard.contains(remittanceOrderBo.getStageOrderNo())) {
            throw new CjjClientException(12001, String.format("该订单号%s多次出现，请核对", remittanceOrderBo.getStageOrderNo()));
        }
        setDockingInfoWithBo(remittanceOrderBo);
        buildRemittanceOrderBoWithOrderNo(remittanceOrderBo);
        orderNosByIdCard.add(remittanceOrderBo.getStageOrderNo());
    }

    /**
     * 根据资方借据号设置核心订单号
     * @param remittanceOrderBo
     */
    public void setOrderNoByDockingOrderNo(RemittanceOrderBo remittanceOrderBo) {
        GetLoanReceiptReq req = new GetLoanReceiptReq();
        req.setLoanReceiptNo(remittanceOrderBo.getDockingOrderNo());
        req.setBank(remittanceOrderBo.getBank());
        BankStageOrderBo bankStageOrderBo = bankGatewayProxyService.getStageOrderByLoanReceipt(req);
        if (bankStageOrderBo == null || CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())) {
            throw new CjjClientException(1001, "资金方借据信息不存在");
        }

        remittanceOrderBo.setStageOrderNo(bankStageOrderBo.getOrderNo());
        Integer realReapyAmount = bankStageOrderBo.getStagePlans().stream()
                .mapToInt(e-> ObjectUtils.defaultIfNull(e.getRealRepayAmount(), 0)).sum();
        remittanceOrderBo.setDockingRealAmount(realReapyAmount);
    }

    public void setDockingInfoWithBo(RemittanceOrderBo remittanceOrderBo) {
        String item;
        String itemName;
        GetOrderInfoBo getOrderInfoBo;
        if (StringUtils.isNotBlank(remittanceOrderBo.getStageOrderNo())) {
            item = remittanceOrderBo.getStageOrderNo();
            itemName = "订单号";
            getOrderInfoBo = GetOrderInfoBo.builder()
                    .orderNos(Lists.newArrayList(remittanceOrderBo.getStageOrderNo()))
                    .bank(remittanceOrderBo.getBank())
                    .build();
        } else {
            getOrderInfoBo = GetOrderInfoBo.builder()
                    .contractNos(Lists.newArrayList(remittanceOrderBo.getDockingOrderNo()))
                    .bank(remittanceOrderBo.getBank())
                    .build();
            item = remittanceOrderBo.getDockingOrderNo();
            itemName = "合同号";
        }

        QueryOrderStatusResp resp = bankGatewayProxyService.getOrderInfos(getOrderInfoBo);
        if (!Objects.isNull(resp) && CollectionUtils.isNotEmpty(resp.getOrderInfoList())) {
            List<QueryOrderStatusResp.OrderInfo> orderInfoList = resp.getOrderInfoList();
            QueryOrderStatusResp.OrderInfo orderInfo = orderInfoList.get(0);
            remittanceOrderBo.setDockingOrderNo(orderInfo.getLoanNo());
            remittanceOrderBo.setStageOrderNo(orderInfo.getOrderNo());
            remittanceOrderBo.setBank(orderInfo.getBank());
            remittanceOrderBo.setDockingOrderStatus(orderInfo.getFundStatus());
            remittanceOrderBo.setCompensateStatus(orderInfo.isMargin());
            remittanceOrderBo.setContractNo(orderInfo.getLoanNo());
            if (remittanceOrderBo.getDockingRealAmount() == null) {
                remittanceOrderBo.setDockingRealAmount(getActualAmountByLoanReceiptNo(remittanceOrderBo));
            }
        } else {
            throw new CjjClientException(12001, String.format("根据%s[%s]在docking获取不到对应信息", itemName, item));
        }
    }

    /**
     * 获取资金方结算金额
     * @param remittanceOrderBo
     * @return
     */
    private Integer getActualAmountByLoanReceiptNo(RemittanceOrderBo remittanceOrderBo) {
        GetLoanReceiptReq req = new GetLoanReceiptReq();
        req.setLoanReceiptNo(remittanceOrderBo.getDockingOrderNo());
        req.setBank(remittanceOrderBo.getBank());
        BankStageOrderBo bankStageOrderBo = bankGatewayProxyService.getStageOrderByLoanReceipt(req);
        if (bankStageOrderBo == null || CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())) {
            throw new CjjClientException(1001, "资金方借据信息不存在");
        }
        return bankStageOrderBo.getStagePlans().stream()
                .mapToInt(e -> ObjectUtils.defaultIfNull(e.getRealRepayAmount(), 0)).sum();
    }

    private void buildRemittanceOrderBoWithIdCard(List<String> orderNosByIdCard, RemittanceOrderBo remittanceOrderBo, List<RemittanceOrderBo> remittanceOrderBos) {
        String uid = getUid(remittanceOrderBo);
        Integer excelAmount = remittanceOrderBo.getExcelAmount();
        StageOrdersResp stageOrdersResp = getStageOrdersResp(uid);
        if (!Objects.isNull(stageOrdersResp)
                && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            ordersInfoList.removeIf(v -> !StringUtils.equals(remittanceOrderBo.getBank(), v.getBank()));
            if (CollectionUtils.isEmpty(ordersInfoList)) {
                throw new CjjClientException(1200, String.format("该身份证号%s找不到对应的订单资方信息", remittanceOrderBo.getIdentificationNo()));
            }
            if (Objects.isNull(excelAmount)) {
                buildOrderNosByIdCardWithException(orderNosByIdCard, ordersInfoList, remittanceOrderBo, remittanceOrderBos);

                List<String> orderNos = ordersInfoList.stream().map(OrdersInfo::getOrderNo).collect(Collectors.toList());
                orderNosByIdCard.addAll(orderNos);
            } else {
                List<OrdersInfo> targetOrders = getTargertOrderInfos(remittanceOrderBo, ordersInfoList);
                if (CollectionUtils.isEmpty(targetOrders)) {
                    throw new CjjClientException(1200, String.format("该身份证号%s找不到对应的订单信息", remittanceOrderBo.getIdentificationNo()));
                }
                buildOrderNosByIdCardWithException(orderNosByIdCard, targetOrders, remittanceOrderBo, remittanceOrderBos);

                List<String> orderNos = ordersInfoList.stream().map(OrdersInfo::getOrderNo).collect(Collectors.toList());
                orderNosByIdCard.addAll(orderNos);
            }
        } else {
            throw new CjjClientException(1200, String.format("该身份证号%s找不到对应的订单信息", remittanceOrderBo.getIdentificationNo()));
        }
    }

    private String getUid(RemittanceOrderBo remittanceOrderBo) {
        String identificationNo = remittanceOrderBo.getIdentificationNo();
        String uid;
        try {
            uid = getUid(identificationNo);
        } catch (Exception e) {
            throw new CjjClientException(1200, "身份信息校验不通过");
        }
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(1200, "身份信息校验不通过");
        }
        return uid;
    }

    private void buildOrderNosByIdCardWithException(List<String> orderNosByIdCard, List<OrdersInfo> ordersInfoList, RemittanceOrderBo remittanceOrderBo, List<RemittanceOrderBo> remittanceOrderBos) {
        for (OrdersInfo ordersInfo : ordersInfoList) {
            RemittanceOrderBo newRemittanceOrderBo = getNewRemittanceBo(remittanceOrderBo, ordersInfo);
            if (orderNosByIdCard.contains(ordersInfo.getOrderNo())) {
                throw new CjjClientException(12001, String.format("该订单号%s多次出现，请核对", ordersInfo.getOrderNo()));
            } else {
                checkStagePlanStatusWithException(ordersInfo);
                buildLoanRemittanceOrderBo(ordersInfo, newRemittanceOrderBo);
                setDockingInfoWithBo(newRemittanceOrderBo);
                remittanceOrderBos.add(newRemittanceOrderBo);
            }
        }
    }

    private RemittanceOrderBo getNewRemittanceBo(RemittanceOrderBo remittanceOrderBo, OrdersInfo ordersInfo) {
        RemittanceOrderBo newRemittanceOrderBo = new RemittanceOrderBo();
        newRemittanceOrderBo.setIdentificationNo(remittanceOrderBo.getIdentificationNo());
        newRemittanceOrderBo.setSerial(remittanceOrderBo.getSerial());
        newRemittanceOrderBo.setStageOrderNo(ordersInfo.getOrderNo());
        return newRemittanceOrderBo;
    }

    public void checkStagePlanStaus(List<OrdersInfo> ordersInfoList) {
        ordersInfoList.forEach(this::checkStagePlanStatusWithException);
    }

    public void checkDockingOrderStatus(List<RemittanceOrderBo> remittanceOrderBos) {

        remittanceOrderBos.forEach(v -> {
            if (!DOCKING_REMITTANCE_PLAN_LENDING_SET.contains(v.getDockingOrderStatus())) {
                throw new CjjClientException(12001, String.format("请核对资方订单「%s」状态", v.getDockingOrderNo()));
            }
        });
    }

    public void checkAllowRemittanceBank(String bank) {
        // if (!configs.getRemittanceLoanAllowBanks().contains(bank)) {
        //     throw new CjjClientException(12001, String.format("该资方「%s」不支持退汇操作，请核对", bank));
        // }
    }

    /**
     * 查询订单信息
     * @param billNos
     * @param range
     * @return
     */
    public List<LoanInfoNewItemFeignV2> tnqBillByBillNos(List<String> billNos, String range){
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setBillNos(billNos);
        req.setRange(range);
        TnqBillRespFeignV2 tnqBillResp = tnqBillClientV2.tnqBillV2(req);
        return tnqBillResp.getLoanList();
    }

    /**
     * 获取用户所有账期对应的分期信息
     * @param uid
     * @param stmtNos
     * @return
     */
    public TNTStmtQueryRespFeign queryStmtOrder(String uid, List<String> stmtNos) {
        TNTStmtQueryReqFeign stmtQueryReq = new TNTStmtQueryReqFeign();
        stmtQueryReq.setContrNo(queryContrNo(uid));
        stmtQueryReq.setStmtNoList(stmtNos);
        TNTStmtQueryRespFeign resp = stmtQueryClient.tntStmtQueryGroup(stmtQueryReq);
        if (resp == null || org.apache.commons.collections.CollectionUtils.isEmpty(resp.getStmtList())) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款账期不存在");
        }
        long count = resp.getStmtList().stream().map(StmtListFeign::getTermList).count();
        if (count == 0) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款账期无待还分期");
        }
        return resp;
    }

    /**
     * 查询用户合同信息
     * @param uid
     * @return
     */
    private String queryContrNo(String uid) {
        //查询合同信息
        TNQContractReqFeign tnqContractReq = new TNQContractReqFeign();
        tnqContractReq.setUid(uid);
        tnqContractReq.setRange("C");
        List<String> productGroupCd = org.assertj.core.util.Lists.newArrayList("DCP_GROUP");
        tnqContractReq.setProductGroupCd(productGroupCd);
        TNQContractRespFeign respFeign = contractClient.tnqContract(tnqContractReq);

        if (respFeign == null || org.apache.commons.collections.CollectionUtils.isEmpty(respFeign.getContrList())) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "查询合同号失败");
        }

        ContractInfoFeign contractInfoFeign = respFeign.getContrList().get(0);
        return contractInfoFeign.getContrNo();
    }

}
