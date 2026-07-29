package cn.caijiajia.accountingoperation.service.accountadjust.customer;

import cn.caijiajia.accountingoperation.bo.adjust.*;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayConfig;
import cn.caijiajia.accountingoperation.bo.reserverepay.RepayReverseAdjustRuleInputBo;
import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.bo.OrderComponentsInfo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustRuleBo;
import cn.caijiajia.accountingoperation.common.constants.ConfirmScenceEnum;
import cn.caijiajia.accountingoperation.common.constants.NegotiateStatus;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderLockEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AjustOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.RequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.dto.CustomerDto;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.*;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.AccountAdjustDetailResp;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.*;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.AdjustConstants;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ErrorResponseConstants;
import cn.caijiajia.accountingoperation.constant.StagePlanStatusEnum;
import cn.caijiajia.accountingoperation.constant.adjust.AdjustSourceEnum;
import cn.caijiajia.accountingoperation.constant.adjust.AdjustTypeEnum;
import cn.caijiajia.accountingoperation.constant.adjust.AutoAdjustStatusEnum;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.proxy.AccountAdjustProxy;
import cn.caijiajia.accountingoperation.proxy.ReductionProx;
import cn.caijiajia.accountingoperation.repository.adjust.AccountAdjustAutoPlanRepository;
import cn.caijiajia.accountingoperation.repository.adjust.AccountAdjustHandleInfoRepository;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.service.StageService;
import cn.caijiajia.accountingoperation.service.accountadjust.*;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.tag.HandlerTagServiceImpl;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.offlinerepay.TransferService;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustRuleService;
import cn.caijiajia.accountingoperation.util.*;
import cn.caijiajia.collection.common.resp.ReductionFrontDataResp;
import cn.caijiajia.feecalculator.common.constant.AdjustDimensionEnum;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustComponentDetail;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderV1Req;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderV1Resp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.henginestarter.toolkit.function.BigDecimalUtil;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyReq;
import cn.sunline.feignclient.AccountingClient;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.validation.Validator;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum.OBTAINED;

/**
 * @description: 客户维度调账
 * @author: xiajiyun
 * @createDate: 2022-11-07 7:16 下午
 */
@Service
@Slf4j
public class CustomerAccountAdjustService {

    @Autowired
    private AccountAdjustHandleInfoRepository adjustHandleInfoRepository;
    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;
    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private AccountAdjustAutoPlanRepository accountAdjustAutoPlanRepository;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;
    @Autowired
    private AdjustCommonService adjustCommonService;
    @Autowired
    private AccountAdjustV1Service accountAdjustV1Service;
    @Autowired
    private AdjustRuleService adjustRuleService;
    @Autowired
    private TnqBillClientProxy billClientProxy;
    @Autowired
    @Lazy
    private AccountAdjustService accountAdjustService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    @Lazy
    private AccountAdjustProxy accountAdjustProxy;
    @Autowired
    private FlowplusRpcService flowplusRpcService;
    @Autowired
    private Configs configs;
    @Autowired
    private StageService stageService;
    @Autowired
    private ReductionProx reductionProx;
    @Autowired
    private Validator validator;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Autowired
    private NegotiateRepayServiceImpl negotiateRepayService;

    @Autowired
    private HandlerTagServiceImpl handlerTagService;
    @Autowired
    private AccountingClient accountingClient;


    @Autowired
    private TransferService transferService;

    @Autowired
    private LoanRpcService loanRpcService;



    /**
     * 经办当月调整信息-查询
     * wiki：http://wiki.caijj.net/pages/viewpage.action?pageId=211273310
     *
     * Ares集成账务调整功能
     * http://wiki.caijj.net/pages/viewpage.action?pageId=260440642
     * //
     *
     * @param queryAdjustInfoReq
     * @return
     */
    public QueryAdjustInfoResp queryAdjustInfo(QueryAdjustInfoReq queryAdjustInfoReq) {
        // 参数校验
        checkParamQueryAdjustInfoReq(queryAdjustInfoReq);

        ReductionFrontDataResp.User user = new ReductionFrontDataResp.User();
        // O系统调用贷后接口获取减免前置数据
        if(RequestTypeEnum.C.matches(queryAdjustInfoReq.getRequestType())) {
            user.setCanAdjustAmount(0);
            user.setCanAdjustNum(0);
        } else {
            ReductionFrontDataResp frontData = reductionProx.getFrontDataAndCheckUser(queryAdjustInfoReq.getHandledId(), queryAdjustInfoReq.getUid());
            user = frontData.getUser();
        }
        QueryAdjustRiskInfoReq queryAdjustRiskInfoReq = new QueryAdjustRiskInfoReq();
        queryAdjustRiskInfoReq.setHandledId(queryAdjustInfoReq.getHandledId());
        queryAdjustRiskInfoReq.setCanAdjustNum(user.getCanAdjustNum());
        queryAdjustRiskInfoReq.setCanAdjustAmount(user.getCanAdjustAmount());
        queryAdjustRiskInfoReq.setUid(queryAdjustInfoReq.getUid());
        return queryAdjustInfoByRisk(queryAdjustRiskInfoReq);
    }

