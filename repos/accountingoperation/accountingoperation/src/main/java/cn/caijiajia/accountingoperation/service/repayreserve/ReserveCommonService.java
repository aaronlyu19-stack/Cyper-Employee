package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.OfflineReserveRepayResultBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineProcessExt;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.bo.reserverepay.OrderNoPlanSortBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveAdjustTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.ReservePlatformEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.OfflineRepayReserveTrialReq;
import cn.caijiajia.accountingoperation.common.req.ares.SaveReserveInfoReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoSaveReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayPageQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayPageQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ParRepaymentFlagEnum;
import cn.caijiajia.accountingoperation.constant.RepayFrontTypeEnum;
import cn.caijiajia.accountingoperation.constant.StagePlanStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.integration.*;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.proxy.LoanProxy;
import cn.caijiajia.accountingoperation.service.CheckCommonService;
import cn.caijiajia.accountingoperation.service.ProductConfigService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;

@Service
@Slf4j
public class ReserveCommonService {
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;
    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Autowired
    private CheckCommonService checkCommonService;
    @Autowired
    private LoanProxy loanProxy;
    @Autowired
    private Configs configs;
    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;
    @Autowired
    private ProductConfigService productConfigService;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;

    @Autowired
    private OfflineRepayReserveService reserveService;
    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;

    public void saveReserve(OfflineReserveRepayReq reserveRepayReq, String uid, List<String> orderNos, List<AccountAdjustPlanInfoDto> planInfos, String invokeFlag) {
        TNQBillRespFeign tnqBillRespFeign = tnqBillClientProxy.findByUidOrOrder(uid, orderNos, RangeType.T);
        // 保存预约信息
        saveOfflineRepayReserveInfo(reserveRepayReq, tnqBillRespFeign.getLoanList(), planInfos, invokeFlag);
    }

    /**
     * 同时包含灵活还款及非灵活还款订单时，优先对非灵活还款订单进行还款
     * @param req
     * @param tnqBillRespFeign
     */
    public void splitSaveReserveInfo(ReserveInfoSaveReq req, TNQBillRespFeign tnqBillRespFeign){
        boolean haveFreeRepayOrder = false;
        List<String> freeRepayOrderNoList = new ArrayList<>();
        for (LoanInfoNewItemFeign item : tnqBillRespFeign.getLoanList()) {
            //是否灵活还款订单
            if (productConfigService.isFreeRepayProduct(item.getProductCd())){
                haveFreeRepayOrder = true;
                freeRepayOrderNoList.add(item.getBillNo());
            }
        }

        int amount = req.getAmount();
        int freeAmount = 0;
        int repayAmount = req.getRepayAmount();
        int freeRepayAmount = 0;

        List<ReservePlanInfoDto> planInfos = req.getPlanInfos();
        List<OfflineReserveRepayReq.ReserveTerm> reserveTermList = new ArrayList<>();
        List<OfflineReserveRepayReq.ReserveTerm> freeReserveTermList = new ArrayList<>();
        for (ReservePlanInfoDto planInfo : planInfos) {
            OfflineReserveRepayReq.ReserveTerm reserveTerm = new OfflineReserveRepayReq.ReserveTerm();
            BeanUtils.copyProperties(planInfo, reserveTerm);
            reserveTerm.setStagePlanNo(planInfo.getPlanNo());
            if (haveFreeRepayOrder && freeRepayOrderNoList.contains(planInfo.getOrderNo())){
                amount -= planInfo.getAmount();
                repayAmount -= planInfo.getRepayAmount();
                freeAmount += planInfo.getAmount();
                freeRepayAmount += planInfo.getRepayAmount();
                freeReserveTermList.add(reserveTerm);
            }else {
                reserveTermList.add(reserveTerm);
            }
        }
        //非灵活还款预约
        if(CollectionUtils.isNotEmpty(reserveTermList)){
            List<String> orderNoList = reserveTermList.stream().map(OfflineReserveRepayReq.ReserveTerm::getOrderNo).distinct().collect(Collectors.toList());
            TNQBillRespFeign billRespFeign = tnqBillClientProxy.findByUidOrOrder(req.getUid(), orderNoList, RangeType.T);
            OfflineReserveRepayReq repayReq = buildOfflineReserveRepayReq(amount, repayAmount, reserveTermList, req.getParRepaymentFlag(), req.getUid());
            // 保存预约信息
            saveOfflineRepayReserveInfo(repayReq, billRespFeign.getLoanList(), null, Constants.OUTTER_INVOKE);
        }

        //灵活还款预约
        if (haveFreeRepayOrder && CollectionUtils.isNotEmpty(freeReserveTermList)){
            List<String> freeOrderNoList = freeReserveTermList.stream().map(OfflineReserveRepayReq.ReserveTerm::getOrderNo).distinct().collect(Collectors.toList());
            TNQBillRespFeign freeBillRespFeign = tnqBillClientProxy.findByUidOrOrder(req.getUid(), freeOrderNoList, RangeType.T);
            OfflineReserveRepayReq freeRepayReq = buildOfflineReserveRepayReq(freeAmount, freeRepayAmount, freeReserveTermList, req.getParRepaymentFlag(), req.getUid());
            saveOfflineRepayReserveInfo(freeRepayReq, freeBillRespFeign.getLoanList(), null, Constants.OUTTER_INVOKE);
        }
    }

    private OfflineReserveRepayReq buildOfflineReserveRepayReq(int amount, int repayAmount, List<OfflineReserveRepayReq.ReserveTerm> reserveTermList, String parRepaymentFlag, String uid){
        OfflineReserveRepayReq repayReq = buildBase(uid);
        repayReq.setAmount(amount);
        repayReq.setRepayAmount(repayAmount);
        repayReq.setIsAccountAdjust(ReserveAdjustTypeEnum.NO_ADJUST.name());
        repayReq.setReserveTerms(reserveTermList);
        repayReq.setParRepaymentFlag(parRepaymentFlag);
        repayReq.setTradeType(TradeTypeEnum.ORDER.name());
        return repayReq;
    }

