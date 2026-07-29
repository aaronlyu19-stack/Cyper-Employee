package cn.caijiajia.accountingoperation.service.repayreserve;


import cn.caijiajia.accountingoperation.bo.reserverepay.ExtendBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.bo.AccountAdjustReserveOrderInfoBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveAdjustTypeEnum;
import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.AccountAdjustReserveCommitReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustWorkOrderReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.constant.RepayFrontTypeEnum;
import cn.caijiajia.accountingoperation.constant.StagePlanStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.integration.AssetLabelFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.CacheService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustV1Service;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feecalculator.common.constant.AdjustDimensionEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustComponentDetail;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AccountAdjustReserveService {
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private AccountAdjustV1Service accountAdjustV1Service;
    @Autowired
    private AccountAdjustService accountAdjustService;
    @Autowired
    private ReserveCommonService reserveCommonService;
    @Autowired
    private AssetLabelFeignClientProxy assetLabelFeignClientProxy;
    @Autowired
    private CacheService cacheService;

    public AdjustOrderCalculateResp reserveAccountAdjustTrial(ReserveAccountAdjustTrialReq reserveReq) {
        String adjustDirection = reserveReq.getAdjustDirection();
        // 要调账的分期列表
        List<String> planNoList = reserveReq.getPlanNoList();
        boolean isTransverse = AdjustDimensionEnum.TRANSVERSE.name().equals(reserveReq.getAdjustDimension());
        // 分期纬度，需要指定分期
        if(isTransverse){
            Checker.checkAndThrowException(CollectionUtils.isEmpty(planNoList), "分期纬度调账,需要勾选分期");
        }

        // 校验调账类型
        boolean adjustDirectionFlag = !AccountAdjustOrderDirectionEnum.DOWN.name().equals(adjustDirection) && !AccountAdjustOrderDirectionEnum.UP.name().equals(adjustDirection);
        Checker.checkAndThrowException(adjustDirectionFlag, "调账类型只能是调减/调增");
        //查询订单
        LoanInfoNewItemFeign itemFeign = tnqBillClientProxy.findByBills(Lists.newArrayList(reserveReq.getStageOrderNo()), RangeType.T).getLoanList().get(0);
        // 过滤已经结清的订单
        filterPayOffOrder(itemFeign);
        AccountAdjustWorkOrderReq workOrderReq = new AccountAdjustWorkOrderReq();
        BeanUtils.copyProperties(reserveReq, workOrderReq);
        Map<BnpTypeEnum, Integer> enumIntegerMap = accountAdjustService.getBnpTypeEnumIntegerMap(itemFeign, itemFeign.getTermList().size());
        //分期计划剩余金额校验
        accountAdjustService.componentAmountCheck(workOrderReq, enumIntegerMap);
        // 分期纬度，过滤指定分期，后面要透传给算费
        if(isTransverse){
            filterTransversePlan(itemFeign, planNoList);
        }
        // 调减
        if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(adjustDirection)) {
            int totalLeftAmount = enumIntegerMap.values().stream().mapToInt(Integer::intValue).sum();
            Checker.checkAndThrowException(reserveReq.getTotalAmount() > totalLeftAmount, "调账总金额不能大于可调成分剩余总金额！");
            // 调用算费系统 算费系统会校验调整总金额
            return accountAdjustV1Service.adjustV1(ParameterThreadLocal.getUid(), reserveReq, itemFeign);
        }
        // 调增
        log.info("调增");

        // 校验：必须有调减才能调增，且调增的金额不能大于总调减
        accountAdjustService.checkAdjustUpTotalAmountUp(reserveReq, itemFeign);
        // 调用算费系统 算费系统会校验调整总金额
        return accountAdjustV1Service.adjustV1(reserveReq, itemFeign);
    }

    public void accountAdjustReserveCommit(AccountAdjustReserveCommitReq commitReq, String invokeFlag) {
        //covertAdjustAfterLeftAmt(commitReq);

        List<AccountAdjustReserveOrderInfoBo> orderInfos = commitReq.getOrderInfos();
        List<String> orderNos = orderInfos.stream().map(AccountAdjustReserveOrderInfoBo::getStageOrderNo).collect(Collectors.toList());
        List<String> planNos = orderInfos.stream().map(AccountAdjustReserveOrderInfoBo::getPlanInfos).flatMap(Collection::stream).map(AccountAdjustPlanInfoDto::getStagePlanNo).collect(Collectors.toList());
        // 校验资方：需要资方试算的订单只允许还逾期或者提前结清
        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUidOrOrder(null, orderNos, RangeType.T);
        reserveCommonService.checkBankTrial(respFeign, planNos);
        String uid = respFeign.getLoanList().get(0).getUid();

        //构建预约还款请求
        OfflineReserveRepayReq reserveRepayReq = buildReserveReq(commitReq, uid);

        List<AccountAdjustPlanInfoDto> planInfos = new ArrayList<>();
        for (AccountAdjustReserveOrderInfoBo orderInfo : orderInfos) {
            planInfos.addAll(orderInfo.getPlanInfos());

            //调账校验
            AccountAdjustWorkOrderReq workOrderReq = new AccountAdjustWorkOrderReq();
            BeanUtils.copyProperties(orderInfo, workOrderReq);
            workOrderReq.setTotalLeftPrinciple(orderInfo.getTotalLeftPrincipal());
            workOrderReq.setAdjustType(commitReq.getAdjustType());
            workOrderReq.setAdjustReason(commitReq.getAdjustReason());
            workOrderReq.setAdjustDirection(commitReq.getAdjustDirection());
            workOrderReq.setAdjustDimension(commitReq.getAdjustDimension());
            workOrderReq.setAnnexPaths(commitReq.getAnnexPaths());
            //计算调整值
            computeAdjAmt(workOrderReq, orderInfo);
            //查询订单信息
            LoanInfoNewItemFeign ordersInfo = accountAdjustService.getLoanCoreOrderInfoOfPayOff(workOrderReq.getStageOrderNo(), RangeType.T.name());
            // 横向调账需要对提交的数据进行处理
            if (AdjustDimensionEnum.TRANSVERSE.name().equals(commitReq.getAdjustDimension())) {
                accountAdjustService.handleTransverseAdjustData(workOrderReq, ordersInfo);
            }
            workOrderReq.getPlanInfos().forEach(planInfo -> planInfo.getAdjustComponentInfos().removeIf(it -> it.getComponents() == ComponentsEnum.PRINCIPAL));
            //校验
            checkAdjust(ParameterThreadLocal.getUid(), workOrderReq, ordersInfo);

            //构建预约还款请求
            reserveRepayReq.setAmount(AmountUtil.null2Zero(reserveRepayReq.getAmount()) + workOrderReq.getTotalLeftAmount());
            reserveRepayReq.setRepayAmount(AmountUtil.null2Zero(reserveRepayReq.getRepayAmount()) + workOrderReq.computeTotalRepay());
            reserveRepayReq.setAccountAdjustAmount(AmountUtil.null2Zero(reserveRepayReq.getAccountAdjustAmount()) + workOrderReq.getTotalAdjustAmount());
            Map<String, LoanTermNewItemFeign> map = tnqBillClientProxy.planNoMap(ordersInfo);
            for (AccountAdjustPlanInfoDto infoDto : workOrderReq.getPlanInfos()) {
                LoanTermNewItemFeign itemFeign = map.get(infoDto.getStagePlanNo());
                OfflineReserveRepayReq.ReserveTerm term = new OfflineReserveRepayReq.ReserveTerm();
                term.setOrderNo(ordersInfo.getBillNo());
                term.setStagePlanNo(infoDto.getStagePlanNo());
                term.setStageNo(Integer.valueOf(itemFeign.getTermNo()));
                term.setRepayDate(itemFeign.getPmtDueDate());
                //使用分期剩余金额计算
                term.setAmount(sumLeftAmt(itemFeign));
                //使用分期剩余金额计算-总调整
                term.setRepayAmount(term.getAmount() - infoDto.computeAdjustAmt());
                reserveRepayReq.getReserveTerms().add(term);
            }
        }
        //保存预约信息
        reserveCommonService.saveReserve(reserveRepayReq, uid, orderNos, planInfos, invokeFlag);
    }

    /**
     * 前端没给调整后剩余应还,用剩余应还和调整金额计算
     * @param commitReq
     */
    private void covertAdjustAfterLeftAmt(AccountAdjustReserveCommitReq commitReq) {
        for (AccountAdjustReserveOrderInfoBo orderInfo : commitReq.getOrderInfos()) {
            int totalAdjustAfterFee=0,totalAdjustAfterWarrantyFee=0,totalAdjustAfterInterest=0,totalAdjustAfterLateFee=0,totalAdjustAfterEarlySettle = 0;
            for (AccountAdjustPlanInfoDto planInfo : orderInfo.getPlanInfos()) {
                for (AccountAdjustPlanInfoDto.AdjustComponentInfo component : planInfo.getAdjustComponentInfos()) {
                    if(ComponentsEnum.PRINCIPAL.equals(component.getComponents())) {
                        continue;
                    }
                    component.setAfterLeftAmount(component.getLeftAmount()-component.getAdjustAmount());
                    switch (component.getComponents()) {
                        case FEE:
                            totalAdjustAfterFee += component.getAfterLeftAmount();
                            break;
                        case WARRANTY_FEE:
                            totalAdjustAfterWarrantyFee += component.getAfterLeftAmount();
                            break;
                        case INTEREST:
                            totalAdjustAfterInterest += component.getAfterLeftAmount();
                            break;
                        case EARLY_SETTLE_FEE:
                            totalAdjustAfterEarlySettle += component.getAfterLeftAmount();
                            break;
                        case LATE_FEE:
                            totalAdjustAfterLateFee += component.getAfterLeftAmount();
                            break;
                        default:
                    }
                }
            }
            orderInfo.setTotalAdjustAfterFee(totalAdjustAfterFee);
            orderInfo.setTotalAdjustAfterWarrantyFee(totalAdjustAfterWarrantyFee);
            orderInfo.setTotalAdjustAfterInterest(totalAdjustAfterInterest);
            orderInfo.setTotalAdjustAfterEarlySettle(totalAdjustAfterEarlySettle);
            orderInfo.setTotalAdjustAfterLateFee(totalAdjustAfterLateFee);
        }
        log.info("预约还款调账请求转化结果:{}",JSON.toJSONString(commitReq));
    }

    private OfflineReserveRepayReq buildReserveReq(AccountAdjustReserveCommitReq commitReq, String uid) {
        OfflineReserveRepayReq reserveRepayReq = reserveCommonService.buildBase(uid);
        reserveRepayReq.setIsAccountAdjust(ReserveAdjustTypeEnum.ADJUST.name());
        reserveRepayReq.setAccountAdjustType(commitReq.getAdjustDirection());
        reserveRepayReq.setAccountAdjustReason(commitReq.getAdjustReason());
        reserveRepayReq.setAdjustGroup(commitReq.getAdjustType());
        reserveRepayReq.setTradeType(TradeTypeEnum.ORDER.name());
        // 扩展参数：调账纬度与文件上传附件路径
        reserveRepayReq.setExtend(JSON.toJSONString(buildExtendBo(commitReq.getAdjustDimension(), commitReq.getAnnexPaths())));
        return reserveRepayReq;
    }

    /**
     * 参数组装
     * @param adjustDimension
     * @param annexPath
     * @return
     */
    public ExtendBo buildExtendBo(String adjustDimension, List<String> annexPath) {
        ExtendBo extendBo = new ExtendBo();
        extendBo.setAdjustDimension(adjustDimension);
        extendBo.setAnnexPath(annexPath);
        return extendBo;
    }

    /**
     * 统计分期剩余未还总金额
     * @param itemFeign
     * @return
     */
    private int sumLeftAmt(LoanTermNewItemFeign itemFeign) {
        return itemFeign.getBnpList().stream().mapToInt(it -> it.getUnpaidAmt().intValue()).sum();
    }

    /**
     * 将期供信息转换为调账分期请求信息（不进行调账）
     *
     * @param termInfo 期供信息
     * @return 调账分期信息
     */
    private AccountAdjustPlanInfoDto convertLoanTermToAdjustPlan(LoanTermNewItemFeign termInfo) {
        AccountAdjustPlanInfoDto result = new AccountAdjustPlanInfoDto();
        // 调账成分
        List<AccountAdjustPlanInfoDto.AdjustComponentInfo> adjustComponentInfos = new ArrayList<>();
        // 成分
        List<LoanBnpNewItemFeign> bnpList = termInfo.getBnpList();
        Map<String, LoanBnpNewItemFeign> bnpMap = bnpList.stream().collect(Collectors.toMap(LoanBnpNewItemFeign::getBnpType, s -> s));
        // 本金成分
        AccountAdjustPlanInfoDto.AdjustComponentInfo principalComponent = new AccountAdjustPlanInfoDto.AdjustComponentInfo();
        principalComponent.setComponents(ComponentsEnum.PRINCIPAL);
        principalComponent.setAdjustAmount(0);
        principalComponent.setLeftAmount(bnpMap.get(BnpTypeEnum.PRINCIPAL.getBnpType()).getUnpaidAmt().intValue());
        principalComponent.setAfterLeftAmount(principalComponent.getLeftAmount());
        adjustComponentInfos.add(principalComponent);

        // 手续费
        AccountAdjustPlanInfoDto.AdjustComponentInfo feeComponent = new AccountAdjustPlanInfoDto.AdjustComponentInfo();
        feeComponent.setComponents(ComponentsEnum.FEE);
        feeComponent.setAdjustAmount(0);
        feeComponent.setLeftAmount(bnpMap.get(BnpTypeEnum.INTEREST.getBnpType()).getUnpaidAmt().intValue());
        feeComponent.setAfterLeftAmount(feeComponent.getLeftAmount());
        adjustComponentInfos.add(feeComponent);

        // 担保费
        AccountAdjustPlanInfoDto.AdjustComponentInfo warrantyFeeComponent = new AccountAdjustPlanInfoDto.AdjustComponentInfo();
        warrantyFeeComponent.setComponents(ComponentsEnum.WARRANTY_FEE);
        warrantyFeeComponent.setAdjustAmount(0);
        warrantyFeeComponent.setLeftAmount(bnpMap.get(BnpTypeEnum.GUARANTEE_FEE.getBnpType()).getUnpaidAmt().intValue());
        warrantyFeeComponent.setAfterLeftAmount(warrantyFeeComponent.getLeftAmount());
        adjustComponentInfos.add(warrantyFeeComponent);

        // 提前结清手续费
        AccountAdjustPlanInfoDto.AdjustComponentInfo earlySettleFeeComponent = new AccountAdjustPlanInfoDto.AdjustComponentInfo();
        earlySettleFeeComponent.setComponents(ComponentsEnum.EARLY_SETTLE_FEE);
        earlySettleFeeComponent.setAdjustAmount(0);
        earlySettleFeeComponent.setLeftAmount(bnpMap.get(BnpTypeEnum.ADV_SETTLE_FEE.getBnpType()).getUnpaidAmt().intValue());
        earlySettleFeeComponent.setAfterLeftAmount(earlySettleFeeComponent.getLeftAmount());
        adjustComponentInfos.add(earlySettleFeeComponent);

        // 滞纳金
        AccountAdjustPlanInfoDto.AdjustComponentInfo lateFeeComponent = new AccountAdjustPlanInfoDto.AdjustComponentInfo();
        lateFeeComponent.setComponents(ComponentsEnum.LATE_FEE);
        lateFeeComponent.setAdjustAmount(0);
        lateFeeComponent.setLeftAmount(bnpMap.get(BnpTypeEnum.LATE_FEE.getBnpType()).getUnpaidAmt().intValue());
        lateFeeComponent.setAfterLeftAmount(lateFeeComponent.getLeftAmount());
        adjustComponentInfos.add(lateFeeComponent);

        // 罚息
        AccountAdjustPlanInfoDto.AdjustComponentInfo interestComponent = new AccountAdjustPlanInfoDto.AdjustComponentInfo();
        interestComponent.setComponents(ComponentsEnum.INTEREST);
        interestComponent.setAdjustAmount(0);
        interestComponent.setLeftAmount(bnpMap.get(BnpTypeEnum.PENALTY.getBnpType()).getUnpaidAmt().intValue());
        interestComponent.setAfterLeftAmount(interestComponent.getLeftAmount());
        adjustComponentInfos.add(interestComponent);

        result.setStagePlanNo(termInfo.getTermId());
        result.setExceedStatus(termInfo.getExceedStatus());
        result.setAdjustComponentInfos(adjustComponentInfos);
        return result;
    }

    public void checkAdjust(String operatorId,
                            AccountAdjustWorkOrderReq workOrderReq,
                            LoanInfoNewItemFeign ordersInfo) {
        // 校验订单状态及资方是否允许调账
        accountAdjustService.checkOrderStatus(ordersInfo);
        // 调账方向校验
        accountAdjustService.checkReqParameter(workOrderReq);
        // 被诈骗客户原因校验
        accountAdjustService.checkCheatedUsers(workOrderReq, ordersInfo);
        // 暂未支持还享花订单多账期预约还款 校验
        accountAdjustService.checkStmt(workOrderReq, ordersInfo);
        // 前端提交的数据校验(校验提交的分期各个成分调账的总和和提交的总和是否一致)
        // 是否合理（都用前端的数据校验意义不大）
        accountAdjustService.checkPlanAdjustAmount(workOrderReq);
        // 校验订单和分期是否在调账中
        accountAdjustService.accountAdjustCheck(workOrderReq.getStageOrderNo(), ordersInfo);
        //校验订单分期金额数据有没有变化（校验前端提交的调整前的各个成分的分期总金额和后端查询的分期总金额）
        accountAdjustService.totalLeftAmountCheck(workOrderReq, ordersInfo);

        List<AccountAdjustPlanInfoDto> adjustPlans = workOrderReq.findAdjustPlan();
        List<AccountAdjustPlanInfoDto> allPlanInfos = workOrderReq.getPlanInfos();
        //调账的系统规则校验（只需校验有调账的分期）
        accountAdjustService.checkAdjustAccountSubmitData(adjustPlans, ordersInfo.getTermList(), workOrderReq.getAdjustDirection());
        workOrderReq.setPlanInfos(adjustPlans);
        //资金配置中心校验（只需校验有调账的分期）
        accountAdjustService.checkCapitalAllocationCenterRule(workOrderReq, ordersInfo);
        workOrderReq.setPlanInfos(allPlanInfos);
        // 调用算费系统 算费系统会校验调整总金额
        ReserveAccountAdjustTrialReq adjustTrialReq = new ReserveAccountAdjustTrialReq();
        BeanUtils.copyProperties(workOrderReq, adjustTrialReq);
        adjustTrialReq.setTotalAmount(workOrderReq.getTotalAdjustAmount());
        // 过滤提交的分期
        accountAdjustService.filterPlan(workOrderReq, ordersInfo);
        // 重新试算
        AdjustOrderCalculateResp calculateResp = accountAdjustV1Service.adjustV1(operatorId, adjustTrialReq, ordersInfo);
        List<PlanInfo> calculatePlanInfos = calculateResp.getPlanInfos();
        Map<String, Map<ComponentsEnum, Integer>> calculateMap = calculatePlanInfos.stream().collect(Collectors.toMap(PlanInfo::getStagePlanNo, r ->
                r.getAdjustComponentDetails().stream().collect(Collectors.toMap(AdjustComponentDetail::getComponents, AdjustComponentDetail::getAmount))));

        List<AccountAdjustPlanInfoDto> planInfos = workOrderReq.getPlanInfos();
        Map<String, Map<ComponentsEnum, Integer>> commitMap = planInfos.stream().collect(Collectors.toMap(AccountAdjustPlanInfoDto::getStagePlanNo, r ->
                r.getAdjustComponentInfos().stream().collect(Collectors.toMap(AccountAdjustPlanInfoDto.AdjustComponentInfo::getComponents, AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount))));
        calculateMap.forEach((k, v) ->
                v.forEach((x, y) -> {
                    Map<ComponentsEnum, Integer> components = commitMap.get(k);
                    Checker.checkAndThrowException(components == null || !y.equals(components.get(x)), "前后试算金额不一致！");
                }));
        //调用repayfront校验
        callRepayFront(workOrderReq, ordersInfo, RepayFrontTypeEnum.ADJUST);
    }


    public void recheckAdjust(AccountAdjustWorkOrderReq workOrderReq,
                              List<LoanInfoNewItemFeign> ordersInfos,
                              OfflineRepayReserveProcess repayReserveProcess,
                              OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail,
                              Integer overdueDays) {
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = repayDetail.getOfflineRepayReserveInfoItem();
        List<OfflineRepayReserveDetailItem> detailItems = repayDetail.getOfflineRepayReserveDetailItems();
        // 扩展参数
        String extend = offlineRepayReserveInfoItem.getExtend();
        String uid = ordersInfos.get(0).getUid();
        //发单人
        String createdId = repayReserveProcess.getCreatedId();
        log.info("recheckAdjust {} createdId={}", repayReserveProcess.getReserveNo(), createdId);
        Map<String, OfflineRepayReserveDetailItem> map = detailItems.stream().collect(Collectors.toMap(OfflineRepayReserveDetailItem::getStagePlanNo, Function.identity()));

        accountAdjustService.checkReqParameter(workOrderReq);
        accountAdjustService.checkCheatedUsersByCustomer(workOrderReq.getAdjustType(), uid);
        accountAdjustService.accountAdjustCheck(ordersInfos);
        ordersInfos.forEach(ordersInfo-> accountAdjustService.checkOrderStatus(ordersInfo));

        //校验分期剩余金额&调整金额
        List<LoanTermNewItemFeign> termList = ordersInfos.stream().map(LoanInfoNewItemFeign::getTermList).flatMap(Collection::stream).collect(Collectors.toList());
        checkPlanLeftAmt(termList, map);

        // 调用算费系统 算费系统会校验调整总金额
        ReserveAccountAdjustTrialReq adjustTrialReq = new ReserveAccountAdjustTrialReq();
        BeanUtils.copyProperties(workOrderReq, adjustTrialReq);
        adjustTrialReq.setTotalAmount(workOrderReq.getTotalAdjustAmount());
        // 设置调账纬度
        if (StringUtils.isNotBlank(extend)) {
            ExtendBo extendBo = JSON.parseObject(extend, ExtendBo.class);
            adjustTrialReq.setAdjustDimension(extendBo.getAdjustDimension());
        }

        List<AdjustOrderCalculateResp> calculateResps = accountAdjustV1Service.adjustV1(createdId, adjustTrialReq, ordersInfos, overdueDays);
        //分期计划 转换分期的调账成分
        richPlan(workOrderReq, calculateResps, ordersInfos);

    }

    private void richPlan(AccountAdjustWorkOrderReq workOrderReq,
                          List<AdjustOrderCalculateResp> calculateResps,
                          List<LoanInfoNewItemFeign> ordersInfos) {
        List<AccountAdjustPlanInfoDto> allPlanInfoDtos = new ArrayList<>();
        Map<String, AdjustOrderCalculateResp> calResultMap = calculateResps.stream().collect(Collectors.toMap(AdjustOrderCalculateResp::getOrderNo, Function.identity()));
        for (LoanInfoNewItemFeign ordersInfo : ordersInfos) {
            Map<String, LoanTermNewItemFeign> termMap = tnqBillClientProxy.planNoMap(ordersInfo);
            AdjustOrderCalculateResp calculateResp = calResultMap.get(ordersInfo.getBillNo());
            List<PlanInfo> planInfos = calculateResp.getPlanInfos();
            List<AccountAdjustPlanInfoDto> planInfoDtos = planInfos.stream().map(plan -> {
                //核心分期
                LoanTermNewItemFeign term = termMap.get(plan.getStagePlanNo());
                Map<BnpTypeEnum, LoanBnpNewItemFeign> bnpMap = tnqBillClientProxy.bnpMap(term);
                AccountAdjustPlanInfoDto item = new AccountAdjustPlanInfoDto();
                item.setStagePlanNo(plan.getStagePlanNo());
                //逾期状态
                item.setExceedStatus(term.getExceedStatus());
                item.setObtainedLabel("");
                //设置标签
                if (StringUtils.isNotBlank(term.getTermNo())) {
                    List<AssetLabelDTO> assetLabels = assetLabelFeignClientProxy.getAssetLabel(ordersInfo.getBillNo(), ordersInfo.getAssetId(),
                            Integer.valueOf(term.getTermNo()), LabelTypeEnum.OBTAINED);
                    if (assetLabels.size() == 1 && StringUtils.isNotBlank(assetLabels.get(0).getObtainedLabel())) {
                        item.setObtainedLabel(TagTypeEnum.valueOf(assetLabels.get(0).getObtainedLabel()).getDesc());
                    }
                }

                Map<ComponentsEnum, AdjustComponentDetail> componentMap
                        = plan.getAdjustComponentDetails().stream().collect(Collectors.toMap(it -> it.getComponents(), Function.identity()));
                //遍历所有的成分
                List<AccountAdjustPlanInfoDto.AdjustComponentInfo> componentInfos = bnpMap.keySet().stream().map(bnpTypeEnum -> {
                    //分期
                    LoanBnpNewItemFeign loanBnpNewItemFeign = bnpMap.get(bnpTypeEnum);
                    AccountAdjustPlanInfoDto.AdjustComponentInfo adjustComponentInfo = new AccountAdjustPlanInfoDto.AdjustComponentInfo();
                    adjustComponentInfo.setComponents(TnqBillClientProxy.BNP_COMPONENT_MAP.get(bnpTypeEnum));
                    //调账前余额
                    adjustComponentInfo.setLeftAmount(loanBnpNewItemFeign.getUnpaidAmt().intValue());
                    //调整金额
                    adjustComponentInfo.setAdjustAmount(0);
                    if (componentMap.containsKey(adjustComponentInfo.getComponents())) {
                        adjustComponentInfo.setAdjustAmount(componentMap.get(adjustComponentInfo.getComponents()).getAmount());
                    }
                    //调账后余额
                    adjustComponentInfo.setAfterLeftAmount(adjustComponentInfo.getLeftAmount() - adjustComponentInfo.getAdjustAmount());
                    return adjustComponentInfo;
                }).collect(Collectors.toList());
                item.setAdjustComponentInfos(componentInfos);
                return item;
            }).collect(Collectors.toList());
            allPlanInfoDtos.addAll(planInfoDtos);
            //设置分期明细
            calWorkOrderAmount(workOrderReq, planInfoDtos);
            //资金配置中心校验（只需校验有调账的分期）
            accountAdjustService.checkCapitalAllocationCenterRule(workOrderReq, ordersInfo);
        }
        //多订单重新设置分期,结算金额
        calWorkOrderAmount(workOrderReq, allPlanInfoDtos);
    }

    private void calWorkOrderAmount(AccountAdjustWorkOrderReq workOrderReq, List<AccountAdjustPlanInfoDto> planInfoDtos) {
        //设置分期明细
        workOrderReq.setPlanInfos(planInfoDtos);
        //汇总金额
        workOrderReq.setTotalAdjustFee(workOrderReq.sumPlanAdjust(ComponentsEnum.FEE));
        workOrderReq.setTotalAdjustWarrantyFee(workOrderReq.sumPlanAdjust(ComponentsEnum.WARRANTY_FEE));
        workOrderReq.setTotalAdjustInterest(workOrderReq.sumPlanAdjust(ComponentsEnum.INTEREST));
        workOrderReq.setTotalAdjustLateFee(workOrderReq.sumPlanAdjust(ComponentsEnum.LATE_FEE));
        workOrderReq.setTotalAdjustEarlySettle(workOrderReq.sumPlanAdjust(ComponentsEnum.EARLY_SETTLE_FEE));
        workOrderReq.setTotalAdjustAmcFee(workOrderReq.sumPlanAdjust(ComponentsEnum.AMC_FEE));
        //原始剩余
        workOrderReq.setTotalLeftPrinciple(workOrderReq.sumPlanLeft(ComponentsEnum.PRINCIPAL));
        workOrderReq.setTotalLeftFee(workOrderReq.sumPlanLeft(ComponentsEnum.FEE));
        workOrderReq.setTotalLeftWarrantyFee(workOrderReq.sumPlanLeft(ComponentsEnum.WARRANTY_FEE));
        workOrderReq.setTotalLeftInterest(workOrderReq.sumPlanLeft(ComponentsEnum.INTEREST));
        workOrderReq.setTotalLeftLateFee(workOrderReq.sumPlanLeft(ComponentsEnum.LATE_FEE));
        workOrderReq.setTotalLeftEarlySettle(workOrderReq.sumPlanLeft(ComponentsEnum.EARLY_SETTLE_FEE));
        workOrderReq.setTotalLeftAmcFee(workOrderReq.sumPlanLeft(ComponentsEnum.AMC_FEE));

    }

    private void checkPlanLeftAmt(List<LoanTermNewItemFeign> termList,
                                  Map<String, OfflineRepayReserveDetailItem> map) {
        for (LoanTermNewItemFeign item : termList) {
            if (map.containsKey(item.getTermId())) {
                int unpaidAmt = tnqBillClientProxy.totalUnpaidAmt(item);
                OfflineRepayReserveDetailItem detailItem = map.get(item.getTermId());
                Checker.checkArgument(detailItem.getAmount() == unpaidAmt, "分期剩余金额发生了变化,请重新试算发单！");
                Checker.checkArgument(detailItem.getRepayAmount() <= unpaidAmt, "分期调整金额不正确,请重新试算发单！");
            }
        }
    }

    private void callRepayFront(AccountAdjustWorkOrderReq workOrderReq,
                                LoanInfoNewItemFeign ordersInfo,
                                RepayFrontTypeEnum repayFrontTypeEnum) {
        Map<String, LoanTermNewItemFeign> map = tnqBillClientProxy.planNoMap(ordersInfo);
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult = Lists.newArrayList();
        for (AccountAdjustPlanInfoDto info : workOrderReq.getPlanInfos()) {
            OfflineRepayReserveTrialResp.TrialResultPlanInfo item = new OfflineRepayReserveTrialResp.TrialResultPlanInfo();
            item.setOrderNo(ordersInfo.getBillNo());

            LoanTermNewItemFeign term = map.get(info.getStagePlanNo());
            item.setPlanNo(term.getTermId());
            item.setStageNo(Integer.parseInt(term.getTermNo()));
            //计算调整后分期总金额
            int afterLeftAmt = info.getAdjustComponentInfos().stream().mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAfterLeftAmount).sum();
            item.setLeftAmount(afterLeftAmt);
            item.setRepayAmount(afterLeftAmt);
            trialResult.add(item);
        }
        TNQBillRespFeign respFeign = new TNQBillRespFeign();
        respFeign.setLoanList(Lists.newArrayList(ordersInfo));
        reserveCommonService.repayFrontCheck(respFeign, trialResult, repayFrontTypeEnum);

    }

    private void computeAdjAmt(AccountAdjustWorkOrderReq workOrderReq, AccountAdjustReserveOrderInfoBo orderInfo) {
        //计算分期的调整值
        List<AccountAdjustPlanInfoDto> planInfos = workOrderReq.getPlanInfos();
        for (AccountAdjustPlanInfoDto planInfo : planInfos) {
            for (AccountAdjustPlanInfoDto.AdjustComponentInfo componentInfo : planInfo.getAdjustComponentInfos()) {
                componentInfo.computeAdjustAmt();
            }
        }

        //计算总的调整值
        workOrderReq.setTotalAdjustFee(orderInfo.getTotalLeftFee() - orderInfo.getTotalAdjustAfterFee());
        workOrderReq.setTotalAdjustWarrantyFee(orderInfo.getTotalLeftWarrantyFee() - orderInfo.getTotalAdjustAfterWarrantyFee());
        workOrderReq.setTotalAdjustEarlySettle(orderInfo.getTotalLeftEarlySettle() - orderInfo.getTotalAdjustAfterEarlySettle());
        workOrderReq.setTotalAdjustLateFee(orderInfo.getTotalLeftLateFee() - orderInfo.getTotalAdjustAfterLateFee());
        workOrderReq.setTotalAdjustInterest(orderInfo.getTotalLeftInterest() - orderInfo.getTotalAdjustAfterInterest());
        workOrderReq.setTotalAdjustAmcFee(orderInfo.getTotalLeftAmcFee() - orderInfo.getTotalAdjustAfterAmcFee());

        //总剩余 和 总减免
        workOrderReq.computeTotalAdjust();
        workOrderReq.computeTotalLeft();

    }


    /**
     * 过滤已经结清的订单
     * @param itemFeign
     */
    private void filterPayOffOrder(LoanInfoNewItemFeign itemFeign){
        itemFeign.getTermList().removeIf(v -> StringUtils.equals(StagePlanStatusEnum.PAY_OFF.name(),
                OrderStatusConverter.termStatus2StagePlanStatus(v)));
        if (CollectionUtils.isEmpty(itemFeign.getTermList())) {
            log.warn("查找不到需要调整的分期");
            throw new CjjClientException(12001, "查找不到需要调整的分期，请核对分期状态");
        }
    }

    /**
     * 分期纬度，过滤指定分期
     * @param itemFeign
     */
    private void filterTransversePlan(LoanInfoNewItemFeign itemFeign, List<String> planNoList){
        itemFeign.getTermList().removeIf(v -> !planNoList.contains(v.getTermId()));
        if (CollectionUtils.isEmpty(itemFeign.getTermList())) {
            log.warn("分期纬度调账，查找不到需要调整的分期");
            throw new CjjClientException(12001, "分期纬度调账，查找不到需要调整的分期，请核对分期状态");
        }
    }

}
