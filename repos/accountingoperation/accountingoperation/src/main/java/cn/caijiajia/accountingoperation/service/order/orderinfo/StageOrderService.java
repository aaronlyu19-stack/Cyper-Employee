package cn.caijiajia.accountingoperation.service.order.orderinfo;

import cn.caijiajia.accountingoperation.bo.AccountBo;
import cn.caijiajia.accountingoperation.bo.OrderDetail;
import cn.caijiajia.accountingoperation.bo.OrderInfoPagingQueryDef;
import cn.caijiajia.accountingoperation.bo.offlinerepay.SelectedBo;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.req.FraudOrderQueryReq;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryReq;
import cn.caijiajia.accountingoperation.common.resp.FraudOrderQueryResp;
import cn.caijiajia.accountingoperation.common.resp.OrderInfoQueryResp;
import cn.caijiajia.accountingoperation.common.resp.OrderInfoResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.delegator.LoanFeignDelegator;
import cn.caijiajia.accountingoperation.domain.OfflineRepayOrderInfo;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.ADFunctions;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.repayreserve.HandleOfflineReserveRepayProcessService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveStoreService;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.CommonGrayUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.feignclient.LoanAccountFeignClient;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanAccountFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/12 20:56
 */

@Service
@Slf4j
public class StageOrderService {

    private static final String JXD = "JXD";
    private static final String EQUAL_PRINCIPAL_AND_FEE = "EQUAL_PRINCIPAL_AND_FEE";

    @Autowired
    private LoanFeignDelegator loanFeignDelegator;

    @Autowired
    private LoanAccountFeignClient accountFeignClient;
    @Autowired
    private LoanAccountFeignClientProxy accountFeignClientProxy;

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private LoanFeignClient loanFeignClient;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private Configs configs;

    @Resource(name = "taskExecutor")
    private Executor taskExecutor;

    @Autowired
    private ADFunctions adFunctions;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;
    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;
    @Autowired
    private WorkOrderCommonService workOrderCommonService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private OverFlowPaymentService overFlowPaymentService;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;
    @Autowired
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;
    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;

    private static DecimalFormat decimalFormat = new DecimalFormat("###,##0.00");

    private static SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");

    private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd 23:59:59");

    public OrderInfoQueryResp getOrderInfo(OrderInfoQueryReq orderInfoQueryReq) {
        List<OrderInfoResp> orderReturnInfos = this.getOrderInfoList(orderInfoQueryReq);
        // 身份证号脱敏优化
        for (OrderInfoResp orderInfoResp: orderReturnInfos) {
            orderInfoResp.setIdentificationNo(workOrderCommonService.desensitization(orderInfoResp.getIdentificationNo(), TuominEnum.IDCARD));
        }
        OrderInfoQueryResp returnMap = new OrderInfoQueryResp();
        returnMap.setData(orderReturnInfos);
        returnMap.setTotalSize(orderInfoQueryReq.getTotalCount());
        return returnMap;
    }

    public String getOrderDetail(String orderNo) {
        List<String> list = new ArrayList<>();
        list.add(orderNo);
        StageOrdersResp stageOrder = getStageOrderFromLoan(null, null, list, null, true, false);
        List<OrderDetail> orderDetails = Lists.newArrayList();
        if(Objects.isNull(stageOrder) || CollectionUtils.isEmpty(stageOrder.getOrdersInfoList())){
            return JSON.toJSONString(orderDetails);
        }
        //
        // && !CollectionUtils.isEmpty(configs.getTtDockings())
        //                && configs.getTtDockings().contains(stageOrder.getOrdersInfoList().get(0).getBank())
        if (!cn.caijiajia.loanutil.enums.BusinessTypeEnum.valueOf(stageOrder.getOrdersInfoList().get(0).getBusinessType()).isHeavyAsset()) {

            GetStageOrderReq req = GetStageOrderReq.builder()
                    .orderNo(orderNo)
                    .bank(stageOrder.getOrdersInfoList().get(0).getBank())
                    .uid(stageOrder.getOrdersInfoList().get(0).getUid())
                    .queryBank(false)
                    .build();
            BankStageOrderBo bankStageOrderBo = bankGatewayProxyService.getStageOrder(req);
            assemblePlanDetail(bankStageOrderBo, orderDetails);
            return JSON.toJSONString(orderDetails);
        }
        Date date = new Date();
        assemblePlanDetail(stageOrder, orderDetails, date);
        return JSON.toJSONString(orderDetails);
    }