    public void saveReserveInfo(ReserveInfoSaveReq req, TNQBillRespFeign tnqBillRespFeign, String invokeFlag) {
        OfflineReserveRepayReq repayReq = buildBase(req.getUid());
        if (StringUtils.isNotBlank(req.getReserveChannel())) {
            repayReq.setReserveChannel(req.getReserveChannel());
            if (ChargeUpRequestSceneEnum.ONLINE_ROBOT.name().equals(req.getReserveChannel()) && StringUtils.isBlank(repayReq.getCreatedId())) {
                repayReq.setOperator(Constants.SYSTEM);
                repayReq.setCreatedId(Constants.SYSTEM);
            }
        }
        repayReq.setAmount(req.getAmount());
        repayReq.setRepayAmount(req.getRepayAmount());
        repayReq.setIsAccountAdjust(ReserveAdjustTypeEnum.NO_ADJUST.name());
        List<ReservePlanInfoDto> planInfos = req.getPlanInfos();
        List<OfflineReserveRepayReq.ReserveTerm> reserveTermList = new ArrayList<>();
        for (ReservePlanInfoDto planInfo : planInfos) {
            OfflineReserveRepayReq.ReserveTerm reserveTerm = new OfflineReserveRepayReq.ReserveTerm();
            BeanUtils.copyProperties(planInfo, reserveTerm);
            reserveTerm.setStagePlanNo(planInfo.getPlanNo());
            reserveTermList.add(reserveTerm);
        }
        repayReq.setReserveTerms(reserveTermList);
        repayReq.setParRepaymentFlag(req.getParRepaymentFlag());
        repayReq.setTradeType(TradeTypeEnum.ORDER.name());
        // 保存预约信息
        saveOfflineRepayReserveInfo(repayReq, tnqBillRespFeign.getLoanList(), null, invokeFlag);
    }


    public List<String> saveAresReserveInfo(SaveReserveInfoReq req, TNQBillRespFeign tnqBillRespFeign, String invokeFlag) {
        OfflineReserveRepayReq repayReq = buildBase(req.getUid());
        repayReq.setReserveChannel(ReservePlatformEnum.ARES.name());
        repayReq.setOperator(req.getOperator());
        repayReq.setExtraOperator(req.getExtraOperator());
        repayReq.setCreatedId(innerssoVoFeignClientProxy.getUserIdByUsername(req.getOperator()));
        repayReq.setAmount(req.getAmount());
        repayReq.setRepayAmount(req.getRepayAmount());
        repayReq.setIsAccountAdjust(ReserveAdjustTypeEnum.NO_ADJUST.name());
        List<ReservePlanInfoDto> planInfos = req.getPlanInfos();
        List<OfflineReserveRepayReq.ReserveTerm> reserveTermList = new ArrayList<>();
        for (ReservePlanInfoDto planInfo : planInfos) {
            OfflineReserveRepayReq.ReserveTerm reserveTerm = new OfflineReserveRepayReq.ReserveTerm();
            BeanUtils.copyProperties(planInfo, reserveTerm);
            reserveTerm.setStagePlanNo(planInfo.getPlanNo());
            reserveTermList.add(reserveTerm);
        }
        repayReq.setReserveTerms(reserveTermList);
        repayReq.setParRepaymentFlag(req.getPartRepayFlag());
        repayReq.setTradeType(TradeTypeEnum.ORDER.name());
        // 保存预约信息
        return saveOfflineRepayReserveInfo(repayReq, tnqBillRespFeign.getLoanList(), null, invokeFlag);
    }

    /**
     * repayfront校验
     * @param respFeign 分期信息
     * @param trialResult 试算后的结果
     * @param repayFrontTypeEnum 校验repayfront场景, 如果预约线下还款调账的时候，是拿不到双保费，所以只能在还款环节校验
     */
    public void repayFrontCheck(TNQBillRespFeign respFeign,
                                List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult,
                                RepayFrontTypeEnum repayFrontTypeEnum) {
        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        Map<String, List<OfflineRepayReserveTrialResp.TrialResultPlanInfo>> orderMap = trialResult.stream()
                .collect(Collectors.groupingBy(OfflineRepayReserveTrialResp.TrialResultPlanInfo::getOrderNo));
        List<RepayOrderVo> repayOrderVoList = new ArrayList<>();
        for (LoanInfoNewItemFeign itemFeign : loanList) {
            String billNo = itemFeign.getBillNo();
            List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> planInfos = orderMap.get(billNo);
            RepayOrderVo vo = new RepayOrderVo();
            vo.setUid(itemFeign.getUid());
            vo.setOrderNo(itemFeign.getBillNo());
            vo.setAssetId(itemFeign.getAssetId());
            vo.setBank(itemFeign.getBank());
            vo.setStagePlanVos(planInfos.stream().map(it -> {
                StagePlanVo planVo = new StagePlanVo();
                planVo.setPlanNo(it.getPlanNo());
                planVo.setStageNo(it.getStageNo());
                planVo.setRepayAmount(it.getRepayAmount()); //实还
                planVo.setLeftAmount(it.getTotalLeftAmount());
                // 预约线下还款调账的时候，是拿不到双保费，所以只能在还款环节校验
                if(RepayFrontTypeEnum.OFFLINE_REPAY.matches(repayFrontTypeEnum)){
                    // 担保费
                    planVo.setWarrantyFee(it.getWarrantyFee());
                    // 内部担保费
                    planVo.setWarrantyFeeIn(it.getInLeftWarrantyFee());
                    // 外部担保费
                    planVo.setWarrantyFeeOut(it.getOutLeftWarrantyFee());
                    // 提前结清手续费
                    planVo.setEarlySettleFee(it.getEarlySettleFee());
                    // 本金
                    planVo.setPrincipal(it.getPrincipal());
                    // 剩余本金
                    planVo.setLeftPrincipalAfterRepay(it.getLeftPrincipalAfterRepay());
                }
                return planVo;
            }).collect(Collectors.toList()));
            repayOrderVoList.add(vo);
        }
        log.info("repayFrontTypeEnum = {}", JSON.toJSONString(repayFrontTypeEnum));
        checkCommonService.callRepayFront(RepayWay.AO_OFFLINE, repayOrderVoList);
    }


    public OfflineReserveRepayReq buildBase(String uid) {
        UserApplyInfoResp personas = personasFeignClientProxy.findPersonas(uid);
        OfflineReserveRepayReq repayReq = new OfflineReserveRepayReq();
        repayReq.setUid(uid);
        repayReq.setReserveChannel(ReservePlatformEnum.OP.name());
        repayReq.setReserveDate(new Date());
        repayReq.setName(personas.getName());
        repayReq.setMobile(personas.getMobile());
        repayReq.setOperator(ParameterThreadLocal.getName());
        repayReq.setCreatedId(ParameterThreadLocal.getUid());
        repayReq.setReserveTerms(Lists.newArrayList());
        repayReq.setReserveStatus(ReserveStatusEnum.INIT.name());
        return repayReq;
    }

