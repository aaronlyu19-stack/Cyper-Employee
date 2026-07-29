package cn.caijiajia.accountingoperation.service.manualdeduct.enjoy;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.reserverepay.RepayReserveConfigBo;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OverDueStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.repayreserve.ReserveCommonService;
import cn.caijiajia.accountingoperation.service.repayreserve.enjoy.EnjoyOfflineRepayService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductGroupItem;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.constants.TagTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.sunline.feignclient.model.tnq.ContractInfoFeign;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import cn.sunline.feignclient.model.tnt.stmt.TermListFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 还享花人工扣款公共服务
 * <p>
 * 提供还享花产品人工扣款、线下还款、账单查询、订单校验等公共功能。
 * 包括账期信息查询、订单过滤、试算校验、打包还款校验等核心业务逻辑。
 * </p>
 *
 * @author xiajiyun
 * @date 2021-12-09
 */
@Service
@Slf4j
public class EnjoyCommonService {

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private NegotiateRepayServiceImpl negotiateRepayService;

    @Autowired
    private ReserveCommonService reserveCommonService;

    @Autowired
    private Configs configs;

    @Autowired
    private EnjoyOfflineRepayService enjoyOfflineRepayService;

    /**
     * 获取用户逾期账期信息
     * <p>
     * 默认查询还享花产品的未结清账单
     * </p>
     *
     * @param uid 用户ID
     * @param stmtNoList 账单号列表，不传则查询用户下所有未结清账单
     * @return 账期查询响应结果
     */
    public TNTStmtQueryRespFeign getTntStmtQueryGroup(String uid, List<String> stmtNoList) {
        return getTntStmtQueryGroup(uid, stmtNoList, Constants.U, BusinessTypeEnum.ENJOY_PAY);
    }

    /**
     * 获取用户账期信息
     * <p>
     * 根据还款状态和业务类型查询用户账期信息
     * </p>
     *
     * @param uid 用户ID
     * @param stmtNoList 账单号列表，不传则查询用户下所有未结清账单
     * @param repayStatus 还款状态，U-未结清，S-已结清
     * @param businessTypeEnum 业务类型
     * @return 账期查询响应结果
     */
    public TNTStmtQueryRespFeign getTntStmtQueryGroup(String uid,
                                                      List<String> stmtNoList,
                                                      String repayStatus,
                                                      BusinessTypeEnum businessTypeEnum) {
        // 获取产品组
        PFProductGroupItem pfProductGroupItem = tnqBillClientProxy.queryProductGroupCd(businessTypeEnum);

        // 根据uid获取还享花合同列表
        List<ContractInfoFeign> contrList = tnqBillClientProxy.selectContractList(uid, Collections.singletonList(pfProductGroupItem.getProductGroupCd()));
        Checker.checkAndThrowException(CollectionUtils.isEmpty(contrList), "未找到该用户还享花合同信息");
        // 合同号
        String contrNo = contrList.get(0).getContrNo();

        // 获取账期信息
        TNTStmtQueryRespFeign tntStmtQueryRespFeign = tnqBillClientProxy.tntStmtQueryGroup(contrNo, repayStatus, stmtNoList);
        if (Objects.isNull(tntStmtQueryRespFeign) || CollectionUtils.isEmpty(tntStmtQueryRespFeign.getStmtList())) {
            throw new CjjClientException(9999, ErrorResponseConstants.UNPAID_STATE_NOT_EXIST);
        }
        return tntStmtQueryRespFeign;
    }


    /**
     * 根据uid、账单号获取订单号列表
     *
     * @param uid 用户ID
     * @param stmtNoList 账单号列表
     * @return 订单号列表
     */
    public List<String> getOrderNoList(String uid, List<String> stmtNoList) {
        // 获取账期信息
        TNTStmtQueryRespFeign tntStmtQueryRespFeign = getTntStmtQueryGroup(uid, stmtNoList);
        List<String> orderNoList = getOrderNoList(tntStmtQueryRespFeign);
        log.debug("getOrderNoList = {}", JSON.toJSONString(orderNoList));
        return orderNoList;
    }

    /**
     * 根据账单信息获取订单号列表
     *
     * @param tntStmtQueryRespFeign 账单查询响应结果
     * @return 订单号列表
     */
    public List<String> getOrderNoList(TNTStmtQueryRespFeign tntStmtQueryRespFeign) {
        List<String> resultList = new ArrayList<>();
        List<StmtListFeign> stmtList = tntStmtQueryRespFeign.getStmtList();
        for (StmtListFeign stmtListFeign : stmtList) {
            List<String> collect = stmtListFeign.getTermList().stream().map(TermListFeign::getBillNo).distinct().collect(Collectors.toList());
            resultList.addAll(collect);
        }
        return resultList;
    }