    private void convertOrderForm(OrderInfoQueryReq orderInfoQueryReq) throws ParseException {
        if (!StringUtils.isEmpty(orderInfoQueryReq.getOrderStatus())) {
            if (orderInfoQueryReq.getOrderStatus().equals(OrderStatusEnum.effect.toString())) {
                orderInfoQueryReq.setEffect("Y");
            }
            if (orderInfoQueryReq.getOrderStatus().equals(OrderStatusEnum.normal.toString())) {
                orderInfoQueryReq.setStatus(StageOrderStatus.LENDING.toString());
            }
            if (orderInfoQueryReq.getOrderStatus().equals(OrderStatusEnum.overdue.toString())) {
                orderInfoQueryReq.setStatus(StageOrderStatus.EXCEED.toString());
            }
            if (orderInfoQueryReq.getOrderStatus().equals(OrderStatusEnum.settle.toString())) {
                orderInfoQueryReq.setStatus(StageOrderStatus.PAY_OFF.toString());
            }
            if (orderInfoQueryReq.getOrderStatus().equals(OrderStatusEnum.all.toString())) {
                orderInfoQueryReq.setStatus("");
            }
        }

        if (!StringUtils.isEmpty(orderInfoQueryReq.getOrderBegin())) {
            orderInfoQueryReq.setOrderBegin(orderInfoQueryReq.getOrderBegin().substring(0, 10));
        }
        if (!StringUtils.isEmpty(orderInfoQueryReq.getOrderEnd())) {
            String date = orderInfoQueryReq.getOrderEnd().substring(0, 10);
            Date dt = df.parse(date);
            Calendar orderEnd = Calendar.getInstance();
            orderEnd.setTime(dt);
            orderEnd.add(Calendar.DAY_OF_YEAR, 1);
            orderInfoQueryReq.setOrderEnd(df.format(orderEnd.getTime()));
        }
        if ("ALL".equals(orderInfoQueryReq.getBusinessType())) {
            orderInfoQueryReq.setBusinessType(null);
        }

        // 开关打开后只查询 bank为分众小贷的订单信息
        //
        if (configs.getOrderInfoFilterSwitch() != null && configs.getOrderInfoFilterSwitch() == 1) {
            orderInfoQueryReq.setBank(BankEnum.FOCUS_LOAN.name());
        }
    }

    private List<OrderInfoResp> getOrderInfoList(OrderInfoQueryReq orderInfoQueryReq) {
        if (!orderInfoQueryReq.validateBaseInput()) {
            throw new CjjClientException(ErrorResponseConstants.BASE_INFO_NOT_EXIST_CODE, ErrorResponseConstants.BASE_INFO_NOT_EXIST_MSG);
        }
        List<OrderInfoResp> orderReturnInfos = Lists.newArrayList();
        transferIndex(orderInfoQueryReq);

        if (!StringUtils.isEmpty(orderInfoQueryReq.getAccountNo())) {
            List<AccountBo> accountBoList = getAccountInfo(buildAccountReq(orderInfoQueryReq));
            if (!CollectionUtils.isEmpty(accountBoList)) {
                if (!StringUtils.isEmpty(orderInfoQueryReq.getUid())) {
                    if (!accountBoList.get(0).getUid().equals(orderInfoQueryReq.getUid())) {

                        return orderReturnInfos;
                    }
                } else {
                    orderInfoQueryReq.setUid(accountBoList.get(0).getUid());
                }
            }
        }

        try {
            AccountBo accountInfo;
            if (!StringUtils.isEmpty(orderInfoQueryReq.getName()) || !StringUtils.isEmpty(orderInfoQueryReq.getMobile())
                    || !StringUtils.isEmpty(orderInfoQueryReq.getIdentificationNo()) || !StringUtils.isEmpty(orderInfoQueryReq.getUid())
                    || !StringUtils.isEmpty(orderInfoQueryReq.getAccountNo())) {
                List<AccountBo> accountList = getAccountInfo(buildAccountReq(orderInfoQueryReq));
                if (CollectionUtils.isEmpty(accountList)) {
                    return orderReturnInfos;
                } else {
                    if (JXD.equals(orderInfoQueryReq.getCompanyBody())) {
                        for (AccountBo accountBo : accountList) {
                            if (accountBo.getUid().toLowerCase().startsWith(JXD.toLowerCase())) {
                                orderInfoQueryReq.setUid(accountBo.getUid());
                            }
                        }
                    } else {
                        accountInfo = accountList.get(0);
                        if (orderInfoQueryReq.getUid() != null) {
                            if (!accountInfo.getUid().equals(orderInfoQueryReq.getUid())) {
                                return orderReturnInfos;
                            }
                        }
                        orderInfoQueryReq.setUid(accountInfo.getUid());
                    }
                }
            }
            generalQueryOrderInfo(orderInfoQueryReq, orderReturnInfos);
        } catch (Exception e) {
            log.warn("loan客户交易查询异常", e);
        }
        return orderReturnInfos;
    }

    private AccountQueryReq buildAccountReq(OrderInfoQueryReq orderInfoQueryReq) {
        return AccountQueryReq.builder()
                .accountNo(orderInfoQueryReq.getAccountNo())
                .uid(orderInfoQueryReq.getUid())
                .mobile(orderInfoQueryReq.getMobile())
                .identificationNo(orderInfoQueryReq.getIdentificationNo())
//                .name(orderInfoQueryReq.getName())
                .customerNo(orderInfoQueryReq.getCustomerNo())
//                .bussinessType(orderInfoQueryReq.getBusinessType())
//                .channel(orderInfoQueryReq.getChannel())
                .build();
    }

    private void transferIndex(OrderInfoQueryReq orderForm) {
        if (!StringUtils.isEmpty(orderForm.getCustomerNo())) {
            CustomerResp customer = loanCustomerFeignClientProxy.get(orderForm.getCustomerNo());
            if (customer != null) {
                orderForm.setUid(customer.getUid());
            }
        }
    }