    /**
     * 将订单的逾期和非逾期拆分
     *
     * @param reserveRepayReq
     * @param planInfos 调账分期信息
     * @return
     */
    private OfflineReserveRepayResultBo splitOrdersStagePlanNo(OfflineReserveRepayReq reserveRepayReq, List<AccountAdjustPlanInfoDto> planInfos) {
        log.info("订单拆分逾期与非逾期, reserveRepayReq = {}", JSON.toJSONString(reserveRepayReq));

        String uid = reserveRepayReq.getUid();
        List<OfflineReserveRepayReq.ReserveTerm> reserveTerms = reserveRepayReq.getReserveTerms();
        // 提交的订单
        List<String> orderNoList = reserveTerms.stream().map(OfflineReserveRepayReq.ReserveTerm::getOrderNo).distinct().collect(Collectors.toList());
        // 提交的分期号
        List<String> stagePlanNoList = reserveTerms.stream().map(OfflineReserveRepayReq.ReserveTerm::getStagePlanNo).distinct().collect(Collectors.toList());
        List<String> statusList = Arrays.asList(StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name());
        List<String> exceedList = new ArrayList<>();
        List<String> lendingList = new ArrayList<>();
        Map<String, OrdersInfo.PlanInfo> planInfoMap = new HashMap<>();
        Map<String, OrdersInfo.PlanInfo> planInfoResultMap = new HashMap<>();
        // 获取订单信息
        StageOrdersResp ordersInfo = loanProxy.getOrdersInfo(orderNoList, uid, statusList);
        List<OrdersInfo> ordersInfoList = ordersInfo.getOrdersInfoList();

        // 过滤分期
        ordersInfoList.forEach(ordersInfo1 -> {
            ordersInfo1.getPlanInfoList().forEach(planInfo -> {
                planInfoMap.put(planInfo.getStagePlanNo(), planInfo);
            });
        });
        planInfoMap.forEach((s, planInfo) -> {
            if (stagePlanNoList.contains(s)) {
                planInfoResultMap.put(s, planInfo);
            }
        });

        // 校验
        if (planInfoResultMap.isEmpty() || stagePlanNoList.size() != planInfoResultMap.size()) {
            throw new CjjClientException(9999, "订单分期拆分异常");
        }

        // 拆分
        planInfoResultMap.forEach((s, planInfo) -> {
            //拆分逾期
            if (checkStagePlanNoRepaymentDate(planInfo.getRepaymentDate(), true)) {
                exceedList.add(s);
            } else {
                // 非逾期
                lendingList.add(s);
            }
        });


        // 组装结果
        OfflineReserveRepayResultBo offlineReserveRepayResultBo = setOfflineReserveRepayResultBo(reserveRepayReq,
                exceedList, lendingList, reserveTerms, planInfos);
        if (Objects.isNull(offlineReserveRepayResultBo.getReserveRepayReqExceed())
                && Objects.isNull(offlineReserveRepayResultBo.getReserveRepayReqLending())) {
            throw new CjjClientException(9999, "无分期可提交");
        }
        log.info("offlineReserveRepayResultBo = {}", JSON.toJSONString(offlineReserveRepayResultBo));
        return offlineReserveRepayResultBo;
    }

    /**
     * 组装结果
     */
    private OfflineReserveRepayResultBo setOfflineReserveRepayResultBo(OfflineReserveRepayReq reserveRepayReq,
                                                                       List<String> exceedList,
                                                                       List<String> lendingList,
                                                                       List<OfflineReserveRepayReq.ReserveTerm> reserveTerms,
                                                                       List<AccountAdjustPlanInfoDto> planInfos) {
        List<OfflineReserveRepayReq.ReserveTerm> reserveTermsExceedResult = new ArrayList<>();
        List<OfflineReserveRepayReq.ReserveTerm> reserveTermsLendingResult = new ArrayList<>();
        // 匹配分期
        for (OfflineReserveRepayReq.ReserveTerm reserveTerm : reserveTerms) {
            String stagePlanNo = reserveTerm.getStagePlanNo();
            // 逾期
            for (String str : exceedList) {
                if (stagePlanNo.equals(str)) {
                    reserveTermsExceedResult.add(reserveTerm);
                    break;
                }
            }
            // 非逾期
            for (String str : lendingList) {
                if (stagePlanNo.equals(str)) {
                    reserveTermsLendingResult.add(reserveTerm);
                    break;
                }
            }
        }

        OfflineReserveRepayResultBo offlineReserveRepayResultBo = new OfflineReserveRepayResultBo();
        // 逾期参数组装
        if (CollectionUtils.isNotEmpty(reserveTermsExceedResult)) {
            OfflineReserveRepayReq offlineReserveRepayReq = new OfflineReserveRepayReq();
            BeanUtils.copyProperties(reserveRepayReq, offlineReserveRepayReq);
            // 应还金额
            int amount = 0;
            // 还款金额
            int repayAmount = 0;
            for (OfflineReserveRepayReq.ReserveTerm reserveTerm : reserveTermsExceedResult) {
                amount += IntegerUtil.nullToZeroInt(reserveTerm.getAmount());
                repayAmount += IntegerUtil.nullToZeroInt(reserveTerm.getRepayAmount());
            }
            offlineReserveRepayReq.setAmount(amount);
            offlineReserveRepayReq.setRepayAmount(repayAmount);
            offlineReserveRepayReq.setReserveTerms(reserveTermsExceedResult);
            // 重新计算调账分期金额
            int accountAdjustAmount = calculateAccountAdjustAmount(planInfos, reserveTermsExceedResult);
            offlineReserveRepayReq.setAccountAdjustAmount(accountAdjustAmount);
            offlineReserveRepayResultBo.setReserveRepayReqExceed(offlineReserveRepayReq);
        }

        // 非逾期参数组装
        if (CollectionUtils.isNotEmpty(reserveTermsLendingResult)) {
            OfflineReserveRepayReq offlineReserveRepayReq = new OfflineReserveRepayReq();
            BeanUtils.copyProperties(reserveRepayReq, offlineReserveRepayReq);
            // 应还金额
            int amount = 0;
            // 还款金额
            int repayAmount = 0;
            for (OfflineReserveRepayReq.ReserveTerm reserveTerm : reserveTermsLendingResult) {
                amount += IntegerUtil.nullToZeroInt(reserveTerm.getAmount());
                repayAmount += IntegerUtil.nullToZeroInt(reserveTerm.getRepayAmount());
            }
            offlineReserveRepayReq.setAmount(amount);
            offlineReserveRepayReq.setRepayAmount(repayAmount);
            offlineReserveRepayReq.setReserveTerms(reserveTermsLendingResult);
            // 重新计算调账分期金额
            int accountAdjustAmount = calculateAccountAdjustAmount(planInfos, reserveTermsLendingResult);
            offlineReserveRepayReq.setAccountAdjustAmount(accountAdjustAmount);
            offlineReserveRepayResultBo.setReserveRepayReqLending(offlineReserveRepayReq);
        }
        return offlineReserveRepayResultBo;
    }