    /**
     * 根据账单信息获取分期ID列表
     *
     * @param tntStmtQueryRespFeign 账单查询响应结果
     * @return 分期ID列表
     */
    private List<String> getTermId(TNTStmtQueryRespFeign tntStmtQueryRespFeign) {
        List<String> resultList = Lists.newArrayList();
        List<StmtListFeign> stmtList = tntStmtQueryRespFeign.getStmtList();
        for (StmtListFeign stmtListFeign : stmtList) {
            List<String> collect = stmtListFeign.getTermList().stream().map(TermListFeign::getTermId).distinct().collect(Collectors.toList());
            resultList.addAll(collect);
        }
        return resultList;
    }

    /**
     * 根据uid、账单号获取扣款类型
     * <p>
     * 根据账单还款日判断是逾期扣款还是结清扣款
     * </p>
     *
     * @param uid 用户ID
     * @param stmtNoList 账单号列表
     * @return 扣款类型，O-逾期扣款，A-结清扣款
     */
    public String getDeductQueryType(String uid, List<String> stmtNoList) {
        // 获取账期信息
        TNTStmtQueryRespFeign tntStmtQueryRespFeign = getTntStmtQueryGroup(uid, stmtNoList);
        List<StmtListFeign> stmtList = tntStmtQueryRespFeign.getStmtList();
        List<Date> pmtDueDateCollect = stmtList.stream().map(StmtListFeign::getPmtDueDate).collect(Collectors.toList());
        List<String> overDueList = new ArrayList<>();
        for (Date pmtDueDate : pmtDueDateCollect) {
            overDueList.add(ManualDeductCommonService.conversionIsOverDue(pmtDueDate));
        }
        log.debug("overDueList = {}", JSON.toJSONString(overDueList));
        if (overDueList.contains(OverDueStatusEnum.N.name()) || overDueList.contains(OverDueStatusEnum.U.name())) {
            return "A";
        }
        return "O";
    }


    /**
     * 根据订单号获取分期信息
     *
     * @param orderNo 订单号列表
     * @return 订单分期信息列表
     */
    public List<LoanInfoNewItemFeign> getOrderNoInfoTnqBill(List<String> orderNo) {
        //查询订单
        List<LoanInfoNewItemFeign> loanList = tnqBillClientProxy.findByBills(orderNo, RangeType.T).getLoanList();
        Checker.checkAndThrowException(CollectionUtils.isEmpty(loanList), ErrorResponseConstants.STAGE_ORDER_NOT_EXIST_MSG);
        return loanList;
    }

    /**
     * 根据账单信息获取分期信息
     * <p>
     * 查询订单信息并过滤已结清、已出让和预出让的订单
     * </p>
     *
     * @param tntStmtQueryGroup 账单查询响应结果
     * @return 订单分期信息列表
     */
    public List<LoanInfoNewItemFeign> getStmtInfoTnqBill(TNTStmtQueryRespFeign tntStmtQueryGroup) {
        // 获取订单号
        List<String> orderNoList = getOrderNoList(tntStmtQueryGroup);
        // 查询订单信息
        List<LoanInfoNewItemFeign> orderNoInfoTnqBill = getOrderNoInfoTnqBill(orderNoList);
        // 校验分期状态
        filterPayOffOrder(orderNoInfoTnqBill);
        // 过滤已经出让的订单
        filterSoldedOrder(orderNoInfoTnqBill);
        // 过滤已经预出让的订单
        filterPreSoldedOrder(orderNoInfoTnqBill);
        return orderNoInfoTnqBill;
    }

    /**
     * 过滤预出让订单
     * <p>
     * 移除processTagType为PRE_SOLD的订单
     * </p>
     *
     * @param itemFeigns 订单分期信息列表
     */
    public void filterPreSoldedOrder(List<LoanInfoNewItemFeign> itemFeigns) {
            itemFeigns.removeIf(itemFeign-> StringUtils.isNotBlank(itemFeign.getProcessTagType()) && StringUtils.equals(itemFeign.getProcessTagType(), TagTypeEnum.PRE_SOLD.name()));
    }

    /**
     * 根据试算结果获取分期信息
     *
     * @param enjoyTrailBOS 试算结果列表
     * @return 订单分期信息列表
     */
    public List<LoanInfoNewItemFeign> getOrderInfoByTrail(List<EnjoyTrailBO> enjoyTrailBOS) {
        // 获取订单号
        List<String> orderNoList = enjoyTrailBOS.stream().map(EnjoyTrailBO::getOrderNo).distinct().collect(Collectors.toList());
        // 查询订单信息
        return getOrderNoInfoTnqBill(orderNoList);
    }