    private void generalQueryOrderInfo(OrderInfoQueryReq orderForm, List<OrderInfoResp> orderReturnInfos) throws Exception {
        convertOrderForm(orderForm);
        StageOrdersResp stageOrdersResp = callLoanForStageOrderList(orderForm);
        log.info("stageOrders:" + JSONObject.toJSONString(stageOrdersResp));
        if (stageOrdersResp == null) {
            return;
        }
        List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
        ordersInfoList = ordersInfoList.stream().filter(item -> isValidateOrder(item, orderForm)).collect(Collectors.toList());

        CopyOnWriteArrayList<OrderInfoResp> concurrentList = new CopyOnWriteArrayList<>();
        List<OrdersInfo> validOrderList = filterFailOrder(ordersInfoList);
        log.info("validOrderList:" + JSONObject.toJSONString(validOrderList));

        if (!CollectionUtils.isEmpty(validOrderList)) {
            //排序 分页
            PagingResult<OrdersInfo> pagingResult = pageResult(orderForm, validOrderList);
            validOrderList = pagingResult.getRecords();
            orderForm.setTotalCount(pagingResult.getRecordCount());
            CountDownLatch latch = new CountDownLatch(validOrderList.size());
            for (OrdersInfo order : validOrderList) {
                FetchAccountDetail fetchAccountDetail = new FetchAccountDetail(concurrentList, order, latch);
                taskExecutor.execute(fetchAccountDetail);
            }
            try {
                latch.await();
                if (!CollectionUtils.isEmpty(concurrentList)) {
                    for (OrderInfoResp info : concurrentList) {
                        orderReturnInfos.add(changeStatus(orderForm, info));
                    }
                }
            } catch (InterruptedException e) {
                log.warn("loan客户交易查询异常", e);
            }

        }

    }

    private PagingResult<OrdersInfo> pageResult(OrderInfoQueryReq orderForm, List<OrdersInfo> validOrderList) {
        OrderInfoPagingQueryDef queryDef = new OrderInfoPagingQueryDef();
        queryDef.setPage(orderForm.getCurrentPage());
        queryDef.setPageSize(orderForm.getPageSize());
        PagingResult<OrdersInfo> pagingResult = new PagingResult(queryDef);
        pagingResult.getRecords().addAll(validOrderList);
        pagingResult.getRecords().sort(new Comparator<OrdersInfo>() {
            @Override
            public int compare(OrdersInfo o1, OrdersInfo o2) {
                return o2.getCreatedAt().compareTo(o1.getCreatedAt());
            }
        });

        pagingResult.cutToPageSize();
        return pagingResult;
    }