    /**
     * 保存预约信息
     * @param reserveRepayReq
     * @param loanList
     * @param planInfos 调账分期信息
     * @return 预约单号
     */
    private List<String> saveOfflineRepayReserveInfo(OfflineReserveRepayReq reserveRepayReq,
                                             List<LoanInfoNewItemFeign> loanList,
                                             List<AccountAdjustPlanInfoDto> planInfos,
                                             String invokeFlag) {
        List<String> reserveNos = Lists.newArrayList();
        // 拆分-逾期和非逾期
        OfflineReserveRepayResultBo offlineReserveRepayResultBo = splitOrdersStagePlanNo(reserveRepayReq, planInfos);

        OfflineReserveRepayReq reserveRepayReqExceed = offlineReserveRepayResultBo.getReserveRepayReqExceed();
        boolean reserveRepayReqExceedIsNull = Objects.isNull(reserveRepayReqExceed);
        OfflineReserveRepayReq reserveRepayReqLending = offlineReserveRepayResultBo.getReserveRepayReqLending();
        boolean reserveRepayReqLendingIsNull = Objects.isNull(reserveRepayReqLending);
        // 是否部分还款
        boolean matches = ParRepaymentFlagEnum.Y.matches(reserveRepayReq.getParRepaymentFlag());
        // 是否调账
        boolean adjust = ReserveAdjustTypeEnum.ADJUST.name().equals(reserveRepayReq.getIsAccountAdjust());
        // 是部分还款且非调账
        boolean flag = matches && !adjust;
        String reserveNo = "";
        // 获取拆单订单
        List<String> splitOrderNoList = getSplitOrderNoList(reserveRepayReqExceed, reserveRepayReqLending);
        // 先提交逾期
        if (!reserveRepayReqExceedIsNull) {
            // 一次结清场景，逾期的预约单不能支持部分还款，否则会出现跳单还款情况
            if (!reserveRepayReqLendingIsNull) {
                log.info("一次结清场景, 手动置为非部分还款状态");
                reserveRepayReqExceed.setParRepaymentFlag(ParRepaymentFlagEnum.N.name());
            }
            // 非调账 且 是部分还款
            if (!adjust && ParRepaymentFlagEnum.Y.matches(reserveRepayReqExceed.getParRepaymentFlag())) {
                // repayfont校验
                repayFrontCheck2(reserveRepayReqExceed, loanList);
            }
            // 特殊处理：如果是调账且没有调整金额，改为非调账
            settingOfflineReserveRepayReq(reserveRepayReqExceed, adjust);
            // 保存预约
            reserveNo = callOfflineRepayReserveInfo(reserveRepayReqExceed, invokeFlag);
            updateSplitDependency(reserveNo, null, DeductTagEnum.O, splitOrderNoList);
            reserveNos.add(reserveNo);
        }
        // 提交结清部分
        if (!reserveRepayReqLendingIsNull) {
            if (StringUtils.isNotBlank(reserveNo)) {
                reserveRepayReqLending.setSuperiorReserveNo(reserveNo);
            }
            if (flag) {
                // repayfont校验部分还款
                boolean skipCheckRepayfront = checkCommonService.skipCheckRepayfront(reserveNo, RepayWay.AO_OFFLINE, splitOrderNoList, loanList);
                if (skipCheckRepayfront) {
                    log.info("部分还款场景且非拆单场景, 不调用repayfont");
                } else {
                    repayFrontCheck2(reserveRepayReqLending, loanList);
                }
            }
            // 特殊处理：如果是调账且没有调整金额，改为非调账
            settingOfflineReserveRepayReq(reserveRepayReqLending, adjust);
            // 保存预约
            String reserveNoLending = callOfflineRepayReserveInfo(reserveRepayReqLending, invokeFlag);
            // 将依赖关系保存到预约单中
            updateSplitDependency(reserveNoLending, reserveNo, DeductTagEnum.A, splitOrderNoList);

            reserveNos.add(reserveNoLending);
        }
        return reserveNos;
    }

    private List<String> getSplitOrderNoList(OfflineReserveRepayReq reserveRepayReqExceed, OfflineReserveRepayReq reserveRepayReqLending) {
        if (reserveRepayReqExceed == null || reserveRepayReqLending == null) {
            return null;
        }
        List<String> orders = reserveRepayReqLending.getReserveTerms().stream().map(OfflineReserveRepayReq.ReserveTerm::getOrderNo).distinct().collect(Collectors.toList());
        List<String> overdueOrders = reserveRepayReqExceed.getReserveTerms().stream().map(OfflineReserveRepayReq.ReserveTerm::getOrderNo).distinct().collect(Collectors.toList());
        return (List<String>) CollectionUtils.intersection(orders, overdueOrders);
    }

    private void updateSplitDependency(String reserveNo, String dependReserveNo, DeductTagEnum deductTagEnum, List<String> splitOrderNoList) {
        if (CollectionUtils.isEmpty(splitOrderNoList)) {
            return;
        }
        OfflineRepayReserveProcess reserveProcess = reserveService.offlineWorkOrderNoExists(reserveNo);
        OfflineProcessExt offlineProcessExt = HandleOfflineReserveRepayProcessService.getOfflineProcessExt(reserveProcess.getExtend());
        if (offlineProcessExt == null) {
            offlineProcessExt = new OfflineProcessExt();
        }
        SplitFactBo splitFactBo = new SplitFactBo();
        splitFactBo.setDeductTag(deductTagEnum);
        splitFactBo.setDependentSerial(dependReserveNo);
        splitFactBo.setOrderList(splitOrderNoList);
        offlineProcessExt.setSplitFactBo(splitFactBo);
        OfflineRepayReserveProcess offlineRepayReserveProcess = new OfflineRepayReserveProcess();
        offlineRepayReserveProcess.setId(reserveProcess.getId());
        offlineRepayReserveProcess.setExtend(JSON.toJSONString(offlineProcessExt));
        offlineRepayReserveStoreService.updateProcessById(offlineRepayReserveProcess);
    }