    /**
     * 经办当月调整信息-查询-Ares查询
     *
     * @param queryAdjustRiskInfoReq
     * @return
     */
    public QueryAdjustInfoResp queryAdjustInfoByRisk(QueryAdjustRiskInfoReq queryAdjustRiskInfoReq) {

        // 已减免客户数量，剩余减免客户数量，剩余可用额度, 使用中额度,已使用额度, 可减免额度, 可减免客户数量
        int paidAdjustNum = 0, unpaidAdjustNum = 0, availableAdjustAmount = 0,
                usedAdjustAmount = 0, paidAdjustAmount = 0, canAdjustAmount = queryAdjustRiskInfoReq.getCanAdjustAmount(),
                canAdjustNum = queryAdjustRiskInfoReq.getCanAdjustNum();
        // 额度使用率
        BigDecimal adjustAmountRate = new BigDecimal(0);

        Long handledId = queryAdjustRiskInfoReq.getHandledId();
        Date date = new Date();
        Date startDate = DateUtil.getStartDateTimeOfMonth(date).toDate();
        // 查询经办当月工单信息
        List<AccountAdjustHandleInfo> accountAdjustHandleInfos = adjustHandleInfoRepository.queryHandledAdjustInfo(handledId, startDate, date);
        if (CollectionUtils.isNotEmpty(accountAdjustHandleInfos)) {
            List<String> workOrderNoCollect = accountAdjustHandleInfos.stream().map(AccountAdjustHandleInfo::getWorkOrderNo).distinct().collect(Collectors.toList());
            // 查询工单信息
            List<AccountAdjustWorkOrder> accountAdjustWorkOrders = accountAdjustWorkOrderRepository.queryAccountAdjustWorkOrder(workOrderNoCollect, WorkOrderStatusEnum.CUSTOMER_STATUS_LIST);
            // 查询工单调账分期明细
            List<AccountAdjustTransLog> accountAdjustTransLogs = accountAdjustTransLogRepository.queryAccountAdjustTransLog(workOrderNoCollect, WorkOrderLockEnum.ADJUST_TRANS_LOG_STATUS);
            // 查询订单信息
            if (CollectionUtils.isNotEmpty(accountAdjustTransLogs)) {
                List<String> specialWorkNos = accountAdjustHandleInfos.stream()
                        .filter(f-> AdjustTypeEnum.SPECIAL_REDUCE.getValue().equals(f.getAdjustType()))
                        .map(AccountAdjustHandleInfo::getWorkOrderNo).collect(Collectors.toList());

                List<String> orderNoCollect = accountAdjustTransLogs.stream().map(AccountAdjustTransLog::getStageOrderNo).distinct().collect(Collectors.toList());
                TnqBillRespFeignV2 byBillsV2 = tnqBillClientProxy.findByBillsV2(orderNoCollect, RangeType.T);
                // 计算使用中
                CustomerAdjustBo usedCustomerAdjustBo = calculationAdjustAmount(byBillsV2, accountAdjustHandleInfos,
                        accountAdjustWorkOrders, accountAdjustTransLogs, specialWorkNos, true);
                log.info("usedCustomerAdjustBo = {}", JSON.toJSONString(usedCustomerAdjustBo));
                usedAdjustAmount = usedCustomerAdjustBo.getUsedAdjustAmount();

                // 计算已使用
                CustomerAdjustBo paidCustomerAdjustBo = calculationAdjustAmount(byBillsV2, accountAdjustHandleInfos,
                        accountAdjustWorkOrders, accountAdjustTransLogs, specialWorkNos, false);
                log.info("paidCustomerAdjustBo = {}", JSON.toJSONString(paidCustomerAdjustBo));
                paidAdjustAmount = paidCustomerAdjustBo.getPaidAdjustAmount();

                // 计算已减免客户数量
                paidAdjustNum = mergeListAndCount(usedCustomerAdjustBo.getUsedAdjustNum(), paidCustomerAdjustBo.getPaidAdjustNum());
                log.info("计算已减免客户数量 = {}", paidAdjustNum);
                // 计算剩余减免客户数量
                unpaidAdjustNum = Math.max(canAdjustNum - paidAdjustNum, 0);
                log.info("计算剩余减免客户数量 = {}", unpaidAdjustNum);

                // 额度使用率
                BigDecimal paidAdjustBigDecimal = new BigDecimal(paidAdjustAmount);
                BigDecimal canAdjustBigDecimal = new BigDecimal(canAdjustAmount);
                if (BigDecimal.ZERO.compareTo(canAdjustBigDecimal) != 0) {
                    // *100 前端展示2.35%
                    adjustAmountRate = paidAdjustBigDecimal.divide(canAdjustBigDecimal, 4, BigDecimal.ROUND_DOWN).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_DOWN);
//                    BigDecimal multiply = bigDecimal.multiply(new BigDecimal(100));
//                    adjustAmountRate = multiply.intValue();
                    log.info("额度使用率 = {}", adjustAmountRate);
                }
            }
        }
        // 剩余可用额度
        availableAdjustAmount = Math.max(canAdjustAmount - usedAdjustAmount - paidAdjustAmount, 0);
        log.info("剩余可用额度 = {}", availableAdjustAmount);
        QueryAdjustInfoResp queryAdjustInfoResp = new QueryAdjustInfoResp();
        queryAdjustInfoResp.setPaidAdjustNum(paidAdjustNum);
        queryAdjustInfoResp.setUnpaidAdjustNum(unpaidAdjustNum);
        queryAdjustInfoResp.setAdjustAmountRate(adjustAmountRate);
        queryAdjustInfoResp.setUsedAdjustAmount(usedAdjustAmount);
        queryAdjustInfoResp.setPaidAdjustAmount(paidAdjustAmount);
        queryAdjustInfoResp.setAvailableAdjustAmount(availableAdjustAmount);
        queryAdjustInfoResp.setCanAdjustNum(queryAdjustRiskInfoReq.getCanAdjustNum());
        queryAdjustInfoResp.setCanAdjustAmount(queryAdjustRiskInfoReq.getCanAdjustAmount());
        if (StringUtils.isNotBlank(queryAdjustRiskInfoReq.getUid())) {
            boolean containExceedPlan = containExceedPlan(queryAdjustRiskInfoReq.getUid());
            queryAdjustInfoResp.setContainExceedPlan(containExceedPlan);
        }
        return queryAdjustInfoResp;
    }

    /**
     * 是否包含逾期订单
     * @param uid
     * @return
     */

    private boolean containExceedPlan(String uid) {
        // 查询订单信息
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(uid, null, RangeType.T);
        // 过滤已结清订单
        filterPayOff(byUidBillsV2);
        return containExceedPlan(byUidBillsV2);
    }

    /**
     * 客户订单-查询
     *
     * @param queryCustomerOrderInfoReq
     * @return
     */
    public QueryCustomerOrderInfoResp queryCustomerOrderInfo(QueryCustomerOrderInfoReq queryCustomerOrderInfoReq) {
        RequestTypeEnum requestTypeEnum = queryCustomerOrderInfoReq.getRequestType();
        // 参数校验
        checkParamQueryCustomerOrderInfoReq(queryCustomerOrderInfoReq);
        // 部门权限校验
        getDepartmentAuthority(requestTypeEnum);

        // 转化公共必须参数
        QueryCustomerOrderInfoBo customerOrderInfoBo = convert(queryCustomerOrderInfoReq);
        //客服/Ares请求,获取贷后客户策略数据
        if (checkIfEnhanceAresCustomerInfoByRequestType(requestTypeEnum)) {
            enhanceAresCustomerInfo(customerOrderInfoBo, queryCustomerOrderInfoReq.getHandledId(), queryCustomerOrderInfoReq.getUid(), queryCustomerOrderInfoReq.getAdjustExceed());
        }
        // 查询订单信息
        TnqBillRespFeignV2 byUidBillsV2 = getOrderList(queryCustomerOrderInfoReq);
        // 处理订单信息与调账试算
        return handleOrderAndAdjustTrial(byUidBillsV2, customerOrderInfoBo);
    }

    /**
     * 检查是否需要增强Ares客户信息
     * @param requestTypeEnum
     * @return
     */
    private boolean checkIfEnhanceAresCustomerInfoByRequestType(RequestTypeEnum requestTypeEnum) {
        return RequestTypeEnum.R.matches(requestTypeEnum) || RequestTypeEnum.C.matches(requestTypeEnum);
    }

    /**
     * 预约还款订单-查询
     *
     * @param queryCustomerOrderInfoReq
     * @return
     */
    public QueryCustomerOrderInfoResp queryRepayOrderInfo(QueryCustomerOrderInfoReq queryCustomerOrderInfoReq) {
        RequestTypeEnum requestTypeEnum = queryCustomerOrderInfoReq.getRequestType();
        // 参数校验
        checkParamQueryCustomerOrderInfoReq(queryCustomerOrderInfoReq);
        // 部门权限校验
        getDepartmentAuthority(requestTypeEnum);
        //订单号校验(RD订单号非必传)
        if(!RequestTypeEnum.RD.matches(queryCustomerOrderInfoReq.getRequestType()) &&
                CollectionUtils.isEmpty(queryCustomerOrderInfoReq.getOrderNoList())) {
            throw new CjjClientException(999 ,"订单号不能为空");
        }

        // 转化公共必须参数
        QueryCustomerOrderInfoBo customerOrderInfoBo = convert(queryCustomerOrderInfoReq);
        customerOrderInfoBo.setRiskAmountRate(Constants.ADJUST_AMOUNT_RATE);
        // 查询订单信息
        TnqBillRespFeignV2 byUidBillsV2 = getRepayOrderList(queryCustomerOrderInfoReq);
        // 排除还享花订单
        filterEnjoyOrder(byUidBillsV2);
        // 处理订单信息与调账试算
        return handleOrderAndAdjustTrial(byUidBillsV2, customerOrderInfoBo);
    }

    /**
     * 排除还享花订单
     * @param byUidBillsV2
     */
    private void filterEnjoyOrder(TnqBillRespFeignV2 byUidBillsV2) {
        OfflineRepayConfig offlineRepayConfig = configs.getOfflineRepayConfig();
        //隔离账单制订单
        if (offlineRepayConfig.isIsolateBill()) {
            log.info("排除还享花订单，before:{}", JSON.toJSONString(byUidBillsV2));
            byUidBillsV2.getLoanList().removeIf(itemFeign -> Constants.PRODUCT_GROUP_CD.equals(itemFeign.getProductGroupCd()));
            log.info("排除还享花订单，after:{}", JSON.toJSONString(byUidBillsV2));
        }
        checkOrderISNull(byUidBillsV2);
    }

    /**
     * 排除还享花订单
     * @param byUidBills
     */
    public void filterEnjoyOrder(TNQBillRespFeign byUidBills) {
        OfflineRepayConfig offlineRepayConfig = configs.getOfflineRepayConfig();
        //隔离账单制订单
        if (offlineRepayConfig.isIsolateBill()) {
            log.info("排除还享花订单，before:{}", JSON.toJSONString(byUidBills));
            byUidBills.getLoanList().removeIf(itemFeign -> Constants.PRODUCT_GROUP_CD.equals(itemFeign.getProductGroupCd()));
            log.info("排除还享花订单，after:{}", JSON.toJSONString(byUidBills));
        }
        checkOrderISNull(byUidBills);
    }
    /**
     * 获取订单信息
     * @param adjustReq
     * @return
     */
    public TnqBillRespFeignV2 getOrderList(QueryCustomerOrderInfoReq adjustReq) {
        String uid = getPersonasUid(adjustReq);
        List<String> orderList = StringUtils.isNotBlank(adjustReq.getOrderNo()) ? Collections.singletonList(adjustReq.getOrderNo()) : null;
        if (CollectionUtils.isNotEmpty(adjustReq.getOrderNoList())) {
            orderList = adjustReq.getOrderNoList();
        }
        // 查询订单信息
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(uid, orderList, RangeType.T);
        //过滤无可调整成分的分期
        filterNoUnpaidAmt(byUidBillsV2, adjustReq.adjustDirection);
        checkOrderISNull(byUidBillsV2);
        return filterPreOrderList(byUidBillsV2);
    }

    /**
     * 获取还款订单信息
     * @param adjustReq
     * @return
     */
    private TnqBillRespFeignV2 getRepayOrderList(QueryCustomerOrderInfoReq adjustReq) {
        String uid = getPersonasUid(adjustReq);
        List<String> orderList = CollectionUtils.isNotEmpty(adjustReq.getOrderNoList()) ? adjustReq.getOrderNoList() : null;
        // 查询订单信息
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(uid, orderList, RangeType.T);
        return filterPreOrderList(byUidBillsV2);
    }

    /**
     * 订单前置过滤
     * 1.过滤已结清分期
     * 2.过滤无调账分期
     * 3.过滤无分期的订单
     * @param byUidBillsV2
     * @return
     */
    private TnqBillRespFeignV2 filterPreOrderList(TnqBillRespFeignV2 byUidBillsV2) {
        // 过滤已结清的分期
        filterPayOff(byUidBillsV2);
        // 过滤已退汇的分期
        filterFailed(byUidBillsV2);
        checkOrderISNull(byUidBillsV2);
        // 过滤分期为空的订单
        filterTermNull(byUidBillsV2);
        // 需要过滤掉不能发起调账的订单
        filterNotAdjustOrderNo(byUidBillsV2);
        return byUidBillsV2;
    }

    /**
     * 获取用户uid
     * @param queryCustomerOrderInfoReq
     * @return
     */
    private String getPersonasUid(QueryCustomerOrderInfoReq queryCustomerOrderInfoReq) {
        String phone = queryCustomerOrderInfoReq.getPhone();
        String customerNo = queryCustomerOrderInfoReq.getCustomerNo();
        String uid = queryCustomerOrderInfoReq.getUid();
        //O系统查personas获取用户uid
        if (RequestTypeEnum.O.matches(queryCustomerOrderInfoReq.getRequestType()) && !StringUtils.isAllBlank(phone, customerNo, uid)) {
            CustomerInfoRes customer = personasFeignClientProxy.getCustomerInfoRes(uid, phone, customerNo);
            return customer.getUid();
        }
        return uid;
    }

    /**
     * 客户维度调账-试算
     *
     * @param customerTrialReq
     * @return
     */
    public QueryCustomerOrderInfoResp customerTrial(CustomerTrialReq customerTrialReq) {
        //入参校验
        customerTrialValidate(customerTrialReq);
        //获取试算订单
        TnqBillRespFeignV2 byUidBillsV2 = filterCustomerTrialOrderList(customerTrialReq.getOrderInfoList());
        //请求参数转换
        QueryCustomerOrderInfoBo customerOrderInfoBo = convert(customerTrialReq);
        RequestTypeEnum requestTypeEnum = customerTrialReq.getRequestType();
        //客服/Ares请求,获取贷后客户策略数据
        if (checkIfEnhanceAresCustomerInfoByRequestType(requestTypeEnum)) {
            enhanceAresCustomerInfo(customerOrderInfoBo, customerTrialReq.getHandledId(), byUidBillsV2.getLoanList().get(0).getUid(), customerTrialReq.getAdjustExceed());
        }
        // 处理订单信息与调账
        return handleOrderAndAdjustTrial(byUidBillsV2, customerOrderInfoBo);
    }

    /**
     * 调账试算入参校验
     * @param customerTrialReq
     */
    private void customerTrialValidate(CustomerTrialReq customerTrialReq) {
        // 参数校验
        checkParamTrailReq(customerTrialReq);
        // 部门权限校验
        getDepartmentAuthority(customerTrialReq.getRequestType());
        // 调增不支持多笔
        checkAdjustDirection(customerTrialReq);
    }

    private TnqBillRespFeignV2 filterCustomerTrialOrderList(List<CustomerTrialReq.AdjustOrderTrialReq> orderInfoList) {
        // 查询订单
        List<String> orderCollect = orderInfoList.stream().map(CustomerTrialReq.AdjustOrderTrialReq::getOrderNo).distinct().collect(Collectors.toList());
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(null, orderCollect, RangeType.T);
        // 过滤前端提交的分期
        List<String> planNoCollect = orderInfoList.stream().map(CustomerTrialReq.AdjustOrderTrialReq::getStagePlanInfoList).flatMap(Collection::stream).distinct().collect(Collectors.toList());
        filterPlanNo(byUidBillsV2, planNoCollect);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(byUidBillsV2.getLoanList()), "没有符合试算的订单");
        return byUidBillsV2;
    }

    /**
     * ares请求增强
     * Ares/客服请求 特殊减免不依赖贷后策略
     * 客服请求 客服调整不依赖贷后策略
     * @param customerOrderInfoBo
     * @param handledId
     * @param uid
     * @param adjustExceed
     */
    private void enhanceAresCustomerInfo(QueryCustomerOrderInfoBo customerOrderInfoBo, Long handledId, String uid, AdjustExceedEnum adjustExceed) {
        // 是否走贷后策略
        boolean enhanceAresCustomerInfoFlag = false;
        if(!AdjustTypeEnum.SPECIAL_REDUCE.getValue().equals(customerOrderInfoBo.getAdjustType())) {
            //是否客服调账(不依赖贷后策略)
            boolean custAdjustFlag = RequestTypeEnum.C.matches(customerOrderInfoBo.getRequestType()) && AdjustTypeEnum.CUST_REDUCE.getValue().equals(customerOrderInfoBo.getAdjustType());
            if(!custAdjustFlag) {
                enhanceAresCustomerInfoFlag = true;
            }
        }
         // 使用贷后策略
        if (enhanceAresCustomerInfoFlag) {
            log.info("uid[{}]使用贷后策略,调账来源[{}], 调账类型[{}]", uid, customerOrderInfoBo.getRequestType().getValue(), customerOrderInfoBo.getAdjustType());
            // 调用贷后接口获取减免前置数据
            ReductionFrontDataResp frontData = reductionProx.getFrontDataAndCheckCustomer(handledId, uid);
            // 基于贷后规则校验调整范围是否可发起
            checkRiskAdjustExceed(frontData, adjustExceed);
            // 使用贷后策略数据
            // 调整范围金额
            customerOrderInfoBo.setExceedStatusAmount(getRiskExceedStatusAmount(frontData, adjustExceed));
            // 贷后接口拿推荐金额比例
            customerOrderInfoBo.setRiskAmountRate(new BigDecimal(frontData.getCustomer().getRecommendationFactor()).multiply(new BigDecimal(100)));
        }
        log.info("uid[{}],调账来源[{}], 调账类型[{}], 调整范围金额[{}], 推荐金额比例[{}]", uid, customerOrderInfoBo.getRequestType().getValue(), customerOrderInfoBo.getAdjustType(), customerOrderInfoBo.getExceedStatusAmount(), customerOrderInfoBo.getRiskAmountRate());

    }

    /**
     * 处理订单信息与调账试算
     *
     * @param byUidBillsV2        订单列表
     * @param customerOrderInfoBo
     * @return
     */
    public QueryCustomerOrderInfoResp handleOrderAndAdjustTrial(TnqBillRespFeignV2 byUidBillsV2, QueryCustomerOrderInfoBo customerOrderInfoBo) {
        log.info("customerOrderInfoBo = {}", JSON.toJSONString(customerOrderInfoBo));
        // 参数校验
        checkHandleOrderAndAdjustParam(customerOrderInfoBo);
        filterOrder(byUidBillsV2, customerOrderInfoBo);
        String operatorId = StringUtils.isNotBlank(ParameterThreadLocal.getUid()) ? ParameterThreadLocal.getUid() : customerOrderInfoBo.getInternalHandleId();
        DirectionEnum adjustDirection = customerOrderInfoBo.getAdjustDirection();
        // 处理调增订单
        if (DirectionEnum.UP.name().equals(customerOrderInfoBo.getAdjustDirection().name())) {
            return handleUpOrder(customerOrderInfoBo, byUidBillsV2);
        }

        int maxOverDueDays = getMaxOverDueDays(byUidBillsV2.getLoanList().get(0).getUid());
        log.info("获取客户最大逾期天数 = {}", maxOverDueDays);
        AdjustOrderV1Req adjustOrderV1Req = getAdjustRuleAndFilterCapitalRule(byUidBillsV2, customerOrderInfoBo, operatorId, maxOverDueDays);
        QueryCustomerOrderInfoResp queryCustomerOrderInfoResp = buildQueryCustomerOrderInfoResp(byUidBillsV2, adjustOrderV1Req);
        //是否包含逾期订单
        boolean containExceedPlan = containExceedPlan(byUidBillsV2);
        queryCustomerOrderInfoResp.setContainExceedPlan(containExceedPlan);
        //最高可减免金额
        int realMaxDeductibleAmount = calRealMaxDeductibleAmount(queryCustomerOrderInfoResp, customerOrderInfoBo, containExceedPlan);
        //客服请求且不包含逾期订单.不需要给出调整金额[输入框内的金额]
        if(!(RequestTypeEnum.C.matches(customerOrderInfoBo.getRequestType()) && !containExceedPlan)){
            queryCustomerOrderInfoResp.setUidMaxAdjustAmount(realMaxDeductibleAmount);
        }
        //调整金额
        int adjustAmount = getAdjustAmount(customerOrderInfoBo, realMaxDeductibleAmount);
        if (adjustAmount > 0) {
            //调算费调整试算接口
            adjustOrderV1Req.setAmount(adjustAmount);
            AdjustOrderV1Resp adjustRuleAndTrail = getAdjustRuleAndTrail(operatorId, byUidBillsV2, maxOverDueDays, adjustDirection,
                    adjustAmount, customerOrderInfoBo.getAdjustType(), adjustOrderV1Req);
            //分配每个订单的减免金额
            buildOrderAdjust(queryCustomerOrderInfoResp, adjustRuleAndTrail);
        }
        //约定期内（天）未还款自动调增
        queryCustomerOrderInfoResp.setExpireDayAutoAdjust(configs.getRepayReserveConfigBo().getExpireDayAutoAdjust());
        queryCustomerOrderInfoResp.setRiskAmountRate(customerOrderInfoBo.getRiskAmountRate().intValue());
        //如果是O系统，返回为空
        queryCustomerOrderInfoResp.setRiskExceedAmount(customerOrderInfoBo.getExceedStatusAmount());
        return queryCustomerOrderInfoResp;
    }

    private boolean containExceedPlan(TnqBillRespFeignV2 byUidBillsV2) {
        List<LoanInfoNewItemFeignV2> loanList = byUidBillsV2.getLoanList();
        return loanList.stream().anyMatch(loan->{
            if(CollectionUtils.isNotEmpty(loan.getTermList())){
                return loan.getTermList().stream().filter(p->p.getOverDueDays() != null).anyMatch(p->p.getOverDueDays().compareTo(0)>0);
            }
            return false;
        });
    }

    /**
     * 获取调账金额
     * @param customerOrderInfoBo
     * @param realMaxDeductibleAmount
     * @return
     */
    private int getAdjustAmount(QueryCustomerOrderInfoBo customerOrderInfoBo, int realMaxDeductibleAmount) {
        int adjustAmount = IntegerUtil.nullToZeroInt(customerOrderInfoBo.getAdjustTotalAmount());
        log.info("本次调帐总金额 = {}", adjustAmount);
        boolean isQuery = Objects.nonNull(customerOrderInfoBo.getQuery()) && customerOrderInfoBo.getQuery();
        if (isQuery) {
            adjustAmount = realMaxDeductibleAmount;
            log.info("重新计算本次调帐总金额 = {}", adjustAmount);
        } else {
            Checker.checkAndThrowException(adjustAmount < 1, "调账试算金额至少1分钱");
        }
        log.info("获取客户最高可减免金额, realMaxDeductibleAmount = {}, adjustAmount = {}", realMaxDeductibleAmount, adjustAmount);
        return adjustAmount;
    }

    private TnqBillRespFeignV2 filterOrder(TnqBillRespFeignV2 byUidBillsV2, QueryCustomerOrderInfoBo customerOrderInfoBo) {
        checkOrderISNull(byUidBillsV2);
        // 过滤已结清的分期
        filterPayOff(byUidBillsV2);
        // 过滤调整范围
        filterExceedStatus(byUidBillsV2, customerOrderInfoBo.getAdjustExceed());
        // 过滤调整产品
        filterOrderType(byUidBillsV2, customerOrderInfoBo.getOrderType());
        // 限制每次调账订单的数据
        filterSortAndMaxOrderNum(byUidBillsV2);
        // 过滤协商还款中订单
        if (customerOrderInfoBo.getCheckNegotiate())
            filterNegotiating(byUidBillsV2);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(byUidBillsV2.getLoanList()),
                String.format("该客户下没有可支持%s的订单分期", customerOrderInfoBo.getAdjustDirection().name()));
        return byUidBillsV2;
    }

    /**
     * 过滤协商还款中订单
     * @param respFeign
     */
    private void filterNegotiating(TnqBillRespFeignV2 respFeign) {
        if (CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return;
        }
        respFeign.getLoanList().removeIf(loanInfoNewItemFeignV2 -> {
            if (Objects.nonNull(loanInfoNewItemFeignV2) && StringUtils.isNotBlank(loanInfoNewItemFeignV2.getNegotiateStatus())) {
                NegotiateStatus negotiateStatus = NegotiateStatus.valueOf(loanInfoNewItemFeignV2.getNegotiateStatus());
                return NegotiateStatus.negotiateNotTerminalStatus().contains(negotiateStatus);
            }
            return false;
        });
    }

    /**
     * 获取调减规则并过滤掉被资金规则拦截的成分
     */
    private AdjustOrderV1Req getAdjustRuleAndFilterCapitalRule(TnqBillRespFeignV2 byUidBillsV2, QueryCustomerOrderInfoBo customerOrderInfoBo, String operatorId, int maxOverDueDays) {
        // 校验资金配置中心规则，找出不能调账的分期成分
        CapitalRuleReqBo capitalRuleReqBo = accountAdjustService.buildCapitalRuleReqBo(byUidBillsV2, customerOrderInfoBo.getAdjustDirection());
        CapitalRuleRespBo capitalRuleRespBo = accountAdjustService.filterCapitalRuleByCustomer(capitalRuleReqBo);
        // 过滤掉分期不能调账
        filterTnqBillRespFeignV2(byUidBillsV2, capitalRuleRespBo);

        // 查询调减规则（成分百分比）
        AdjustRuleAndTrailBo adjustRuleAndTrailBo = new AdjustRuleAndTrailBo();
        adjustRuleAndTrailBo.setOperatorId(operatorId);
        adjustRuleAndTrailBo.setTotalAmount(0);
        adjustRuleAndTrailBo.setMaxOverDueDays(maxOverDueDays);
        adjustRuleAndTrailBo.setDirectionEnum(customerOrderInfoBo.getAdjustDirection());
        adjustRuleAndTrailBo.setAdjustType(customerOrderInfoBo.getAdjustType());
        AdjustOrderV1Req adjustOrderV1Req = accountAdjustV1Service.getDownAdjustRule(adjustRuleAndTrailBo, byUidBillsV2, capitalRuleRespBo);
        // 过滤掉分期为空
        filterAdjustOrderV1Req(adjustOrderV1Req);
        log.info("获取调减规则并过滤掉被资金规则拦截的成分 adjustOrderV1Req = {}", JSON.toJSONString(adjustOrderV1Req));
        return adjustOrderV1Req;
    }


    /**
     * 处理调增订单
     */
    private QueryCustomerOrderInfoResp handleUpOrder(QueryCustomerOrderInfoBo customerOrderInfoBo, TnqBillRespFeignV2 byUidBillsV2) {
        Boolean query = customerOrderInfoBo.getQuery();
        DirectionEnum adjustDirection = customerOrderInfoBo.getAdjustDirection();
        QueryCustomerOrderInfoResp queryCustomerOrderInfoResp = new QueryCustomerOrderInfoResp();
        queryCustomerOrderInfoResp.setUid(byUidBillsV2.getLoanList().get(0).getUid());
        queryCustomerOrderInfoResp.setOrderInfoList(Lists.newArrayList());

        // 订单信息
        List<QueryCustomerOrderInfoResp.OrderInfoResp> orderInfoRespList = Lists.newArrayList();
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeign : byUidBillsV2.getLoanList()) {
            // 产品组：账单制
            boolean isStmt = Constants.PRODUCT_GROUP_CD.equals(loanInfoNewItemFeign.getProductGroupCd());
            String billNo = loanInfoNewItemFeign.getBillNo();
            // 组装订单基本信息
            QueryCustomerOrderInfoResp.OrderInfoResp orderInfoResp = new QueryCustomerOrderInfoResp.OrderInfoResp();
            orderInfoResp.setOrderNo(billNo);
            orderInfoResp.setApplyTime(loanInfoNewItemFeign.getApplyTime());
            orderInfoResp.setBankName(BankEnum.valueOf(loanInfoNewItemFeign.getBank()).getBankName());
            orderInfoResp.setAssetId(loanInfoNewItemFeign.getAssetId());
            orderInfoResp.setOrderOverDueStatus(loanInfoNewItemFeign.getExceedStatus());
            orderInfoResp.setOrderType(isStmt ? AjustOrderTypeEnum.STMT.getDesc() : AjustOrderTypeEnum.ORDER.getDesc());
            // 组装分期信息
            buildStagePlanInfoResp(loanInfoNewItemFeign, orderInfoResp);
            // 计算总息费
            int feeTotal = calculationOrderAmount(orderInfoResp);
            orderInfoResp.setFeeTotal(feeTotal);
            orderInfoRespList.add(orderInfoResp);
        }
        queryCustomerOrderInfoResp.setOrderInfoList(orderInfoRespList);
        // 查询场景
        if (Objects.nonNull(query) && query) {
            return queryCustomerOrderInfoResp;
        }

        // 调增金额校验-客户维度
        accountAdjustService.checkAdjustUpTotalAmountUpByCustomer(customerOrderInfoBo.getAdjustTotalAmount(), byUidBillsV2.getLoanList().get(0));
        // 试算
        AdjustOrderV1Resp adjustRuleAndTrail = getAdjustRuleAndTrail(null, byUidBillsV2, null,
                adjustDirection, customerOrderInfoBo.getAdjustTotalAmount(), customerOrderInfoBo.getAdjustType(), null);
        // 分配每个订单的减免金额
        buildOrderAdjust(queryCustomerOrderInfoResp, adjustRuleAndTrail);
        //是否包含逾期订单
        queryCustomerOrderInfoResp.setContainExceedPlan(containExceedPlan(byUidBillsV2));
        return queryCustomerOrderInfoResp;
    }

    /**
     * 客户维度调账-发起工单
     *
     * @param startWorkOrderReq
     * @return
     */
    public StartWorkOrderResp startWorkOrder(StartWorkOrderReq startWorkOrderReq) {
        // 参数校验
        checkParamStartWorkOrderReq(startWorkOrderReq);
        // 获取外部确认场景
        ConfirmScenceEnum confirmScenceEnum = getConfirmScence(startWorkOrderReq);
        // 外部确认场景校验
        validateConfirmScence(startWorkOrderReq, confirmScenceEnum);
        List<String> orderOriginal = startWorkOrderReq.getOrderInfoList().stream().map(StartWorkOrderReq.AccountAdjustTrial::getOrderNo).distinct().collect(Collectors.toList());
        // 过滤请求参数，只保留调账的成分
        filterComponent(startWorkOrderReq);
        // 获取提交的订单
        List<String> orderCollect = startWorkOrderReq.getOrderInfoList().stream().map(StartWorkOrderReq.AccountAdjustTrial::getOrderNo).distinct().collect(Collectors.toList());
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(null, orderCollect, RangeType.T);
        validNegotiateOrder(byUidBillsV2);
        List<String> planNoCollect = startWorkOrderReq.getOrderInfoList().stream().map(StartWorkOrderReq.AccountAdjustTrial::getStagePlanInfoList).flatMap(Collection::stream).map(StartWorkOrderReq.AccountAdjustTrial.PlanInfos::getStagePlanNo).collect(Collectors.toList());
        // 过滤前端提交的分期
        filterPlanNo(byUidBillsV2, planNoCollect);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(byUidBillsV2.getLoanList()), Constants.ADJUST_TRAIL_EXCEPTION);

        String uid = byUidBillsV2.getLoanList().get(0).getUid();
        UserApplyInfoResp personasInfo = personasFeignClientProxy.findPersonasInfo(uid);
        String redisKey = String.format(Constants.ADJUST_KEY, uid);
        // 客户最大逾期天数
        int maxOverDueDays = billClientProxy.getMaxOverDueDays(uid, RangeType.L);
        AccountAdjustBo accountAdjustBo = null;
        boolean isThrowCjjException = true;
        try {
            distributedLock.lock(redisKey);
            int totalLeftPrincipal = validConcurrencyAndBackTotalLeftPrin(byUidBillsV2, startWorkOrderReq, orderCollect, planNoCollect);
            checkAdjustOrder(byUidBillsV2, startWorkOrderReq,isThrowCjjException);
            // 组装新增工单的字段参数
            AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO = accountAdjustService.buildAccountAdjustWorkOrderExtBO(maxOverDueDays,
                    AdjustDimensionEnum.LONGITUDINAL, AdjustSourceEnum.ADJUST_WORK, startWorkOrderReq.getExpireDayAutoAdjust(), uid, confirmScenceEnum);
            //创建工单数据（所有的分期）
            accountAdjustBo = accountAdjustService.buildAccountAdjustBoByCustomer(startWorkOrderReq, byUidBillsV2,
                    totalLeftPrincipal, accountAdjustWorkOrderExtBO);
            // 组装经办信息
            AccountAdjustHandleInfo accountAdjustHandleInfo = buildAccountAdjustHandleInfo(startWorkOrderReq, accountAdjustBo);
            // 调用工单系统前插入记录
            accountAdjustProxy.saveAccountAdjustRecord(accountAdjustBo, accountAdjustHandleInfo);
        } catch (Exception ex) {
            log.error("customerAccountAdjust startWorkOrder error", ex);
            throw new CjjClientException(12001, ex.getMessage(), ex);
        } finally {
            distributedLock.unlock(redisKey);
        }
        AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        accountAdjustBo.setConfirmScenceEnum(confirmScenceEnum);
        String workOrderNo = workOrderInfo.getWorkOrderNo();
        log.info("客户维度调账工单创建成功！开始发起审批流！workOrderNo{}", workOrderNo);
        StartWorkOrderResp resp = new StartWorkOrderResp();
        // 调用工单系统：发起工单
        ProcessInstanceResp processInstanceResp;
        accountAdjustProxy.updateRecordByWorkOrderNo(workOrderNo,WorkOrderStatusEnum.APPROVING,null);
        try {
            processInstanceResp = flowplusRpcService.startAccountAdjustProcessByCustomer(accountAdjustBo, startWorkOrderReq, byUidBillsV2, personasInfo);
            Checker.checkAndThrowException(processInstanceResp == null || StringUtils.isEmpty(processInstanceResp.getOrderNo()),
                    "bpm审批流返回值异常！");
        } catch (Exception e) {
            accountAdjustProxy.updateRecordByCustomer(null, accountAdjustBo, WorkOrderStatusEnum.EXCEPTION);
            log.error("调用BPM审批流异常!", e);
            throw new CjjClientException(12001, "调用BPM审批流异常！", e);
        }
        accountAdjustProxy.updateRecordByWorkOrderNo(workOrderNo,null,processInstanceResp.getOrderNo());
        log.info("客户维度调账工单发单成功！workOrderNo:{},taskNo:{}", workOrderInfo, processInstanceResp.getOrderNo());
        //调loancore锁单
        if (Objects.nonNull(confirmScenceEnum) && confirmScenceEnum.equals(ConfirmScenceEnum.FPN_CONFIRM)) {
            log.info("客户维度调账工单调用loancore进行锁单，workOrderNo:{}, 场景：{}", workOrderInfo, confirmScenceEnum.name());
            //锁单
            String bizSerial = startWorkOrderReq.getBizSerial();
            AccountingApplyReq accountingApplyReq = new AccountingApplyReq();
            accountingApplyReq.setBizSerial(bizSerial);
            accountingApplyReq.setOrderNoList(orderOriginal);
            accountingClient.apply(accountingApplyReq);
        }
        List<OrderComponentsInfo> orderComponentsInfoList = getOrderComponentsInfoList(orderOriginal, accountAdjustBo);
        resp.setOrderComponentsInfos(orderComponentsInfoList);
        resp.setBpmNo(processInstanceResp.getOrderNo());
        resp.setWorkOrderNo(workOrderNo);
        return resp;
    }

    /**
     * 检查是否有订单在协商还款中
     * @param byUidBillsV2
     */
    private void validNegotiateOrder(TnqBillRespFeignV2 byUidBillsV2) {
        boolean anyMatch = byUidBillsV2.getLoanList().stream().anyMatch(e -> negotiateRepayService.checkOrderNegotiating(e));
        Checker.checkAndThrowException(anyMatch, "存在协商还款中的订单");
    }

    /**
     * 对当前订单状态进行校验
     * @param byUidBillsV2
     * @param startWorkOrderReq
     * @param isThrowCjjException
     */
    public void checkAdjustOrder(TnqBillRespFeignV2 byUidBillsV2, StartWorkOrderReq startWorkOrderReq, boolean isThrowCjjException) {
        String uid = byUidBillsV2.getLoanList().get(0).getUid();
        DirectionEnum adjustDirection = startWorkOrderReq.getAdjustDirection();
        boolean isDown = DirectionEnum.DOWN.name().equals(startWorkOrderReq.getAdjustDirection().name());
        // 重新试算校验调账最大可调金额
        if (isDown && checkAdjustAmountGraySwitch(uid)) {
            log.info("重新试算校验调账最大可调金额, uid:{}", uid);
            checkAdjustAmount(startWorkOrderReq, byUidBillsV2);
        }
        // 不允许调账的资方
        accountAdjustService.checkByBank(byUidBillsV2, isThrowCjjException);
        // 校验-被诈骗客户
        accountAdjustService.checkCheatedUsersByCustomer(startWorkOrderReq.getAdjustType(), uid);
        // 还款中不允许账务调整
        accountAdjustService.checkStagePlanStatusByCustomer(byUidBillsV2, isThrowCjjException);
        // 校验订单分期状态(出让，核销，核销处理中不能调账)
        accountAdjustService.checkOrderPlanStatusByCustomer(byUidBillsV2, isThrowCjjException);
        // 灵活还款产品不支持调账
        accountAdjustService.checkSupportAnyRepayIndByCustomer(byUidBillsV2, isThrowCjjException);
        // 资金配置中心校验
        accountAdjustService.checkCapitalRulByCustomer(startWorkOrderReq, byUidBillsV2);
        // 校验该订单是不是调账中
        accountAdjustService.accountAdjustCheckByCustomer(byUidBillsV2, isThrowCjjException);
        // 调账的系统规则校验（只需校验有调账的分期）
        accountAdjustService.checkAdjustAccountSubmitDataByCustomer(startWorkOrderReq, byUidBillsV2, adjustDirection);

    }

    /**
     * 重新试算校验调账金额是否是否灰度
     * @param uid
     * @return
     */
    public boolean checkAdjustAmountGraySwitch(String uid) {
        // 获取灰度配置
        CommonGraySwitchConfigBo configBo = configs.getCheckAdjustAmountGraySwitchConfigBo();
        // 判断是否在灰度内
        return CommonGrayUtil.inGray(configBo, uid);
    }

    /**
     * 获取外部确认场景，并进行校验
     */
    public ConfirmScenceEnum getConfirmScence(StartWorkOrderReq startWorkOrderReq) {
        ConfirmScenceEnum confirmScence = null;
        for (StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial : startWorkOrderReq.getOrderInfoList()) {
            if (accountAdjustTrial.getConfirmScence() != null) {
                if (Objects.isNull(confirmScence))
                    confirmScence = accountAdjustTrial.getConfirmScence();
                else {
                    if (!confirmScence.equals(accountAdjustTrial.getConfirmScence()))
                        Checker.throwClientException("存在多个订单的确认场景");
                }
            }
        }
        return confirmScence;

    }

    /**
     * 获取外部确认场景，并进行校验
     * 赋强公证校验（仅对需赋强公证订单进行校验）：
     * 1、剩余未还本金 ≥ 500元
     * 2、当前订单主体仅为分众小贷或中禾信
     * 3、当资方为非分众小贷时，订单需对资结清。（分众小贷无限制）
     * 4、订单实际利率＜24%
     * 5、过程标不为“诉讼中”、“待出让”、处置标不为“出让”、“已核销”
     */
    public void validateConfirmScence(StartWorkOrderReq startWorkOrderReq, ConfirmScenceEnum confirmScence) {
        if (Objects.isNull(confirmScence))
            return;
        List<String> orderCollect = startWorkOrderReq.getOrderInfoList().stream().map(StartWorkOrderReq.AccountAdjustTrial::getOrderNo).distinct().collect(Collectors.toList());
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(null, orderCollect, RangeType.T);
        Map<String, LoanInfoNewItemFeignV2> orderMap = byUidBillsV2.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
        for (StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial : startWorkOrderReq.getOrderInfoList()) {
            if (accountAdjustTrial.getConfirmScence() != null) {
                if (!confirmScence.equals(accountAdjustTrial.getConfirmScence())) {
                    Checker.throwClientException("确认场景不一致");
                }
                // 富强公证校验
                if (confirmScence.equals(ConfirmScenceEnum.FPN_CONFIRM)) {
                    this.validateFpn(accountAdjustTrial, orderMap);
                }

            }
        }
    }
    /**
     * 富强公证校验（仅对需赋强公证订单进行校验
     *      1、剩余未还本金 ≥ 500元
     *      2、当前订单主体仅为分众小贷或中禾信
     *      3、当资方为非分众小贷时，订单需对资结清。（分众小贷无限制）
     *      4、订单实际利率＜24%
     *      5、过程标不为“诉讼中”、“待出让”、处置标不为“出让”、“已核销”
     * @param accountAdjustTrial
     * @param orderMap
     */
    private void validateFpn(StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial, Map<String, LoanInfoNewItemFeignV2> orderMap) {
        String orderNo = accountAdjustTrial.getOrderNo();
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = orderMap.get(orderNo);
        AssetLabelDTO assetLabelDTO = handlerTagService.queryAssetLabelInfo(loanInfoNewItemFeignV2.getBillNo(), loanInfoNewItemFeignV2.getAssetId());
        // 1、剩余未还本金 ≥ 500元
        Map<BnpTypeEnum, Integer> componentsMap = accountAdjustService.getBnpTypeEnumIntegerMapByCustomer(loanInfoNewItemFeignV2);
        Integer totalLeftPrin = componentsMap.getOrDefault(BnpTypeEnum.PRINCIPAL, 0);
        Checker.checkAndThrowException(totalLeftPrin.compareTo(AdjustConstants.TOTAL_LEFT_AMOUNT_MIN) < 0, "剩余未还本金不足500元，" + orderNo );
        // 2、3 当前订单主体仅为分众小贷或中禾信，当资方为非分众小贷时，订单需对资结清
        negotiateRepayService.validBankGua(loanInfoNewItemFeignV2);
        // 4、订单实际利率＜24%
        Checker.checkAndThrowException(BigDecimalUtil.GreaterThanOrEqual(loanInfoNewItemFeignV2.getInterestRate(), new BigDecimal(AdjustConstants.INTEREST_RATE)), "订单实际利率大于24%，" + orderNo );
        // 5、过程标不为“诉讼中”、“待出让”，处置标不为“出让”，核销标不为“已核销”
        if (StringUtils.isNotBlank(loanInfoNewItemFeignV2.getHandleTagType())) {
            Checker.checkAndThrowException(
                    StringUtils.equals(loanInfoNewItemFeignV2.getHandleTagType(), cn.caijiajia.loan.common.constants.TagTypeEnum.SOLD.name()), "当前订单处置标不正确，" + orderNo );
        }
        if (StringUtils.isNotBlank(loanInfoNewItemFeignV2.getProcessTagType())) {
            Checker.checkAndThrowException(
                    StringUtils.equals(loanInfoNewItemFeignV2.getProcessTagType(), cn.caijiajia.loan.common.constants.TagTypeEnum.PRE_SOLD.name()) ||
                            StringUtils.equals(loanInfoNewItemFeignV2.getProcessTagType(), cn.caijiajia.loan.common.constants.TagTypeEnum.LITIGATION.name()), orderNo + "，当前订单过程标不正确，过程标：" + loanInfoNewItemFeignV2.getProcessTagType());
        }
        if(assetLabelDTO != null && TagTypeEnum.OUT_TABLE.name().equals(assetLabelDTO.getWriteOffLabel())){
            Checker.throwClientException("订单已核销，" + orderNo );
        }

    }

    /**
     * 并发校验 并返回剩余未还总本金
     * @param byUidBillsV2
     * @param startWorkOrderReq
     * @param orderCollect
     * @param planNoCollect
     * @return
     */
    public int validConcurrencyAndBackTotalLeftPrin(TnqBillRespFeignV2 byUidBillsV2, StartWorkOrderReq startWorkOrderReq,
                                                     List<String> orderCollect, List<String> planNoCollect) {
        // 过滤已经结清的分期
        filterPayOff(byUidBillsV2);
        // 校验提交的分期（分期是否发生变化）
        checkPlan(orderCollect, planNoCollect, byUidBillsV2);
        // 校验提交的剩余应还金额
        return accountAdjustService.amountCheckByCustomer(startWorkOrderReq, byUidBillsV2);
    }

    /**
     * 客户维度调账-经办工单减免信息查询
     */
    public QueryWorkOrderInfoResp queryWorkOrderInfo(QueryWorkOrderInfoReq queryWorkOrderInfoReq) {
        checkParamQueryWorkOrderInfoReq(queryWorkOrderInfoReq);
        int pageNum = Objects.isNull(queryWorkOrderInfoReq.getPageNum()) ? 1 : queryWorkOrderInfoReq.getPageNum();
        int pageSize = Objects.isNull(queryWorkOrderInfoReq.getPageSize()) ? 10 : queryWorkOrderInfoReq.getPageSize();
        PageHelper.startPage(pageNum, pageSize);
        List<AccountAdjustHandleInfo> accountAdjustHandleInfos = adjustHandleInfoRepository.queryWorkOrderInfo(queryWorkOrderInfoReq);
        PageInfo<AccountAdjustHandleInfo> pageInfoResp = PageInfo.of(accountAdjustHandleInfos);
        List<QueryWorkOrderInfoResp.WorkOrderInfo> collect = pageInfoResp.getList().stream().map(o -> {
            QueryWorkOrderInfoResp.WorkOrderInfo workOrderInfo = new QueryWorkOrderInfoResp.WorkOrderInfo();
            BeanUtils.copyProperties(o, workOrderInfo);
            workOrderInfo.setAdjustAmount(o.getCurrentAdjustAmount());
            return workOrderInfo;
        }).collect(Collectors.toList());
        return new QueryWorkOrderInfoResp(pageInfoResp.getTotal(), collect);
    }

    /**
     * 贷后做实时计算用的接口，尽量不要随便动
     *
     * @param selectWorkOrderListReq
     * @return
     */
    public SelectWorkOrderListResp selectWorkOrderList(SelectWorkOrderListReq selectWorkOrderListReq) {
        List<AccountAdjustHandleInfo> accountAdjustHandleInfos = adjustHandleInfoRepository.selectWorkOrderList(selectWorkOrderListReq);
        if (CollectionUtils.isEmpty(accountAdjustHandleInfos)) {
            return null;
        }
        List<SelectWorkOrderListResp.WorkOrderList> collect = accountAdjustHandleInfos.stream().map(accountAdjustHandleInfo -> {
            SelectWorkOrderListResp.WorkOrderList workOrderList = new SelectWorkOrderListResp.WorkOrderList();
            BeanUtils.copyProperties(accountAdjustHandleInfo, workOrderList);
            return workOrderList;
        }).collect(Collectors.toList());

        return SelectWorkOrderListResp.builder().list(collect).build();
    }

    /**
     * 工单详情查询
     * bizSerial和workOrderNo都不为空,已workOrderNo为查询条件
     * @param detailReq
     * @return
     */
    public QueryWorkOrderDetailResp queryWorkOrderDetail(QueryWorkOrderDetailReq detailReq) {
        QueryWorkOrderDetailResp resp = new QueryWorkOrderDetailResp();
        String bizSerial = detailReq.getBizSerial();
        String workOrderNo = detailReq.getWorkOrderNo();
        if(StringUtils.isAllEmpty(bizSerial, workOrderNo)) {
            throw new CjjClientException(ErrorResponseConstants.ORDER_NO_BIZ_SERIAL_NO_BOTH_BLANK_CODE, ErrorResponseConstants.ORDER_NO_BIZ_SERIAL_NO_BOTH_BLANK_MSG);
        }

        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        AccountAdjustWorkOrderExample.Criteria criteria = example.createCriteria();
        if(StringUtils.isNotEmpty(workOrderNo)) {
            criteria.andWorkOrderNoEqualTo(workOrderNo);
        } else {
            criteria.andBizSerialEqualTo(bizSerial);
        }
        List<AccountAdjustWorkOrder> workOrders = accountAdjustWorkOrderRepository.queryAccountAdjustWorkOrder(example);
        if(CollectionUtils.isNotEmpty(workOrders)) {
            AccountAdjustWorkOrder workOrder = workOrders.get(0);
            resp.setWorkOrderNo(workOrder.getWorkOrderNo());
            resp.setBizSerial(workOrder.getBizSerial());
            resp.setUid(workOrder.getUid());
            resp.setBpmNo(workOrder.getTaskNo());
            resp.setStatus(workOrder.getStatus());
            List<AccountAdjustTransLog> transLogs = accountAdjustTransLogRepository.queryTransLogRecoredByWorkOrderNo(workOrder.getWorkOrderNo());
            if(transLogs != null) {
                List<String> succOrderNos = transLogs.stream().filter(f->WorkOrderLockEnum.SUCCESS.name().equals(f.getStatus())).map(AccountAdjustTransLog::getStageOrderNo).distinct().collect(Collectors.toList());
                resp.setSuccOrderNos(succOrderNos);
                List<String> failOrderNos = transLogs.stream().filter(f->WorkOrderLockEnum.FAIL.name().equals(f.getStatus())).map(AccountAdjustTransLog::getStageOrderNo).distinct().collect(Collectors.toList());
                resp.setFailOrderNos(failOrderNos);
            }
        }
        return resp;
    }

    /**
     * 文件下载并base64加密
     * @param paths
     * @return
     */
    public List<String> downFiles(List<String> paths) {
        return flowplusRpcService.getFileBase64Encode(paths);
    }

    /**
     * 1。计算使用中额度与使用中额度订单的客户数量
     * 2。计算已使用额度与已使用额度订单的客户数量
     * 使用中：发生了分期调账，但是分期未结清
     * 已使用：发生了分期调账，且分期已结清
     * 调账额度 = 调减 - 调增 - 系统自动调增
     *
     * @param accountAdjustHandleInfos 经办表
     * @param accountAdjustWorkOrders  工单主表
     * @param accountAdjustTransLogs   调账明细表
     * @param isUsed                   true: 计算使用中额度，false: 计算已使用额度
     * @return
     */
    private CustomerAdjustBo calculationAdjustAmount(TnqBillRespFeignV2 byBillsV2,
                                                     List<AccountAdjustHandleInfo> accountAdjustHandleInfos,
                                                     List<AccountAdjustWorkOrder> accountAdjustWorkOrders,
                                                     List<AccountAdjustTransLog> accountAdjustTransLogs,
                                                     List<String> specialWorkNos,
                                                     boolean isUsed) {
        CustomerAdjustBo customerAdjustBo = new CustomerAdjustBo();
        // 使用中额度
        customerAdjustBo.setUsedAdjustAmount(0);
        // 已使用额度
        customerAdjustBo.setPaidAdjustAmount(0);

        if (adjustIsNull(accountAdjustHandleInfos, accountAdjustWorkOrders, accountAdjustTransLogs)) {
            return customerAdjustBo;
        }

        // 过滤订单分期状态
        List<LoanInfoNewItemFeignV2> loanListTemp = byBillsV2.getLoanList();
//        filterOrder(loanListTemp, isUsed);
        if (CollectionUtils.isEmpty(loanListTemp)) {
            log.info("isUsed = {}, 订单分期为空", isUsed);
            return customerAdjustBo;
        }

        // 过滤工单状态
        List<AccountAdjustWorkOrder> workOrderCollect = filterWorkOrderNo(accountAdjustWorkOrders, isUsed);
        if (CollectionUtils.isEmpty(workOrderCollect)) {
            log.info("isUsed = {}, 过滤后工单为空", isUsed);
            return customerAdjustBo;
        }
        // 分期id
        List<String> termCollect = loanListTemp.stream()
                .map(LoanInfoNewItemFeignV2::getTermList)
                .flatMap(Collection::stream)
                .map(LoanTermNewItemFeignV2::getTermId)
                .collect(Collectors.toList());
        // 工单
        List<String> workOrderNoCollect = workOrderCollect.stream().map(AccountAdjustWorkOrder::getWorkOrderNo).collect(Collectors.toList());
        log.info("isUsed = {}, workOrderNoCollect = {}", isUsed, JSON.toJSONString(workOrderNoCollect));

        // 过滤调账分期
        List<AccountAdjustTransLog> accountAdjustTransLogCollect = filterAccountAdjustTransLogs(accountAdjustTransLogs,
                workOrderNoCollect, termCollect, isUsed);
        if (CollectionUtils.isEmpty(accountAdjustTransLogCollect)) {
            log.info("isUsed = {}, 调账分期过滤后为空", isUsed);
            return customerAdjustBo;
        }
        // 过滤已结清的分期
        List<String> planList = filterPayOffPlan(byBillsV2.getLoanList());
        log.info("isUsed = {}, 过滤已结清的分期后 = {}", isUsed, JSON.toJSONString(planList));
        // 计算使用中额度订单的客户数量
        List<String> uidCollect = accountAdjustTransLogCollect.stream().filter(f->!specialWorkNos.contains(f.getWorkOrderNo())).map(AccountAdjustTransLog::getUid).distinct().collect(Collectors.toList());
        log.info("isUsed = {}, 计算使用中额度订单的客户数量 = {}", isUsed, JSON.toJSONString(uidCollect));
        // 计算调账金额
        int usedAdjustAmount = calculationAdjustAmt(accountAdjustTransLogCollect, planList, specialWorkNos, isUsed);
        log.info("isUsed = {}, 计算调账金额 = {}", isUsed, usedAdjustAmount);
        if (isUsed) {
            customerAdjustBo.setUsedAdjustAmount(usedAdjustAmount);
            customerAdjustBo.setUsedAdjustNum(uidCollect);
        } else {
            customerAdjustBo.setPaidAdjustAmount(usedAdjustAmount);
            customerAdjustBo.setPaidAdjustNum(uidCollect);
        }
        return customerAdjustBo;
    }


    /**
     * 计算调账金额
     */
    private int calculationAdjustAmt(List<AccountAdjustTransLog> accountAdjustTransLogCollect, List<String> planList, List<String> specialWorkNos, boolean isUsed) {
        int amount = 0;
        //排除特殊减免订单
        accountAdjustTransLogCollect = accountAdjustTransLogCollect.stream().filter(f-> !specialWorkNos.contains(f.getWorkOrderNo())).collect(Collectors.toList());
        // 调减的工单
        List<AccountAdjustTransLog> downAdjustTransLogCollect = accountAdjustTransLogCollect.stream()
                .filter(o -> DirectionEnum.DOWN.name().equals(o.getFeeDirection()))
                .distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(downAdjustTransLogCollect)) {
            return amount;
        }
        // 调减的金额
        int downAdjustAmount = calculationAutoAmount(downAdjustTransLogCollect);
        log.info("人工调减的金额 = {}, 工单 = {}", downAdjustAmount, JSON.toJSONString(downAdjustTransLogCollect));

        // 系统自动调增的金额
        int autoUpAmount = getAutoUpAmount(downAdjustTransLogCollect);
        log.info("系统自动调增的金额，  = {}", autoUpAmount);

        // 人工调增的工单
        List<AccountAdjustTransLog> upAdjustTransLogCollect = accountAdjustTransLogCollect.stream()
                .filter(o -> DirectionEnum.UP.name().equals(o.getStatus()))
                .distinct().collect(Collectors.toList());
        int upAdjustAmount = calculationAutoAmount(upAdjustTransLogCollect);
        log.info("人工调增的金额，  = {}, 工单 = {}", upAdjustAmount, JSON.toJSONString(upAdjustTransLogCollect));

        // 过滤已结清的分期
        List<AccountAdjustTransLog> payOffTransLogCollect = downAdjustTransLogCollect.stream()
                .filter(o -> CollectionUtils.isNotEmpty(planList) && planList.contains(o.getStagePlanNo()))
                .collect(Collectors.toList());
        // 计算已经结清的金额
        int payOffAmt = calculationAutoAmount(payOffTransLogCollect);
        log.info("计算已经结清的金额 = {}，payOffTransLogCollect = {}", payOffAmt, JSON.toJSONString(payOffTransLogCollect));
        // true: 计算使用中额度，false: 计算已使用额度
        if (!isUsed) {
            amount = Math.min(downAdjustAmount - autoUpAmount, payOffAmt);
            log.info("计算已经使用金额， amount = {}, downAdjustAmount = {}, autoUpAmount ={}, upAdjustAmount = {}, payOffAmt = {}",
                    amount, downAdjustAmount, autoUpAmount, upAdjustAmount, payOffAmt);
        } else {
            amount = downAdjustAmount - autoUpAmount - upAdjustAmount - payOffAmt;
            log.info("计算使用中金额， amount = {}, downAdjustAmount = {}, autoUpAmount ={}, upAdjustAmount = {}, payOffAmt = {}",
                    amount, downAdjustAmount, autoUpAmount, upAdjustAmount, payOffAmt);
        }
        return Math.max(amount, 0);
    }


    /**
     * 获取系统自动调增的金额
     *
     * @return
     */
    private int getAutoUpAmount(List<AccountAdjustTransLog> downAdjustTransLogCollect) {
        int autoUpAmount = 0;
        List<String> downWorkOrderNos = null;
        if (CollectionUtils.isNotEmpty(downAdjustTransLogCollect)) {
            downWorkOrderNos = downAdjustTransLogCollect.stream().map(AccountAdjustTransLog::getWorkOrderNo).distinct().collect(Collectors.toList());
        }

        List<AccountAdjustAutoPlan> accountAdjustAutoPlanList = accountAdjustAutoPlanRepository.getAccountAdjustAutoPlanList(downWorkOrderNos, AutoAdjustStatusEnum.AUTO_SUCCESS_STATUS);
        if (CollectionUtils.isNotEmpty(accountAdjustAutoPlanList)) {
            // 自动调增成功的工单号
            List<String> collect = accountAdjustAutoPlanList.stream().map(AccountAdjustAutoPlan::getAutoWorkOrderNo).distinct().collect(Collectors.toList());
            // 获取自动调增成功的分期
            List<AccountAdjustTransLog> accountAdjustTransLogs1 = accountAdjustTransLogRepository.queryAccountAdjustTransLog(collect, Lists.newArrayList(WorkOrderLockEnum.SUCCESS.getBizName()));
            int adjustAmount = calculationAutoAmount(accountAdjustTransLogs1);
            log.info("系统自动调增金额 = {}, 自动调增成功的工单号 = {}", adjustAmount, JSON.toJSONString(collect));
            autoUpAmount = adjustAmount;
            log.info("系统自动调增金额计算后， autoAmount = {}", autoUpAmount);
        }
        return autoUpAmount;
    }


    /**
     * 计算调整金额
     *
     * @param accountAdjustTransLogs
     * @return
     */
    private int calculationAutoAmount(List<AccountAdjustTransLog> accountAdjustTransLogs) {
        int autoAmount = 0;
        if (CollectionUtils.isNotEmpty(accountAdjustTransLogs)) {
            for (AccountAdjustTransLog accountAdjustTransLog : accountAdjustTransLogs) {
                // 本金
                Integer principal = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getPrincipal());
                // 利息
                Integer fee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getFee());
                // 违约金
                Integer rawLateFee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getRawLateFee());
                // 罚息
                Integer interest = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getInterest());
                // 担保费
                Integer warrantyFee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getWarrantyFee());
                // 提前结清手续费
                Integer earlySettle = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getEarlySettle());
                autoAmount += principal + fee + rawLateFee + interest + warrantyFee + earlySettle;
            }
        }
        return autoAmount;
    }


    private boolean adjustIsNull(List<AccountAdjustHandleInfo> accountAdjustHandleInfos,
                                 List<AccountAdjustWorkOrder> accountAdjustWorkOrders,
                                 List<AccountAdjustTransLog> accountAdjustTransLogs) {
        boolean flag = false;
        if (CollectionUtils.isEmpty(accountAdjustHandleInfos) || CollectionUtils.isEmpty(accountAdjustWorkOrders)
                || CollectionUtils.isEmpty(accountAdjustTransLogs)) {
            log.info("经办表，工单主表，调账明细表，任意一项为空");
            flag = true;
        }
        return flag;
    }

    private void filterOrder(List<LoanInfoNewItemFeignV2> loanListTemp, boolean isUsed) {
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : loanListTemp) {
            if (isUsed) {
                loanInfoNewItemFeignV2.getTermList()
                        .removeIf(o -> StagePlanStatus.PAY_OFF.name().equals(OrderStatusConverter.termStatus2StagePlanStatusV2(o)));
            } else {
                loanInfoNewItemFeignV2.getTermList()
                        .removeIf(o -> !StagePlanStatus.PAY_OFF.name().equals(OrderStatusConverter.termStatus2StagePlanStatusV2(o)));

            }
        }
        loanListTemp.removeIf(o -> CollectionUtils.isEmpty(o.getTermList()));
    }

    /**
     * 过滤已结清的分期
     *
     * @param loanListTemp
     */
    private List<String> filterPayOffPlan(List<LoanInfoNewItemFeignV2> loanListTemp) {
        List<LoanTermNewItemFeignV2> list = Lists.newArrayList();
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : loanListTemp) {
            List<LoanTermNewItemFeignV2> collect = loanInfoNewItemFeignV2.getTermList()
                    .stream().filter(o -> StagePlanStatus.PAY_OFF.name().equals(OrderStatusConverter.termStatus2StagePlanStatusV2(o)))
                    .collect(Collectors.toList());
            list.addAll(collect);
        }
        if (CollectionUtils.isNotEmpty(list)) {
            return list.stream().map(LoanTermNewItemFeignV2::getTermId).distinct().collect(Collectors.toList());
        }
        return null;
    }


    /**
     * 过滤工单
     *
     * @param accountAdjustWorkOrders
     * @param isUsed
     * @return
     */
    private List<AccountAdjustWorkOrder> filterWorkOrderNo(List<AccountAdjustWorkOrder> accountAdjustWorkOrders, boolean isUsed) {
        List<AccountAdjustWorkOrder> workOrderCollect = null;
        // 工单状态
        if (isUsed) {
            workOrderCollect = accountAdjustWorkOrders.stream()
                    .filter(o -> WorkOrderStatusEnum.CUSTOMER_STATUS_LIST.contains(o.getStatus()))
                    .distinct()
                    .collect(Collectors.toList());
        } else {
            workOrderCollect = accountAdjustWorkOrders.stream()
                    .filter(o -> WorkOrderStatusEnum.CUSTOMER_USED_STATUS_LIST.contains(o.getStatus()))
                    .distinct()
                    .collect(Collectors.toList());
        }
        return workOrderCollect;
    }

    /**
     * 过滤调账分期
     */
    private List<AccountAdjustTransLog> filterAccountAdjustTransLogs(List<AccountAdjustTransLog> accountAdjustTransLogs,
                                                                     List<String> workOrderNoCollect,
                                                                     List<String> termCollect,
                                                                     boolean isUsed) {
        List<AccountAdjustTransLog> accountAdjustTransLogCollect = null;
        // 调账分期
        if (isUsed) {
            accountAdjustTransLogCollect = accountAdjustTransLogs.stream()
                    .filter(o -> workOrderNoCollect.contains(o.getWorkOrderNo()))
                    .filter(o -> WorkOrderLockEnum.ADJUST_TRANS_LOG_STATUS.contains(o.getStatus()))
                    .filter(o -> termCollect.contains(o.getStagePlanNo()))
                    .collect(Collectors.toList());
        } else {
            // 调账成功的分期
            accountAdjustTransLogCollect = accountAdjustTransLogs.stream()
                    .filter(o -> workOrderNoCollect.contains(o.getWorkOrderNo()))
                    .filter(o -> WorkOrderLockEnum.SUCCESS.getBizName().equals(o.getStatus()))
                    .filter(o -> termCollect.contains(o.getStagePlanNo()))
                    .collect(Collectors.toList());
        }
        return accountAdjustTransLogCollect;
    }

    /**
     * 合并并统计数量
     *
     * @param list1
     * @param list2
     * @return
     */
    private int mergeListAndCount(List<String> list1, List<String> list2) {
        List<String> mergeList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(list1)) {
            mergeList.addAll(list1);
        }
        if (CollectionUtils.isNotEmpty(list2)) {
            mergeList.addAll(list2);
        }
        if (CollectionUtils.isNotEmpty(mergeList)) {
            return (int) mergeList.stream().distinct().count();
        }
        return 0;
    }

    /**
     * 校验参数
     *
     * @param queryCustomerOrderInfoReq
     */
    private void checkParamQueryCustomerOrderInfoReq(QueryCustomerOrderInfoReq queryCustomerOrderInfoReq) {
        Checker.checkAndThrowException(Objects.isNull(queryCustomerOrderInfoReq.getRequestType()), "请求类型不能为空");

        if(RequestTypeEnum.O.matches(queryCustomerOrderInfoReq.getRequestType())) {
            Checker.checkAndThrowException(StringUtils.isAllBlank(queryCustomerOrderInfoReq.getPhone(),
                    queryCustomerOrderInfoReq.getUid(), queryCustomerOrderInfoReq.getCustomerNo(),
                    queryCustomerOrderInfoReq.getOrderNo()),
                    "手机号，uid,客户号,订单号，4选一");
        } else if(RequestTypeEnum.RD.matches(queryCustomerOrderInfoReq.getRequestType())) {
            Checker.checkAndThrowException(StringUtils.isBlank(queryCustomerOrderInfoReq.getUid()),
                    "uid不能为空");
        } else if (RequestTypeEnum.N.matches(queryCustomerOrderInfoReq.getRequestType())) {
            Checker.checkAndThrowException(StringUtils.isBlank(queryCustomerOrderInfoReq.getOrderNo()),
                    "订单号不能为空");
        }else {
            Checker.checkAndThrowException(StringUtils.isBlank(queryCustomerOrderInfoReq.getUid()),
                    "uid不能为空");
            if(RequestTypeEnum.R.matches(queryCustomerOrderInfoReq.getRequestType()) ) {
                Checker.checkAndThrowException(Objects.isNull(queryCustomerOrderInfoReq.getHandledId()), "经办id不能为空");
                Checker.checkAndThrowException(Objects.isNull(queryCustomerOrderInfoReq.getAvailableAdjustAmount()),
                        "剩余可用额度不能为空");
            }
        }

        Checker.checkAndThrowException(Objects.isNull(queryCustomerOrderInfoReq.getAdjustExceed()), "调整范围不能为空");
        Checker.checkAndThrowException(Objects.isNull(queryCustomerOrderInfoReq.getOrderType()), "调整产品不能为空");
        Checker.checkAndThrowException(Objects.isNull(queryCustomerOrderInfoReq.getAdjustDirection()), "调账方向不能为空");
        Checker.checkAndThrowException(StringUtils.isBlank(queryCustomerOrderInfoReq.getAdjustType()), "调整分类不能为空");

        boolean isUp = queryCustomerOrderInfoReq.getAdjustDirection().name().equals(DirectionEnum.UP.name());
        Checker.checkAndThrowException(isUp && StringUtils.isBlank(queryCustomerOrderInfoReq.getOrderNo()),
                "调增场景，必须输入订单号");
    }

    /**
     * 过滤已退汇的分期
     *
     * @param respFeign
     */
    public void filterFailed(TnqBillRespFeignV2 respFeign) {
        if (CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return;
        }
        respFeign.getLoanList().forEach(loanInfoNewItemFeign -> {
            if (CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList())) {
                return;
            }
            loanInfoNewItemFeign.getTermList().removeIf(v -> StringUtils.equals(StagePlanStatusEnum.FAILED.name(),
                    OrderStatusConverter.termStatus2StagePlanStatusV2(v)));
        });
        respFeign.getLoanList().removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
    }

    /**
     * 过滤已结清的分期
     *
     * @param respFeign
     */
    public void filterPayOff(TnqBillRespFeignV2 respFeign) {
        if (CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return;
        }
        respFeign.getLoanList().forEach(loanInfoNewItemFeign -> {
            if (CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList())) {
                return;
            }
            loanInfoNewItemFeign.getTermList().removeIf(v -> StringUtils.equals(StagePlanStatusEnum.PAY_OFF.name(),
                    OrderStatusConverter.termStatus2StagePlanStatusV2(v)));
        });
        respFeign.getLoanList().removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
    }

    /**
     * 过滤无需调整分期
     *
     * @param respFeign
     * @param adjustDirection
     */
    public void filterNoUnpaidAmt(TnqBillRespFeignV2 respFeign, DirectionEnum adjustDirection) {
        if (CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return;
        }
        if (DirectionEnum.DOWN == adjustDirection) {
            respFeign.getLoanList().forEach(loanInfoNewItemFeign -> {
                if (CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList())) {
                    return;
                }
                loanInfoNewItemFeign.getTermList().removeIf(v -> v.getBnpList().stream()
                        .filter(p -> !p.getBnpType().equals(BnpTypeEnum.PRINCIPAL.getBnpType())).mapToInt(LoanBnpNewItemFeignV2::getUnpaidAmt).sum() == 0);
            });
            respFeign.getLoanList().removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
        }
    }

    /**
     * 过滤核销、出让、退汇订单
     *
     * @param respFeign
     */
    public void filterSold(TnqBillRespFeignV2 respFeign) {
        if (CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return;
        }
        respFeign.getLoanList().forEach(loanInfoNewItemFeign -> {
            if (CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList())) {
                return;
            }
            loanInfoNewItemFeign.getTermList().removeIf(loanTermNewItemFeignV2 -> {
                String orderStatus = OrderStatusConverter.termStatus2StagePlanStatusV2(loanTermNewItemFeignV2);
                return stageService.isWriteOffStagePlanNew(orderStatus);
            });
        });
        respFeign.getLoanList().removeIf(infoNewItemFeignV2 -> CollectionUtils.isEmpty(infoNewItemFeignV2.getTermList()));
    }

    /**
     * 过滤调整范围
     */
    private void filterExceedStatus(TnqBillRespFeignV2 respFeign, AdjustExceedEnum adjustExceedEnum) {
        if (CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return;
        }
        respFeign.getLoanList().forEach(loanInfoNewItemFeign -> {
            if (CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList())) {
                return;
            }
            // 获取逾期计划，不包含当天到期
            List<LoanTermNewItemFeignV2> collect = loanInfoNewItemFeign.getTermList()
                    .stream().filter(planInfo ->
                            DateUtil.compareDate(planInfo.getPmtDueDate(), new Date()) < 0
                    ).collect(Collectors.toList());

            // 逾期计划
            if (AdjustExceedEnum.O.matches(adjustExceedEnum)) {
                List<String> collect1 = collect.stream().map(LoanTermNewItemFeignV2::getTermId).collect(Collectors.toList());
                loanInfoNewItemFeign.getTermList().removeIf(o -> !collect1.contains(o.getTermId()));
            }
            // 逾期计划及M0当期
            if (AdjustExceedEnum.U.matches(adjustExceedEnum)) {
                List<String> usCollect = Lists.newArrayList();
                if (CollectionUtils.isNotEmpty(collect)) {
                    // 逾期计划
                    List<String> uCollect = collect.stream().map(LoanTermNewItemFeignV2::getTermId).collect(Collectors.toList());
                    usCollect.addAll(uCollect);
                }
                // 当天到期
//                List<LoanTermNewItemFeignV2> cCollect = loanInfoNewItemFeign.getTermList()
//                        .stream().filter(planInfo ->
//                                DateUtil.compareDate(planInfo.getPmtDueDate(), new Date()) == 0
//                        ).collect(Collectors.toList());
//                if (CollectionUtils.isNotEmpty(cCollect)) {
//                    List<String> collect1 = cCollect.stream().map(LoanTermNewItemFeignV2::getTermId).collect(Collectors.toList());
//                    usCollect.add(collect1.get(0));
//                }
                // 最近一期未到期的分期
                List<LoanTermNewItemFeignV2> sCollect = loanInfoNewItemFeign.getTermList()
                        .stream().filter(planInfo ->
                                DateUtil.compareDate(planInfo.getPmtDueDate(), new Date()) >= 0
                        ).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(sCollect)) {
                    List<String> collect1 = sCollect.stream().map(LoanTermNewItemFeignV2::getTermId).collect(Collectors.toList());
                    usCollect.add(collect1.get(0));
                }
                loanInfoNewItemFeign.getTermList().removeIf(o -> !usCollect.contains(o.getTermId()));
            }
        });
        respFeign.getLoanList().removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
    }

    /**
     * 过滤调整产品
     *
     * @param respFeign
     */
    private void filterOrderType(TnqBillRespFeignV2 respFeign, AjustOrderTypeEnum orderType) {
        if (CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return;
        }
        // 账单制产品组
        if (AjustOrderTypeEnum.STMT.matches(orderType)) {
            respFeign.getLoanList().removeIf(o -> !Constants.PRODUCT_GROUP_CD.equals(o.getProductGroupCd()));
        } else if (AjustOrderTypeEnum.ORDER.matches(orderType)) {
            respFeign.getLoanList().removeIf(o -> Constants.PRODUCT_GROUP_CD.equals(o.getProductGroupCd()));
        }
    }

    /**
     * 转换对象
     */
    private QueryCustomerOrderInfoBo convert(QueryCustomerOrderInfoReq queryCustomerOrderInfoReq) {
        QueryCustomerOrderInfoBo customerOrderInfoBo = new QueryCustomerOrderInfoBo();
        BeanUtils.copyProperties(queryCustomerOrderInfoReq, customerOrderInfoBo);
        //默认推荐比例 100%
        customerOrderInfoBo.setRiskAmountRate(Constants.ADJUST_AMOUNT_RATE);
        customerOrderInfoBo.setQuery(true);
        if (RequestTypeEnum.N.equals(queryCustomerOrderInfoReq.getRequestType()))
            customerOrderInfoBo.setCheckNegotiate(false);
        return customerOrderInfoBo;
    }


    /**
     * 获取订单基本信息、汇总最大减免与订单可减免
     * 组装返回结果对象
     */
    public QueryCustomerOrderInfoResp buildQueryCustomerOrderInfoResp(TnqBillRespFeignV2 respFeign,
                                                                      AdjustOrderV1Req adjustOrderV1Req) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(respFeign.getLoanList()), "该客户没有可调账的订单");
        String uid = respFeign.getLoanList().get(0).getUid();
        QueryCustomerOrderInfoResp queryCustomerOrderInfoResp = new QueryCustomerOrderInfoResp();
        queryCustomerOrderInfoResp.setUid(uid);

        // 订单最高可调减金额汇总
        int orderMaxAdjustAmount = 0;
        // 订单信息
        List<QueryCustomerOrderInfoResp.OrderInfoResp> orderInfoRespList = Lists.newArrayList();
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeign : respFeign.getLoanList()) {
            // 产品组：账单制
            boolean isStmt = Constants.PRODUCT_GROUP_CD.equals(loanInfoNewItemFeign.getProductGroupCd());
            String billNo = loanInfoNewItemFeign.getBillNo();
            // 组装订单基本信息
            QueryCustomerOrderInfoResp.OrderInfoResp orderInfoResp = new QueryCustomerOrderInfoResp.OrderInfoResp();
            orderInfoResp.setOrderNo(billNo);
            orderInfoResp.setApplyTime(loanInfoNewItemFeign.getApplyTime());
            orderInfoResp.setBankName(BankEnum.valueOf(loanInfoNewItemFeign.getBank()).getBankName());
            orderInfoResp.setAssetId(loanInfoNewItemFeign.getAssetId());
            orderInfoResp.setOrderOverDueStatus(loanInfoNewItemFeign.getExceedStatus());
            orderInfoResp.setOrderType(isStmt ? AjustOrderTypeEnum.STMT.getDesc() : AjustOrderTypeEnum.ORDER.getDesc());
            // 组装分期信息
            buildStagePlanInfoResp(loanInfoNewItemFeign, orderInfoResp);
            // 计算总息费
            int feeTotal = calculationOrderAmount(orderInfoResp);
            orderInfoResp.setFeeTotal(feeTotal);
            // 计算订单最高可减免
            int maxAdjustAmount = calculationOrderMaxAdjustAmount(loanInfoNewItemFeign, adjustOrderV1Req);
            log.info("订单号= {}, 总息费 = {}, 最高可减免 = {}", billNo, feeTotal, maxAdjustAmount);
            orderInfoResp.setMaxAdjustAmount(maxAdjustAmount);
            orderMaxAdjustAmount += maxAdjustAmount;
            orderInfoRespList.add(orderInfoResp);
        }
        queryCustomerOrderInfoResp.setOrderInfoList(orderInfoRespList);
        queryCustomerOrderInfoResp.setOrderMaxAdjustAmount(orderMaxAdjustAmount);

        // 订单号重排序，按逾期阶段降序、借款时间升序
        orderSort(queryCustomerOrderInfoResp);
        log.info("获取订单基本信息、分配每个订单的最大可减免, queryCustomerOrderInfoResp = {}", JSON.toJSONString(queryCustomerOrderInfoResp));
        return queryCustomerOrderInfoResp;
    }


    /**
     * 组装分期信息
     *
     * @return
     */
    private void buildStagePlanInfoResp(LoanInfoNewItemFeignV2 loanInfoNewItemFeign,
                                        QueryCustomerOrderInfoResp.OrderInfoResp orderInfoResp) {
        // 订单总利息, 罚息, 违约金, 提前结清手续费, 担保费, 本金, 资产管理咨询费
        int totalLeftFee = 0, totalLeftInterest = 0, totalLeftLateFee = 0, totalLeftPrepaymentFee = 0,
                totalLeftWarrantyFee = 0, totalLeftPrincipal = 0, totalLeftAmcFee = 0;
        // 分期
        List<QueryCustomerOrderInfoResp.StagePlanInfoResp> stagePlanInfoList = Lists.newArrayList();

        // 计算分期成分余额
        for (LoanTermNewItemFeignV2 l : loanInfoNewItemFeign.getTermList()) {
            // 获取标
            String obtainedLabelName = getObtainedLabelName(loanInfoNewItemFeign, l);

            QueryCustomerOrderInfoResp.StagePlanInfoResp stagePlanInfoResp = new QueryCustomerOrderInfoResp.StagePlanInfoResp();
            stagePlanInfoResp.setStageNo(l.getTermNo());
            stagePlanInfoResp.setStagePlanNo(l.getTermId());
            stagePlanInfoResp.setExceedStatus(l.getExceedStatus());
            stagePlanInfoResp.setObtainedLabel(obtainedLabelName);

            // 分期成分明细列表（剩余应还）
            List<QueryCustomerOrderInfoResp.PreAdjustComponentInfo> preAdjustComponentInfos = Lists.newArrayList();
            // 分期成分剩余应还
            int planLeftAmount = 0;
            for (LoanBnpNewItemFeignV2 component : l.getBnpList()) {
                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(component.getBnpType());
                // 分期成分剩余应还
                int amount = IntegerUtil.nullToZeroInt(component.getUnpaidAmt());
                // 已调减额度
                int adjustDownAmount = IntegerUtil.nullToZeroInt(component.getAdjAmt());
                adjustDownAmount = Math.max(adjustDownAmount, 0);
                ComponentsEnum componentsEnum = null;
                switch (bnpTypeEnum) {
                    case INTEREST:
                        componentsEnum = ComponentsEnum.FEE;
                        totalLeftFee += amount;
                        planLeftAmount += amount;
                        break;
                    case PENALTY:
                        componentsEnum = ComponentsEnum.INTEREST;
                        totalLeftInterest += amount;
                        planLeftAmount += amount;
                        break;
                    case LATE_FEE:
                        componentsEnum = ComponentsEnum.LATE_FEE;
                        totalLeftLateFee += amount;
                        planLeftAmount += amount;
                        break;
                    case ADV_SETTLE_FEE:
                        componentsEnum = ComponentsEnum.EARLY_SETTLE_FEE;
                        totalLeftPrepaymentFee += amount;
                        planLeftAmount += amount;
                        break;
                    case GUARANTEE_FEE:
                        componentsEnum = ComponentsEnum.WARRANTY_FEE;
                        totalLeftWarrantyFee += amount;
                        planLeftAmount += amount;
                        break;
                    case PRINCIPAL:
                        componentsEnum = ComponentsEnum.PRINCIPAL;
                        totalLeftPrincipal += amount;
                        planLeftAmount += amount;
                        break;
                    case AMC_FEE:
                        componentsEnum = ComponentsEnum.AMC_FEE;
                        totalLeftAmcFee += amount;
                        planLeftAmount += amount;
                        break;
                    default:
                        break;
                }
                // 成分明细
                if (componentsEnum != null) {
                    QueryCustomerOrderInfoResp.PreAdjustComponentInfo preAdjustComponent = new QueryCustomerOrderInfoResp.PreAdjustComponentInfo();
                    // 成分
                    preAdjustComponent.setComponents(componentsEnum);
                    // 成分剩余应还
                    preAdjustComponent.setLeftAmount(amount);
                    // 该成份已调减金额
                    preAdjustComponent.setDownAmount(adjustDownAmount);
                    preAdjustComponentInfos.add(preAdjustComponent);
                }
            }
            // 调整前剩余应还金额
            stagePlanInfoResp.setLeftAmount(planLeftAmount);
            // 分期成分明细列表（剩余应还）
            stagePlanInfoResp.setPreAdjustComponentInfos(preAdjustComponentInfos);
            stagePlanInfoList.add(stagePlanInfoResp);
        }
        // 订单剩余应还总利息
        orderInfoResp.setTotalLeftFee(totalLeftFee);
        // 订单剩余应还总担保费
        orderInfoResp.setTotalLeftWarrantyFee(totalLeftWarrantyFee);
        // 订单剩余应还总提前结清手续费
        orderInfoResp.setTotalLeftPrepaymentFee(totalLeftPrepaymentFee);
        // 订单剩余应还总违约金
        orderInfoResp.setTotalLeftLateFee(totalLeftLateFee);
        // 订单剩余应还总罚息
        orderInfoResp.setTotalLeftInterest(totalLeftInterest);
        // 订单剩余应还总本金
        orderInfoResp.setTotalLeftPrincipal(totalLeftPrincipal);
        // 订单剩余应还总资产管理咨询费
        orderInfoResp.setTotalLeftAmcFee(totalLeftAmcFee);
        // 分期列表
        orderInfoResp.setStagePlanInfoList(stagePlanInfoList);
    }

    /**
     * 获取标
     *
     * @return
     */
    private String getObtainedLabelName(LoanInfoNewItemFeignV2 loanInfoNewItemFeign, LoanTermNewItemFeignV2 l) {
        List<AssetLabelDTO> assetLabels = adjustCommonService.getAssetLabel(loanInfoNewItemFeign.getBillNo(), loanInfoNewItemFeign.getAssetId(),
                Integer.valueOf(l.getTermNo()), OBTAINED);
        if (assetLabels.size() == 1 && StringUtils.isNotBlank(assetLabels.get(0).getObtainedLabel())) {
            return TagTypeEnum.valueOf(assetLabels.get(0).getObtainedLabel()).getDesc();
        }
        return null;
    }

    /**
     * 计算订单总息费
     */
    private int calculationOrderAmount(QueryCustomerOrderInfoResp.OrderInfoResp orderInfoResp) {
        return orderInfoResp.getTotalLeftFee() + orderInfoResp.getTotalLeftWarrantyFee()
                + orderInfoResp.getTotalLeftPrepaymentFee() + orderInfoResp.getTotalLeftLateFee()
                + orderInfoResp.getTotalLeftInterest() + orderInfoResp.getTotalLeftAmcFee();
    }

    /**
     * 查询调账规则
     */
    private RepayReverseAdjustRuleBo getAdjustRule(String uid,
                                                   QueryCustomerOrderInfoBo customerOrderInfoBo,
                                                   String operatorId,
                                                   Integer maxOverDueDays) {
        //查询调减规则
        ReserveAccountAdjustTrialReq reserveReq = ReserveAccountAdjustTrialReq.builder().adjustType(customerOrderInfoBo.getAdjustType()).build();
        RepayReverseAdjustRuleInputBo ruleInputBo = accountAdjustV1Service.buildAdjustInput(operatorId, uid,
                reserveReq.getAdjustType(), maxOverDueDays);
        return adjustRuleService.findAdjustRule(ruleInputBo);
    }


    /**
     * 计算订单最高可减免
     * 获取调账规则，获取订单最高减免，调增不调用规则
     */
    private int calculationOrderMaxAdjustAmount(LoanInfoNewItemFeignV2 loanInfoNewItemFeign,
                                                AdjustOrderV1Req adjustOrderV1Req) {
        // 最大可调账金额
        int maxAdjustAmount = 0;
        // 分期
        List<AdjustOrderV1Req.PlanInfoV1> planCollect = adjustOrderV1Req.getOrderInfoV1Req().stream()
                .map(AdjustOrderV1Req.OrderInfoV1::getPlanInfo)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());

        Map<String, List<AdjustOrderV1Req.PlanInfoV1>> planMap = planCollect.stream().collect(Collectors.groupingBy(AdjustOrderV1Req.PlanInfoV1::getStagePlanNo));

        log.info("收集能调账的分期-成分, planAdjustComponentCollect = {}", JSON.toJSONString(planMap));
        for (LoanTermNewItemFeignV2 itemFeign : loanInfoNewItemFeign.getTermList()) {
            if (MapUtils.isEmpty(planMap) || Objects.isNull(planMap.get(itemFeign.getTermId()))) {
                continue;
            }
            // 最大可调减金额
            maxAdjustAmount += buildMaxAdjustAmountByDown(itemFeign, planMap.get(itemFeign.getTermId()));
        }
        return maxAdjustAmount;
    }


    /**
     * 组装订单最高减免金额-调减
     *
     * @param itemFeign
     * @param plans
     * @return
     */
    private int buildMaxAdjustAmountByDown(LoanTermNewItemFeignV2 itemFeign,
                                           List<AdjustOrderV1Req.PlanInfoV1> plans) {
        Map<ComponentsEnum, AdjustOrderV1Req.PlanAdjustComponentV1> componentV1Map = Maps.newHashMap();
        for (AdjustOrderV1Req.PlanInfoV1 planInfoV1 : plans) {
            componentV1Map = planInfoV1.getPlanAdjustComponentV1s().stream()
                    .collect(Collectors.toMap(AdjustOrderV1Req.PlanAdjustComponentV1::getComponent, Function.identity()));
        }

        // 成分的未还金额
        Map<BnpTypeEnum, LoanBnpNewItemFeignV2> bnpMap = billClientProxy.bnpMapV2(itemFeign);
        // 分期未还成分
        int unpaidInterest = billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.INTEREST);
        int unpaidPenalty = billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.PENALTY);
        int unpaidLateFee = billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.LATE_FEE);
        int unpaidGuaranteeFee = billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.GUARANTEE_FEE);
        int unpaidAdvSettleFee = billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.ADV_SETTLE_FEE);
        int unpaidAmcFee = billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.AMC_FEE);

        // 调账规则计算后的最大可调减金额
        // 手续费
        BigDecimal fee = getComponentPercentAmount(componentV1Map, ComponentsEnum.FEE, unpaidInterest);
        // 罚息
        BigDecimal interest = getComponentPercentAmount(componentV1Map, ComponentsEnum.INTEREST, unpaidPenalty);
        // 违约金
        BigDecimal lateFee = getComponentPercentAmount(componentV1Map, ComponentsEnum.LATE_FEE, unpaidLateFee);
        // 担保费
        BigDecimal warrantyFee = getComponentPercentAmount(componentV1Map, ComponentsEnum.WARRANTY_FEE, unpaidGuaranteeFee);
        // 提前结清手续费
        BigDecimal earlySettleFee = getComponentPercentAmount(componentV1Map, ComponentsEnum.EARLY_SETTLE_FEE, unpaidAdvSettleFee);
        //资产管理咨询费
        BigDecimal amcFee = getComponentPercentAmount(componentV1Map, ComponentsEnum.AMC_FEE, unpaidAmcFee);
        BigDecimal amount = fee.add(interest).add(lateFee).add(warrantyFee).add(earlySettleFee).add(amcFee);
        return amount.multiply(new BigDecimal(100)).intValue();
    }

    /**
     * 收集能调账的分期-成分
     */
    private List<AdjustPlanComponentBo> getPlanAdjustComponentCollect(AdjustOrderV1Req adjustOrderV1Req) {
        List<AdjustPlanComponentBo> mapList = Lists.newArrayList();
        if (Objects.isNull(adjustOrderV1Req)
                || CollectionUtils.isEmpty(adjustOrderV1Req.getOrderInfoV1Req())) {
            return mapList;
        }

        // 能调账的分期-成分
        for (AdjustOrderV1Req.OrderInfoV1 orderInfoV1 : adjustOrderV1Req.getOrderInfoV1Req()) {
            List<AdjustOrderV1Req.PlanInfoV1> planInfo = orderInfoV1.getPlanInfo();
            for (AdjustOrderV1Req.PlanInfoV1 planInfoV1 : planInfo) {
                List<AdjustOrderV1Req.PlanAdjustComponentV1> planAdjustComponentV1s = planInfoV1.getPlanAdjustComponentV1s();
                if (CollectionUtils.isNotEmpty(planAdjustComponentV1s)) {
                    for (AdjustOrderV1Req.PlanAdjustComponentV1 planAdjustComponentV1 : planAdjustComponentV1s) {
                        AdjustPlanComponentBo adjustPlanComponentBo = new AdjustPlanComponentBo();
                        adjustPlanComponentBo.setStagePlanNo(planInfoV1.getStagePlanNo());
                        adjustPlanComponentBo.setComponent(planAdjustComponentV1.getComponent());
                        adjustPlanComponentBo.setPercent(planAdjustComponentV1.getPercent());
                        mapList.add(adjustPlanComponentBo);
                    }
                }
            }
        }
        return mapList;
    }


    /**
     * 成分转换
     *
     * @param planAdjustComponentV1s
     * @return
     */
    private Map<ComponentsEnum, AdjustOrderV1Req.PlanAdjustComponentV1> convertComponentsEnum(List<AdjustOrderV1Req.PlanAdjustComponentV1> planAdjustComponentV1s) {
        return planAdjustComponentV1s.stream().collect(Collectors.toMap(AdjustOrderV1Req.PlanAdjustComponentV1::getComponent, Function.identity()));
    }

    /**
     * 调账规则系数计算后的应还
     *
     * @param componentV1Map
     * @param componentsEnum
     * @return
     */
    private BigDecimal getComponentPercentAmount(Map<ComponentsEnum, AdjustOrderV1Req.PlanAdjustComponentV1> componentV1Map,
                                                 ComponentsEnum componentsEnum,
                                                 int unpaidAmt) {
        if (!componentV1Map.containsKey(componentsEnum)) {
            return BigDecimal.ZERO;
        }
        BigDecimal bigDecimal = new BigDecimal(unpaidAmt);
        // 和算费保持一致，进位处理
        return bigDecimal.multiply(new BigDecimal(componentV1Map.get(componentsEnum).getPercent())).divide(new BigDecimal(10000))
                .setScale(2, BigDecimal.ROUND_UP);
    }

    /**
     * 订单号重排序，按逾期阶段降序、借款时间升序
     */
    public void orderSort(QueryCustomerOrderInfoResp queryCustomerOrderInfoResp) {
        queryCustomerOrderInfoResp.getOrderInfoList()
                .sort(Comparator.comparing(QueryCustomerOrderInfoResp.OrderInfoResp::getOrderOverDueStatus).reversed()
                        .thenComparing(QueryCustomerOrderInfoResp.OrderInfoResp::getApplyTime));
    }


    /**
     * 返回[客户最高可调减金额],计算 [订单可减免总金额]
     *
     * O系统最高可减免默认返回 [订单可减免总金额]
     * 客服且没有逾期订单默认返回 [订单可减免总金额]
     * Ares且特殊减免默认返回 [订单可减免总金额]
     *
     */
    private int calRealMaxDeductibleAmount(QueryCustomerOrderInfoResp queryCustomerOrderInfoResp,
                                  QueryCustomerOrderInfoBo customerOrderInfoBo, boolean containExceedPlan) {
        log.info("重新计算本次的调整金额、订单的最大减免汇总， queryCustomerOrderInfoResp = {}, customerOrderInfoBo = {}",
                JSON.toJSONString(queryCustomerOrderInfoResp), JSON.toJSONString(customerOrderInfoBo));
        //订单最高可调减金额汇总
        int orderMaxAdjustAmount = queryCustomerOrderInfoResp.getOrderMaxAdjustAmount();
        boolean isBackFlag = backOrderMaxAdjustAmount(customerOrderInfoBo.getRequestType(), customerOrderInfoBo.getAdjustType(), containExceedPlan);
        if(isBackFlag) {
            queryCustomerOrderInfoResp.setOrderMaxAdjustAmount(orderMaxAdjustAmount);
            return orderMaxAdjustAmount;
        }

        // 最高可减免金额
        int maxAdjustAmount = 0;
        // 剩余可用额度(试算接口必传)
        int availableAdjustAmount = IntegerUtil.nullToZeroInt(customerOrderInfoBo.getAvailableAdjustAmount());
        // 客户最高可调减金额(调整范围金额)
        Integer exceedStatusAmount = customerOrderInfoBo.getExceedStatusAmount();
        if(RequestTypeEnum.C.matches(customerOrderInfoBo.getRequestType())) {
            if (Objects.isNull(exceedStatusAmount)) {
                maxAdjustAmount = orderMaxAdjustAmount;
            } else {
                maxAdjustAmount = Math.min(orderMaxAdjustAmount, exceedStatusAmount);
                log.info("两者取小后的 最高可减免金额 = {}, 客户最高可调减金额(调整范围金额) = {}, 订单最高可调减金额汇总 ={}",
                        maxAdjustAmount, exceedStatusAmount, orderMaxAdjustAmount);
            }
        } else {
            if (Objects.isNull(exceedStatusAmount)) {
                maxAdjustAmount = Math.min(orderMaxAdjustAmount, availableAdjustAmount);
                log.info("两者取小后的 最高可减免金额 = {}, 剩余可用额度 = {}, 订单最高可调减金额汇总 ={}",
                        maxAdjustAmount, availableAdjustAmount, orderMaxAdjustAmount);
            } else {
                maxAdjustAmount = Math.min(orderMaxAdjustAmount, availableAdjustAmount);
                maxAdjustAmount = Math.min(exceedStatusAmount, maxAdjustAmount);
                log.info("三者取小后的 最高可减免金额 = {}, 剩余可用额度 = {}, 订单最高可调减金额汇总 ={}, 客户最高可调减金额(调整范围金额) = {}",
                        maxAdjustAmount, availableAdjustAmount, orderMaxAdjustAmount, exceedStatusAmount);
            }
        }
        // 订单最高可调减金额汇总
        queryCustomerOrderInfoResp.setOrderMaxAdjustAmount(maxAdjustAmount);
        //实际最高可减免金额 = 最高可减免金额 * 推荐调账比例
        BigDecimal adjustAmountResult = new BigDecimal(maxAdjustAmount).multiply(customerOrderInfoBo.getRiskAmountRate())
                .divide(Constants.ADJUST_AMOUNT_RATE);
        return adjustAmountResult.intValue();
    }

    /**
     * 是否直接返回订单最高可减免金额
     * @param requestTypeEnum
     * @param adjustType
     * @param containExceedPlan
     * @return
     */
    private boolean backOrderMaxAdjustAmount(RequestTypeEnum requestTypeEnum, String adjustType, boolean containExceedPlan) {
        if (RequestTypeEnum.O.matches(requestTypeEnum)) {
            return true;
        }
        //特殊减免规则输出订单最高可调减金额汇总，不受贷后输出的客户可调减金额及剩余可用额度管控
        if (RequestTypeEnum.R.matches(requestTypeEnum) && AdjustTypeEnum.SPECIAL_REDUCE.getValue().equals(adjustType)) {
            return true;
        }
        //客服请求,客户不存在逾期订单时,返回订单最高可调减金额
        if(RequestTypeEnum.C.matches(requestTypeEnum) && !containExceedPlan) {
            return true;
        }
        if (RequestTypeEnum.RD.matches(requestTypeEnum)) {
            return true;
        }
        if (RequestTypeEnum.N.matches(requestTypeEnum)) {
            return true;
        }
        return false;
    }

    /**
     * 校验参数
     */
    private void checkParamTrailReq(CustomerTrialReq customerTrialReq) {
        Checker.checkAndThrowException(Objects.isNull(customerTrialReq.getRequestType()), "请求类型不能为空");
        boolean isRiskReq = RequestTypeEnum.R.matches(customerTrialReq.getRequestType());
        //Ares请求需要经办人获取数据
        if (isRiskReq) {
            Checker.checkAndThrowException(Objects.isNull(customerTrialReq.getHandledId()), "经办id不能为空");
            Checker.checkAndThrowException(!AdjustTypeEnum.SPECIAL_REDUCE.getValue().equals(customerTrialReq.getAdjustType())
                    && (IntegerUtil.nullToZeroInt(customerTrialReq.getAvailableAdjustAmount()) <= 0 || customerTrialReq.getAvailableAdjustAmount() < customerTrialReq.getAdjustTotalAmount()), "剩余可用额度小于调账金额，您不能发起调账试算");
        }

        Checker.checkAndThrowException(Objects.isNull(customerTrialReq.getAdjustExceed()), "调整范围不能为空");
        Checker.checkAndThrowException(Objects.isNull(customerTrialReq.getOrderType()), "调整产品不能为空");
        Checker.checkAndThrowException(Objects.isNull(customerTrialReq.getAdjustDirection()), "调账方向不能为空");
        Checker.checkAndThrowException(StringUtils.isBlank(customerTrialReq.getAdjustType()), "调整分类不能为空");
        Checker.checkAndThrowException(IntegerUtil.nullToZeroInt(customerTrialReq.getAdjustTotalAmount()) <= 0,
                "本次调整总金额不能为0");

        Checker.checkAndThrowException(CollectionUtils.isEmpty(customerTrialReq.getOrderInfoList()), "调整的订单信息列表不能为空");
        for (CustomerTrialReq.AdjustOrderTrialReq adjustOrderTrialReq : customerTrialReq.getOrderInfoList()) {
            Checker.checkAndThrowException(StringUtils.isBlank(adjustOrderTrialReq.getOrderNo()), "订单号不能为空");
            Checker.checkAndThrowException(CollectionUtils.isEmpty(adjustOrderTrialReq.getStagePlanInfoList()), "分期号不能为空");
        }
    }

    /**
     * 调增不支持多笔
     *
     * @param customerTrialReq
     */
    private void checkAdjustDirection(CustomerTrialReq customerTrialReq) {
        DirectionEnum adjustDirection = customerTrialReq.getAdjustDirection();
        boolean isUp = DirectionEnum.UP.name().equals(adjustDirection.name());
        Checker.checkAndThrowException(isUp && customerTrialReq.getOrderInfoList().size() > 1,
                "不支持多笔订单调增");
    }


    /**
     * 过滤分期
     *
     * @param byUidBillsV2
     */
    public void filterPlanNo(TnqBillRespFeignV2 byUidBillsV2, List<String> planNoCollect) {
        if (CollectionUtils.isEmpty(byUidBillsV2.getLoanList())) {
            return;
        }
        byUidBillsV2.getLoanList().forEach(infoNewItemFeignV2 -> {
            if (CollectionUtils.isEmpty(infoNewItemFeignV2.getTermList())) {
                return;
            }
            infoNewItemFeignV2.getTermList().removeIf(o -> !planNoCollect.contains(o.getTermId()));
        });
        byUidBillsV2.getLoanList().removeIf(o -> CollectionUtils.isEmpty(o.getTermList()));
    }

    private QueryCustomerOrderInfoBo convert(CustomerTrialReq customerTrialReq) {
        QueryCustomerOrderInfoBo customerOrderInfoBo = new QueryCustomerOrderInfoBo();
        BeanUtils.copyProperties(customerTrialReq, customerOrderInfoBo);
        customerOrderInfoBo.setRiskAmountRate(Constants.ADJUST_AMOUNT_RATE);
        if (RequestTypeEnum.N.equals(customerTrialReq.getRequestType()))
            customerOrderInfoBo.setCheckNegotiate(false);
        return customerOrderInfoBo;
    }

    /**
     * 获取客户最大逾期天数
     *
     * @return
     */
    private int getMaxOverDueDays(String uid) {
        return billClientProxy.getMaxOverDueDays(uid, RangeType.L);
    }

    /**
     * 调用调账规则并试算
     *
     * @param operatorId           操作人id
     * @param byUidBillsV2         订单列表
     * @param maxOverDueDays       最大逾期天数
     * @param directionEnum        调账方向
     * @param orderMaxAdjustAmount 本次调账金额
     * @param adjustType           调账分类
     * @param adjustOrderV1Req     如果传入了调账规则，则直接用，否则会调用调账规则
     * @return
     */
    private AdjustOrderV1Resp getAdjustRuleAndTrail(String operatorId,
                                                    TnqBillRespFeignV2 byUidBillsV2,
                                                    Integer maxOverDueDays,
                                                    DirectionEnum directionEnum,
                                                    Integer orderMaxAdjustAmount,
                                                    String adjustType,
                                                    AdjustOrderV1Req adjustOrderV1Req) {
        AdjustRuleAndTrailBo adjustRuleAndTrailBo = new AdjustRuleAndTrailBo();
        adjustRuleAndTrailBo.setOperatorId(operatorId);
        adjustRuleAndTrailBo.setTotalAmount(orderMaxAdjustAmount);
        adjustRuleAndTrailBo.setMaxOverDueDays(maxOverDueDays);
        adjustRuleAndTrailBo.setDirectionEnum(directionEnum);
        adjustRuleAndTrailBo.setAdjustType(adjustType);
        return accountAdjustV1Service.getAdjustRuleAndTrail(adjustRuleAndTrailBo, byUidBillsV2, adjustOrderV1Req);
    }

    /**
     * 分配每个订单的减免金额
     */
    private void buildOrderAdjust(QueryCustomerOrderInfoResp queryCustomerOrderInfoResp,
                                  AdjustOrderV1Resp adjustOrderV1Resp) {
        List<QueryCustomerOrderInfoResp.OrderInfoResp> orderInfoRespList = queryCustomerOrderInfoResp.getOrderInfoList();
        Checker.checkAndThrowException(CollectionUtils.isEmpty(orderInfoRespList),
                "该用户没有可调账的订单");
        Checker.checkAndThrowException(Objects.isNull(adjustOrderV1Resp) ||
                CollectionUtils.isEmpty(adjustOrderV1Resp.getOrderInfoV1Res()), "试算异常，请稍后重试");
        // 试算返回的订单信息
        List<AdjustOrderV1Resp.OrderInfoV1Res> orderInfoV1Res = adjustOrderV1Resp.getOrderInfoV1Res();
        Map<String, AdjustOrderV1Resp.OrderInfoV1Res> trailOrderMap = orderInfoV1Res.stream()
                .collect(Collectors.toMap(AdjustOrderV1Resp.OrderInfoV1Res::getOrderNo, Function.identity()));

        for (QueryCustomerOrderInfoResp.OrderInfoResp orderInfoResp : orderInfoRespList) {
            if (!trailOrderMap.containsKey(orderInfoResp.getOrderNo())) {
                continue;
            }

            // 试算返回的分期信息
            AdjustOrderV1Resp.OrderInfoV1Res orderInfoV1Res1 = trailOrderMap.get(orderInfoResp.getOrderNo());
            Map<String, PlanInfo> trailPlanNoMap = orderInfoV1Res1.getPlanInfo().stream().collect(Collectors.toMap(PlanInfo::getStagePlanNo, Function.identity()));
            // 订单减免金额
            int adjustAmount = 0;
            for (QueryCustomerOrderInfoResp.StagePlanInfoResp stagePlanInfoResp : orderInfoResp.getStagePlanInfoList()) {
                PlanInfo planInfo = trailPlanNoMap.get(stagePlanInfoResp.getStagePlanNo());
                if (Objects.isNull(planInfo)) {
                    continue;
                }
                // 分期成分明细列表（剩余应还）
                Map<ComponentsEnum, QueryCustomerOrderInfoResp.PreAdjustComponentInfo> stagePlanInfoRespMap = stagePlanInfoResp.getPreAdjustComponentInfos().stream()
                        .collect(Collectors.toMap(QueryCustomerOrderInfoResp.PreAdjustComponentInfo::getComponents, Function.identity()));
                // 调账成分明细（调整金额）
                List<QueryCustomerOrderInfoResp.AdjustComponentInfo> adjustOrderCalculateResp = Lists.newArrayList();
                if (CollectionUtils.isNotEmpty(planInfo.getAdjustComponentDetails())) {
                    for (AdjustComponentDetail adjustComponentDetail : planInfo.getAdjustComponentDetails()) {
                        adjustAmount += adjustComponentDetail.getAmount();
                        // 应还成分
                        QueryCustomerOrderInfoResp.PreAdjustComponentInfo preComponentDetailResp = stagePlanInfoRespMap.get(adjustComponentDetail.getComponents());
                        if (Objects.isNull(preComponentDetailResp)) {
                            continue;
                        }
                        // 调整金额
                        QueryCustomerOrderInfoResp.AdjustComponentInfo adjustComponentDetailResp = new QueryCustomerOrderInfoResp.AdjustComponentInfo();
                        adjustComponentDetailResp.setComponents(adjustComponentDetail.getComponents());
                        adjustComponentDetailResp.setAmount(adjustComponentDetail.getAmount());
                        adjustComponentDetailResp.setDirection(adjustComponentDetail.getDirection().name());
                        adjustOrderCalculateResp.add(adjustComponentDetailResp);
                    }
                }
                // 调整金额
                stagePlanInfoResp.setAdjustComponentInfos(adjustOrderCalculateResp);
                // 分期调整成分
                Map<ComponentsEnum, QueryCustomerOrderInfoResp.AdjustComponentInfo> planComponentsEnumMap = stagePlanInfoResp.getAdjustComponentInfos().stream()
                        .collect(Collectors.toMap(QueryCustomerOrderInfoResp.AdjustComponentInfo::getComponents, Function.identity()));
                List<QueryCustomerOrderInfoResp.PostAdjustComponentInfo> postAdjustComponentInfos = Lists.newArrayList();
                // 计算调整后应还
                for (QueryCustomerOrderInfoResp.PreAdjustComponentInfo detailResp : stagePlanInfoResp.getPreAdjustComponentInfos()) {
                    QueryCustomerOrderInfoResp.AdjustComponentInfo adjustComponentDetailResp = planComponentsEnumMap.get(detailResp.getComponents());
                    int adjustAmt = Objects.isNull(adjustComponentDetailResp) || Objects.isNull(adjustComponentDetailResp.getAmount()) ? 0 : adjustComponentDetailResp.getAmount();
                    // 调整后应还
                    int postAmount = 0;
                    boolean isUp = DirectionEnum.UP.name().equals(adjustOrderV1Resp.getDirection().name());
                    if (isUp) {
                        postAmount = detailResp.getLeftAmount() + adjustAmt;
                    } else {
                        postAmount = Math.max(detailResp.getLeftAmount() - adjustAmt, 0);
                    }
                    QueryCustomerOrderInfoResp.PostAdjustComponentInfo postComponentDetailResp = new QueryCustomerOrderInfoResp.PostAdjustComponentInfo();
                    postComponentDetailResp.setComponents(detailResp.getComponents());
                    postComponentDetailResp.setAmount(postAmount);
//                    postComponentDetailResp.setDirection(detailResp.getDirection());
                    postAdjustComponentInfos.add(postComponentDetailResp);
                }
                stagePlanInfoResp.setPostAdjustComponentInfos(postAdjustComponentInfos);
            }
            orderInfoResp.setAdjustAmount(adjustAmount);
        }
    }


    /**
     * 参数校验
     */
    public void checkParamStartWorkOrderReq(StartWorkOrderReq startWorkOrderReq) {
        Checker.checkAndThrowException(Objects.isNull(startWorkOrderReq.getRequestType()), "请求类型不能为空");
        Checker.checkAndThrowException(IntegerUtil.nullToZeroInt(startWorkOrderReq.getAdjustTotalAmount()) <= 0, "本次调账金额不能为0");
        Checker.checkAndThrowException(Objects.isNull(startWorkOrderReq.getAdjustExceed()), "调整范围不能为空");

        Checker.checkAndThrowException(Objects.isNull(startWorkOrderReq.getAdjustDirection()), "调账方向不能为空");
        Checker.checkAndThrowException(StringUtils.isBlank(startWorkOrderReq.getAdjustType()), "调整分类不能为空");
        Checker.checkAndThrowException(StringUtils.isBlank(startWorkOrderReq.getAdjustReason()), "调账原因不能为空");
        Checker.checkAndThrowException(StringUtils.isBlank(startWorkOrderReq.getDescription()), "减免说明不能为空");

        //Ares校验,构建经办人信息需要D
        if(RequestTypeEnum.R.matches(startWorkOrderReq.getRequestType()) ||
                RequestTypeEnum.RD.matches(startWorkOrderReq.getRequestType())) {
            Checker.checkAndThrowException(Objects.isNull(startWorkOrderReq.getHandledId()), "经办人不能为空");
        }
        if(RequestTypeEnum.R.matches(startWorkOrderReq.getRequestType()) && !AdjustTypeEnum.SPECIAL_REDUCE.getValue().equals(startWorkOrderReq.getAdjustType())) {
            Checker.checkAndThrowException(Objects.isNull(startWorkOrderReq.getRiskAmountRate()), "推荐金额比例不能为空");
            Checker.checkAndThrowException(Objects.isNull(startWorkOrderReq.getRiskExceedAmount()), "调整范围金额不能为空");
        }

        List<StartWorkOrderReq.AccountAdjustTrial> accountAdjustTrialList = startWorkOrderReq.getOrderInfoList();
        Checker.checkAndThrowException(CollectionUtils.isEmpty(accountAdjustTrialList),
                "请勾选订单");
        List<String> orderNoCollect = accountAdjustTrialList.stream().map(StartWorkOrderReq.AccountAdjustTrial::getOrderNo).collect(Collectors.toList());
        Optional<String> any = orderNoCollect.stream().filter(StringUtils::isBlank).findAny();
        Checker.checkAndThrowException(any.isPresent(), "勾选的订单不能为空");

        List<StartWorkOrderReq.AccountAdjustTrial.PlanInfos> planInfosCollect = accountAdjustTrialList.stream()
                .map(StartWorkOrderReq.AccountAdjustTrial::getStagePlanInfoList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        Checker.checkAndThrowException(CollectionUtils.isEmpty(planInfosCollect), "请勾选分期");
        for (StartWorkOrderReq.AccountAdjustTrial.PlanInfos planInfos : planInfosCollect) {
            Checker.checkAndThrowException(StringUtils.isBlank(planInfos.getStagePlanNo()), "分期号不能为空");
            Checker.checkAndThrowException(CollectionUtils.isEmpty(planInfos.getAdjustComponentInfos()), "调整成分列表不能为空");
        }

    }

    /**
     * 校验提交的分期
     */
    private void checkPlan(List<String> orderCollect, List<String> planNoCollect,
                           TnqBillRespFeignV2 byUidBillsV2) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(byUidBillsV2.getLoanList()), Constants.ADJUST_TRAIL_EXCEPTION);

        List<LoanInfoNewItemFeignV2> loanList = byUidBillsV2.getLoanList();
        List<String> billCollect = loanList.stream().map(LoanInfoNewItemFeignV2::getBillNo).distinct().collect(Collectors.toList());
        List<String> termCollect = loanList.stream()
                .map(LoanInfoNewItemFeignV2::getTermList)
                .flatMap(Collection::stream)
                .map(LoanTermNewItemFeignV2::getTermId)
                .collect(Collectors.toList());
        log.info("orderCollect = {}, billCollect = {}, planNoCollect = {}, termCollect = {}",
                orderCollect.size(), billCollect.size(), planNoCollect.size(), termCollect.size());
        Checker.checkAndThrowException(orderCollect.size() != billCollect.size() || planNoCollect.size() != termCollect.size(),
                Constants.ADJUST_TRAIL_EXCEPTION);
    }

    /**
     * 过滤请求参数保留调账的成分
     */
    public void filterComponent(StartWorkOrderReq startWorkOrderReq) {
        startWorkOrderReq.getOrderInfoList().removeIf(accountAdjustTrial -> CollectionUtils.isEmpty(accountAdjustTrial.getStagePlanInfoList()));
        Checker.checkAndThrowException(CollectionUtils.isEmpty(startWorkOrderReq.getOrderInfoList()), "没有可调账的订单分期");
        for (StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial : startWorkOrderReq.getOrderInfoList()) {
            accountAdjustTrial.getStagePlanInfoList()
                    .removeIf(planInfos -> CollectionUtils.isEmpty(planInfos.getAdjustComponentInfos()));
        }
        startWorkOrderReq.getOrderInfoList()
                .removeIf(o -> CollectionUtils.isEmpty(o.getStagePlanInfoList()));
        // 过滤减免为0的订单
        if (DirectionEnum.DOWN.name().equals(startWorkOrderReq.getAdjustDirection().name())) {
            startWorkOrderReq.getOrderInfoList()
                    .removeIf(o -> o.getAdjustAmount() < 1);
        }
        Checker.checkAndThrowException(CollectionUtils.isEmpty(startWorkOrderReq.getOrderInfoList()), "缺少需要调账的成分明细");
    }


    /**
     * 组装经办信息
     */
    public AccountAdjustHandleInfo buildAccountAdjustHandleInfo(StartWorkOrderReq startWorkOrderReq,
                                                                 AccountAdjustBo accountAdjustBo) {
        // 贷后请求，需要记录
        boolean isRiskReq = RequestTypeEnum.R.matches(startWorkOrderReq.getRequestType()) || RequestTypeEnum.RD.matches(startWorkOrderReq.getRequestType());
        if (!isRiskReq) {
            return null;
        }
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();

        AccountAdjustHandleInfo accountAdjustHandleInfo = new AccountAdjustHandleInfo();
        accountAdjustHandleInfo.setWorkOrderNo(accountAdjustWorkOrderInfo.getWorkOrderNo());
        accountAdjustHandleInfo.setUid(accountAdjustWorkOrderInfo.getUid());
        accountAdjustHandleInfo.setHandleId(startWorkOrderReq.getHandledId());
        // 可减免客户数量
        accountAdjustHandleInfo.setCanAdjustNum(startWorkOrderReq.getCanAdjustNum());
        // 已减免客户数量
        accountAdjustHandleInfo.setPaidAdjustNum(startWorkOrderReq.getPaidAdjustNum());
        // 剩余减免客户数量
        accountAdjustHandleInfo.setUnpaidAdjustNum(startWorkOrderReq.getUnpaidAdjustNum());
        accountAdjustHandleInfo.setAdjustAmountRate(startWorkOrderReq.getAdjustAmountRate());
        accountAdjustHandleInfo.setCanAdjustAmount(startWorkOrderReq.getCanAdjustAmount());
        accountAdjustHandleInfo.setUsedAdjustAmount(startWorkOrderReq.getUsedAdjustAmount());
        accountAdjustHandleInfo.setPaidAdjustAmount(startWorkOrderReq.getPaidAdjustAmount());
        accountAdjustHandleInfo.setAvailableAdjustAmount(startWorkOrderReq.getAvailableAdjustAmount());
        accountAdjustHandleInfo.setCurrentAdjustAmount(startWorkOrderReq.getAdjustTotalAmount());
        accountAdjustHandleInfo.setAdjustDirection(startWorkOrderReq.getAdjustDirection().name());
        // 订单最高可调减金额汇总
        accountAdjustHandleInfo.setOrderMaxAdjustAmount(startWorkOrderReq.getOrderMaxAdjustAmount());
        // 贷后输出推荐金额比例
        accountAdjustHandleInfo.setRiskAmountRate(startWorkOrderReq.getRiskAmountRate());
        // 客户最高可减免金额
        accountAdjustHandleInfo.setUidMaxAdjustAmount(startWorkOrderReq.getUidMaxAdjustAmount());
        // 调整范围
        accountAdjustHandleInfo.setAdjustExceed(startWorkOrderReq.getAdjustExceed().getValue());
        // 调整分类
        accountAdjustHandleInfo.setAdjustType(startWorkOrderReq.getAdjustType());
        // 贷后输出对应调整范围的金额(uid维度)
        accountAdjustHandleInfo.setRiskExceedAmount(startWorkOrderReq.getRiskExceedAmount());
        // 状态
        accountAdjustHandleInfo.setStatus(accountAdjustWorkOrderInfo.getWorkOrderStatusEnum().getBizName());
        return accountAdjustHandleInfo;
    }

    /**
     * 参数校验
     *
     * @param queryAdjustInfoReq
     */
    private void checkParamQueryAdjustInfoReq(QueryAdjustInfoReq queryAdjustInfoReq) {
        //客服不需要,O系统/Ares请求需要
        if(!RequestTypeEnum.C.matches(queryAdjustInfoReq.getRequestType())) {
            Checker.checkAndThrowException(Objects.isNull(queryAdjustInfoReq.getHandledId()), "经办id不能为空");
        }
        Checker.checkAndThrowException(StringUtils.isBlank(queryAdjustInfoReq.getUid()), "uid不能为空");
    }

    /**
     * 重排序并限制每次调账订单的数据
     */
    private void filterSortAndMaxOrderNum(TnqBillRespFeignV2 byUidBillsV2) {
        if (CollectionUtils.isEmpty(byUidBillsV2.getLoanList())) {
            return;
        }
        Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
        int adjustOrderMaxNum = Objects.isNull(accountAdjustConfig.get("adjustOrderMaxNum")) ? 15 : Integer.parseInt(accountAdjustConfig.get("adjustOrderMaxNum").toString());
        // 重排序，按逾期状态、借款时间
        byUidBillsV2.getLoanList().sort(Comparator.comparing(LoanInfoNewItemFeignV2::getExceedStatus)
                .thenComparing(LoanInfoNewItemFeignV2::getApplyTime));

        if (byUidBillsV2.getLoanList().size() > adjustOrderMaxNum) {
            List<String> filterOrder = Lists.newArrayList();
            List<String> collect = byUidBillsV2.getLoanList().stream().map(LoanInfoNewItemFeignV2::getBillNo).collect(Collectors.toList());
            for (int i = 0; i < collect.size(); i++) {
                if (filterOrder.size() == adjustOrderMaxNum) {
                    break;
                }
                filterOrder.add(collect.get(i));
            }
            // 过滤不在配置的数量内订单
            byUidBillsV2.getLoanList().removeIf(o -> CollectionUtils.isNotEmpty(filterOrder) && !filterOrder.contains(o.getBillNo()));
        }
    }

    /**
     * 参数校验
     *
     * @param queryWorkOrderInfoReq
     */
    private void checkParamQueryWorkOrderInfoReq(QueryWorkOrderInfoReq queryWorkOrderInfoReq) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(queryWorkOrderInfoReq.getHandledIdList()), "经办人id不能为空");
    }

    private void checkHandleOrderAndAdjustParam(QueryCustomerOrderInfoBo customerOrderInfoBo) {
        ValidateUtil.validate(validator, customerOrderInfoBo);

        boolean isQuery = Objects.nonNull(customerOrderInfoBo.getQuery()) && customerOrderInfoBo.getQuery();
        Checker.checkAndThrowException(!isQuery
                && IntegerUtil.nullToZeroInt(customerOrderInfoBo.getAdjustTotalAmount()) <= 0, "调整金额不能为0");

        //Ares/客服请求(O系统会默认比例,其他请求类型从贷后获取)
        Checker.checkAndThrowException(Objects.isNull(customerOrderInfoBo.getRiskAmountRate()), "推荐金额比例为空，不能发起减免");
        //Ares请求特殊减免可用额度为0也可调账(ares可用调整额度入参传递)
        if(RequestTypeEnum.R.matches(customerOrderInfoBo.getRequestType()) && !AdjustTypeEnum.SPECIAL_REDUCE.getValue().equals(customerOrderInfoBo.getAdjustType())) {
            Checker.checkAndThrowException(IntegerUtil.nullToZeroInt(customerOrderInfoBo.getAvailableAdjustAmount()) <= 0, "剩余可用额度为0，不能发起减免");
        }

    }

    /**
     * 贷后输出的推荐比例格式化
     *
     * @return
     */
    private BigDecimal formatRiskAmountRate(String recommendationFactor) {
        log.info("recommendationFactor = {}", recommendationFactor);
        Checker.checkAndThrowException(StringUtils.isBlank(recommendationFactor), "减免推荐系数为空");
        BigDecimal bigDecimal = new BigDecimal(recommendationFactor);
        BigDecimal riskAmountRate = bigDecimal.multiply(new BigDecimal(100));
        log.info("推荐比例格式化 = {}", riskAmountRate);
        return riskAmountRate;
    }

    /**
     * 获取贷后输出的调整范围金额
     *
     * @return
     */
    private Integer getRiskExceedStatusAmount(ReductionFrontDataResp frontDat, AdjustExceedEnum adjustExceed) {
        ReductionFrontDataResp.Customer customer = frontDat.getCustomer();
        switch (adjustExceed) {
            case O:
                return customer.getOverduePlanMaxAmount();
            case U:
                return customer.getCurrentPlanMaxAmount();
            case A:
                return customer.getAllPlanMaxAmount();
            default:
                return null;
        }
    }

    /**
     * 基于贷后规则校验调整范围是否可发起
     */
    private void checkRiskAdjustExceed(ReductionFrontDataResp frontData, AdjustExceedEnum adjustExceedEnum) {
        ReductionFrontDataResp.Customer customer = frontData.getCustomer();
        // 本次是否可进行逾期计划调整或逾期及最近一期M0调整
        Boolean canCurrentPlanAdjust = customer.getCanCurrentPlanAdjust();
        // 本次是否可进行全部计划调整
        Boolean canAllPlanAdjust = customer.getCanAllPlanAdjust();
        boolean isCanCurrentPlanAdjust = AdjustExceedEnum.isCanCurrentPlanAdjust(adjustExceedEnum);
        boolean isCanAllPlanAdjust = AdjustExceedEnum.isCanAllPlanAdjust(adjustExceedEnum);
        Checker.checkAndThrowException(isCanCurrentPlanAdjust && Objects.nonNull(canCurrentPlanAdjust) && !canCurrentPlanAdjust, "该调整范围您不能发起减免，请更换!");
        Checker.checkAndThrowException(isCanAllPlanAdjust && Objects.nonNull(canAllPlanAdjust) && !canAllPlanAdjust, "该调整范围您不能发起减免，请更换");
    }


    /**
     * 校验当前操作人所在部门是否有权限查询
     * 客服/O系统都能查到部门权限,Ares不需要校验
     */
    public void getDepartmentAuthority(RequestTypeEnum requestType) {
        //Ares不需要校验部门权限
        if (RequestTypeEnum.R.matches(requestType) || RequestTypeEnum.RD.matches(requestType) || RequestTypeEnum.N.matches(requestType)) {
            return;
        }

        Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
        if(RequestTypeEnum.O.matches(requestType)) {
            validateOAuthority(accountAdjustConfig, "customerAdjustDepartment");
        } else if(RequestTypeEnum.C.matches(requestType)) {
            validateCAuthority(accountAdjustConfig, "custServiceAdjustDepartment");
        }
    }

    /**
     * O系统权限校验,不在配置内的有权限(不明所以!!)
     * @param accountAdjustConfig
     * @param configKey
     */
    private void validateOAuthority(Map<String, Object> accountAdjustConfig, String configKey) {
        if (Objects.isNull(accountAdjustConfig.get(configKey))) {
            return;
        }
        List<String> customerAdjustDepartments = (List<String>) accountAdjustConfig.get(configKey);
        if (CollectionUtils.isEmpty(customerAdjustDepartments)) {
            return;
        }
        String operatorUid = ParameterThreadLocal.getUid();
        Org department = innerssoVoFeignClientProxy.getUserDepartment(operatorUid);
        if (department != null) {
            String pathLabel = department.getPathLabel();
            log.info("customerAdjustDepartments = {}, pathLabel = {}", JSON.toJSONString(customerAdjustDepartments), pathLabel);
            Optional<String> any = customerAdjustDepartments.stream().filter(pathLabel::contains).findAny();
            Checker.checkAndThrowException(any.isPresent(), "所在部门没有查询权限");
        }
    }

    /**
     * 客服部门配置,配置内的有权限操作
     * @param accountAdjustConfig
     * @param configKey
     */
    private void validateCAuthority(Map<String, Object> accountAdjustConfig, String configKey) {
        if (Objects.isNull(accountAdjustConfig.get(configKey))) {
            return;
        }
        List<String> customerAdjustDepartments = (List<String>) accountAdjustConfig.get(configKey);
        if (CollectionUtils.isEmpty(customerAdjustDepartments)) {
            return;
        }
        String operatorUid = ParameterThreadLocal.getUid();
        Org department = innerssoVoFeignClientProxy.getUserDepartment(operatorUid);
        if (department != null) {
            String pathLabel = department.getPathLabel();
            log.info("custServiceAdjustDepartment = {}, pathLabel = {}", JSON.toJSONString(customerAdjustDepartments), pathLabel);
            boolean isContains = customerAdjustDepartments.stream().anyMatch(pathLabel::contains);
            Checker.checkAndThrowException(!isContains, "所在部门没有查询权限");
        }
    }

    /**
     * 过滤分期为空的订单
     *
     * @param byUidBillsV2
     */
    private void filterTermNull(TnqBillRespFeignV2 byUidBillsV2) {
        List<LoanInfoNewItemFeignV2> loanList = byUidBillsV2.getLoanList();
        if (CollectionUtils.isNotEmpty(loanList)) {
            loanList.removeIf(v -> CollectionUtils.isEmpty(v.getTermList()));
        }
        checkOrderISNull(byUidBillsV2);
    }


    /**
     * 需要过滤掉不能发起调账的订单
     */
    private void filterNotAdjustOrderNo(TnqBillRespFeignV2 byUidBillsV2) {
        boolean isThrowCjjException = false;
        // 不允许调账的资方
        accountAdjustService.checkByBank(byUidBillsV2, isThrowCjjException);
        checkOrderISNull(byUidBillsV2);
        // 还款中不允许账务调整
        accountAdjustService.checkStagePlanStatusByCustomer(byUidBillsV2, isThrowCjjException);
        checkOrderISNull(byUidBillsV2);
        // 校验订单分期状态(出让，核销，核销处理中不能调账)
        accountAdjustService.checkOrderPlanStatusByCustomer(byUidBillsV2, isThrowCjjException);
        checkOrderISNull(byUidBillsV2);
        // 灵活还款产品不支持调账
        accountAdjustService.checkSupportAnyRepayIndByCustomer(byUidBillsV2, isThrowCjjException);
        checkOrderISNull(byUidBillsV2);
        // 校验该订单是不是调账中
        accountAdjustService.accountAdjustCheckByCustomer(byUidBillsV2, isThrowCjjException);
        checkOrderISNull(byUidBillsV2);
    }

    private void checkOrderISNull(TnqBillRespFeignV2 byUidBillsV2) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(byUidBillsV2.getLoanList()),
                "该客户下没有可调账的订单分期");
    }

    private void checkOrderISNull(TNQBillRespFeign byUidBills) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(byUidBills.getLoanList()),
                "该客户下没有可调账的订单分期");
    }


    private StartWorkOrderReq buildStartWorkOrderReq(QueryCustomerOrderInfoResp queryCustomerOrderInfoResp,
                                                     DirectionEnum adjustDirection) {
        // 调整的订单列表
        List<StartWorkOrderReq.AccountAdjustTrial> orderInfoList = Lists.newArrayList();
        for (QueryCustomerOrderInfoResp.OrderInfoResp orderInfoResp : queryCustomerOrderInfoResp.getOrderInfoList()) {
            StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial = new StartWorkOrderReq.AccountAdjustTrial();
            accountAdjustTrial.setOrderNo(orderInfoResp.getOrderNo());
            List<StartWorkOrderReq.AccountAdjustTrial.PlanInfos> stagePlanInfoList = Lists.newArrayList();
            for (QueryCustomerOrderInfoResp.StagePlanInfoResp stagePlanInfoResp : orderInfoResp.getStagePlanInfoList()) {
                StartWorkOrderReq.AccountAdjustTrial.PlanInfos planInfos = new StartWorkOrderReq.AccountAdjustTrial.PlanInfos();
                planInfos.setStagePlanNo(stagePlanInfoResp.getStagePlanNo());

                List<StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo> adjustComponentInfos = Lists.newArrayList();
                for (QueryCustomerOrderInfoResp.AdjustComponentInfo adjustComponentInfo : stagePlanInfoResp.getAdjustComponentInfos()) {
                    ComponentsEnum components = adjustComponentInfo.getComponents();
                    // 本金不调
                    if (ComponentsEnum.PRINCIPAL.name().equals(components.name())) {
                        continue;
                    }
                    StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo adjustComponentInfo1 = new StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo();
                    adjustComponentInfo1.setComponents(components);
                    adjustComponentInfo1.setAmount(adjustComponentInfo.getAmount());
                    adjustComponentInfos.add(adjustComponentInfo1);
                }

                planInfos.setAdjustComponentInfos(adjustComponentInfos);
                stagePlanInfoList.add(planInfos);
            }
            accountAdjustTrial.setStagePlanInfoList(stagePlanInfoList);
            orderInfoList.add(accountAdjustTrial);
        }

        StartWorkOrderReq startWorkOrderReq = new StartWorkOrderReq();
        startWorkOrderReq.setAdjustDirection(adjustDirection);
        startWorkOrderReq.setOrderInfoList(orderInfoList);
        log.info("buildStartWorkOrderReq = {}", JSON.toJSONString(startWorkOrderReq));
        return startWorkOrderReq;
    }


    /**
     * 过滤掉分期为空
     *
     * @param adjustOrderV1Req
     */
    private void filterAdjustOrderV1Req(AdjustOrderV1Req adjustOrderV1Req) {
        log.info("调账试算请求-未过滤分期 = {}", JSON.toJSONString(adjustOrderV1Req));
        if (Objects.nonNull(adjustOrderV1Req) && CollectionUtils.isNotEmpty(adjustOrderV1Req.getOrderInfoV1Req())) {
            adjustOrderV1Req.getOrderInfoV1Req().removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfo()));
        }
    }

    /**
     * 过滤掉分期不能调账
     *
     * @param capitalRuleRespBo
     */
    private void filterTnqBillRespFeignV2(TnqBillRespFeignV2 respFeignV2, CapitalRuleRespBo capitalRuleRespBo) {
        if (CollectionUtils.isEmpty(respFeignV2.getLoanList())
                || Objects.isNull(capitalRuleRespBo) || CollectionUtils.isEmpty(capitalRuleRespBo.getOrderList())) {
            return;
        }
        // 不能调账的分期
        List<String> planNoList = Lists.newArrayList();

        Map<String, List<ComponentsEnum>> map = Maps.newHashMap();
        for (CapitalRuleRespBo.AdjustOrder adjustOrder : capitalRuleRespBo.getOrderList()) {
            if (CollectionUtils.isEmpty(adjustOrder.getAdjustPlanList())) {
                continue;
            }
            for (CapitalRuleRespBo.AdjustOrder.AdjustPlan adjustPlan : adjustOrder.getAdjustPlanList()) {
                List<CapitalRuleRespBo.AdjustOrder.AdjustComponent> adjustComponentList = adjustPlan.getAdjustComponentList();
                if (CollectionUtils.isNotEmpty(adjustComponentList)) {
                    List<ComponentsEnum> collect = adjustComponentList.stream().filter(v -> Objects.nonNull(v.getCapitalRuleNotAdjust()) && v.getCapitalRuleNotAdjust())
                            .map(CapitalRuleRespBo.AdjustOrder.AdjustComponent::getComponents)
                            .collect(Collectors.toList());
                    map.put(adjustPlan.getStagePlanNo(), collect);
                }
            }
        }
        if (MapUtils.isEmpty(map)) {
            return;
        }

        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : respFeignV2.getLoanList()) {
            if (CollectionUtils.isEmpty(loanInfoNewItemFeignV2.getTermList())) {
                continue;
            }

            for (LoanTermNewItemFeignV2 term : loanInfoNewItemFeignV2.getTermList()) {
                // 不能调账的成分
                List<ComponentsEnum> componentsEnums = map.get(term.getTermId());
                if (CollectionUtils.isEmpty(componentsEnums)) {
                    continue;
                }

                // 订单分期成分剩余应还金额> 0, 本金除外
                List<LoanBnpNewItemFeignV2> collect = term.getBnpList().stream()
                        .filter(v -> !v.getBnpType().equals(BnpTypeEnum.PRINCIPAL.getBnpType()) &&
                                IntegerUtil.nullToZeroInt(v.getUnpaidAmt()) > 0)
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(collect)) {
                    continue;
                }
                int count = 0;
                for (LoanBnpNewItemFeignV2 bnp : collect) {
                    for (ComponentsEnum componentsEnum : componentsEnums) {
                        BnpTypeEnum bnpTypeEnum = convertBnpTypeEnum(componentsEnum);
                        if (Objects.nonNull(bnpTypeEnum) && bnpTypeEnum.getBnpType().equals(bnp.getBnpType())) {
                            count++;
                        }
                    }
                }
                if (count > 0 && collect.size() == count) {
                    planNoList.add(term.getTermId());
                }
            }
        }
        log.info("filterTnqBillRespFeignV2(), planNoList = {}", JSON.toJSONString(planNoList));
        if (CollectionUtils.isEmpty(planNoList)) {
            return;
        }
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : respFeignV2.getLoanList()) {
            loanInfoNewItemFeignV2.getTermList().removeIf(v -> planNoList.contains(v.getTermId()));
        }
        respFeignV2.getLoanList().removeIf(v -> CollectionUtils.isEmpty(v.getTermList()));
        checkOrderISNull(respFeignV2);
    }


    /**
     * 成分代码不一致，做转化一致
     *
     * @param componentsEnum
     * @return
     */
    private BnpTypeEnum convertBnpTypeEnum(ComponentsEnum componentsEnum) {
        // 利息
        if (componentsEnum == ComponentsEnum.FEE) {
            return BnpTypeEnum.INTEREST;
            // 罚息
        } else if (componentsEnum == ComponentsEnum.INTEREST) {
            return BnpTypeEnum.PENALTY;
            //复利
        } else if (componentsEnum == ComponentsEnum.COMPOUND_INTEREST) {
            return BnpTypeEnum.COMPOUND;
            // 滞纳金
        } else if (componentsEnum == ComponentsEnum.LATE_FEE) {
            return BnpTypeEnum.LATE_FEE;
            // 担保费
        } else if (componentsEnum == ComponentsEnum.WARRANTY_FEE) {
            return BnpTypeEnum.GUARANTEE_FEE;
            // 提前结清手续费
        } else if (componentsEnum == ComponentsEnum.EARLY_SETTLE_FEE) {
            return BnpTypeEnum.ADV_SETTLE_FEE;
            //资产管理咨询费
        } else if (componentsEnum == ComponentsEnum.AMC_FEE) {
            return BnpTypeEnum.AMC_FEE;
        }
        return null;
    }

    /**
     * 订单调整明细
     * @param orders
     * @param accountAdjustBo
     * @return
     */
    public List<OrderComponentsInfo> getOrderComponentsInfoList(List<String> orders, AccountAdjustBo accountAdjustBo) {
        List<OrderComponentsInfo> orderComponentsInfoList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(orders))
            return orderComponentsInfoList;
        TnqBillRespFeignV2 byBillsV2 = tnqBillClientProxy.findByBillsV2(orders, RangeType.T);
        Map<String, LoanInfoNewItemFeignV2> byBillsV2Map = byBillsV2.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
        //订单调账明细
        Map<String, AccountAdjustDetailResp> workOrderAdjustInfo = getWorkOrderAdjustInfo(accountAdjustBo);
        log.info("调账明细详情，accountAdjustBo:{}, workOrderAdjustInfo:{}", JSON.toJSONString(accountAdjustBo), JSON.toJSONString(workOrderAdjustInfo));
        // 组装结果
        for (String order : orders) {
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = byBillsV2Map.get(order);
            // 订单当前未还明细
            Map<BnpTypeEnum, Integer> unpaidComponentsMap = accountAdjustService.getBnpTypeEnumIntegerMapByCustomer(loanInfoNewItemFeignV2);
            Map<BnpTypeEnum, Integer> scheduledComponentsMap = accountAdjustService.getScheduledAmtBnpTypeEnumIntegerMapByOrder(loanInfoNewItemFeignV2);
            AccountAdjustDetailResp accountAdjustDetailResp = workOrderAdjustInfo.get(order);
            OrderComponentsInfo orderComponentsInfo = getOrderComponentsInfo(scheduledComponentsMap, unpaidComponentsMap, accountAdjustDetailResp, order);
            orderComponentsInfoList.add(orderComponentsInfo);
        }
        log.info("订单列表：{}，accountAdjustBo:{}, orderComponentsInfoList:{}", orders, JSON.toJSONString(accountAdjustBo), JSON.toJSONString(orderComponentsInfoList));
        return orderComponentsInfoList;
    }

    /**
     * 组装订单调整明细
     * @param scheduledComponentsMap
     * @param unpaidComponentsMap
     * @param accountAdjustDetailResp
     * @param order
     * @return
     */
    private OrderComponentsInfo getOrderComponentsInfo(Map<BnpTypeEnum, Integer> scheduledComponentsMap,Map<BnpTypeEnum, Integer> unpaidComponentsMap,  AccountAdjustDetailResp accountAdjustDetailResp, String order) {
        OrderComponentsInfo orderComponentsInfo = new OrderComponentsInfo();
        orderComponentsInfo.setOrderNo(order);
        List<OrderComponentsInfo.AdjustComponentInfo> adjustComponentInfos = Lists.newArrayList();
        // 订单各成分应还金额
        int totalScheduledPrincipal = AccountingOperationUtil.getComponentAmount(scheduledComponentsMap, BnpTypeEnum.PRINCIPAL);
        int totalScheduledFee = AccountingOperationUtil.getComponentAmount(scheduledComponentsMap, BnpTypeEnum.INTEREST);
        int totalScheduledWarrantyFee = AccountingOperationUtil.getComponentAmount(scheduledComponentsMap, BnpTypeEnum.GUARANTEE_FEE);
        int totalScheduledInterest = AccountingOperationUtil.getComponentAmount(scheduledComponentsMap, BnpTypeEnum.PENALTY);
        int totalScheduledPrepaymentFee = AccountingOperationUtil.getComponentAmount(scheduledComponentsMap, BnpTypeEnum.ADV_SETTLE_FEE);
        int totalScheduledLateFee = AccountingOperationUtil.getComponentAmount(scheduledComponentsMap, BnpTypeEnum.LATE_FEE);
        int totalScheduledCompound = AccountingOperationUtil.getComponentAmount(scheduledComponentsMap, BnpTypeEnum.COMPOUND);
        int totalScheduledAmcFee = AccountingOperationUtil.getComponentAmount(scheduledComponentsMap, BnpTypeEnum.AMC_FEE);

        // 订单各成分未还金额
        int totalLeftPrincipal = AccountingOperationUtil.getComponentAmount(unpaidComponentsMap, BnpTypeEnum.PRINCIPAL);
        int totalLeftFee = AccountingOperationUtil.getComponentAmount(unpaidComponentsMap, BnpTypeEnum.INTEREST);
        int totalLeftWarrantyFee = AccountingOperationUtil.getComponentAmount(unpaidComponentsMap, BnpTypeEnum.GUARANTEE_FEE);
        int totalLeftInterest = AccountingOperationUtil.getComponentAmount(unpaidComponentsMap, BnpTypeEnum.PENALTY);
        int totalLeftPrepaymentFee = AccountingOperationUtil.getComponentAmount(unpaidComponentsMap, BnpTypeEnum.ADV_SETTLE_FEE);
        int totalLeftLateFee = AccountingOperationUtil.getComponentAmount(unpaidComponentsMap, BnpTypeEnum.LATE_FEE);
        int totalLeftCompound = AccountingOperationUtil.getComponentAmount(unpaidComponentsMap, BnpTypeEnum.COMPOUND);
        int totalLeftAmcFee = AccountingOperationUtil.getComponentAmount(unpaidComponentsMap, BnpTypeEnum.AMC_FEE);

        // 各成分调整金额
        int totalAdjustPrincipal = 0;
        int totalAdjustFee = 0;
        int totalAdjustWarrantyFee = 0;
        int totalAdjustInterest = 0;
        int totalAdjustPrepaymentFee = 0;
        int totalAdjustLateFee = 0;
        int totalAdjustCompound = 0;
        int totalAdjustAmcFee = 0;

        if (Objects.nonNull(accountAdjustDetailResp)) {
            totalAdjustFee = Optional.ofNullable(accountAdjustDetailResp.getTotalAdjustFee()).orElse(0);
            totalAdjustWarrantyFee = Optional.ofNullable(accountAdjustDetailResp.getTotalAdjustWarrantyFee()).orElse(0);
            totalAdjustInterest = Optional.ofNullable(accountAdjustDetailResp.getTotalAdjustInterest()).orElse(0);
            totalAdjustPrepaymentFee = Optional.ofNullable(accountAdjustDetailResp.getTotalAdjustEarlySettle()).orElse(0);
            totalAdjustLateFee = Optional.ofNullable(accountAdjustDetailResp.getTotalAdjustLateFee()).orElse(0);
            totalAdjustAmcFee = Optional.ofNullable(accountAdjustDetailResp.getTotalAdjustAmcFee()).orElse(0);
        }
        adjustComponentInfos.add(new OrderComponentsInfo.AdjustComponentInfo(ComponentsEnum.PRINCIPAL, totalScheduledPrincipal, totalLeftPrincipal, totalAdjustPrincipal));
        adjustComponentInfos.add(new OrderComponentsInfo.AdjustComponentInfo(ComponentsEnum.FEE, totalScheduledFee, totalLeftFee, totalAdjustFee));
        adjustComponentInfos.add(new OrderComponentsInfo.AdjustComponentInfo(ComponentsEnum.WARRANTY_FEE, totalScheduledWarrantyFee, totalLeftWarrantyFee, totalAdjustWarrantyFee));
        adjustComponentInfos.add(new OrderComponentsInfo.AdjustComponentInfo(ComponentsEnum.AMC_FEE, totalScheduledAmcFee, totalLeftAmcFee, totalAdjustAmcFee));
        adjustComponentInfos.add(new OrderComponentsInfo.AdjustComponentInfo(ComponentsEnum.INTEREST, totalScheduledInterest, totalLeftInterest, totalAdjustInterest));
        adjustComponentInfos.add(new OrderComponentsInfo.AdjustComponentInfo(ComponentsEnum.EARLY_SETTLE_FEE, totalScheduledPrepaymentFee, totalLeftPrepaymentFee, totalAdjustPrepaymentFee));
        adjustComponentInfos.add(new OrderComponentsInfo.AdjustComponentInfo(ComponentsEnum.LATE_FEE, totalScheduledLateFee, totalLeftLateFee, totalAdjustLateFee));
        adjustComponentInfos.add(new OrderComponentsInfo.AdjustComponentInfo(ComponentsEnum.COMPOUND_INTEREST, totalScheduledCompound, totalLeftCompound, totalAdjustCompound));
        orderComponentsInfo.setAdjustComponentInfos(adjustComponentInfos);
        // 计算订单维度金额
        int totalScheduledAmount = totalScheduledPrincipal + totalScheduledFee + totalScheduledWarrantyFee + totalScheduledAmcFee + totalScheduledInterest + totalScheduledPrepaymentFee + totalScheduledLateFee + totalScheduledCompound;
        int totalLeftAmount = totalLeftPrincipal + totalLeftFee + totalLeftWarrantyFee + totalLeftAmcFee + totalLeftInterest + totalLeftPrepaymentFee + totalLeftLateFee + totalLeftCompound;
        int totalAdjustAmount = totalAdjustPrincipal + totalAdjustFee + totalAdjustWarrantyFee + totalAdjustAmcFee + totalAdjustInterest + totalAdjustPrepaymentFee + totalAdjustLateFee + totalAdjustCompound;
        orderComponentsInfo.setScheduledAmount(totalScheduledAmount);
        orderComponentsInfo.setLeftAmount(totalLeftAmount);
        orderComponentsInfo.setAdjustAmount(totalAdjustAmount);
        orderComponentsInfo.setAfterLeftAmount(totalLeftAmount - totalAdjustAmount);
        orderComponentsInfo.setAfterScheduledAmount(totalScheduledAmount - totalAdjustAmount);
        log.info("订单号{},订单未还成分明细:{}， 订单调整明细：{}, 计算结果{}", order, JSON.toJSONString(unpaidComponentsMap), JSON.toJSONString(accountAdjustDetailResp), JSON.toJSONString(orderComponentsInfo));
        return orderComponentsInfo;

    }

    /**
     * 订单调账明细
     * @param accountAdjustBo
     * @return
     */
    public Map<String, AccountAdjustDetailResp> getWorkOrderAdjustInfo(AccountAdjustBo accountAdjustBo) {
        List<AccountAdjustDetailResp> respList = Lists.newArrayList();
        if (Objects.nonNull(accountAdjustBo) && CollectionUtils.isNotEmpty(accountAdjustBo.getAccountAdjustTransLogInfos())) {
            Map<String, List<AccountAdjustBo.AccountAdjustTransLogInfo>> orderCollect = accountAdjustBo.getAccountAdjustTransLogInfos().stream()
                    .collect(Collectors.groupingBy(AccountAdjustBo.AccountAdjustTransLogInfo::getStageOrderNo));
            orderCollect.forEach((orderNo, accountAdjustTransLogInfos) -> {
                AccountAdjustDetailResp detailResp = new AccountAdjustDetailResp();
                detailResp.setStageOrderNo(orderNo);
                AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
                // 组装工单-订单信息
                accountAdjustService.encapsulateRespdata(detailResp, workOrderInfo, accountAdjustTransLogInfos);
                respList.add(detailResp);
            });
        }
        return respList.stream().collect(Collectors.toMap(AccountAdjustDetailResp::getStageOrderNo, Function.identity()));
    }

    /**
     * 校验调账最大可调金额
     * @param startWorkOrderReq
     * @param byUidBillsV2
     */
    public void checkAdjustAmount(StartWorkOrderReq startWorkOrderReq, TnqBillRespFeignV2 byUidBillsV2) {
        String uid = byUidBillsV2.getLoanList().get(0).getUid();
        List<String> orderNos = byUidBillsV2.getLoanList().stream().map(LoanInfoNewItemFeignV2::getBillNo).distinct().collect(Collectors.toList());
        Integer maxAdjustAmount = getMaxAdjustAmount(startWorkOrderReq, uid, orderNos);
        Integer totalAdjustAmount = getAdjustTotalAmount(startWorkOrderReq);
        log.info("uid:{}, 最大可调金额:{}, 当前调账金额;{}", uid, maxAdjustAmount, totalAdjustAmount);
        if (maxAdjustAmount < totalAdjustAmount) {
            log.warn("异常，uid:{},orderNos:{},maxAdjustAmount{},totalAdjustAmount:{}.提交金额大于最大可调金额", uid, JSON.toJSONString(orderNos), maxAdjustAmount, totalAdjustAmount);
            Checker.throwClientException(Constants.ADJUST_AMOUNT_ERROR);
        }
    }

    /**
     * 获取调账总金额
     * @param startWorkOrderReq
     * @return
     */
    private Integer getAdjustTotalAmount(StartWorkOrderReq startWorkOrderReq) {
        // 调整总手续费变化量,调整总滞纳金变化量,调整总罚息变化量,调整总担保费变化量, 调整总提前结清手续费
        int fee = 0, lateFee = 0, interest = 0, warrantyFee = 0, earlySettle = 0;
        for (StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial : startWorkOrderReq.getOrderInfoList()) {
            // 汇总订单每个成分的调账金额
            for (StartWorkOrderReq.AccountAdjustTrial.PlanInfos planInfos : accountAdjustTrial.getStagePlanInfoList()) {
                Map<ComponentsEnum, StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo> bnpMap = planInfos.getAdjustComponentInfos().stream()
                        .collect(Collectors.toMap(StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo::getComponents, Function.identity()));
                fee += accountAdjustService.getAdjustAmount(bnpMap, ComponentsEnum.FEE);
                lateFee += accountAdjustService.getAdjustAmount(bnpMap, ComponentsEnum.LATE_FEE);
                interest += accountAdjustService.getAdjustAmount(bnpMap, ComponentsEnum.INTEREST);
                warrantyFee += accountAdjustService.getAdjustAmount(bnpMap, ComponentsEnum.WARRANTY_FEE);
                earlySettle += accountAdjustService.getAdjustAmount(bnpMap, ComponentsEnum.EARLY_SETTLE_FEE);
            }
        }
        int totalAdjustAmount = fee + lateFee + interest + warrantyFee + earlySettle;
        log.info("startWorkOrderReq:{},订单调账总金额:{}, fee:{}, lateFee:{}, interest:{}, warrantyFee:{},earlySettle:{}", JSON.toJSONString(startWorkOrderReq), totalAdjustAmount, fee, lateFee, interest, warrantyFee, earlySettle);
        return totalAdjustAmount;
    }

    /**
     * 获取订单最大可调减金额
     *
     * @param startWorkOrderReq
     * @param uid
     * @param orderNos
     * @return
     */
    public Integer getMaxAdjustAmount(StartWorkOrderReq startWorkOrderReq, String uid, List<String> orderNos) {
        QueryCustomerOrderInfoReq queryCustomerOrderInfoReq = QueryCustomerOrderInfoReq.builder()
                .requestType(startWorkOrderReq.getRequestType())
                .adjustDirection(startWorkOrderReq.getAdjustDirection())
                .adjustExceed(startWorkOrderReq.getAdjustExceed())
                .orderType(AjustOrderTypeEnum.ALL)
                .uid(uid)
                .orderNoList(orderNos)
                .adjustType(startWorkOrderReq.getAdjustType())
                .handledId(startWorkOrderReq.getHandledId())
                .orderNo(CollectionUtils.isNotEmpty(orderNos) ? orderNos.get(0) : null)
                .availableAdjustAmount(startWorkOrderReq.getAvailableAdjustAmount())
                .build();
        Integer maxAdjustAmount = 0;
        QueryCustomerOrderInfoResp customerOrderInfoResp = queryCustomerOrderInfo(queryCustomerOrderInfoReq);
        maxAdjustAmount = customerOrderInfoResp.getOrderMaxAdjustAmount();
        log.info("uid:{},最大可调金额为:{},orderNos:{}", uid, maxAdjustAmount, JSON.toJSONString(orderNos));
        log.info("uid最大可调金额为:{},orderNos:{},customerOrderInfoResp:{}", uid, JSON.toJSONString(orderNos), JSON.toJSONString(customerOrderInfoResp));
        return (Objects.isNull(maxAdjustAmount) || maxAdjustAmount < 0) ? 0 : maxAdjustAmount;

    }
}