    private List<OrdersInfo> filterFailOrder(List<OrdersInfo> ordersInfoList) {
        List<OrdersInfo> validOrderList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(ordersInfoList)) {
            for (OrdersInfo order : ordersInfoList) {
                if (order.getLendStatus() != null && !order.getLendStatus().equals(LoanStatusEnum.LEND_FAIL.toString())) {
                    validOrderList.add(order);
                }
            }
        }
        return validOrderList;
    }


    private boolean isValidateOrder(OrdersInfo item, OrderInfoQueryReq orderForm) {
        if (!Constants.ORDER_VIEW_SHOW_LIST.contains(item.getLendStatus())) {
            return false;
        }

        if (StringUtils.isNotBlank(orderForm.getOrderBegin())) {
            if (!item.getCreatedAt().after(DateUtil.convert2Date(orderForm.getOrderBegin(), DateUtil.DATE_FORMAT_WITH_HYPHEN))) {
                return false;
            }
        }
        if (StringUtils.isNotBlank(orderForm.getOrderEnd())) {
            if (!item.getCreatedAt().before(DateUtil.convert2Date(orderForm.getOrderEnd(), DateUtil.DATE_FORMAT_WITH_HYPHEN))) {
                return false;
            }
        }

        if (StringUtils.isNotBlank(orderForm.getOrderEnd()) && StringUtils.isNotBlank(orderForm.getOrderBegin())) {
            if (item.getCreatedAt().after(DateUtil.convert2Date(orderForm.getOrderEnd(), DateUtil.DATE_FORMAT_WITH_HYPHEN))
                    || item.getCreatedAt().before(DateUtil.convert2Date(orderForm.getOrderBegin(), DateUtil.DATE_FORMAT_WITH_HYPHEN))) {
                return false;
            }
        }

        if (StringUtils.isNotBlank(orderForm.getChannel())) {
            if (!item.getBank().equals(orderForm.getChannel())) {
                return false;
            }
        }

        if (StringUtils.isNotBlank(orderForm.getBank())) {
            if (!item.getBank().equals(orderForm.getBank())) {
                return false;
            }
        }
        if (StringUtils.isNotBlank(orderForm.getStatus())) {
            Date currentDate = new Date();
            if (!(item.getLendStatus().equals(orderForm.getStatus())
                    && !(DateUtil.convert2Str(item.getCreatedAt(), DateUtil.DATE_FORMAT_WITH_HYPHEN).equals(DateUtil.convert2Str(currentDate, DateUtil.DATE_FORMAT_WITH_HYPHEN))))) {
                return false;
            }
        }

        if (StringUtils.isNotBlank(orderForm.getEffect()) && Constants.EFFECT_Y.equals(orderForm.getEffect())) {
            Date currentDate = new Date();
            if (!(Constants.BANK_ORDER_LENDING_STATUS.equals(item.getLendStatus())
                    && (DateUtil.convert2Str(item.getCreatedAt(), DateUtil.DATE_FORMAT_WITH_HYPHEN).equals(DateUtil.convert2Str(currentDate, DateUtil.DATE_FORMAT_WITH_HYPHEN))))) {
                return false;
            }
        }

        if (StringUtils.isNotBlank(orderForm.getAccountNo())) {
            if (!item.getAccountNo().equals(orderForm.getAccountNo())) {
                return false;
            }
        }

        return true;
    }

    private StageOrdersResp callLoanForStageOrderList(OrderInfoQueryReq orderForm) {
        List<String> orderList = null;
        if (StringUtils.isNotBlank(orderForm.getOrderNo())) {
            orderList = new ArrayList<>();
            orderList.add(orderForm.getOrderNo());
        }
        List<String> businessTypeList = null;
        if (StringUtils.isNotBlank(orderForm.getBusinessType())) {
            businessTypeList = new ArrayList<>();
            businessTypeList.add(orderForm.getBusinessType());

        }
        return getStageOrderFromLoan(orderForm.getUid(), businessTypeList, orderList, null, true, false);
    }

    private List<AccountBo> getAccountInfo(AccountQueryReq accountQueryReq) {

        List<AccountQueryResp> accountQueryResps = accountFeignClientProxy.queryAccounts(accountQueryReq);
        if (CollectionUtils.isEmpty(accountQueryResps)) {
            return Collections.emptyList();
        }
       return BeanCopyUtil.listDepthCopy(accountQueryResps, AccountBo.class);
    }

    private StageOrdersResp getStageOrderFromLoan(String uid, List<String> businessTypes, List<String> orderNos, List<String> statuses, Boolean includePlan, Boolean queryArchivedData) {
        boolean notQueryLimitSwitch = notQueryLimitSwitch(uid);
        if (notQueryLimitSwitch) {
            return loanFeignClientProxy.getOrdersInfo(uid, businessTypes, orderNos, statuses, includePlan, queryArchivedData, false);
        } else {
            return loanFeignClientProxy.getOrdersInfo(uid, businessTypes, orderNos, statuses, includePlan, queryArchivedData);
        }
    }

    private class FetchAccountDetail implements Runnable {
        private CopyOnWriteArrayList<OrderInfoResp> infoList;
        private OrdersInfo order;
        private CountDownLatch latch;

        public FetchAccountDetail(CopyOnWriteArrayList<OrderInfoResp> infoList, OrdersInfo order, CountDownLatch latch) {
            this.order = order;
            this.infoList = infoList;
            this.latch = latch;
        }

        @Override
        public void run() {
            try {
                OrderInfoResp info = new OrderInfoResp();
                info.setOrderNo(order.getOrderNo());
                info.setBank(BankEnum.valueOf(order.getBank()).getBankName());
                final BusinessTypeEnum businessTypeEnum = BusinessTypeEnum.valueOf(order.getBusinessType());
                info.setBusinessType(businessTypeEnum.getDescription());
                info.setProductType(BusinessTypeEnum.productNameFrom(businessTypeEnum));
                boolean notQueryLimitSwitch = notQueryLimitSwitch(order.getUid());
                if (!notQueryLimitSwitch) {
                    List<AccountBo> accountBos = getAccountInfo(AccountQueryReq.builder().accountNo(order.getAccountNo()).build());
                    if (!CollectionUtils.isEmpty(accountBos)) {
                        info.setAccountNo(accountBos.get(0).getAccountNo());
                        info.setName(accountBos.get(0).getName());
                        info.setIdentificationNo(accountBos.get(0).getIdentificationNo());
                        info.setMobile(accountBos.get(0).getMobile());
                    }
                }
                if (!StringUtils.isEmpty(order.getLendCardId())) {
                    CardBo card = adFunctions.getCardsByCardId(order.getLendCardId());
                    if (card != null && card.getCardNo() != null) {
                        info.setCreditCardNo(card.getCardNo());
                    }
                }
                info.setPrinciple(decimalFormat.format(order.getPrincipal() / 100D));
                info.setOrderStatusType(order.getLendStatus());
                info.setDate(df.format(order.getCreatedAt()));
                infoList.add(info);
            } catch (Exception e) {
                log.warn("loan客户交易查询异常", e);
            } finally {
                latch.countDown();
            }
        }
    }

    private OrderInfoResp changeStatus(OrderInfoQueryReq orderForm, OrderInfoResp info) {
        Date nowDate = new Date();
        if (orderForm.getOrderStatus().equals("all")) {
            if (info.getOrderStatusType().equals(StageOrderStatus.LENDING.toString()) && info.getDate() != null && info.getDate().equals(df.format(nowDate))) {
                info.setOrderStatus("生效");
            } else if (info.getOrderStatusType().equals(StageOrderStatus.LENDING.toString()) && info.getDate() != null && !info.getDate().equals(df.format(nowDate))) {
                info.setOrderStatus("正常");
            } else if (info.getOrderStatusType().equals(StageOrderStatus.EXCEED.toString())) {
                info.setOrderStatus("逾期");
            } else if (info.getOrderStatusType().equals(StageOrderStatus.PAY_OFF.toString())) {
                info.setOrderStatus("结清");
            } else if (info.getOrderStatusType().equals(StageOrderStatus.WRITING_OFF.toString())) {
                info.setOrderStatus("核销处理中");
            } else if (info.getOrderStatusType().equals(StageOrderStatus.WRITE_OFF.toString())) {
                info.setOrderStatus("核销");
            } else if (info.getOrderStatusType().equals(StageOrderStatus.SOLD.toString())) {
                info.setOrderStatus("出让");
            } else {
                info.setOrderStatus("");
            }
        } else {
            switch (orderForm.getOrderStatus()) {
                case "effect":
                    if (info.getOrderStatusType().equals(StageOrderStatus.LENDING.toString()) && info.getDate() != null && info.getDate().equals(df.format(nowDate))) {
                        info.setOrderStatus("生效");
                    }
                    break;
                case "normal":
                    if (info.getOrderStatusType().equals(StageOrderStatus.LENDING.toString()) && info.getDate() != null && !info.getDate().equals(df.format(nowDate))) {
                        info.setOrderStatus("正常");
                    }
                    break;
                case "overdue":
                    if (info.getOrderStatusType().equals(StageOrderStatus.EXCEED.toString())) {
                        info.setOrderStatus("逾期");
                    }
                    break;
                case "settle":
                    if (info.getOrderStatusType().equals(StageOrderStatus.PAY_OFF.toString())) {
                        info.setOrderStatus("结清");
                    }
                    break;
                default:
                    info.setOrderStatus("");
                    break;
            }
        }
        return info;
    }

    private void assemblePlanDetail(BankStageOrderBo bankStageOrderBo, List<OrderDetail> orderDetails) {
        List<BankStagePlanBo> stagePlans = bankStageOrderBo.getStagePlans();
        if (CollectionUtils.isEmpty(stagePlans)) {
            return;
        }

        for (BankStagePlanBo bankStagePlanBo : stagePlans) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setStageNo(String.valueOf(bankStagePlanBo.getStageNo()));
            orderDetail.setStagePlanNo(bankStagePlanBo.getStagePlanNo());
            orderDetail.setPrinciple(decimalFormat.format(bankStagePlanBo.getPrincipal() == null ? 0 / 100D : bankStagePlanBo.getPrincipal() / 100D));
            orderDetail.setFee(decimalFormat.format(bankStagePlanBo.getInterest() == null ? 0 / 100D : bankStagePlanBo.getInterest() / 100D));
            ////            orderDetail.setFee1(decimalFormat.format(plan.getSelfFee() / 100D));
            ////            orderDetail.setFee2(decimalFormat.format(plan.getCooperatorFee() / 100D));
            orderDetail.setLateFee(decimalFormat.format(0 / 100D));
            orderDetail.setInterest(decimalFormat.format(0 / 100D));
            orderDetail.setRequireAmount(decimalFormat.format(bankStagePlanBo.getTotalAmount() / 100D));
            orderDetail.setRepaymentDate(df.format(bankStagePlanBo.getRepayDate()));
            orderDetail.setRepaidAt(bankStagePlanBo.getRealRepayDate() == null ? "" : df.format(bankStagePlanBo.getRealRepayDate()));
            if (StagePlanStatus.PAY_OFF.toString().equals(bankStagePlanBo.getHbStatus())) {
                orderDetail.setRepaidAmount(decimalFormat.format(bankStagePlanBo.getRealRepayAmount() == null ? 0 / 100D : bankStagePlanBo.getRealRepayAmount() / 100D));
                orderDetail.setRepaidPrincipal(decimalFormat.format(bankStagePlanBo.getPrincipal() == null ? 0 / 100D : bankStagePlanBo.getPrincipal() / 100D));
                orderDetail.setRepaidFee(decimalFormat.format(bankStagePlanBo.getInterest() == null ? 0 / 100D : bankStagePlanBo.getInterest() / 100D));
                orderDetail.setRepaidLateFee(decimalFormat.format(0 / 100D));
                orderDetail.setRepaidInterest(decimalFormat.format(0 / 100D));
            } else {
                orderDetail.setRepaidAmount(decimalFormat.format(0 / 100D));
                orderDetail.setRepaidPrincipal(decimalFormat.format(0 / 100D));
                orderDetail.setRepaidFee(decimalFormat.format(0 / 100D));
                orderDetail.setRepaidLateFee(decimalFormat.format(0 / 100D));
                orderDetail.setRepaidInterest(decimalFormat.format(0 / 100D));
            }
            orderDetail.setRepaymentWay("资方扣款");
            orderDetail.setOverDueStatus(bankStagePlanBo.getHbStatus() == null ? "未知"
                    : (StagePlanStatusEnum.LENDING.toString().equals(bankStagePlanBo.getHbStatus()) && bankStagePlanBo.getRepayDate().before(new Date())) ? "逾期" : "未逾期");
            orderDetail.setHold("N");
            orderDetail.setRepaymentStatus(bankStagePlanBo.getHbStatus());
            orderDetails.add(orderDetail);
        }
    }

    private void assemblePlanDetail(StageOrdersResp stageOrdersResp, List<OrderDetail> orderDetails, Date date) {
        List<OrdersInfo.PlanInfo> stagePlans = stageOrdersResp.getOrdersInfoList().get(0).getPlanInfoList();
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        for (OrdersInfo.PlanInfo plan : stagePlans) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setStageNo(String.valueOf(plan.getStageNo()));
            orderDetail.setStagePlanNo(plan.getStagePlanNo());
            orderDetail.setPrinciple(decimalFormat.format(plan.getPrincipal() / 100D));
            orderDetail.setFee(decimalFormat.format(plan.getFee() / 100D));
            orderDetail.setAmcFee(decimalFormat.format(ObjectUtils.defaultIfNull(plan.getAmcFee(),0) / 100D));
            orderDetail.setWarrantyFee(decimalFormat.format(ObjectUtils.defaultIfNull(plan.getWarrantyFee(),0) / 100D));
            orderDetail.setEarlySettleFee(decimalFormat.format(ObjectUtils.defaultIfNull(plan.getPrepaymentFee(),0) / 100D));
//            orderDetail.setFee2(decimalFormat.format(plan.getCooperatorFee() / 100D));
            orderDetail.setLateFee(decimalFormat.format(plan.getLateFee() / 100D));
            orderDetail.setInterest(decimalFormat.format(plan.getInterest() / 100D));
            orderDetail.setRequireAmount(decimalFormat.format(plan.getAmount() / 100D));
            orderDetail.setRepaymentDate(df.format(plan.getRepaymentDate()));
            orderDetail.setRepaidAt(plan.getRepaidAt() == null ? "" : df.format(plan.getRepaidAt()));
            //
            if (plan.getLendStatus().equals(StagePlanStatus.PAY_OFF.toString())) {
                orderDetail.setRepaidAmount(decimalFormat.format(plan.getAmount() / 100D));
                orderDetail.setRepaidPrincipal(decimalFormat.format(plan.getPrincipal() / 100D));
                orderDetail.setRepaidFee(decimalFormat.format(plan.getFee() / 100D));
                orderDetail.setRepaidWarrantyFee(decimalFormat.format(ObjectUtils.defaultIfNull(plan.getWarrantyFee(),0) / 100D));
                orderDetail.setRepaidAmcFee(decimalFormat.format(ObjectUtils.defaultIfNull(plan.getAmcFee(),0) / 100D));
                orderDetail.setRepaidEarlySettleFee(decimalFormat.format(ObjectUtils.defaultIfNull(plan.getPrepaymentFee(),0) / 100D));
                orderDetail.setRepaidLateFee(decimalFormat.format(plan.getLateFee() / 100D));
                orderDetail.setRepaidInterest(decimalFormat.format(plan.getInterest() / 100D));
            } else {
                orderDetail.setRepaidAmount(decimalFormat.format((plan.getAmount() - plan.getLeftAmount()) / 100D));
                orderDetail.setRepaidPrincipal(decimalFormat.format((plan.getPrincipal() - plan.getLeftPrincipal()) / 100D));
                orderDetail.setRepaidFee(decimalFormat.format((plan.getFee() - plan.getLeftFee()) / 100D));
                orderDetail.setRepaidAmcFee(decimalFormat.format((ObjectUtils.defaultIfNull(plan.getAmcFee(),0) - ObjectUtils.defaultIfNull(plan.getLeftAmcFee(),0)) / 100D));
                orderDetail.setRepaidWarrantyFee(decimalFormat.format((ObjectUtils.defaultIfNull(plan.getWarrantyFee(),0) - ObjectUtils.defaultIfNull(plan.getLeftWarrantyFee(),0)) / 100D));
                orderDetail.setRepaidEarlySettleFee(decimalFormat.format((ObjectUtils.defaultIfNull(plan.getPrepaymentFee(),0) - ObjectUtils.defaultIfNull(plan.getLeftPrepaymentFee(),0)) / 100D));
                orderDetail.setRepaidLateFee(decimalFormat.format((plan.getLateFee() - plan.getLeftLateFee()) / 100D));
                orderDetail.setRepaidInterest(decimalFormat.format((plan.getInterest() - plan.getLeftInterest()) / 100D));
            }

            if (StringUtils.isEmpty(plan.getDeductType()) && "PAY_OFF".equals(plan.getLendStatus())) {
                plan.setDeductType(DeductTypeEnum.MANUAL_REPAY.toString());
            }
            orderDetail.setRepaymentWay(!StringUtils.isEmpty(plan.getDeductType()) ? DeductTypeEnum.valueOf(plan.getDeductType()).getDescription() : plan.getDeductType());
            setYearRatio(orderDetail, ordersInfo);
            orderDetail.setOverDueStatus(plan.getExceedStatus());
            setHold(date, plan, orderDetail);
            setRepaymentStatus(plan, orderDetail);
            orderDetails.add(orderDetail);
        }
    }

    private void setYearRatio(OrderDetail orderDetail, OrdersInfo ordersInfo) {
        BigDecimal feeRate = ordersInfo.getFeeRate();
        if (feeRate != null) {
            if (ordersInfo.getAnnualFeeRate() != null) {
                orderDetail.setYearRatio(ordersInfo.getAnnualFeeRate().setScale(2, BigDecimal.ROUND_HALF_UP) + "%");
            }

            if (StringUtils.isBlank(orderDetail.getYearRatio())) {
                if (EQUAL_PRINCIPAL_AND_FEE.equals(ordersInfo.getCalcFeeMethod())) {
                    orderDetail.setYearRatio(feeRate.multiply(new BigDecimal(1200)).setScale(2, BigDecimal.ROUND_HALF_UP) + "%");
                }
            }
        }

    }

    private void setHold(Date date, OrdersInfo.PlanInfo plan, OrderDetail orderDetail) {
        try {
            if (dateFormat.parse(dateFormat.format(plan.getRepaymentDate())).before(date)) {
                orderDetail.setHold("Y");
            } else {
                orderDetail.setHold("N");
            }
        } catch (ParseException e) {
            log.warn(" getOrderDetail parseException : ", e);

        }
    }

    private void setRepaymentStatus(OrdersInfo.PlanInfo plan, OrderDetail orderDetail) {
        if (plan.getLendStatus().equals(StagePlanStatus.PAY_OFF.toString())) {
            if (!plan.getExceedStatus().equals(ExceedStatus.M0.toString())) {
                orderDetail.setRepaymentStatus(RepaymentStatus.OVERDUE_PAY_OFF.getDescription());
            } else {
                orderDetail.setRepaymentStatus(isAheadRepay(plan) ? RepaymentStatus.AHEAD_PAY_OFF.getDescription() :
                        RepaymentStatus.NORMAL_PAY_OFF.getDescription());
            }
        }
    }

    /**
     * 获取还款状态
     * @param orderNoList
     * @return
     */
    public Map<String, String> getRepaymentStatusMap(List<String> orderNoList) {
        StageOrdersResp stageOrder = getStageOrderFromLoan(null, null,
                                                           orderNoList, null, true, false);
        if(Objects.isNull(stageOrder) || CollectionUtils.isEmpty(stageOrder.getOrdersInfoList())){
            return Collections.emptyMap();
        }

        Map<String, String> repayStatusMap = Maps.newHashMap();
        for (OrdersInfo ordersInfo : stageOrder.getOrdersInfoList()) {
            for (OrdersInfo.PlanInfo plan :ordersInfo.getPlanInfoList()) {
                if (plan.getLendStatus().equals(StagePlanStatus.PAY_OFF.toString())) {
                    if (!plan.getExceedStatus().equals(ExceedStatus.M0.toString())) {
                        repayStatusMap.put(plan.getStagePlanNo(), RepaymentStatus.OVERDUE_PAY_OFF.getDescription());
                    } else {
                        final String status = isAheadRepay(plan) ? RepaymentStatus.AHEAD_PAY_OFF.getDescription() :
                                RepaymentStatus.NORMAL_PAY_OFF.getDescription();
                        repayStatusMap.put(plan.getStagePlanNo(), status);
                    }
                }
            }
        }
        return repayStatusMap;
    }

    private boolean isAheadRepay(OrdersInfo.PlanInfo stagePlan) {
        //特殊逻辑，以前白条退货逻辑中没有给repaidAt赋值
        return stagePlan.getRepaidAt() == null || stagePlan.getRepaymentDate().after(stagePlan.getRepaidAt());
    }

    public FraudOrderQueryResp queryFraudOrder(FraudOrderQueryReq req){
        String uid = req.getUid();
        //查询该uid30天内借款且三天内结清的订单
        List<LoanInfoNewItemFeignV2> filterBillList = getLoanInfoNewItemFeignV2s(uid);
        if (CollectionUtils.isEmpty(filterBillList)){
            return null;
        }
        //查询三天内订单还款工单记录
        Map<String, List<OfflineRepayOrderInfo>> offlineOrderMap = getOfflineRepayMap(uid, filterBillList);
        if (MapUtils.isEmpty(offlineOrderMap)) {
            return null;
        }

        FraudOrderQueryResp resp = new FraudOrderQueryResp();
        List<FraudOrderQueryResp.FraudOrder> fraudOrderList = new ArrayList<>();
        //订单信息聚合
        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = filterBillList.stream().collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
        //查询用户信息
        UserApplyInfoResp userInfo = personasFeignClientProxy.findPersonas(uid);
        for (Map.Entry<String, List<OfflineRepayOrderInfo>> entry : offlineOrderMap.entrySet()) {
            String orderNo = entry.getKey();
            //获取挂账流水信息
            List<OverFlowPayment> overFlowPayments  = getOverflowPaytment(uid, orderNo, offlineOrderMap);
            if (CollectionUtils.isEmpty(overFlowPayments)) {
                continue;
            }
            FraudOrderQueryResp.FraudOrder fraudOrder = convertFraudOrder(loanInfoMap.get(orderNo));
            List<FraudOrderQueryResp.TransInfo> transInfoList = convertTransInfo(overFlowPayments, userInfo.getName());
            fraudOrder.setTransInfoList(transInfoList);
            //判断是否存在他人代还记录
            Optional<FraudOrderQueryResp.TransInfo> optional = transInfoList.stream().filter(it -> Boolean.FALSE.equals(it.isSelfRepay())).findFirst();
            if (optional.isPresent()){
                fraudOrderList.add(fraudOrder);
            }
        }

        resp.setFraudOrderList(fraudOrderList);
        return resp;
    }

    private List<OverFlowPayment> getOverflowPaytment(String uid, String orderNo, Map<String, List<OfflineRepayOrderInfo>> offlineOrderMap) {
        List<OfflineRepayOrderInfo> offlineRepayOrderInfos = offlineOrderMap.get(orderNo);
        List<String> workOrderList = offlineRepayOrderInfos.stream().map(OfflineRepayOrderInfo::getWorkOrderNo).collect(Collectors.toList());
        List<OfflineRepayReserveProcess> repayReserveProcesses = offlineRepayReserveStoreService.queryOfflineRepayProcess(uid, workOrderList, ReserveStatus.SUCCESS.name());
        log.info("queryFraudOrder repayReserveProcesses:{}", JSON.toJSONString(repayReserveProcesses));
        if (CollectionUtils.isEmpty(repayReserveProcesses)){
            return Collections.emptyList();
        }

        //过滤银行流水
        List<String> matchBankSerialInfos = repayReserveProcesses.stream().filter(it->StringUtils.isNotBlank(it.getMatchBankSerialInfo())).map(OfflineRepayReserveProcess::getMatchBankSerialInfo).collect(Collectors.toList());
        List<SelectedBo> selectedBos = HandleOfflineReserveRepayProcessService.getSelectedBos(matchBankSerialInfos);
        if (CollectionUtils.isEmpty(selectedBos)){
            return Collections.emptyList();
        }
        List<String> bankSerials = selectedBos.stream().map(SelectedBo::getBankSerial).collect(Collectors.toList());
        return overFlowPaymentService.getOverFlowPayment(bankSerials);

    }

    /**
     * 查询三天内订单还款工单记录
     * @param uid
     * @param filterBillList
     * @return
     */
    private Map<String, List<OfflineRepayOrderInfo>> getOfflineRepayMap(String uid, List<LoanInfoNewItemFeignV2> filterBillList) {
        List<String> orderList = filterBillList.stream().map(LoanInfoNewItemFeignV2::getBillNo).collect(Collectors.toList());
        Map<String, List<OfflineRepayOrderInfo>> offlineOrderMap = offlineRepayOrderInfoService.queryOfflineOrderInfo(uid, orderList, configs.getReserveRepayControlConfig().getOfflineOrderDay());
        log.info("queryFraudOrder offlineOrderMap:{}", JSON.toJSONString(offlineOrderMap));
        if (MapUtils.isEmpty(offlineOrderMap)){
            return Collections.emptyMap();
        }
        return offlineOrderMap;
    }

    private List<LoanInfoNewItemFeignV2> getLoanInfoNewItemFeignV2s(String uid) {
        TnqBillRespFeignV2 billRespFeignV2 = tnqBillClientProxy.findByUidBillsV2(uid, null, RangeType.L);
        List<LoanInfoNewItemFeignV2> filterBillList = billRespFeignV2.getLoanList().stream().filter(it -> cn.sunline.cls.param.enums.LoanStatusEnum.S.name().equals(it.getLoanStatus()) &&
                DateUtil.getDiffDays(it.getWithdrawDate(), new Date()) <= configs.getReserveRepayControlConfig().getWithDrawDay() &&
                DateUtil.getDiffDays(it.getPaidOutDate(), new Date()) <= configs.getReserveRepayControlConfig().getPaidOutDay()).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filterBillList)){
            return Collections.emptyList();
        }
        log.info("queryFraudOrder filterBillList:{}", JSON.toJSONString(filterBillList));
        return filterBillList;
    }

    private FraudOrderQueryResp.FraudOrder convertFraudOrder(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2){
        FraudOrderQueryResp.FraudOrder fraudOrder = new FraudOrderQueryResp.FraudOrder();
        fraudOrder.setBillNo(loanInfoNewItemFeignV2.getBillNo());
        fraudOrder.setWithDrowDate(loanInfoNewItemFeignV2.getWithdrawDate());
        fraudOrder.setPaidOutDate(loanInfoNewItemFeignV2.getPaidOutDate());
        return fraudOrder;
    }
    private List<FraudOrderQueryResp.TransInfo> convertTransInfo(List<OverFlowPayment> overFlowPayments, String userName){
        List<FraudOrderQueryResp.TransInfo> transInfoList = new ArrayList<>();
        for (OverFlowPayment overFlowPayment : overFlowPayments) {
            FraudOrderQueryResp.TransInfo transInfo = new FraudOrderQueryResp.TransInfo();
            transInfo.setBankSerial(overFlowPayment.getBankSerial());
            transInfo.setPaymentAccount(overFlowPayment.getPaymentAccount());
            transInfo.setPaymentName(overFlowPayment.getPaymentName());
            transInfo.setTransDate(overFlowPayment.getTransDate());
            transInfo.setSelfRepay(isSelf(userName, overFlowPayment.getPaymentName()));
            transInfoList.add(transInfo);
        }
        return transInfoList;
    }
    private boolean isSelf(String userName, String name){
        if (StringUtils.isBlank(name)){
            return true;
        }
        return name.equals(userName);
    }
    /**
     * 切换sdk开关
     * @param bizSerial 业务流水号
     * @return  切换sdk开关
     */
    public boolean notQueryLimitSwitch(String bizSerial) {
        // 获取灰度配置
        CommonGraySwitchConfigBo configBo = configs.getNotQueryLimitSwitch();
        // 判断是否在灰度内
        return CommonGrayUtil.inGray(configBo, bizSerial);
    }
}