    /**
     * 调用核心，保存预约信息
     *
     * @param reserveRepayReq
     * @return
     */
    public String callOfflineRepayReserveInfo(OfflineReserveRepayReq reserveRepayReq, String invokeFlag) {
        log.info("调用loancore，保存预约信息 saveOfflineRepayReserveInfo = {}", JSON.toJSONString(reserveRepayReq));
        Integer repayAmount = reserveRepayReq.getRepayAmount();
        if (IntegerUtil.nullToZeroInt(repayAmount) <= 0) {
            throw new CjjClientException(9999, "还款金额错误，请重新试算");
        }
        reserveRepayReq.setSubmitAmount(repayAmount);
        OfflineReserveRepayResp resp = offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(reserveRepayReq, invokeFlag);
        Checker.checkAndThrowException(resp == null, "保存预约信息失败");
        if (!RespCode.isSuccess(resp.getRespCode())) {
            log.warn("保存预约信息 = {}", JSON.toJSONString(resp));
            // 重复分期提交的话术映射
            if (RespCode.E_011.name().equals(resp.getRespCode())) {
                throw new CjjClientException(9999, "本次预约信息包含已提交分期，请勿重复提交");
            }
            throw new CjjClientException(9999, resp.getRespDesc());
        }
        return resp.getReserveNo();
    }


    /**
     * repayfront校验部分还款金额
     *
     * @param reserveRepayReq
     */
    private void repayFrontCheck2(OfflineReserveRepayReq reserveRepayReq, List<LoanInfoNewItemFeign> loanList) {
        if (CollectionUtils.isEmpty(loanList)) {
            return;
        }
        // 分期列表
        List<String> planNoList = reserveRepayReq.getReserveTerms().stream().map(OfflineReserveRepayReq.ReserveTerm::getStagePlanNo).collect(Collectors.toList());
        TNQBillRespFeign respFeign = new TNQBillRespFeign();
        respFeign.setLoanList(loanList);
        // 重新试算为了能拿到双保费成分透传给repayfront校验
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult =
                checkCommonService.getTrialResult(reserveRepayReq.getUid(), respFeign, planNoList, reserveRepayReq.getRepayAmount());
        Map<String, OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResultMap = trialResult.stream().collect(Collectors.toMap(OfflineRepayReserveTrialResp.TrialResultPlanInfo::getPlanNo, Function.identity()));
        log.info("重新试算为了能拿到双保费成分透传给repayfront校验, trialResultMap = {}", JSON.toJSONString(trialResultMap));
        List<RepayOrderVo> repayOrderVoList = new ArrayList<>();
        List<OfflineReserveRepayReq.ReserveTerm> reserveTerms = reserveRepayReq.getReserveTerms();
        Map<String, List<OfflineReserveRepayReq.ReserveTerm>> orderMap = reserveTerms.stream()
                .collect(Collectors.groupingBy(OfflineReserveRepayReq.ReserveTerm::getOrderNo));

        for (LoanInfoNewItemFeign itemFeign : loanList) {
            String billNo = itemFeign.getBillNo();
            List<OfflineReserveRepayReq.ReserveTerm> planInfos = orderMap.get(billNo);
            RepayOrderVo vo = new RepayOrderVo();
            vo.setUid(itemFeign.getUid());
            vo.setOrderNo(itemFeign.getBillNo());
            vo.setAssetId(itemFeign.getAssetId());
            vo.setBank(itemFeign.getBank());
            vo.setStagePlanVos(planInfos.stream().map(it -> {
                String stagePlanNo = it.getStagePlanNo();
                OfflineRepayReserveTrialResp.TrialResultPlanInfo trialResultPlanInfo = trialResultMap.get(stagePlanNo);
                StagePlanVo planVo = new StagePlanVo();
                planVo.setPlanNo(stagePlanNo);
                planVo.setStageNo(it.getStageNo());
                planVo.setRepayAmount(it.getRepayAmount() != null ? (int) Math.floor(it.getRepayAmount() / 2) : 0); //实还
                planVo.setLeftAmount(it.getRepayAmount());
                if(trialResultPlanInfo != null){
                    // 担保费
                    planVo.setWarrantyFee(trialResultPlanInfo.getWarrantyFee());
                    // 内部担保费
                    planVo.setWarrantyFeeIn(trialResultPlanInfo.getInLeftWarrantyFee());
                    // 外部担保费
                    planVo.setWarrantyFeeOut(trialResultPlanInfo.getOutLeftWarrantyFee());
                    // 提前结清手续费
                    planVo.setEarlySettleFee(trialResultPlanInfo.getEarlySettleFee());
                    // 本金
                    planVo.setPrincipal(trialResultPlanInfo.getPrincipal());
                    // 剩余本金
                    planVo.setLeftPrincipalAfterRepay(trialResultPlanInfo.getLeftPrincipalAfterRepay());
                }
                return planVo;
            }).collect(Collectors.toList()));
            repayOrderVoList.add(vo);
        }
        checkCommonService.callRepayFront(RepayWay.AO_OFFLINE, repayOrderVoList);
    }


    public void commonCheck(List<OfflineRepayReserveTrialReq.TrialPlanInfo> planInfos, List<LoanInfoNewItemFeign> loanList) {
        Map<String, List<String>> planNoMap = planInfos.stream().collect(Collectors.groupingBy(OfflineRepayReserveTrialReq.TrialPlanInfo::getOrderNo,
                Collectors.mapping(OfflineRepayReserveTrialReq.TrialPlanInfo::getPlanNo, Collectors.toList())));
        Map<String, List<LoanTermNewItemFeign>> orderNoMap = loanList.stream().collect(Collectors
                .toMap(LoanInfoNewItemFeign::getBillNo, LoanInfoNewItemFeign::getTermList));
        Map<String, String> productCdMap = loanList.stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, LoanInfoNewItemFeign::getProductCd));
        skipPlanCheck(planNoMap, orderNoMap, productCdMap);