    /**
     * 过滤已经结清的订单
     * <p>
     * 移除状态为PAY_OFF的分期，并移除所有分期都已结清的订单
     * </p>
     *
     * @param itemFeign 订单分期信息列表
     */
    public void filterPayOffOrder(List<LoanInfoNewItemFeign> itemFeign) {
        for (LoanInfoNewItemFeign loanInfoNewItemFeign : itemFeign) {
            loanInfoNewItemFeign.getTermList().removeIf(v -> StringUtils.equals(StagePlanStatusEnum.PAY_OFF.name(),
                    OrderStatusConverter.termStatus2StagePlanStatus(v)));
        }
        itemFeign.removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
        if (CollectionUtils.isEmpty(itemFeign)) {
            throw new CjjClientException(9999, ErrorResponseConstants.UNPAID_STATE_NOT_EXIST);
        }
    }


    /**
     * 根据分期ID列表过滤分期
     * <p>
     * 保留termIdList中指定的分期，移除其他分期
     * </p>
     *
     * @param itemFeign 订单分期信息列表
     * @param termIdList 要保留的分期ID列表
     */
    public void filterTermId(List<LoanInfoNewItemFeign> itemFeign, List<String> termIdList) {
        itemFeign.forEach(loanInfoNewItemFeign -> {
            loanInfoNewItemFeign.getTermList().removeIf(o -> !termIdList.contains(o.getTermId()));
        });
        itemFeign.removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
        if (CollectionUtils.isEmpty(itemFeign)) {
            throw new CjjClientException(9999, ErrorResponseConstants.UNPAID_STATE_NOT_EXIST);
        }
    }


    /**
     * 校验账单下是否包含了锁单分期
     * <p>
     * 检查账单中的分期是否有正在扣款的（payFlag=Y），如果有则抛出异常
     * </p>
     *
     * @param enjoyManualDeductContext 扣款上下文
     * @param orderNoInfoTnqBill 订单分期信息列表
     */
    public void checkStmtPayFlag(EnjoyManualDeductContext enjoyManualDeductContext,
                                 List<LoanInfoNewItemFeign> orderNoInfoTnqBill) {
        List<String> stmtNoList = enjoyManualDeductContext.getStmtNoList();
        List<LoanTermNewItemFeign> payFlagList = Lists.newArrayList();

        // 分期还款中
        orderNoInfoTnqBill.forEach(loanInfoNewItemFeign -> {
            List<LoanTermNewItemFeign> collect = loanInfoNewItemFeign.getTermList()
                    .stream().filter(o -> Constants.Y.equals(o.getPayFlag()))
                    .collect(Collectors.toList());
            payFlagList.addAll(collect);
        });

        if (CollectionUtils.isEmpty(payFlagList)) {
            return;
        }
        // 获取账单信息
        TNTStmtQueryRespFeign tntStmtQueryGroup = getTntStmtQueryGroup(enjoyManualDeductContext.getUid(), stmtNoList);
        // 账单下的分期
        Map<String, List<TermListFeign>> termIdMap = tntStmtQueryGroup.getStmtList().stream().collect(Collectors.toMap(StmtListFeign::getStmtNo, StmtListFeign::getTermList));
        // 校验
        termIdMap.forEach((s, termListFeigns) -> {
            termListFeigns.forEach(termListFeign -> {
                boolean b = payFlagList.stream()
                        .anyMatch(p -> termListFeign.getTermId().equals(p.getTermId()) && Constants.Y.equals(p.getPayFlag()));
                Checker.checkAndThrowException(b, String.format("[%s]账期订单[%s]正在扣款中，请稍后再试", s, termListFeign.getBillNo()));
            });
        });

    }


    /**
     * 获取客户信息
     *
     * @param uid 用户ID
     * @param customerNo 客户号
     * @param mobileNo 手机号
     * @return 客户信息
     */
    public CustomerInfoRes getCustomerInfo(String uid, String customerNo, String mobileNo) {
        OrderInfoQueryByUserReq req = new OrderInfoQueryByUserReq();
        req.setUid(uid);
        req.setCustomerNo(customerNo);
        req.setPhoneNum(mobileNo);
        log.debug("查询客户信息, 入参 = {}", JSON.toJSONString(req));
        CustomerInfoRes customerInfoRes = personasFeignClientProxy.find(req);
        Checker.checkAndThrowException(Objects.isNull(customerInfoRes), ErrorResponseConstants.USER_QUERY_ERROR_MSG);
        return customerInfoRes;
    }

    /**
     * 获取客户信息
     * <p>
     * 根据uid或客户号查询客户信息
     * </p>
     *
     * @param uid 用户ID（可选）
     * @param customerNo 客户号（可选）
     * @return 客户信息
     */
    public CustomerInfoRes getCustomerInfo(String uid, String customerNo) {
        OrderInfoQueryByUserReq req = new OrderInfoQueryByUserReq();
        if(StringUtils.isNotEmpty(uid)) {
            req.setUid(uid);
        }
        if(StringUtils.isNotEmpty(customerNo)) {
            req.setCustomerNo(customerNo);
        }
        log.debug("查询客户信息, 入参 = {}", JSON.toJSONString(req));
        CustomerInfoRes customerInfoRes = personasFeignClientProxy.find(req);
        Checker.checkAndThrowException(Objects.isNull(customerInfoRes), ErrorResponseConstants.USER_QUERY_ERROR_MSG);
        return customerInfoRes;
    }

    /**
     * 试算校验
     * <p>
     * 校验还款阶段试算金额与提交金额是否一致，
     * 并校验试算阶段金额与提交金额是否一致
     * </p>
     *
     * @param trailRepayAmountList 还款阶段试算结果
     * @param enjoyTrailBOS 试算阶段试算结果
     * @param submitRepayAmount 提交的实还金额
     * @param parRepaymentFlag 部分还款标识
     */
    public void checkEnjoyTrail(List<EnjoyTrailBO> trailRepayAmountList,
                                List<EnjoyTrailBO> enjoyTrailBOS,
                                Integer submitRepayAmount, String parRepaymentFlag) {
        // 还款阶段-试算后的实还
        int trailRepayAmount = trailRepayAmountList.stream().mapToInt(value -> IntegerUtil.nullToZeroInt(value.getRepayAmount())).sum();
        log.debug("submitRepayAmount = {}, trailRepayAmount = {}", submitRepayAmount, trailRepayAmount);
        String errorMsg = Constants.Y.equals(parRepaymentFlag) ? "分期发生了变化，请重新试算" : "提交金额与试算金额不一致，请核对";
        Checker.checkAndThrowException(submitRepayAmount != trailRepayAmount, errorMsg);

        // 试算阶段-实还
        if (StringUtils.isBlank(parRepaymentFlag) || Constants.N.equals(parRepaymentFlag)){
            int enjoyTrailRepayAmount = enjoyTrailBOS.stream().mapToInt(enjoyTrailBO -> IntegerUtil.nullToZeroInt(enjoyTrailBO.getRepayAmount())).sum();
            log.debug("submitRepayAmount = {}, enjoyTrailRepayAmount = {}", submitRepayAmount, enjoyTrailRepayAmount);
            Checker.checkAndThrowException(submitRepayAmount != enjoyTrailRepayAmount, ErrorResponseConstants.STAGE_PLAN_CHANGED);
        }
    }