//        settlementInAdvanceCheck(planNoMap, orderNoMap);
    }

    public void skipPlanCheck(Map<String, List<String>> planNoMap, Map<String, List<LoanTermNewItemFeign>> orderNoMap, Map<String, String> productCdMap) {
        planNoMap.forEach((k, v) -> {
            List<LoanTermNewItemFeign> itemFeigns = orderNoMap.get(k);
            List<LoanTermNewItemFeign> repayPlan = itemFeigns.stream().filter(i -> v.contains(i.getTermId())
                    && StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(i))).collect(Collectors.toList());
            Checker.checkAndThrowException(v.size() != repayPlan.size(), "所提交分期的状态发生变化,请重新查询试算!");
            LoanTermNewItemFeign maxTerm = repayPlan.stream().max(comparing(LoanTermNewItemFeign::getPmtDueDate)).get();
            List<LoanTermNewItemFeign> notRepayPlan = itemFeigns.stream().filter(i -> !v.contains(i.getTermId())
                    && StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(i))).collect(Collectors.toList());
            for (LoanTermNewItemFeign item : notRepayPlan) {
                if (item.getPmtDueDate().before(maxTerm.getPmtDueDate())) {
                    throw new CjjClientException(12001, "不允许跳期提交");
                } else if (item.getPmtDueDate().equals(maxTerm.getPmtDueDate())) {
                    if (Integer.parseInt(maxTerm.getTermNo()) > Integer.parseInt(item.getTermNo())) {
                        throw new CjjClientException(12001, "不允许跳期提交");
                    }
                }
            }
//            String productCd = productCdMap.get(k);
//            //是否为灵活还款订单
//            boolean freeRepayProduct = productConfigService.isFreeRepayProduct(productCd);
//            if (freeRepayProduct){
//                skipFreeProductCheck(v, itemFeigns);
//            }else {
//                skipNotFreeProductCheck(v, itemFeigns);
//            }
        });
    }

    /**
     * 非灵活还款跳期校验
     * @param termIdList
     * @param itemFeigns
     */
    private void skipNotFreeProductCheck(List<String> termIdList, List<LoanTermNewItemFeign> itemFeigns) {
        List<LoanTermNewItemFeign> repayPlan = itemFeigns.stream().filter(i -> termIdList.contains(i.getTermId())
                && StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(i))).collect(Collectors.toList());
        log.info("skipNotFreeProductCheck repayPlan:{}, termIdList:{}", JSON.toJSONString(repayPlan), JSON.toJSONString(termIdList));
        Checker.checkAndThrowException(termIdList.size() != repayPlan.size(), "所提交分期的状态发生变化,请重新查询试算!");
        List<LoanTermNewItemFeign> notRepayPlan = itemFeigns.stream().filter(i -> !termIdList.contains(i.getTermId())
                && StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(i))).collect(Collectors.toList());
        log.info("skipNotFreeProductCheck notRepayPlan:{}", JSON.toJSONString(notRepayPlan));
        LoanTermNewItemFeign maxTerm = repayPlan.stream().max(comparing(LoanTermNewItemFeign::getPmtDueDate)).get();
        for (LoanTermNewItemFeign item : notRepayPlan) {
            if (item.getPmtDueDate().before(maxTerm.getPmtDueDate())) {
                throw new CjjServerException(12001, "不允许跳期提交");
            } else if (item.getPmtDueDate().equals(maxTerm.getPmtDueDate())) {
                if (Integer.parseInt(maxTerm.getTermNo()) > Integer.parseInt(item.getTermNo())) {
                    throw new CjjServerException(12001, "不允许跳期提交");
                }
            }
        }
    }

    private void skipFreeProductCheck(List<String> termIdList, List<LoanTermNewItemFeign> itemFeigns) {
        List<LoanTermNewItemFeign> repayPlan = itemFeigns.stream().filter(i -> termIdList.contains(i.getTermId())
                && (StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(i))
                || (StagePlanStatus.PAY_OFF.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(i))) && DateUtil.compareDate(i.getPmtDueDate(), new Date()) >= 0))
                .collect(Collectors.toList());
        log.info("skipFreeProductCheck repayPlan:{}, termIdList:{}", JSON.toJSONString(repayPlan), JSON.toJSONString(termIdList));
        Checker.checkAndThrowException(termIdList.size() != repayPlan.size(), "所提交分期的状态发生变化,请重新查询试算!");
        List<LoanTermNewItemFeign> notRepayPlan = itemFeigns.stream().filter(i -> !termIdList.contains(i.getTermId())
                        && (StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(i))
                        || (StagePlanStatus.PAY_OFF.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(i))) && DateUtil.compareDate(i.getPmtDueDate(), new Date()) >= 0))
                .collect(Collectors.toList());
        log.info("skipFreeProductCheck notRepayPlan:{}", JSON.toJSONString(notRepayPlan));
        LoanTermNewItemFeign maxTerm = repayPlan.stream().max(comparing(LoanTermNewItemFeign::getPmtDueDate)).get();
        for (LoanTermNewItemFeign item : notRepayPlan) {
            if (item.getPmtDueDate().before(maxTerm.getPmtDueDate())) {
                throw new CjjServerException(12001, "不允许跳期提交");
            } else if (item.getPmtDueDate().equals(maxTerm.getPmtDueDate())) {
                if (Integer.parseInt(maxTerm.getTermNo()) > Integer.parseInt(item.getTermNo())) {
                    throw new CjjServerException(12001, "不允许跳期提交");
                }
            }
        }
    }

    /**
     * 用于拆分校验
     *
     * @param planInfos
     * @param loanList
     */
    public void splitCommonCheck(List<OfflineRepayReserveTrialReq.TrialPlanInfo> planInfos, List<LoanInfoNewItemFeign> loanList) {
        Map<String, List<String>> planNoMap = planInfos.stream().collect(Collectors.groupingBy(OfflineRepayReserveTrialReq.TrialPlanInfo::getOrderNo,
                Collectors.mapping(OfflineRepayReserveTrialReq.TrialPlanInfo::getPlanNo, Collectors.toList())));
        Map<String, List<LoanTermNewItemFeign>> orderNoMap = loanList.stream().collect(Collectors
                .toMap(LoanInfoNewItemFeign::getBillNo, LoanInfoNewItemFeign::getTermList));
        splitSkipPlanCheck(planNoMap, orderNoMap);
    }

    /**
     * 用于拆分校验
     *
     * @param planNoMap
     * @param orderNoMap
     */
    public void splitSkipPlanCheck(Map<String, List<String>> planNoMap, Map<String, List<LoanTermNewItemFeign>> orderNoMap) {
        planNoMap.forEach((k, v) -> {
            List<LoanTermNewItemFeign> itemFeigns = orderNoMap.get(k);
            List<LoanTermNewItemFeign> repayPlan = itemFeigns.stream().filter(i -> v.contains(i.getTermId())
                    && StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(i))).collect(Collectors.toList());
            Checker.checkAndThrowException(v.size() != repayPlan.size(), "所提交分期的状态发生变化,请重新查询试算!");
        });
    }

    public void settlementInAdvanceCheck(Map<String, List<String>> planNoMap, Map<String, List<LoanTermNewItemFeign>> orderNoMap) {
        if (planNoMap.size() > 1) {
            planNoMap.forEach((order, planNos) -> {
                if (tnqBillClientProxy.earlySettle(planNos, orderNoMap.get(order))) {
                    Checker.throwClientException("提前结清的订单只能单独还款！");
                }
            });
        }
    }

    /**
     * 获取订单信息
     * @param req
     * @return
     */
    public TNQBillRespFeign findTNQBillRespFeign(ReserveInfoSaveReq req) {
        //再次试算
        List<String> orderNoList = req.getPlanInfos().stream().map(ReservePlanInfoDto::getOrderNo).distinct().collect(Collectors.toList());
        return tnqBillClientProxy.findByUidOrOrder(req.getUid(), orderNoList, RangeType.T);
    }

    /**
     * 校验资方：需要资方试算的订单只允许还逾期或者提前结清
     * @param respFeign
     * @param planNoCollect 提交的分期号
     */
    public void checkBankTrial(TNQBillRespFeign respFeign,
                               List<String> planNoCollect){
        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        for (LoanInfoNewItemFeign loanInfoNewItemFeign: loanList) {
            loanInfoNewItemFeign.getTermList().removeIf(o -> !planNoCollect.contains(o.getTermId()));
        }
        if(CollectionUtils.isEmpty(loanList)){
            throw new CjjClientException(9999, "提交的订单分期错误，请刷新重试");
        }
        // 校验资方：需要资方试算的订单只允许还逾期或者提前结清
        //checkBank(loanList);
    }

    /**
     * 校验资方：需要资方试算的订单只允许还逾期或者提前结清
     * @param loanList
     */
    public void checkBank(List<LoanInfoNewItemFeign> loanList){
        loanList.forEach(item -> {
            if (CollectionUtils.isNotEmpty(configs.getEarlySettleTrialBankConfig())
                    && configs.getEarlySettleTrialBankConfig().contains(item.getBank())) {
                List<LoanTermNewItemFeign> termList = item.getTermList();
                // 未来期
                boolean unDueTermList = termList.stream().anyMatch(it->
                        DateUtil.compareDate(it.getPmtDueDate(), new Date())>=0);
                // 逾期
                boolean dueTermList = termList.stream().anyMatch(it->
                        DateUtil.compareDate(it.getPmtDueDate(), new Date())<0);

                if(unDueTermList && dueTermList){
                    throw new CjjClientException(12001, "订单：" + item.getBillNo() + "需要资方试算，只允许还逾期或者提前结清");
                }
            }
        });
    }


    /**
     * 重新计算调账分期金额
     * @param planInfos
     * @param reserveTerm
     * @return
     */
    private int calculateAccountAdjustAmount(List<AccountAdjustPlanInfoDto> planInfos, List<OfflineReserveRepayReq.ReserveTerm> reserveTerm){
        List<String> stagePlanNoList = reserveTerm.stream().map(OfflineReserveRepayReq.ReserveTerm::getStagePlanNo).collect(Collectors.toList());
        int accountAdjustAmount = 0;
        if(CollectionUtils.isNotEmpty(planInfos)){
            List<AccountAdjustPlanInfoDto> collect = planInfos.stream()
                    .filter(o -> stagePlanNoList.contains(o.getStagePlanNo()))
                    .collect(Collectors.toList());
            for (AccountAdjustPlanInfoDto accountAdjustPlanInfoDto: collect) {
                int sum = accountAdjustPlanInfoDto.getAdjustComponentInfos().stream()
                        .mapToInt(value -> IntegerUtil.nullToZeroInt(value.getAdjustAmount()))
                        .sum();
                accountAdjustAmount += sum;
            }
        }
        return accountAdjustAmount;
    }

    /**
     * 特殊处理：如果是调账且没有调整金额，改为非调账
     * @param reserveRepayReqLending
     */
    private void settingOfflineReserveRepayReq(OfflineReserveRepayReq reserveRepayReqLending, boolean adjust){
        // 调账金额
        Integer accountAdjustAmount = reserveRepayReqLending.getAccountAdjustAmount();
        if(adjust && IntegerUtil.nullToZeroInt(accountAdjustAmount) <= 0){
            reserveRepayReqLending.setIsAccountAdjust(ReserveAdjustTypeEnum.NO_ADJUST.name());
            reserveRepayReqLending.setAccountAdjustType(null);
            reserveRepayReqLending.setAccountAdjustAmount(null);
            reserveRepayReqLending.setAccountAdjustReason(null);
            reserveRepayReqLending.setAdjustGroup(null);
            log.info("settingOfflineReserveRepayReq-调整字段后 = {}", JSON.toJSONString(reserveRepayReqLending));
        }

    }


    /**
     * 校验还款日是逾期还是非逾期
     *
     * @param repaymentDate
     * @param isOverdue     是否逾期
     */
    public boolean checkStagePlanNoRepaymentDate(Date repaymentDate, boolean isOverdue) {
        Date date = new Date();
        // 逾期
        if (isOverdue) {
            return DateUtil.compareDate(repaymentDate, date) < 0;
        }

        // 非逾期
        return DateUtil.compareDate(repaymentDate, date) >= 0;
    }

    /**
     * 订单分期重排序，排序规则保持和还款试算一致，先拆单再排序
     * 排序规则：1-按还款日期升序，2-如果多订单多分期，还款日相同，优化还完同一订单
     * 下例子是排序好的
     * 订单   分期   还款日期
     * A01   P01    2021-11-01
     * A01   P02    2021-12-05
     * B01   P01    2021-11-01
     */
    public List<OrderNoPlanSortBo> orderNoPlanSort(List<OrderNoPlanSortBo> list) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(list), "订单分期重排序，入参为空");
        List<OrderNoPlanSortBo> sortList = new ArrayList<>();

        // 先拆单
        // 拆分逾期
        List<OrderNoPlanSortBo> exceedCollect = list.stream().filter(trialPlanInfo ->
                checkStagePlanNoRepaymentDate(trialPlanInfo.getRepayDate(), true)).collect(Collectors.toList());

        // 拆分非逾期
        List<OrderNoPlanSortBo> lendingCollect = list.stream().filter(trialPlanInfo ->
                checkStagePlanNoRepaymentDate(trialPlanInfo.getRepayDate(), false)).collect(Collectors.toList());

        // 逾期分期重排序
        // 按还款日期升序, 如果存在同日期按订单升序
        exceedCollect.sort(Comparator.comparing(OrderNoPlanSortBo::getRepayDate).thenComparing(OrderNoPlanSortBo::getOrderNo));
        // 去重订单
        List<String> distinctOrderNoList = exceedCollect.stream()
                .map(OrderNoPlanSortBo::getOrderNo)
                .distinct()
                .collect(Collectors.toList());
        int num = 1;
        for (String orderNo : distinctOrderNoList) {
            for (OrderNoPlanSortBo orderNoPlanSortBo : exceedCollect) {
                if (orderNoPlanSortBo.getOrderNo().equals(orderNo)) {
                    orderNoPlanSortBo.setSort(num);
                    sortList.add(orderNoPlanSortBo);
                    num++;
                }
            }
        }

        // 结清分期重排序
        // 按还款日期升序, 如果存在同日期按订单升序
        lendingCollect.sort(Comparator.comparing(OrderNoPlanSortBo::getRepayDate).thenComparing(OrderNoPlanSortBo::getOrderNo));
        // 去重订单
        List<String> lendingDistinctOrderNoList = lendingCollect.stream()
                .map(OrderNoPlanSortBo::getOrderNo)
                .distinct()
                .collect(Collectors.toList());
        for (String orderNo : lendingDistinctOrderNoList) {
            for (OrderNoPlanSortBo orderNoPlanSortBo : lendingCollect) {
                if (orderNoPlanSortBo.getOrderNo().equals(orderNo)) {
                    orderNoPlanSortBo.setSort(num);
                    sortList.add(orderNoPlanSortBo);
                    num++;
                }
            }
        }

        return sortList;
    }


    /**
     * 检查依赖预约单是否调账
     *
     * @param superiorReserveNo 依赖预约单
     * @return
     */
    public boolean checkSuperIsAdjust(String superiorReserveNo) {
        if (StringUtils.isNotBlank(superiorReserveNo)) {
            // 查询依赖预约单信息
            OfflineReserveRepayQueryResp.ReserveRepayDetail superOfflineRepayReserveInfo = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(superiorReserveNo);
            Checker.checkAndThrowException(Objects.isNull(superOfflineRepayReserveInfo), "未找到预约单信息");
            String isAccountAdjust = superOfflineRepayReserveInfo.getOfflineRepayReserveInfoItem().getIsAccountAdjust();
            // 依赖预约单是否调账
            return ReserveAdjustTypeEnum.ADJUST.name().equals(isAccountAdjust);
        }
        return false;
    }

    /**
     * 获取预约单信息
     *
     * @param reserveNo
     * @return
     */
    public OfflineRepayReserveProcess getOfflineRepayReserveProcess(String reserveNo) {
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andReserveNoEqualTo(reserveNo);
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = offlineRepayReserveProcessMapper.selectByExample(example);
        return offlineRepayReserveProcesses.isEmpty()? null:offlineRepayReserveProcesses.get(0);
    }

    /**
     * 检查是否在预约中
     * @param loanInfoNewItemFeignV2
     */
    public boolean isOfflineReserving(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        OfflineReserveRepayPageQueryReq repayPageQueryReq = new OfflineReserveRepayPageQueryReq();
        repayPageQueryReq.setPageSize(Integer.MAX_VALUE);
        repayPageQueryReq.setUid(loanInfoNewItemFeignV2.getUid());
        repayPageQueryReq.setBillNo(loanInfoNewItemFeignV2.getBillNo());
        OfflineReserveRepayPageQueryResp repayPageQueryResp = offlineReserveRepayClientProxy.reserveRepayPageQuery(repayPageQueryReq);
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> reserveRepayDetails = repayPageQueryResp.getDetails();
        List<String> statusList = Lists.newArrayList();
        statusList.add(ReserveStatus.INIT.name());
        statusList.add(ReserveStatus.SYNC.name());
        statusList.add(ReserveStatus.MATCH.name());
        if (CollectionUtils.isNotEmpty(reserveRepayDetails)) {
            return reserveRepayDetails.stream().map(reserveRepayDetail -> reserveRepayDetail.getOfflineRepayReserveInfoItem().getReserveStatus()).anyMatch(statusList::contains);

        }
        return false;
    }

    /**
     * 检查是否在预约中
     * @param loanInfoNewItemFeign
     */
    public boolean isOfflineReserving(LoanInfoNewItemFeign loanInfoNewItemFeign) {
        OfflineReserveRepayPageQueryReq repayPageQueryReq = new OfflineReserveRepayPageQueryReq();
        repayPageQueryReq.setPageSize(Integer.MAX_VALUE);
        repayPageQueryReq.setUid(loanInfoNewItemFeign.getUid());
        repayPageQueryReq.setBillNo(loanInfoNewItemFeign.getBillNo());
        OfflineReserveRepayPageQueryResp repayPageQueryResp = offlineReserveRepayClientProxy.reserveRepayPageQuery(repayPageQueryReq);
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> reserveRepayDetails = repayPageQueryResp.getDetails();
        List<String> statusList = Lists.newArrayList();
        statusList.add(ReserveStatus.INIT.name());
        statusList.add(ReserveStatus.SYNC.name());
        statusList.add(ReserveStatus.MATCH.name());
        if (CollectionUtils.isNotEmpty(reserveRepayDetails)) {
            return reserveRepayDetails.stream().map(reserveRepayDetail -> reserveRepayDetail.getOfflineRepayReserveInfoItem().getReserveStatus()).anyMatch(statusList::contains);

        }
        return false;
    }

}