    /**
     * 账期号格式转换
     * <p>
     * 将账期号格式从yyyyMM转换为yyyy-MM
     * </p>
     *
     * @param stmtNo 账期号，格式为yyyyMM
     * @return 格式化后的账期号，格式为yyyy-MM
     */
    public static String convertStmtNo(String stmtNo) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(stmtNo).insert(4, "-");
        return stringBuffer.toString();
    }

    /**
     * 提示信息处理
     * <p>
     * 从错误消息中提取实际的业务错误信息，去除技术性错误提示
     * </p>
     *
     * @param errorMsg 原始错误消息
     * @return 处理后的错误消息
     */
    public static String standardErrorMsg(String errorMsg) {
        log.debug("errorMsg = {}", errorMsg);
        if (StringUtils.isBlank(errorMsg)) {
            return errorMsg;
        }
        try {
            String oldErrorMsg = errorMsg;
            errorMsg = StringUtils.substringBetween(errorMsg, "\"message\":\"", "\",\"status\"");
            if (StringUtils.isBlank(errorMsg)) {
                errorMsg = oldErrorMsg;
            }
        } catch (Exception e) {
            log.warn("返回结果解析异常：", e);
        }
        return errorMsg.replace("业务流执行process用户主动设置状态为ERROR，原因：", "");

    }


    /**
     * 校验跨账单
     * <p>
     * 验证要还款的账单列表是否符合跨账期还款规则，
     * 暂不支持跨账期还款，只能连续从��早账期开始还款
     * </p>
     *
     * @param stmtList 要还款的账单列表
     * @param uid 用户ID
     */
    public void checkSpanStmt(List<String> stmtList, String uid) {
        TNTStmtQueryRespFeign tntStmtQueryGroup = getTntStmtQueryGroup(uid, null);
        List<String> enjoyTrailCollect = tntStmtQueryGroup.getStmtList().stream().map(StmtListFeign::getStmtNo).distinct().collect(Collectors.toList());
        Checker.checkAndThrowException(enjoyTrailCollect.size() < stmtList.size(), "账单发生变化，请重新试算提交");
        // 重排序
        enjoyTrailCollect.sort(Comparator.naturalOrder());
        stmtList.sort(Comparator.naturalOrder());

        for (int i = 0; i < stmtList.size(); i++) {
            Checker.checkAndThrowException(!stmtList.get(i).equals(enjoyTrailCollect.get(i)), "暂不支持跨账期还款");
        }
    }

    /**
     * 校验协商还款中
     * <p>
     * 检查订单列表中是否存在协商还款中的订单，
     * 如果存在且人工扣款不支持协商还款，则抛出异常
     * </p>
     *
     * @param orderNoInfoTnqBill 订单分期信息列表
     */
    public void checkNegotiating(List<LoanInfoNewItemFeign> orderNoInfoTnqBill) {
        if (!manualDeductCommonService.checkManualDeductSupportNegotiate()) {
            boolean anyMatch = orderNoInfoTnqBill.stream().anyMatch(e -> negotiateRepayService.checkOrderNegotiating(e));
            Checker.checkAndThrowException(anyMatch, ErrorResponseConstants.NEGOTIATING_STATE_EXISTED);

        }
    }

    /**
     * 检查业务类型
     * <p>
     * 校验订单的业务类型是否与期望的业务类型一致
     * </p>
     *
     * @param businessTypeEnum 期望的业务类型
     * @param billNo 订单号
     * @param errorMsg 业务类型不匹配时的错误提示
     */
    public void checkBusinessType(BusinessTypeEnum businessTypeEnum, String billNo, String errorMsg) {
        LoanInfoNewItemFeign loanInfoNewItemFeign = tnqBillClientProxy.findByBill(billNo, RangeType.L);
        if (Objects.nonNull(businessTypeEnum)) {
            Checker.checkAndThrowException(!businessTypeEnum.name().equals(loanInfoNewItemFeign.getBusinessType()), errorMsg);
        }
    }

    /**
     * 根据条件过滤结清分期或者逾期分期
     * <p>
     * 当扣款标签为O（逾期扣款）时，过滤掉未逾期的分期
     * </p>
     *
     * @param orderNoInfoTnqBill 订单分期信息列表
     * @param deductTag 扣款标签，O-逾期扣款
     */
    public void filterTermByDeductTag(List<LoanInfoNewItemFeign> orderNoInfoTnqBill, String deductTag) {
        if (DeductTagEnum.O.name().equals(deductTag)) {
            orderNoInfoTnqBill.stream().forEach(loanInfoNewItemFeign -> {
                loanInfoNewItemFeign.getTermList().removeIf(item -> DateUtil.compareDate(item.getPmtDueDate(), new Date()) >= 0);
            });
        }
        orderNoInfoTnqBill.removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
        if (CollectionUtils.isEmpty(orderNoInfoTnqBill)) {
            throw new CjjClientException(9999, ErrorResponseConstants.UNPAID_STATE_NOT_EXIST);
        }

    }

    /**
     * 过滤订单信息
     * <p>
     * 执行一系列校验和过滤：
     * 1. 校验协商还款状态
     * 2. 过滤已结清订单
     * 3. 过滤已出让订单
     * 4. 过滤预出让订单
     * 5. 校验账单锁单状态
     * </p>
     *
     * @param enjoyManualDeductContext 扣款上下文
     * @return 过滤后的订单分期信息列表
     */
    public List<LoanInfoNewItemFeign> checkAndGetLoanInfo(EnjoyManualDeductContext enjoyManualDeductContext) {
        // 查询订单
        List<LoanInfoNewItemFeign> orderNoInfoTnqBill = getOrderNoInfoTnqBill(enjoyManualDeductContext.getOrderNoList());
        // 校验是否存在协商还款中订单
        checkNegotiating(orderNoInfoTnqBill);
        // 过滤已经结清的订单
        filterPayOffOrder(orderNoInfoTnqBill);
        // 过滤已经出让的订单
        filterSoldedOrder(orderNoInfoTnqBill);
        // 过滤已经预出让的订单
        filterPreSoldedOrder(orderNoInfoTnqBill);
        // 校验账单下是否包含了锁单分期
        checkStmtPayFlag(enjoyManualDeductContext, orderNoInfoTnqBill);
        log.debug("过滤后订单信息[{}]", JSON.toJSONString(orderNoInfoTnqBill));
        return orderNoInfoTnqBill;
    }

    /**
     * 过滤已经出让的订单
     * <p>
     * 移除状态为SOLD（已出让）的分期，并移除所有分期都已出让的订单
     * </p>
     *
     * @param itemFeign 订单分期信息列表
     */
    public void filterSoldedOrder(List<LoanInfoNewItemFeign> itemFeign) {
        for (LoanInfoNewItemFeign loanInfoNewItemFeign : itemFeign) {
            loanInfoNewItemFeign.getTermList().removeIf(v -> StringUtils.equals(StagePlanStatusEnum.SOLD.name(),
                    OrderStatusConverter.termStatus2StagePlanStatus(v)));
        }
        itemFeign.removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
        if (CollectionUtils.isEmpty(itemFeign)) {
            throw new CjjClientException(9999, ErrorResponseConstants.UNPAID_STATE_NOT_EXIST);
        }
    }

    /**
     * 增强扣款信息
     * <p>
     * 根据扣款类型补充账单号和分期信息
     * </p>
     *
     * @param enjoyManualDeductContext 扣款上下文
     * @param orderNoInfoTnqBill 订单分期信息列表
     */
    public void enhanceEnjoyManualDeductInfo(EnjoyManualDeductContext enjoyManualDeductContext, List<LoanInfoNewItemFeign> orderNoInfoTnqBill) {
        // 订单信息处理
        if (TradeTypeEnum.ORDER.equals(enjoyManualDeductContext.getTradeType())) {
            // 根据条件过滤结清分期或者逾期分期
            filterTermByDeductTag(orderNoInfoTnqBill, enjoyManualDeductContext.getDeductTag());
            // 获取账单信息
            List<String> stmtNoList = getStmtNoListFromOrderNoInfo(orderNoInfoTnqBill);
            // 获取分期信息
            List<TrailOrderInfo> trailOrderInfos = getTrailOrderInfo(orderNoInfoTnqBill);
            enjoyManualDeductContext.setStmtNoList(stmtNoList);
            enjoyManualDeductContext.setRequestOrderInfoList(trailOrderInfos);
        }
        log.debug("stmtNoList[{}], orderNoList[{}], trailOrderInfos[{}]", enjoyManualDeductContext.getStmtNoList(), enjoyManualDeductContext.getOrderNoList(), JSON.toJSONString(enjoyManualDeductContext.getRequestOrderInfoList()));
    }

    /**
     * 获取分期信息
     * <p>
     * 将订单分期信息转换为试算订单信息
     * </p>
     *
     * @param orderNoInfoTnqBill 订单分期信息列表
     * @return 试算订单信息列表
     */
    public List<TrailOrderInfo> getTrailOrderInfo(List<LoanInfoNewItemFeign> orderNoInfoTnqBill) {
        List<TrailOrderInfo> orderInfos = Lists.newArrayList();
        for (LoanInfoNewItemFeign loanInfoNewItemFeign : orderNoInfoTnqBill) {
            List<TrailOrderInfo> collect = loanInfoNewItemFeign.getTermList().stream().map(loanTermNewItemFeign -> TrailOrderInfo.builder()
                    .orderNo(loanInfoNewItemFeign.getBillNo())
                    .stagePlanNo(loanTermNewItemFeign.getTermId())
                    .stageNo(Integer.valueOf(loanTermNewItemFeign.getTermNo()))
                    .build()).collect(Collectors.toList());
            orderInfos.addAll(collect);
        }
        return orderInfos;
    }

    /**
     * 获取分期信息（从线下还款预约详情）
     * <p>
     * 将线下还款预约详情转换为试算订单信息
     * </p>
     *
     * @param offlineRepayReserveDetailItems 线下还款预约详情列表
     * @return 试算订单信息列表
     */
    public List<TrailOrderInfo> getTrailOrderInfoByOfflineRepayReserveDetailItems(List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems) {
        return offlineRepayReserveDetailItems.stream().map(offlineRepayReserveDetailItem -> TrailOrderInfo.builder()
                .orderNo(offlineRepayReserveDetailItem.getOrderNo())
                .stagePlanNo(offlineRepayReserveDetailItem.getStagePlanNo())
                .stageNo(offlineRepayReserveDetailItem.getStageNo())
                .build()).collect(Collectors.toList());
    }


    /**
     * 获取账单号列表（从订单信息）
     *
     * @param orderNoInfoTnqBill 订单分期信息列表
     * @return 账单号列表（去重）
     */
    public List<String> getStmtNoListFromOrderNoInfo(List<LoanInfoNewItemFeign> orderNoInfoTnqBill) {
        return orderNoInfoTnqBill.stream().map(LoanInfoNewItemFeign::getTermList).flatMap(List::stream).map(LoanTermNewItemFeign::getStmtNo).distinct().collect(Collectors.toList());
    }

    /**
     * 收集账单号（从订单号）
     * <p>
     * 根据订单号查询订单信息并提取账单号
     * </p>
     *
     * @param orderNoList 订单号列表
     * @return 账单号列表
     */
    public List<String> getStmtNoListFromOrderNo(List<String> orderNoList) {
        // 查询订单
        List<LoanInfoNewItemFeign> orderNoInfoTnqBill = getOrderNoInfoTnqBill(orderNoList);
        List<String> stmtNoList = getStmtNoListFromOrderNoInfo(orderNoInfoTnqBill);
        return stmtNoList;
    }

    /**
     * 检查账期中的订单是否在线下还款中
     * <p>
     * 查询账期中的所有订单，检查是否有正在线下还款的订单
     * </p>
     *
     * @param uid 用户ID
     * @param stmtNoList 账单号列表
     * @param tradeType 交易类型
     */
    public void checkIsOfflineReserving(String uid, List<String> stmtNoList, TradeTypeEnum tradeType) {
        // 获取账期中所有订单号
        List<String> orderNoList = getOrderNoList(uid, stmtNoList);
        // 查询订单
        List<LoanInfoNewItemFeign> orderNoInfoTnqBill = getOrderNoInfoTnqBill(orderNoList);
        Optional<LoanInfoNewItemFeign> anyMatch = orderNoInfoTnqBill.stream().filter(reserveCommonService::isOfflineReserving).findAny();
        if (anyMatch.isPresent()) {
            LoanInfoNewItemFeign loanInfoNewItemFeign = anyMatch.get();
            Checker.checkAndThrowException(TradeTypeEnum.ORDER == tradeType, ErrorResponseConstants.OFFLINE_REPAYING_ORDER);
            Checker.checkAndThrowException(TradeTypeEnum.STMT == tradeType, String.format(ErrorResponseConstants.OFFLINE_REPAYING_STMT, loanInfoNewItemFeign.getBillNo()));
        }
    }

    /**
     * 账单部分还款灰度开关
     *
     * @return true-开启灰度，false-关闭灰度
     */
    public boolean grayRepayFrontCheck(){
        RepayReserveConfigBo repayReserveConfigBo = configs.getRepayReserveConfigBo();
        return Constants.OPEN.equals(repayReserveConfigBo.getIsRepayFrontCheck());
    }


    /**
     * 账单制打包校验开关
     * <p>
     * 检查是否需要对账单制打包还款进行校验，
     * 灰度内的用户不进行拦截
     * </p>
     *
     * @param uid 用户ID
     * @return true-需要校验，false-不需要校验
     */
    public boolean grayPackageCheck(String uid){
        RepayReserveConfigBo repayReserveConfigBo = configs.getRepayReserveConfigBo();
        List<String> packageNoCheckUidList = repayReserveConfigBo.getPackageNoCheckUidList();
        // 灰度内不拦截
        boolean grayFlag = isGrayFlag(uid, packageNoCheckUidList);
        return Constants.OPEN.equals(repayReserveConfigBo.getIsPackageCheck()) && !grayFlag;
    }

    private static boolean isGrayFlag(String uid, List<String> uidList) {
        if (StringUtils.isBlank(uid) || CollectionUtils.isEmpty(uidList)){
            return false;
        }
        return uidList.stream().anyMatch(uid::startsWith);
    }

    /**
     * 打包校验
     * <p>
     * 校验打包还款规则：
     * 1. 不允许逾期和非逾期打包
     * 2. 账期制不允许非逾期多账期打包（支持一期或者结清）
     * </p>
     *
     * @param uid 用户ID
     * @param stmtNoList 账单号列表
     * @param tradeType 交易类型
     */
    public void validPackgeRepapy(String uid, List<String> stmtNoList, TradeTypeEnum tradeType) {
        // 获取用户未还账期
        List<StmtListFeign> unpaidStmtListFeigns = getTntStmtQueryGroup(uid, null).getStmtList();
        // 过滤账期
        List<StmtListFeign> stmtListFeigns = unpaidStmtListFeigns.stream().filter(stmtListFeign -> stmtNoList.contains(stmtListFeign.getStmtNo())).collect(Collectors.toList());
        // 分组
        Map<Boolean, List<StmtListFeign>> collectMap = stmtListFeigns.stream().collect(Collectors.groupingBy(stmtListFeign -> DateUtil.compareDate(stmtListFeign.getPmtDueDate(), new Date()) < 0 ? Boolean.TRUE : Boolean.FALSE));
        List<StmtListFeign> overDueStmtListFeigns = collectMap.get(Boolean.TRUE);
        List<StmtListFeign> unOverDueStmtListFeigns = collectMap.get(Boolean.FALSE);
        // 不允许逾期非逾期打包
        Checker.checkAndThrowException(CollectionUtils.isNotEmpty(overDueStmtListFeigns) && CollectionUtils.isNotEmpty(unOverDueStmtListFeigns), ErrorResponseConstants.NOT_SUPPORTED_OVERDUE_PACK_CODE);
        // 账期制不允许非逾期多账期打包（支持一期或者结清）
        if (TradeTypeEnum.STMT == tradeType) {
            if (CollectionUtils.isNotEmpty(unOverDueStmtListFeigns) && (unOverDueStmtListFeigns.size() > 1 && unOverDueStmtListFeigns.size() < unpaidStmtListFeigns.size())) {
                Checker.throwClientException(ErrorResponseConstants.UN_OVERDUE_REPAY_ERROR_CODE);
            }
        }

    }

    /**
     * 组装试算信息
     * <p>
     * 根据试算结果组装返回给前端的试算结果详情
     * </p>
     *
     * @param enjoyTrailBOS 试算结果列表
     * @param uid 用户ID
     * @param respFeign 订单查询响应
     * @param planNoList 分期号列表
     * @param repayAmount 还款金额
     * @return 试算结果分期信息列表
     */
    public List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> getTrialResult(List<EnjoyTrailBO> enjoyTrailBOS, String uid,
                                                                                 TNQBillRespFeign respFeign,
                                                                                 List<String> planNoList,
                                                                                 Integer repayAmount) {
        log.debug("组装试算信息");
        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        Map<String, String> feignMap = loanList.stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, LoanInfoNewItemFeign::getBank));
        Map<String, LoanTermNewItemFeign> stageMap = new HashMap<>();
        Map<String, Integer> leftAmountMap = new HashMap<>();
        // 组装参数
        for (LoanInfoNewItemFeign itemFeign : loanList) {
            List<LoanTermNewItemFeign> termList = itemFeign.getTermList();
            termList.removeIf(t -> !planNoList.contains(t.getTermId()));
            for (LoanTermNewItemFeign it : termList) {
                int leftAmount = it.getBnpList().stream().mapToInt(t -> (Optional.ofNullable(t.getUnpaidAmt())
                        .orElse(BigDecimal.ZERO).intValue())).sum();
                leftAmountMap.put(it.getTermId(), leftAmount);
                // 分期信息
                stageMap.put(it.getTermId(), it);
            }
        }
        // 组装试算返回结果
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> resultPlanInfoList = enjoyTrailBOS.stream().map(p -> {
            // 分期号
            String stagePlanNo = p.getTermId();
            OfflineRepayReserveTrialResp.TrialResultPlanInfo trialResultPlanInfo = new OfflineRepayReserveTrialResp.TrialResultPlanInfo();
            trialResultPlanInfo.setOrderNo(p.getOrderNo());
            trialResultPlanInfo.setBankName(feignMap.get(p.getOrderNo()));
            trialResultPlanInfo.setPlanNo(stagePlanNo);
            trialResultPlanInfo.setStageNo(p.getTermNo()); // 期数
            trialResultPlanInfo.setLeftAmount(leftAmountMap.get(stagePlanNo));
            trialResultPlanInfo.setRepayAmount(p.getRepayAmount());
            // 本金
            trialResultPlanInfo.setPrincipal(p.getLeftPrincipal());
            // 剩余本金
            trialResultPlanInfo.setLeftPrincipalAfterRepay(p.getLeftPrincipalAfterRepay());
            trialResultPlanInfo.setFee(p.getLeftFee());
            trialResultPlanInfo.setWarrantyFee(p.getLeftWarrantyFee());
            trialResultPlanInfo.setLateFee(p.getLeftLateFee());
            trialResultPlanInfo.setInterest(p.getLeftPentyFee());
            trialResultPlanInfo.setEarlySettleFee(p.getLeftEarlySettleFee());
            // 还款日
            trialResultPlanInfo.setRepayDate(stageMap.get(stagePlanNo).getPmtDueDate());
            // 内部担保费
            trialResultPlanInfo.setInLeftWarrantyFee(p.getInLeftWarrantyFee());
            // 外部担保费
            trialResultPlanInfo.setOutLeftWarrantyFee(p.getOutLeftWarrantyFee());
            return trialResultPlanInfo;
        }).collect(Collectors.toList());
        // 结果
        log.debug("uid：{}, repayAmount:{},试算结果：{}", uid, repayAmount, JSON.toJSONString(resultPlanInfoList));
        return resultPlanInfoList;
    }

    /**
     * 校验打包还款
     * <p>
     * 执行打包还款的各项校验：
     * 1. 校验账单制下各订单还款规则
     * 2. 校验不允许跨账单
     * 3. 校验打包还款规则
     * </p>
     *
     * @param stmtNoList 账单号列表
     * @param uid 用户ID
     * @param tradeType 交易类型
     * @param trailBOList 试算结果列表
     * @param repayAmount 还款金额
     */
    public void checkPackgeRepapy(List<String> stmtNoList, String uid, TradeTypeEnum tradeType, List<EnjoyTrailBO> trailBOList, Integer repayAmount) {
        if (grayRepayFrontCheck()) {
            //校验账单制下各订单还款规则
            enjoyOfflineRepayService.checkEnjoyRepay(uid, trailBOList, repayAmount);
            if (grayPackageCheck(uid)) {
                // 校验不允许跨账单
                checkSpanStmt(stmtNoList, uid);
                // 打包校验
                validPackgeRepapy(uid, stmtNoList, tradeType);
            }
        }
    }
}
