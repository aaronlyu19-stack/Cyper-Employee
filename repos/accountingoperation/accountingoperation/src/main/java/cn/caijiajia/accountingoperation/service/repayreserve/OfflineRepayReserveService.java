package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountentry.common.util.JsonUtil;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.OfflineRepayWorkOrderExtendBo;
import cn.caijiajia.accountingoperation.bo.chargeup.DeductMatchInfoBo;
import cn.caijiajia.accountingoperation.bo.chargeup.MatchInfoGroupBo;
import cn.caijiajia.accountingoperation.bo.chargeup.OrderMatchInfoBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.*;
import cn.caijiajia.accountingoperation.bo.reserverepay.OrderNoPlanSortBo;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.ChargeUpInfoBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeUpRecordRepayInfo;
import cn.caijiajia.accountingoperation.common.bo.OverFlowPaymentBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.dto.OfflineRepayPlanInfoDto;
import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.OfflineRepayReserveTrialReq;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.ReceiptHandleReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoQueryReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoSaveReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoUpdateReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReservePlanInfoQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayPageQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.*;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayPageQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OperatorGroupEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.*;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustWorkOrderMapper;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.proxy.OfflineRepayProxy;
import cn.caijiajia.accountingoperation.repository.OfflineRepayChargeRelationRepository;
import cn.caijiajia.accountingoperation.service.CacheService;
import cn.caijiajia.accountingoperation.service.CheckCommonService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.accountadjust.customer.CustomerAccountAdjustService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.util.*;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.common.vo.OffLineRepayInfo;
import cn.caijiajia.repayengine.common.vo.RepayOrderInfo;
import cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.cls.param.enums.TradeType;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OfflineRepayReserveService {

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private OfflineRepayService offlineRepayService;

    @Autowired
    private ReserveCommonService loancoreReserveService;
    @Autowired
    private ReserveCommonService reserveCommonService;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;
    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;
    @Autowired
    private OfflineRepayProxy offlineRepayProxy;
    @Autowired
    protected OverFlowPaymentService overFlowPaymentService;
    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;
    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;
    @Autowired
    private OfflineRepayReserveProcessMapper repayReserveProcessMapper;
    @Autowired
    private AccountAdjustWorkOrderMapper accountAdjustWorkOrderMapper;
    @Autowired
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private CheckCommonService checkCommonService;
    @Autowired
    private HandleOfflineReserveRepayProcessService handleOfflineReserveRepayProcessService;
    @Autowired
    private EnjoyTrialService enjoyTrialService;
    @Autowired
    private EnjoyCommonService enjoyCommonService;
    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;
    @Autowired
    private CacheService cacheService;
    @Autowired
    private WorkOrderCommonService workOrderCommonService;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;
    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Autowired
    private CustomerAccountAdjustService customerAccountAdjustService;

    @Autowired
    private MatchOfflineReserveRepayInfoService matchOfflineReserveRepayInfoService;
    @Autowired
    private OfflineRepayChargeRelationRepository offlineRepayChargeRelationRepository;

    @Autowired
    private OfflineRepayReserveService reserveService;

    @Autowired
    private OfflineRepayReserveDetailService offlineRepayReserveDetailService;

    private final Integer ZERO = 0;
    private final Integer TWO = 2;



    public PlanInfoQueryByUserResp queryPlanInfoByUser(OrderInfoQueryByUserReq req) {
        CustomerInfoRes customer = personasFeignClientProxy.find(req);
        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUid(customer.getUid(),
                Lists.newArrayList(LoanStatusEnum.N, LoanStatusEnum.O, LoanStatusEnum.T), RangeType.T);

        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        PlanInfoQueryByUserResp queryByUserResp = new PlanInfoQueryByUserResp();
        List<OfflineRepayPlanInfoDto> planInfoDtoList = getPlanInfoDtos(loanList);
        queryByUserResp.setPlanInfoDtos(planInfoDtoList);
        queryByUserResp.setUserName(customer.getName());
        queryByUserResp.setCustomerNo(customer.getCustomerNo());
        queryByUserResp.setPhoneNum(workOrderCommonService.desensitization(customer.getMobile(), TuominEnum.MOBILE));
        queryByUserResp.setUid(customer.getUid());
        return queryByUserResp;
    }

    public OrderInfoQueryByUserResp queryOrderInfoByUser(OrderInfoQueryByUserReq req) {
        CustomerInfoRes customer = personasFeignClientProxy.find(req);
        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUidOrOrder(customer.getUid(), null, RangeType.T);
        // 排除还享花订单
        customerAccountAdjustService.filterEnjoyOrder(respFeign);
        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        loanList = loanList.stream().filter(l -> OrderStatusConverter.LEND_EXCEED.contains(OrderStatusConverter
                .loanCore2LoanOrderStatus(l))).collect(Collectors.toList());
        List<OrderInfoQueryByUserResp.OrderSimpleInfo> list = new ArrayList<>();
        for (LoanInfoNewItemFeign itemFeign : loanList) {
            boolean setGray = itemFeign.getTermList().stream().anyMatch(t -> Constants.PAY_FLAG.equals(t.getPayFlag()));
            OrderInfoQueryByUserResp.OrderSimpleInfo simpleInfo = OrderInfoQueryByUserResp.OrderSimpleInfo.builder()
                    .orderNo(itemFeign.getBillNo()).assetId(itemFeign.getAssetId()).bank(bankNameENToCN(itemFeign.getBank()))
                    .exceedStatus(itemFeign.getExceedStatus()).status(OrderStatusConverter.loanCore2LoanOrderStatus(itemFeign)).setGray(setGray)
                    .leftAmount((Optional.ofNullable(itemFeign.getUnpaidAmt()).orElse(BigDecimal.ZERO).intValue())).build();
            list.add(simpleInfo);
        }
        return OrderInfoQueryByUserResp.builder().orderSimpleInfos(list).userName(customer.getName()).customerNo(customer.getCustomerNo())
                .uid(customer.getUid()).phoneNum(workOrderCommonService.desensitization(customer.getMobile(), TuominEnum.MOBILE)).build();
    }

    private List<OfflineRepayPlanInfoDto> getPlanInfoDtos(List<LoanInfoNewItemFeign> loanList) {
        List<OfflineRepayPlanInfoDto> planInfoDtoList = new ArrayList<>();
        OfflineRepayConfig offlineRepayConfig = configs.getOfflineRepayConfig();
        for (LoanInfoNewItemFeign itemFeign : loanList) {
            //隔离账单制订单
            if (offlineRepayConfig.isIsolateBill() && Constants.PRODUCT_GROUP_CD.equals(itemFeign.getProductGroupCd())){
                continue;
            }
            List<LoanTermNewItemFeign> termList = itemFeign.getTermList();
            if (CollectionUtils.isNotEmpty(termList)) {
                //灵活还款需展示已逾期未结清及未到期计划
//                if(productConfigService.isFreeRepayProduct(itemFeign.getProductCd())){
//                    termList = termList.stream().filter(t-> (StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(t)) && TermStatus.O.equals(t.getTermStatus()))
//                            || DateUtil.compareDate(t.getPmtDueDate(), new Date()) >= 0).collect(Collectors.toList());
//                }else {
//                    termList = termList.stream().filter(t -> StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(t)))
//                            .collect(Collectors.toList());
//                }
                termList = termList.stream().filter(t -> StagePlanStatus.LENDING.name().equals(OrderStatusConverter.termStatus2StagePlanStatus(t)))
                        .collect(Collectors.toList());

                if (CollectionUtils.isEmpty(termList)) {
                    continue;
                }
                List<AssetLabelDTO> assetLabelList = offlineRepayService.getAssetLabel(itemFeign.getBillNo(),
                        itemFeign.getAssetId(), null, LabelTypeEnum.OBTAINED);
                Map<Integer, AssetLabelDTO> labelMap = assetLabelList.stream().collect(Collectors.toMap(AssetLabelDTO::getStageNo, Function.identity()));
                for (LoanTermNewItemFeign term : termList) {
                    OfflineRepayPlanInfoDto planInfoDto = new OfflineRepayPlanInfoDto();
                    planInfoDto.setOrderNo(itemFeign.getBillNo());
                    planInfoDto.setPlanNo(term.getTermId());
                    planInfoDto.setStageNo(term.getTermNo());
                    planInfoDto.setAssetId(itemFeign.getAssetId());
                    planInfoDto.setBank(bankNameENToCN(itemFeign.getBank()));
                    planInfoDto.setExceedStatus(term.getExceedStatus());
                    planInfoDto.setRepaymentDate(term.getPmtDueDate());
                    planInfoDto.setStatus(OrderStatusConverter.termStatus2StagePlanStatus(term));
                    AssetLabelDTO assetLabelDTO = labelMap.get(Integer.valueOf(term.getTermNo()));
                    String assetLabel = assetLabelDTO != null ? StringUtils.isNotBlank(assetLabelDTO.getObtainedLabel()) ?
                            TagTypeEnum.valueOf(assetLabelDTO.getObtainedLabel()).getDesc() : null : null;
                    planInfoDto.setObtainedLabel(assetLabel);
                    int leftAmount = term.getBnpList().stream().mapToInt(t -> (Optional.ofNullable(t.getUnpaidAmt())
                            .orElse(BigDecimal.ZERO).intValue())).sum();
                    planInfoDto.setLeftAmount(leftAmount);
                    planInfoDto.setSetGray(Constants.PAY_FLAG.equals(term.getPayFlag()));
                    planInfoDtoList.add(planInfoDto);
                }
            }
        }
        return planInfoDtoList;
    }

    /**
     * 线下还款不调账-拆分试算
     *
     * @param trialReq
     * @return
     */
    public OfflineRepayReserveTrialResp offlineRepayReserveTrialSplit(OfflineRepayReserveTrialReq trialReq) {
        boolean repayDateIsNull = trialReq.getTrialPlanInfoList().stream().anyMatch(trialPlanInfo -> Objects.isNull(trialPlanInfo.getRepayDate()));
        Checker.checkAndThrowException(repayDateIsNull, "还款日期不能为空");

        String uid = trialReq.getUid();
        List<OfflineRepayReserveTrialReq.TrialPlanInfo> trialPlanInfoList = trialReq.getTrialPlanInfoList();

        List<String> orderNoList = trialPlanInfoList.stream().map(OfflineRepayReserveTrialReq.TrialPlanInfo::getOrderNo).distinct().collect(Collectors.toList());
        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUidOrOrder(null, orderNoList, RangeType.T);
        List<String> planNoCollect = trialPlanInfoList.stream().map(OfflineRepayReserveTrialReq.TrialPlanInfo::getPlanNo).distinct().collect(Collectors.toList());
//         校验资方：需要资方试算的订单只允许还逾期或者提前结清
        reserveCommonService.checkBankTrial(respFeign, planNoCollect);

        // 执行试算
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> list = offlineRepayReserveTrial(trialPlanInfoList, uid);

        OfflineRepayReserveTrialResp result = OfflineRepayReserveTrialResp.builder().resultPlanInfoList(list).build();
        // 分期重拍序
        return orderByOfflineRepayReserveTrialResp(result);
    }

    /**
     * 试算
     *
     * @return
     */
    private List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> offlineRepayReserveTrial(List<OfflineRepayReserveTrialReq.TrialPlanInfo> trialPlanInfoList,
                                                                                            String uid) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(trialPlanInfoList), "提交的试算的分期不能为空！");
        List<String> orderNoList = trialPlanInfoList.stream().map(OfflineRepayReserveTrialReq.TrialPlanInfo::getOrderNo).distinct().collect(Collectors.toList());
        List<String> planNoList = trialPlanInfoList.stream().map(OfflineRepayReserveTrialReq.TrialPlanInfo::getPlanNo).distinct().collect(Collectors.toList());
        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUidOrOrder(null, orderNoList, RangeType.T);
        reserveCommonService.commonCheck(trialPlanInfoList, respFeign.getLoanList());
        return checkCommonService.getTrialResult(uid, respFeign, planNoList, null);
    }


    public Set<String> findRepayStmt(List<String> plans, List<LoanInfoNewItemFeign> loanList) {
        List<LoanTermNewItemFeign> terms = Lists.newArrayList();
        loanList.stream().forEach(itemFeign -> terms.addAll(itemFeign.getTermList()));
        Set<String> stmts = terms.stream()
                .filter(it -> StringUtils.isNotBlank(it.getStmtNo()) && plans.contains(it.getTermId()))
                .map(it -> it.getStmtNo()).collect(Collectors.toSet());
        return stmts;
    }


    public ReserveInfoQueryResp queryReserveInfo(ReserveInfoQueryReq req) {
                        ReserveInfoQueryResp reserveInfoQueryResp = new ReserveInfoQueryResp();
        List<ReserveInfoQueryResp.ReserveInfo> reserveInfoList = new ArrayList<>();
        reserveInfoQueryResp.setReserveInfos(reserveInfoList);
        OfflineRepayReserveProcess aoOfflineRepayReserveInfo = null;
        // 线下还款工单号、调账工单号，需要查询AO库
        if(!StringUtils.isAllEmpty(req.getOfflineRepayWorkNo(), req.getAccountAdjustWorkNo())){
            aoOfflineRepayReserveInfo = getAoOfflineRepayReserveInfo(req);
            if(Objects.isNull(aoOfflineRepayReserveInfo)){
                return reserveInfoQueryResp;
            }
        }

        String reserveNo = req.getReserveNo();
        String aoReserveNo = "";
        // AO的预约单与页面的预约单号对比
        if(!Objects.isNull(aoOfflineRepayReserveInfo)){
            aoReserveNo = aoOfflineRepayReserveInfo.getReserveNo();
            boolean reserveNoNotNull = StringUtils.isNotBlank(reserveNo) && StringUtils.isNotBlank(aoReserveNo);
            if(reserveNoNotNull && !reserveNo.equals(aoReserveNo)){
                return reserveInfoQueryResp;
            }
        }

        OfflineReserveRepayPageQueryReq repayPageQueryReq = getOfflineReserveRepayPageQueryReq(req, aoReserveNo);
        // 查询loancore预约信息
        OfflineReserveRepayPageQueryResp repayPageQueryResp = offlineReserveRepayClientProxy.reserveRepayPageQuery(repayPageQueryReq);

        reserveInfoQueryResp.setTotalCount(repayPageQueryResp.getTotalRecord());
        reserveInfoQueryResp.setTotalPages(repayPageQueryResp.getTotalPageNum());

        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> details = repayPageQueryResp.getDetails();
        if (CollectionUtils.isNotEmpty(details)) {
            List<String> reserveNoList = details.stream().map(OfflineReserveRepayQueryResp.ReserveRepayDetail::getReserveNo).collect(Collectors.toList());
            OfflineRepayReserveProcessExample processExample = new OfflineRepayReserveProcessExample();
            processExample.createCriteria().andReserveNoIn(reserveNoList);
            List<OfflineRepayReserveProcess> reserveProcessList = offlineReserveQueryService.queryOfflineRepayReserveProcess(processExample);
            Map<String, OfflineRepayReserveProcess> processMap = reserveProcessList.stream().collect(Collectors.toMap(OfflineRepayReserveProcess::getReserveNo, Function.identity()));
            List<String> adjustWorkNoList = reserveProcessList.stream().map(OfflineRepayReserveProcess::getAccountAdjustWorkNo).filter(StringUtils::isNotBlank).collect(Collectors.toList());
            Map<String, String> bmpNoMap = new HashMap<>();
            if (CollectionUtils.isNotEmpty(adjustWorkNoList)) {
                AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
                example.createCriteria().andWorkOrderNoIn(adjustWorkNoList);
                List<AccountAdjustWorkOrder> adjustWorkOrders = accountAdjustWorkOrderMapper.selectByExample(example);
                bmpNoMap = adjustWorkOrders.stream().collect(Collectors.toMap(AccountAdjustWorkOrder::getWorkOrderNo, AccountAdjustWorkOrder::getTaskNo));
            }
            for (OfflineReserveRepayQueryResp.ReserveRepayDetail detail : details) {
                OfflineRepayReserveInfoItem reserveInfoItem = detail.getOfflineRepayReserveInfoItem();
                List<OfflineRepayReserveDetailItem> detailItems = detail.getOfflineRepayReserveDetailItems();
                String orderNo = detailItems.get(0).getOrderNo();
                TradeType tradeType = TradeType.ORDER;
                // 账单号
                if (TradeTypeEnum.STMT.name().equals(detail.getOfflineRepayReserveInfoItem().getTradeType())) {
                    orderNo = detail.getOfflineRepayReserveDetailItems().get(0).getStmtNo();
                    tradeType = TradeType.STMT;
                }
                ReserveInfoQueryResp.ReserveInfo reserveInfo = new ReserveInfoQueryResp.ReserveInfo();
                reserveInfo.setReserveNo(detail.getReserveNo());
                BeanUtils.copyProperties(reserveInfoItem, reserveInfo);
                reserveInfo.setUserName(reserveInfoItem.getName());
                reserveInfo.setPhoneNum(workOrderCommonService.desensitization(reserveInfoItem.getMobile(), TuominEnum.MOBILE));
                reserveInfo.setChannel(reserveInfoItem.getReserveChannel());
                reserveInfo.setStatus(ReserveStatus.valueOf(reserveInfoItem.getReserveStatus()).name());
                reserveInfo.setOrderNo(orderNo);
                reserveInfo.setTradeTypeEnum(tradeType);
                reserveInfo.setIsAdjustAccount(reserveInfoItem.getIsAccountAdjust());
                Set<String> failStatus = Sets.newHashSet(ReserveStatus.FAIL.name(), ReserveStatus.INVALID.name());
                if (failStatus.contains(reserveInfoItem.getReserveStatus())) {
                    reserveInfo.setFailMsg(reserveInfoItem.getErrorMsg());
                }
                ReserveStatusEnum reserveStatusEnum = ReserveStatusEnum.valueOf(reserveInfoItem.getReserveStatus());
                OfflineRepayReserveProcess reserveProcess = processMap.get(detail.getReserveNo());
                if (reserveProcess != null) {
                    reserveInfo.setOfflineRepayWorkOrderNo(reserveProcess.getOfflineRepayWorkNo());
                    reserveInfo.setAdjustWorkOrderNo(reserveProcess.getAccountAdjustWorkNo());
                    reserveStatusEnum = ReserveStatusEnum.valueOf(reserveProcess.getReserveStatus());
                    if (ReserveStatus.SUCCESS.name().equals(reserveInfoItem.getReserveStatus())) {
                        reserveInfo.setIncomeTime(reserveProcess.getEntryTime());
                    }
                    if (failStatus.contains(reserveInfoItem.getReserveStatus())) {
                        reserveInfo.setFailMsg(reserveProcess.getErrorMsg());
                    }
                    if (StringUtils.isNotBlank(reserveProcess.getAccountAdjustWorkNo())) {
                        reserveInfo.setAdjustBpmNo(bmpNoMap.get(reserveProcess.getAccountAdjustWorkNo()));
                    }
                }
                reserveInfo.setReserveStatus(reserveStatusEnum);
                // 是否部分还款
                reserveInfo.setParRepaymentFlag(reserveInfoItem.getParRepaymentFlag());
                reserveInfoList.add(reserveInfo);
            }
        }
        reserveInfoQueryResp.setReserveInfos(reserveInfoList);
        return reserveInfoQueryResp;
    }

    private OfflineReserveRepayPageQueryReq getOfflineReserveRepayPageQueryReq(ReserveInfoQueryReq req, String aoReserveNo) {
        String reserveNo = req.getReserveNo();

        OfflineReserveRepayPageQueryReq repayPageQueryReq = new OfflineReserveRepayPageQueryReq();
        repayPageQueryReq.setPageNo(req.getPageNum());
        repayPageQueryReq.setPageSize(req.getPageSize());
        repayPageQueryReq.setMobile(req.getPhoneNum());
        repayPageQueryReq.setName(req.getUserName());
        repayPageQueryReq.setOperator(req.getOperator());
        repayPageQueryReq.setReserveChannel(req.getChannel());
        repayPageQueryReq.setReserveStartDate(req.getStartTime());
        repayPageQueryReq.setReserveEndDate(req.getEndTime());
        repayPageQueryReq.setUid(req.getUid());
        repayPageQueryReq.setBillNo(req.getOrderNo());
        repayPageQueryReq.setReserveNo(StringUtils.isNotBlank(aoReserveNo) ? aoReserveNo : reserveNo);

        if (StringUtils.isAllBlank(req.getPhoneNum(), req.getUid(), req.getUserName(), req.getOperator(), req.getChannel())) {
            if (req.getStartTime() == null || req.getEndTime() == null) {
                repayPageQueryReq.setReserveStartDate(DateUtil.getStartOfToday());
                repayPageQueryReq.setReserveEndDate(DateUtil.getEndOfToday());
            }
        }
        List<String> statusList = getStatusList(req.getType());
        //按查询条件过滤
        if (CollectionUtils.isNotEmpty(req.getReserveState())) {
            statusList = statusList.stream().filter(it -> req.getReserveState().contains(it)).collect(Collectors.toList());
        }
        //强制过滤查询不到结果
        if (CollectionUtils.isEmpty(statusList)) {
            statusList.add("");
        }
        repayPageQueryReq.setReserveStatus(statusList);
        return repayPageQueryReq;
    }

    public List<String> getStatusList(int type) {
        List<String> statusList = Lists.newArrayList();
        if (ZERO.equals(type)) {
            statusList.add(ReserveStatus.INIT.name());
            statusList.add(ReserveStatus.SYNC.name());
        } else if (TWO.equals(type)){
            statusList.add(ReserveStatus.INIT.name());
            statusList.add(ReserveStatus.SYNC.name());
            statusList.add(ReserveStatus.MATCH.name());
            statusList.add(ReserveStatus.SUCCESS.name());
            statusList.add(ReserveStatus.FAIL.name());
            statusList.add(ReserveStatus.INVALID.name());
        } else {
            statusList.add(ReserveStatus.MATCH.name());
            statusList.add(ReserveStatus.SUCCESS.name());
            statusList.add(ReserveStatus.FAIL.name());
            statusList.add(ReserveStatus.INVALID.name());
        }
        return statusList;
    }

    public ReservePlanInfoQueryResp queryReservePlanInfo(ReservePlanInfoQueryReq req) {
        OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail = getReserveInfo(req.getReserveNo());
        List<OfflineRepayReserveDetailItem> detailItems = reserveRepayDetail.getOfflineRepayReserveDetailItems();

        List<ReservePlanInfoDto> reservePlanInfoDtoList = new ArrayList<>();
        for (OfflineRepayReserveDetailItem detailItem : detailItems) {
            // 逾期天数
            Integer OverdueDays = DateUtil.differenceDay(detailItem.getRepayDate().getTime());

            ReservePlanInfoDto reservePlanInfoDto = new ReservePlanInfoDto();
            BeanUtils.copyProperties(detailItem, reservePlanInfoDto);
            reservePlanInfoDto.setPlanNo(detailItem.getStagePlanNo());
            reservePlanInfoDto.setOverdueDays(OverdueDays);
            reservePlanInfoDtoList.add(reservePlanInfoDto);
        }
        ReservePlanInfoQueryResp queryResp = new ReservePlanInfoQueryResp();
        queryResp.setReserveNo(req.getReserveNo());
        queryResp.setReservePlanInfoList(reservePlanInfoDtoList);
        return queryResp;
    }

    public void saveReserveInfo(ReserveInfoSaveReq req, String invokeFlag) {
        // 不支持提前结清非最后一期部分还款
        checkSettleParRepayment(req);
        // 提交的订单数量不能超过阈值
        checkOrderNumber(req);
        // 获取订单信息
        TNQBillRespFeign tnqBillRespFeign = reserveCommonService.findTNQBillRespFeign(req);
        // 订单制与账单制订单不支持打包还款
        checkOrderType(tnqBillRespFeign);
        // 跳单、重新试算、repayfront校验
        checkRepay(req, false, tnqBillRespFeign, null, null, null);
//        loancoreReserveService.splitSaveReserveInfo(req, tnqBillRespFeign);
        loancoreReserveService.saveReserveInfo(req, tnqBillRespFeign, invokeFlag);
    }


    /**
     * 跳单、重新试算、repayfront校验
     *
     * @param req
     * @param adjust              是否调账
     * @param respFeign           订单信息
     * @param repayAmount         实还金额
     * @param superiorReserveNo   依赖预约单
     * @param repayReserveProcess
     * @return
     */
    public List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> checkRepay(ReserveInfoSaveReq req,
                                                                             boolean adjust,
                                                                             TNQBillRespFeign respFeign,
                                                                             Integer repayAmount,
                                                                             String superiorReserveNo, OfflineRepayReserveProcess repayReserveProcess) {
        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        List<String> planNoList = req.getPlanInfos().stream().map(ReservePlanInfoDto::getPlanNo).distinct().collect(Collectors.toList());
        //跳单校验
        String str = JSON.toJSONString(req.getPlanInfos());
        List<OfflineRepayReserveTrialReq.TrialPlanInfo> target = JSON.parseArray(str, OfflineRepayReserveTrialReq.TrialPlanInfo.class);
        reserveCommonService.commonCheck(target, loanList);
        Set<String> stmt = findRepayStmt(planNoList, loanList);
        log.info("checkRepay {} {}", JSON.toJSONString(planNoList), JSON.toJSONString(stmt));
        Checker.checkArgument(stmt.size() <= 1, "暂未支持还享花订单多账期预约还款");
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult = checkCommonService.getTrialResult(req.getUid(), respFeign, planNoList, repayAmount);
        log.info("trialResult = {}", JSON.toJSONString(trialResult));
        // 是否包含了逾期和非逾期
        boolean overdueSettle = isOverdueSettle(req);
        // 检查依赖预约单是否调账
        boolean superIsAdjust = reserveCommonService.checkSuperIsAdjust(superiorReserveNo);

        // 非调账、不包含逾期且不包含提前结清的、依赖预约单非调账，需要校验
        if (!adjust && !overdueSettle && !superIsAdjust) {
            checkTwoTrialResult(req, trialResult);
        }
        boolean skipCheckRepayfront = checkCommonService.skipCheckRepayfront(superiorReserveNo, RepayWay.AO_OFFLINE, repayReserveProcess, loanList);
        if (!skipCheckRepayfront) {
            log.info("repayfront进行校验 ");
            reserveCommonService.repayFrontCheck(respFeign, trialResult, RepayFrontTypeEnum.OFFLINE_REPAY);
        }
        return trialResult;
    }

    /**
     * 订单制-创建工单并提交RE线下还款
     *
     * @param infoSaveReq
     * @param repayReserveProcess
     * @param repayDetail
     * @param tnqBillRespFeign
     * @return
     */
    public String createOffline(ReserveInfoSaveReq infoSaveReq,
                                OfflineRepayReserveProcess repayReserveProcess,
                                OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail,
                                TNQBillRespFeign tnqBillRespFeign,
                                OfflineRepayReserveContext context) {
        // 是否调账
        boolean adjust = ReserveAdjustTypeEnum.ADJUST.name().equals(repayDetail.getOfflineRepayReserveInfoItem().getIsAccountAdjust());
        // 预约单号
        String reserveNo = repayReserveProcess.getReserveNo();
        // 依赖预约单
        String superiorReserveNo = repayDetail.getOfflineRepayReserveInfoItem().getSuperiorReserveNo();

        Integer repayAmount = null;
        // 是否部分还款
        if (ParRepaymentFlagEnum.Y.matches(repayReserveProcess.getParRepaymentFlag())) {
            repayAmount = repayDetail.getOfflineRepayReserveInfoItem().getRepayAmount();
        }
        // 获取客户信息
        CustomerInfoRes customerInfoRes = personasFeignClientProxy.findCustomer(infoSaveReq.getUid());
        // 账单制校验，是否有处理中的
        checkStmtProcessing(infoSaveReq, tnqBillRespFeign, customerInfoRes);
        // 还款前重校验：跳单、重新试算、repayfront
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResultPlanInfos = checkRepay(infoSaveReq, adjust, tnqBillRespFeign, repayAmount, superiorReserveNo, repayReserveProcess);
        //根据挂帐金额试算各个分期实还金额
        log.info("线下还款提交时试算的分期结果 {} ", JsonUtil.toJSONString(trialResultPlanInfos));
        // 校验金额，试算金额不能比页面提交金额大
        checkTrialAmount(trialResultPlanInfos, repayDetail);
        // 重新更新调账预约单金额
        updateAdjustAmount(trialResultPlanInfos, repayDetail, adjust);
        // 预约单是否已经生成了线下还款工单号
        OfflineRepayReserveProcess offlineRepayReserveProcesses = offlineWorkOrderNoExists(reserveNo);
        String workOrderNo = offlineRepayReserveProcesses.getOfflineRepayWorkNo();
        OfflineRepayWorkOrderWithBLOBs workOrderWithBLOBs = null;
        // 生成新工单号
        if(StringUtils.isBlank(workOrderNo)){
            workOrderNo = createWorkNo();
            // 创建工单
            workOrderWithBLOBs = newSaveWorkOrder(workOrderNo, customerInfoRes, repayReserveProcess, trialResultPlanInfos, adjust, tnqBillRespFeign);
            // 更新工单号到预约单
            updateOfflineRepayWorkOrderNo(reserveNo, workOrderNo);
            // 透传到bizflow流程
            context.getRepayReserveProcess().setOfflineRepayWorkNo(workOrderNo);
            log.info("workOrderNo = {}, 更新工单号到预约单 = {}", workOrderNo, reserveNo);
        }else {
            workOrderWithBLOBs = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo).get(0);
            log.info("workOrderWithBLOBs = {}", JSON.toJSONString(workOrderWithBLOBs));
        }

        // 提交repayengine
        RepayApplySubmitResp submitResp = repayFeignClientProxy.repayApply(submitRepay(tnqBillRespFeign, repayReserveProcess, workOrderNo, trialResultPlanInfos, context.isNewMatchChargeUpLogSwitch()));
        // 校验re返回结果是否需要重试
        checkRepayApplySubmitResp(submitResp);
        //更新extend
        updateExtend(workOrderWithBLOBs, submitResp);
        return workOrderNo;

    }


    /**
     * 还享花账单制-创建工单并提交RE还款
     *
     * @param infoSaveReq
     * @param repayReserveProcess
     * @param repayDetail
     * @param tnqBillRespFeign
     * @return
     */
    public String enjoyCreateOffline(ReserveInfoSaveReq infoSaveReq,
                                     OfflineRepayReserveProcess repayReserveProcess,
                                     OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail,
                                     TNQBillRespFeign tnqBillRespFeign,
                                     OfflineRepayReserveContext context) {
        String uid = infoSaveReq.getUid();
        String reserveNo = repayReserveProcess.getReserveNo();
        //部分还款标示
        String parRepaymentFlag = repayReserveProcess.getParRepaymentFlag();

        // 实还
        int repayAmount = infoSaveReq.getRepayAmount();
        List<String> stmtNoCollect = repayDetail.getOfflineRepayReserveDetailItems()
                .stream()
                .map(OfflineRepayReserveDetailItem::getStmtNo)
                .distinct()
                .collect(Collectors.toList());
        // 获取客户信息
        CustomerInfoRes customerInfoRes = personasFeignClientProxy.findCustomer(infoSaveReq.getUid());
        //简单校验 有处理中的账单制就重试等待
        checkStmtProcessing(infoSaveReq, tnqBillRespFeign, customerInfoRes);
        List<TrailOrderInfo> trailOrderInfos = enjoyCommonService.getTrailOrderInfoByOfflineRepayReserveDetailItems(repayDetail.getOfflineRepayReserveDetailItems());
        // 重新试算-传入还款金额
        List<EnjoyTrailBO> trailRepayAmountList = enjoyTrialService.handleBillRepayTrial(uid, stmtNoCollect, repayAmount, trailOrderInfos);
        // 账单试算
        List<EnjoyTrailBO> enjoyTrailBOS = enjoyTrialService.handleBillRepayTrial(uid, stmtNoCollect, null, trailOrderInfos);
        // 试算结果比较
        enjoyCommonService.checkEnjoyTrail(trailRepayAmountList, enjoyTrailBOS, repayAmount, parRepaymentFlag);
        // 校验不允许跨账单
        enjoyCommonService.checkSpanStmt(stmtNoCollect, uid);

        // 预约单是否已经生成了线下还款工单号
        OfflineRepayReserveProcess offlineRepayReserveProcesses = offlineWorkOrderNoExists(reserveNo);
        String workOrderNo = offlineRepayReserveProcesses.getOfflineRepayWorkNo();
        OfflineRepayWorkOrderWithBLOBs workOrderWithBLOBs = null;
        // 生成新工单号
        if(StringUtils.isBlank(workOrderNo)){
            workOrderNo = createWorkNo();
            // 创建工单
            workOrderWithBLOBs = enjoyNewSaveWorkOrder(workOrderNo, customerInfoRes,
                    repayReserveProcess, trailRepayAmountList, tnqBillRespFeign);
            // 更新工单号到预约单
            updateOfflineRepayWorkOrderNo(reserveNo, workOrderNo);
            // 透传到bizflow流程
            context.getRepayReserveProcess().setOfflineRepayWorkNo(workOrderNo);
            log.info("workOrderNo = {}, 更新工单号到预约单 = {}", workOrderNo, reserveNo);
        }else {
            workOrderWithBLOBs = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo).get(0);
            log.info("workOrderWithBLOBs = {}", JSON.toJSONString(workOrderWithBLOBs));
        }

        // 还享花账单制-组装RE请求参数对象
        RepayApplySubmitReq repayApplySubmitReq = enjoySubmitRepay(uid, workOrderNo, trailRepayAmountList, offlineRepayReserveProcesses, context.isNewMatchChargeUpLogSwitch());
        // 提交repayengine
        RepayApplySubmitResp submitResp = repayFeignClientProxy.repayApply(repayApplySubmitReq);
        // 校验re返回结果是否需要重试
        checkRepayApplySubmitResp(submitResp);
        //更新extend
        updateExtend(workOrderWithBLOBs, submitResp);
        return workOrderNo;
    }

    private void checkStmtProcessing(ReserveInfoSaveReq infoSaveReq,
                                     TNQBillRespFeign tnqBillRespFeign,
                                     CustomerInfoRes customerInfoRes) {
        List<String> planNoList = infoSaveReq.getPlanInfos().stream().map(ReservePlanInfoDto::getPlanNo).collect(Collectors.toList());
        Set<String> stmt = findRepayStmt(planNoList, tnqBillRespFeign.getLoanList());
        log.info("checkStmtProcessing {} ", JSON.toJSONString(stmt));
        //账单制校验，是否有处理中的
        if (stmt.size() > 0) {
            if (configs.getRepayReserveConfigBo().getSkipCheckStmtUid().contains(customerInfoRes.getUid())) {
                return;
            }
            List<OfflineRepayWorkOrder> process = offlineRepayWorkOrderService.selectWorkOrderByCustomer(customerInfoRes.getCustomerNo(), WorkOrderStatusEnum.PROCESS_SET);
            log.info("checkStmtProcessing workOrder size {} ", process.size());
            if (CollectionUtils.isEmpty(process)) {
                return;
            }
            List<String> workOrderNos = process.stream().map(OfflineRepayWorkOrder::getWorkOrderNo).collect(Collectors.toList());
            List<OfflineRepayOrderInfo> repayOrderInfos = offlineRepayOrderInfoService.selectByWorkOrderNos(workOrderNos);
            log.info("checkStmtProcessing repay order size {} ", repayOrderInfos.size());
            if (CollectionUtils.isEmpty(repayOrderInfos)) {
                return;
            }
            //简单判断 有处理中的账单制就重试等待。
            repayOrderInfos = repayOrderInfos.stream()
                    .filter(it -> it.getOrderNo().startsWith(PayBusinessTypeEnum.ENJOY_PAY.getPrefix()) || it.getOrderNo().startsWith(PayBusinessTypeEnum.FUN_PAY.getPrefix()))
                    .collect(Collectors.toList());
            log.info("checkStmtProcessing repay stmt order size {} ", repayOrderInfos.size());
            Checker.checkBizFlow(CollectionUtils.isEmpty(repayOrderInfos), "有处理中的账单线下还款");
        }
    }

    /**
     * 订单制-组装RE请求参数对象
     *
     * @param tnqBillRespFeign
     * @param repayReserveProcess
     * @param workOrderNo
     * @param planInfos
     * @param newMatchChargeUpLogSwitch
     * @return
     */
    private RepayApplySubmitReq submitRepay(TNQBillRespFeign tnqBillRespFeign, OfflineRepayReserveProcess repayReserveProcess, String workOrderNo,
                                            List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> planInfos, boolean newMatchChargeUpLogSwitch) {
        int repayAmount = 0;
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (OfflineRepayReserveTrialResp.TrialResultPlanInfo stageRepayTrial : planInfos) {
            RepayApplySubmitReq.StagePlanItem stagePlanItem = new RepayApplySubmitReq.StagePlanItem();
            stagePlanItem.setPayType(PayType.AO_OFFLINE_PAY);
            //分期试算金额
            Integer amount = stageRepayTrial.getRepayAmount();
            stagePlanItem.setAmount(amount);
            stagePlanItem.setStageOrderNo(stageRepayTrial.getOrderNo());
            stagePlanItem.setOrderNo(stageRepayTrial.getOrderNo());
            stagePlanItem.setStagePlanNo(stageRepayTrial.getPlanNo());
            stagePlanItem.setStageNo(stageRepayTrial.getStageNo());
            stagePlanItems.add(stagePlanItem);
            repayAmount += Optional.ofNullable(amount).orElse(0);
        }
        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        payItem.setPayType(PayType.AO_OFFLINE_PAY);
        payItem.setPayAmount(repayAmount);
        payItem.setPayInstrumentNo(workOrderNo);

        List<RepayApplySubmitReq.PayItem> payItems = Lists.newArrayList();
        payItems.add(payItem);
        //增加还款渠道channel和workOrderType
        Map<String, String> extentMap = new HashMap<>();
        extentMap.put("extRepayType", PaymentTypeEnum.OFFLINE.getBizName());
        // 线下还款短信场景码
        extentMap.put("sceneCode", Constants.OFF_AUT_REP);
        // 预销账明细（先冻结，入账成功后以次销账）
        List<ChargeUpRecordRepayInfo> chargeUpRecordRepayInfos = transferChargeRecordUp(repayReserveProcess);
        extentMap.put(Constants.OFFLINE_APPLY_CHARGE_UP_RECORD, JSON.toJSONString(chargeUpRecordRepayInfos));
        // 试算标识
        String trialMode = checkCommonService.getTrialMode(tnqBillRespFeign);
        extentMap.put(Constants.OFFLINE_APPLY_TRIAL_MODE, trialMode);

        RepayApplySubmitReq submitReq = RepayApplySubmitReq.builder()
                .uid(repayReserveProcess.getUid())
                .bizSerial(workOrderNo)
                .requestSource(Constants.SYSTEMNAME)
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayWay(RepayWay.AO_OFFLINE)
                .repayAmount(repayAmount)
                .stagePlanItemList(stagePlanItems)
                .payItemList(payItems)
                .extInfoMap(extentMap)
                .build();
        if(newMatchChargeUpLogSwitch) {
            List<OffLineRepayInfo> offLineRepayList = createOffLineRepayInfos(repayReserveProcess, workOrderNo, stagePlanItems);
            submitReq.setOffLineRepayList(offLineRepayList);
        }
        enhanceSplitFact(submitReq, repayReserveProcess);
        return submitReq;
    }

    private void enhanceSplitFact(RepayApplySubmitReq submitReq, OfflineRepayReserveProcess reserveProcess) {
        try {
            OfflineProcessExt offlineProcessExt = HandleOfflineReserveRepayProcessService.getOfflineProcessExt(reserveProcess.getExtend());
            SplitFactBo splitFactBo = Optional.ofNullable(offlineProcessExt).map(OfflineProcessExt::getSplitFactBo).orElse(null);
            if (splitFactBo != null) {
                DeductTagEnum deductTag = splitFactBo.getDeductTag();
                SplitFactBo newSplitFactBo = new SplitFactBo();
                newSplitFactBo.setDeductTag(deductTag);
                newSplitFactBo.setOrderList(splitFactBo.getOrderList());
                if (deductTag == DeductTagEnum.A) {
                    String dependentSerial = splitFactBo.getDependentSerial();
                    OfflineRepayReserveProcess dependentOfflineReserveProcess = reserveService.offlineWorkOrderNoExists(dependentSerial);
                    String offlineRepayWorkNo = dependentOfflineReserveProcess.getOfflineRepayWorkNo();
                    newSplitFactBo.setDependentSerial(offlineRepayWorkNo);
                }
                offlineProcessExt.setSplitFactBo(newSplitFactBo);
                // 更新offlineProcessExt
                OfflineRepayReserveProcess offlineRepayReserveProcess = new OfflineRepayReserveProcess();
                offlineRepayReserveProcess.setId(reserveProcess.getId());
                offlineRepayReserveProcess.setExtend(JSON.toJSONString(offlineProcessExt));
                reserveProcess.setExtend(JSON.toJSONString(offlineProcessExt));
                offlineRepayReserveStoreService.updateProcessById(offlineRepayReserveProcess);
                Map<String, String> extInfoMap = submitReq.getExtInfoMap();
                extInfoMap.put(Constants.DEDUCT_TAG_SPLIT_FACT, JSON.toJSONString(newSplitFactBo));
                submitReq.setExtInfoMap(extInfoMap);
                log.info("originalSplitFactBo:{}, newSplitFactBo;{}", JSON.toJSONString(splitFactBo), JSON.toJSONString(newSplitFactBo));
            }
        } catch (Exception e) {
            log.error("enhanceSplitFact error,submitReq:{}, reserveNo:{}", JSON.toJSONString(submitReq), reserveProcess.getReserveNo(), e);
        }
    }

    private List<OffLineRepayInfo> createOffLineRepayInfos(OfflineRepayReserveProcess repayReserveProcess, String workOrderNo, List<RepayApplySubmitReq.StagePlanItem> stagePlanItems) {
        // 查询预约订单明细
        List<OrderMatchInfoBo> orderMatchInfoBoList = getOrderMatchInfoBoList(stagePlanItems);
        List<SelectedBo> selectedBos = HandleOfflineReserveRepayProcessService.getSelectedBos(repayReserveProcess.getMatchBankSerialInfo());
        Map<String, Integer> bankSerialAvailableAmountMap = selectedBos.stream().collect(Collectors.toMap(SelectedBo::getBankSerial, SelectedBo::getRepayAmount));
        List<String> bankSerialList = selectedBos.stream().map(SelectedBo::getBankSerial).collect(Collectors.toList());
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryOverFlowPaymentByBankSerialList(bankSerialList);
        List<MatchInfoGroupBo> matchInfoGroupBoList = matchOfflineReserveRepayInfoService.getMatchInfoGroupBoList(orderMatchInfoBoList, overFlowPayments, bankSerialAvailableAmountMap, workOrderNo);
        List<OfflineRepayChargeRelation> offlineRepayChargeRelation = matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelation(matchInfoGroupBoList, workOrderNo, repayReserveProcess.getReserveNo());
        offlineRepayChargeRelationRepository.saveAllByHints(offlineRepayChargeRelation, null);
        return getOfflineRepayInfoList(matchInfoGroupBoList);
    }

    /**
     * 获取线下还款信息
     * @param receiptHandleReq 线下还款请求信息
     * @param workOrderNo 线下还款工作单号
     * @param stagePlanItems 线下还款分期信息
     * @return 线下还款信息
     */
    public List<OffLineRepayInfo> createOffLineRepayInfos(ReceiptHandleReq receiptHandleReq, String workOrderNo, List<RepayApplySubmitReq.StagePlanItem> stagePlanItems) {
        // 查询预约订单明细
        List<OrderMatchInfoBo> orderMatchInfoBoList = getOrderMatchInfoBoList(stagePlanItems);
        List<ChargeUpInfoBo> transferList = receiptHandleReq.getTransferList();

        Map<String, Integer> bankSerialAvailableAmountMap = transferList.stream().collect(Collectors.toMap(ChargeUpInfoBo::getBankSerial, ChargeUpInfoBo::getOverFlowAmount));
        List<String> bankSerialList = transferList.stream().map(ChargeUpInfoBo::getBankSerial).collect(Collectors.toList());
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryOverFlowPaymentByBankSerialList(bankSerialList);
        overFlowPayments.forEach(overFlowPayment -> {overFlowPayment.setRepayOrderNo(null);});
        List<MatchInfoGroupBo> matchInfoGroupBoList = matchOfflineReserveRepayInfoService.getMatchInfoGroupBoList(orderMatchInfoBoList, overFlowPayments, bankSerialAvailableAmountMap, workOrderNo);
        List<OfflineRepayChargeRelation> offlineRepayChargeRelation = matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelation(matchInfoGroupBoList, workOrderNo, null);
        offlineRepayChargeRelationRepository.saveAllByHints(offlineRepayChargeRelation, null);
        return getOfflineRepayInfoList(matchInfoGroupBoList);
    }

    private List<OffLineRepayInfo> getOfflineRepayInfoList(List<MatchInfoGroupBo> matchInfoGroupBoList) {
        return matchInfoGroupBoList.stream().map(this::buildOffLineRepayInfo).collect(Collectors.toList());

    }

    private OffLineRepayInfo buildOffLineRepayInfo(MatchInfoGroupBo matchInfoGroupBo) {
        OffLineRepayInfo offLineRepayInfo = new OffLineRepayInfo();
        List<RepayOrderInfo> repayOrderInfos = matchInfoGroupBo.getOrderMatchInfoBoList().stream()
                .map(this::getRepayOrderInfo).collect(Collectors.toList());
        List<DeductDetailInfo> deductDetailInfos = matchInfoGroupBo.getDeductMatchInfoBoList().stream()
                .map(this::getDeductDetailInfo).collect(Collectors.toList());
        offLineRepayInfo.setRepayOrderInfoList(repayOrderInfos);
        offLineRepayInfo.setDeductDetailInfoList(deductDetailInfos);
        return offLineRepayInfo;
    }

    private DeductDetailInfo getDeductDetailInfo(DeductMatchInfoBo deductMatchInfoBo) {
        DeductDetailInfo deductDetailInfo = new DeductDetailInfo();
        deductDetailInfo.setBankSerial(deductMatchInfoBo.getBankSerial());
        deductDetailInfo.setDeductSerial(deductMatchInfoBo.getDeductNo());
        deductDetailInfo.setDeductSeqNo(deductMatchInfoBo.getSequence());
        deductDetailInfo.setDeductAmount(deductMatchInfoBo.getAmount());
        deductDetailInfo.setChargeUpChannel(deductMatchInfoBo.getChargeUpChannel());
        deductDetailInfo.setChargeUpChannelType(deductMatchInfoBo.getChargeUpChannelType());
        return deductDetailInfo;
    }

    private RepayOrderInfo getRepayOrderInfo(OrderMatchInfoBo orderMatchInfoBo) {
        return RepayOrderInfo.builder().stageOrderNo(orderMatchInfoBo.getOrderNo()).build();
    }

    private List<OrderMatchInfoBo> getOrderMatchInfoBoList(List<RepayApplySubmitReq.StagePlanItem> planInfos) {
        Map<String, Integer> orderAmountMap = planInfos.stream()
                .collect(Collectors.groupingBy(
                        RepayApplySubmitReq.StagePlanItem::getOrderNo,
                        Collectors.summingInt(RepayApplySubmitReq.StagePlanItem::getAmount)
                ));
        return orderAmountMap.entrySet().stream()
                .map(e -> new OrderMatchInfoBo(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    private List<ChargeUpRecordRepayInfo> transferChargeRecordUp(OfflineRepayReserveProcess repayReserveProcess) {
        JSONObject jsonObject = JSON.parseObject(configs.getChargeConfigsV2().toString());
        JSONObject shuHe = jsonObject.getJSONObject(Constants.SHUHE_UPPER_CASE);
        List<SelectedBo> selectedBos = HandleOfflineReserveRepayProcessService.getSelectedBos(repayReserveProcess.getMatchBankSerialInfo());
        return selectedBos.stream().map(selectedBo -> {
            ChargeUpRecordRepayInfo chargeUpRecordRepayInfo = new ChargeUpRecordRepayInfo();
            chargeUpRecordRepayInfo.setBankSerial(selectedBo.getBankSerial());
            chargeUpRecordRepayInfo.setAmount(selectedBo.getRepayAmount());
            chargeUpRecordRepayInfo.setChannel(selectedBo.getChannel());
            JSONObject channelInfo = shuHe.getJSONObject(selectedBo.getChannel());
            String payType = channelInfo != null ? channelInfo.getString("TYPE") : null;
            chargeUpRecordRepayInfo.setPayType(payType);
            return chargeUpRecordRepayInfo;
        }).collect(Collectors.toList());
    }


    /**
     * 还享花账单制-组装RE请求参数对象
     *
     * @param uid
     * @param workOrderNo                  工单号
     * @param trailRepayAmountList         还享花试算结果
     * @param offlineRepayReserveProcesses
     * @param newMatchChargeUpLogSwitch
     * @return
     */
    private RepayApplySubmitReq enjoySubmitRepay(String uid,
                                                 String workOrderNo,
                                                 List<EnjoyTrailBO> trailRepayAmountList, OfflineRepayReserveProcess offlineRepayReserveProcesses, boolean newMatchChargeUpLogSwitch) {
        Map<String, String> extInfoMap = Maps.newHashMapWithExpectedSize(4);
        extInfoMap.put("extRepayType", PaymentTypeEnum.OFFLINE.getBizName());
        // 账单号
        List<String> stmtNoList = trailRepayAmountList.stream().map(EnjoyTrailBO::getStmtNo).distinct().collect(Collectors.toList());

        // 组装还款分期列表
        int repayAmount = 0;
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (EnjoyTrailBO orderInfo : trailRepayAmountList) {
            String orderNo = orderInfo.getOrderNo();
            int trailRepayAmount = IntegerUtil.nullToZeroInt(orderInfo.getRepayAmount());

            RepayApplySubmitReq.StagePlanItem stagePlanItem = new RepayApplySubmitReq.StagePlanItem();
            stagePlanItem.setPayType(PayType.AO_OFFLINE_PAY);
            //试算实际要还的金额
            stagePlanItem.setAmount(trailRepayAmount);
            stagePlanItem.setStageOrderNo(orderNo);
            stagePlanItem.setOrderNo(orderNo);
            stagePlanItem.setStagePlanNo(orderInfo.getTermId());
            stagePlanItem.setStageNo(orderInfo.getTermNo());
            stagePlanItems.add(stagePlanItem);
            repayAmount += trailRepayAmount;
        }

        // 支付信息列表
        List<RepayApplySubmitReq.PayItem> payItems = Lists.newArrayList();
        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        payItem.setPayType(PayType.AO_OFFLINE_PAY);
        payItem.setPayAmount(repayAmount);
        payItem.setPayInstrumentNo(workOrderNo);
        payItems.add(payItem);

        RepayApplySubmitReq repayApplySubmitReq = new RepayApplySubmitReq();
        repayApplySubmitReq.setUid(uid);
        repayApplySubmitReq.setRequestSource(Constants.SYSTEMNAME);
        repayApplySubmitReq.setBizSerial(workOrderNo);
        repayApplySubmitReq.setRepayAmount(repayAmount);
        repayApplySubmitReq.setRepayType(RepayType.BY_AMOUNT);
        repayApplySubmitReq.setRepayWay(RepayWay.AO_OFFLINE);
        repayApplySubmitReq.setBillNoList(stmtNoList);
        repayApplySubmitReq.setSceneCode(Constants.OFF_AUT_REP);
        repayApplySubmitReq.setStagePlanItemList(stagePlanItems);
        repayApplySubmitReq.setPayItemList(payItems);
        repayApplySubmitReq.setExtInfoMap(extInfoMap);
        if(newMatchChargeUpLogSwitch) {
            List<OffLineRepayInfo> offLineRepayList = createOffLineRepayInfos(offlineRepayReserveProcesses, workOrderNo, stagePlanItems);
            repayApplySubmitReq.setOffLineRepayList(offLineRepayList);
        }
        enhanceSplitFact(repayApplySubmitReq, offlineRepayReserveProcesses);
        return repayApplySubmitReq;
    }


    /**
     * 订单制-创建线下还款工单
     *
     * @param workOrderNo
     * @param customerDto
     * @param repayReserveProcess
     * @param trialResultPlanInfos
     * @param adjust
     * @param tnqBillRespFeign
     * @return
     */
    public OfflineRepayWorkOrderWithBLOBs newSaveWorkOrder(String workOrderNo,
                                                           CustomerInfoRes customerDto,
                                                           OfflineRepayReserveProcess repayReserveProcess,
                                                           List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResultPlanInfos,
                                                           Boolean adjust, TNQBillRespFeign tnqBillRespFeign) {

        //先写死，1.后台job触发无法获取到. 2.用户从app发起的也无法获取到.
        ParameterThreadLocal.setEnterprise(Constants.SHUHE);
        Checker.checkArgument(CollectionUtils.isNotEmpty(trialResultPlanInfos), "订单试算结果为空");
        log.info("payments原始 = {}", JSON.toJSONString(repayReserveProcess));
        List<OverFlowPaymentBo> payments = findPayment(repayReserveProcess);
        log.info("payments处理后 = {}", JSON.toJSONString(payments));

        String operator = ParameterThreadLocal.getName() == null ? Constants.SYSTEM : ParameterThreadLocal.getName();
        // 对公账户在此设置
        OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = new OfflineRepayWorkOrderWithBLOBs();
        offlineRepayWorkOrderWithBLOBs.setWorkOrderNo(workOrderNo);
        // 对公账户
        offlineRepayWorkOrderWithBLOBs.setCollectionAccount(payments.get(0).getChannel());
        offlineRepayWorkOrderWithBLOBs.setCustomerNo(customerDto.getCustomerNo());
        offlineRepayWorkOrderWithBLOBs.setName(customerDto.getName());
        int repayAmount = trialResultPlanInfos.stream().mapToInt(p -> Optional.ofNullable(p.getRepayAmount()).orElse(0)).sum();
        offlineRepayWorkOrderWithBLOBs.setRepayAmount(repayAmount);
        //挂账流水总金额
        int sum = payments.stream().mapToInt(OverFlowPaymentBo::getOverFlowAmount).sum();
        offlineRepayWorkOrderWithBLOBs.setBalanceAmount(sum);
        offlineRepayWorkOrderWithBLOBs.setOperator(operator);
        offlineRepayWorkOrderWithBLOBs.setOperateDate(new Date());
        offlineRepayWorkOrderWithBLOBs.setStatus(WorkOrderStatusEnum.SUCCESS.getBizName());
        offlineRepayWorkOrderWithBLOBs.setAuditDate(new Date());
        offlineRepayWorkOrderWithBLOBs.setAdjust(adjust.toString());
        //预约备注
        offlineRepayWorkOrderWithBLOBs.setRepayExplain(repayReserveProcess.getRemark());

        List<String> stagePlanNos = trialResultPlanInfos.stream().map(OfflineRepayReserveTrialResp.TrialResultPlanInfo::getPlanNo).collect(Collectors.toList());

        List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = offlineRepayOrderInfoTotalBos(workOrderNo, customerDto, trialResultPlanInfos, tnqBillRespFeign);

        log.info("After {}", JSON.toJSONString(offlineRepayOrderInfoBos));
        //
        offlineRepayWorkOrderWithBLOBs.setCertificate(null);
        offlineRepayWorkOrderWithBLOBs.setTransferInformation(JSON.toJSONString(buildTransferInfo(payments)));

        if (offlineRepayService.determineWorkOrderExisted(workOrderNo)) {
            throw new CjjClientException(12001, "相同工单号已存在请核实");
        }
        offlineRepayProxy.initOfflineRepay(workOrderNo, stagePlanNos, offlineRepayWorkOrderWithBLOBs, offlineRepayOrderInfoBos);
        return offlineRepayWorkOrderWithBLOBs;
    }


    /**
     * 还享花账单制-创建线下还款工单
     *
     * @param workOrderNo         线下还款工单号
     * @param customerDto         客户信息
     * @param repayReserveProcess 预约信息
     * @param trailBOList         还享花试算结果
     * @param tnqBillRespFeign    分期信息
     * @return
     */
    public OfflineRepayWorkOrderWithBLOBs enjoyNewSaveWorkOrder(String workOrderNo,
                                                                CustomerInfoRes customerDto,
                                                                OfflineRepayReserveProcess repayReserveProcess,
                                                                List<EnjoyTrailBO> trailBOList,
                                                                TNQBillRespFeign tnqBillRespFeign) {
        Date date = new Date();
        //先写死，1.后台job触发无法获取到. 2.用户从app发起的也无法获取到.
        ParameterThreadLocal.setEnterprise(Constants.SHUHE);
        Checker.checkArgument(CollectionUtils.isNotEmpty(trailBOList), "还享花试算结果为空");
        log.info("payments原始 = {}", JSON.toJSONString(repayReserveProcess));
        List<OverFlowPaymentBo> payments = findPayment(repayReserveProcess);
        log.info("payments处理后 = {}", JSON.toJSONString(payments));

        String operator = ParameterThreadLocal.getName() == null ? Constants.SYSTEM : ParameterThreadLocal.getName();
        // 对公账户在此设置
        OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = new OfflineRepayWorkOrderWithBLOBs();
        offlineRepayWorkOrderWithBLOBs.setWorkOrderNo(workOrderNo);
        // 对公账户
        offlineRepayWorkOrderWithBLOBs.setCollectionAccount(payments.get(0).getChannel());
        offlineRepayWorkOrderWithBLOBs.setCustomerNo(customerDto.getCustomerNo());
        offlineRepayWorkOrderWithBLOBs.setName(customerDto.getName());
        int repayAmount = trailBOList.stream().mapToInt(p -> Optional.ofNullable(p.getRepayAmount()).orElse(0)).sum();
        offlineRepayWorkOrderWithBLOBs.setRepayAmount(repayAmount);
        //挂账流水总金额
        int sum = payments.stream().mapToInt(OverFlowPaymentBo::getOverFlowAmount).sum();
        offlineRepayWorkOrderWithBLOBs.setBalanceAmount(sum);
        offlineRepayWorkOrderWithBLOBs.setOperator(operator);
        offlineRepayWorkOrderWithBLOBs.setOperateDate(date);
        offlineRepayWorkOrderWithBLOBs.setStatus(WorkOrderStatusEnum.SUCCESS.getBizName());
        offlineRepayWorkOrderWithBLOBs.setAuditDate(date);
        offlineRepayWorkOrderWithBLOBs.setAdjust("false");
        //预约备注
        offlineRepayWorkOrderWithBLOBs.setRepayExplain(repayReserveProcess.getRemark());
        // 分期号
        List<String> stagePlanNos = trailBOList.stream().map(EnjoyTrailBO::getTermId).collect(Collectors.toList());

        // 组装对象-OfflineRepayOrderInfoBo
        List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = enjoyOfflineRepayOrderInfoTotalBos(workOrderNo,
                customerDto,
                trailBOList,
                tnqBillRespFeign);

        log.info("After {}", JSON.toJSONString(offlineRepayOrderInfoBos));
        //
        offlineRepayWorkOrderWithBLOBs.setCertificate(null);
        offlineRepayWorkOrderWithBLOBs.setTransferInformation(JSON.toJSONString(buildTransferInfo(payments)));

        if (offlineRepayService.determineWorkOrderExisted(workOrderNo)) {
            throw new CjjClientException(12001, "相同工单号已存在请核实");
        }
        offlineRepayProxy.initOfflineRepay(workOrderNo, stagePlanNos, offlineRepayWorkOrderWithBLOBs, offlineRepayOrderInfoBos);
        return offlineRepayWorkOrderWithBLOBs;
    }


    private void updateExtend(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs,
                              RepayApplySubmitResp submitResp) {
        OfflineRepayWorkOrderExtendBo extend = buildExtend(submitResp);
        offlineRepayWorkOrderWithBLOBs.setExtend(JSON.toJSONString(extend));
        offlineRepayWorkOrderService.updateExtend(offlineRepayWorkOrderWithBLOBs.getWorkOrderNo(), offlineRepayWorkOrderWithBLOBs.getExtend());
    }

    /**
     * 构建挂账信息
     */
    private List<ChargeUpInfoBo> buildTransferInfo(List<OverFlowPaymentBo> payments) {
        List<ChargeUpInfoBo> transferInfos = Lists.newArrayList();
        for (OverFlowPaymentBo payment : payments) {
            ChargeUpInfoBo chargeUpInfoBo = new ChargeUpInfoBo();
            // 与原来线下还款命名不一致
            chargeUpInfoBo.setPaymentName(payment.getPaymentName());
            chargeUpInfoBo.setPaymentAccount(payment.getPaymentAccount());
            chargeUpInfoBo.setTransAmount(payment.getTransAmount());
            chargeUpInfoBo.setChannel(payment.getChannel());
            // channel转对公账户
            chargeUpInfoBo.setAbstr(payment.getAbstr());
            chargeUpInfoBo.setOverFlowAmount(payment.getOverFlowAmount());
            chargeUpInfoBo.setBankSerial(payment.getBankSerial());
            //业务日期格式转换
            LocalDate localDate = DateTransUtil.dateToLocalDate(payment.getTransDate());
            String transDateStr = DateTransUtil.localDateToString(localDate, ChargeUpConstants.FORMAT_DATE);
            chargeUpInfoBo.setTransDate(transDateStr);
            chargeUpInfoBo.setRemark(payment.getRemark());
            // 是否部分还款
            // 缴款类型
            chargeUpInfoBo.setPaymentType(PaymentTypeEnum.OFFLINE.getBizName());
            chargeUpInfoBo.setSelfPay(payment.getSelfPay());
            transferInfos.add(chargeUpInfoBo);
        }
        return transferInfos;
    }

    private OfflineRepayWorkOrderExtendBo buildExtend(RepayApplySubmitResp submitResp) {
        OfflineRepayWorkOrderExtendBo extendBo = new OfflineRepayWorkOrderExtendBo();
        extendBo.setReTransSerial(submitResp.getRepayApplyNo());
        return extendBo;
    }

    private List<OverFlowPaymentBo> findPayment(OfflineRepayReserveProcess repayReserveProcess) {
        Checker.checkArgument(StringUtils.isNotBlank(repayReserveProcess.getMatchBankSerial()), "挂账流水不能为空");
        List<String> ids = Arrays.stream(StringUtils.split(repayReserveProcess.getMatchBankSerial(), ",")).collect(Collectors.toList());
        // 根据流水查询信息，创建日期升序
        List<OverFlowPayment> payments = overFlowPaymentService.queryOverFlowPaymentByBankSerialListSort(ids);
        Checker.checkArgument(CollectionUtils.isNotEmpty(payments), "挂账流水不能为空");
        String matchBankSerialInfo = repayReserveProcess.getMatchBankSerialInfo();
        List<SelectedBo> selectedBos = JSON.parseObject(matchBankSerialInfo, new TypeReference<List<SelectedBo>>() {
        });

        List<OverFlowPaymentBo> paymentBos = BeanCopyUtil.listDepthCopy(payments, OverFlowPaymentBo.class);
        // 当前流水溢缴款可用金额
        for (OverFlowPaymentBo overFlowPayment : paymentBos) {
            for (SelectedBo selectedBo : selectedBos) {
                if (overFlowPayment.getBankSerial().equals(selectedBo.getBankSerial())) {
                    int overFlowAmount = overFlowPayment.getOverFlowAmount()
                            - IntegerUtil.nullToZeroInt(overFlowPayment.getFrozenAmount())
                            + IntegerUtil.nullToZeroInt(selectedBo.getRepayAmount());
                    overFlowPayment.setOverFlowAmount(overFlowAmount);
                }
                overFlowPayment.setSelfPay(selectedBo.getSelfPay());
            }
        }
        return paymentBos;
    }

    private List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoTotalBos(String workNo,
                                                                        CustomerInfoRes customerDto,
                                                                        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResultPlanInfos,
                                                                        TNQBillRespFeign tnqBillRespFeign) {
        OfflineRepayOrderInfoExtentBo extentBo = new OfflineRepayOrderInfoExtentBo();
        Map<String, String> feignMap = tnqBillRespFeign.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, f -> {
            extentBo.setChannel(f.getChannel());
            extentBo.setBusinessType(f.getBusinessType());
            return JSON.toJSONString(extentBo);
        }));

        return trialResultPlanInfos.stream().map(it -> {
            OfflineRepayOrderInfoBo totalBo = new OfflineRepayOrderInfoBo();
            totalBo.setWorkOrderNo(workNo);
            totalBo.setUid(customerDto.getUid());
            totalBo.setOrderNo(it.getOrderNo());
            totalBo.setStagePlanNo(it.getPlanNo());
            totalBo.setBank(it.getBankName());
            totalBo.setAmount(IntegerUtil.nullToZeroInt(it.getRepayAmount()));
            totalBo.setPrincipal(IntegerUtil.nullToZeroInt(it.getPrincipal()));
            totalBo.setFee(IntegerUtil.nullToZeroInt(it.getFee()));
            totalBo.setInterest(IntegerUtil.nullToZeroInt(it.getInterest()));
            totalBo.setLateFee(IntegerUtil.nullToZeroInt(it.getLateFee()));
            totalBo.setWarrantyFee(IntegerUtil.nullToZeroInt(it.getWarrantyFee()));
            totalBo.setEarlySettleFee(IntegerUtil.nullToZeroInt(it.getEarlySettleFee()));
            totalBo.setAmcFee(IntegerUtil.nullToZeroInt(it.getAmcFee()));
            totalBo.setExtend(feignMap.get(it.getOrderNo()));
            return totalBo;
        }).collect(Collectors.toList());
    }


    /**
     * 还享花账单制组装对象-OfflineRepayOrderInfoBo
     *
     * @param workNo           线下还款工单号
     * @param customerDto      客户信息
     * @param trailBOList      还享花试算结果
     * @param tnqBillRespFeign 分期信息
     * @return
     */
    private List<OfflineRepayOrderInfoBo> enjoyOfflineRepayOrderInfoTotalBos(String workNo,
                                                                             CustomerInfoRes customerDto,
                                                                             List<EnjoyTrailBO> trailBOList,
                                                                             TNQBillRespFeign tnqBillRespFeign) {
        OfflineRepayOrderInfoExtentBo extentBo = new OfflineRepayOrderInfoExtentBo();
        Map<String, String> feignMap = tnqBillRespFeign.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, f -> {
            extentBo.setChannel(f.getChannel());
            extentBo.setBusinessType(f.getBusinessType());
            return JSON.toJSONString(extentBo);
        }));

        Map<String, String> bankMap = tnqBillRespFeign.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, LoanInfoNewItemFeign::getBank));

        return trailBOList.stream().map(it -> {
            OfflineRepayOrderInfoBo totalBo = new OfflineRepayOrderInfoBo();
            totalBo.setWorkOrderNo(workNo);
            totalBo.setUid(customerDto.getUid());
            totalBo.setOrderNo(it.getOrderNo());
            totalBo.setStagePlanNo(it.getTermId());
            totalBo.setBank(bankMap.get(it.getOrderNo()));
            totalBo.setAmount(IntegerUtil.nullToZeroInt(it.getRepayAmount()));
            // 本金
            totalBo.setPrincipal(IntegerUtil.nullToZeroInt(it.getLeftPrincipal()));
            // 罚息
            totalBo.setInterest(IntegerUtil.nullToZeroInt(it.getLeftPentyFee()));
            // 滞纳金
            totalBo.setLateFee(IntegerUtil.nullToZeroInt(it.getLeftLateFee()));
            // 手续费
            totalBo.setFee(IntegerUtil.nullToZeroInt(it.getLeftFee()));
            // 应还保费
            totalBo.setWarrantyFee(IntegerUtil.nullToZeroInt(it.getLeftWarrantyFee()));
            // 应还资产管理咨询费
            totalBo.setAmcFee(IntegerUtil.nullToZeroInt(it.getLeftAmcFee()));
            // 提前结清手续费
            totalBo.setEarlySettleFee(IntegerUtil.nullToZeroInt(it.getLeftEarlySettleFee()));
            totalBo.setExtend(feignMap.get(it.getOrderNo()));
            return totalBo;
        }).collect(Collectors.toList());
    }

    public void checkTwoTrialResult(ReserveInfoSaveReq req, List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult) {
        req.getPlanInfos().forEach(p -> trialResult.forEach(t -> {
            if (p.getPlanNo().equals(t.getPlanNo())) {
                Checker.checkAndThrowException((t.getLeftAmount() != p.getAmount()
                        || t.getRepayAmount() != p.getRepayAmount()), ErrorResponseConstants.PLAN_LEFT_AMOUNT_ERROR_MSG);
            }
        }));
    }

    /**
     * updateReserveInfo
     * @param req req
     * @param invokeFlag invokeFlag
     */
    public void updateReserveInfo(ReserveInfoUpdateReq req, String invokeFlag) {
        OfflineReserveRepayReq reserveRepayReq = new OfflineReserveRepayReq();
        reserveRepayReq.setReserveNo(req.getReserveNo());
        if (req.isSetAsInvalid()) {
            OfflineReserveRepayQueryResp.ReserveRepayDetail reserveInfo = getReserveInfo(req.getReserveNo());
            OfflineRepayReserveInfoItem reserveInfoItem = reserveInfo.getOfflineRepayReserveInfoItem();

            String creatorId = reserveInfoItem.getCreatorId();
            String uid = ParameterThreadLocal.getUid();
            String operatorName = ParameterThreadLocal.getName();
            String channel = reserveInfoItem.getReserveChannel();
            Checker.checkAndThrowException((req.isCheckCreator() && ReservePlatformEnum.OP.name().equals(channel) && !uid.equals(creatorId)), "只有预约人才能置为失效！");
            List<String> statusList = Arrays.asList(ReserveStatus.INIT.name(), ReserveStatus.SYNC.name());
            Checker.checkAndThrowException(!statusList.contains(reserveInfoItem.getReserveStatus()), "当前状态已不能置为失效！");

            reserveRepayReq.setReserveStatus(ReserveStatus.INVALID.name());
            reserveRepayReq.setCurrentReserveStatus(reserveInfoItem.getReserveStatus());
            if (req.isCheckCreator()) {
                reserveRepayReq.setErrorCode(ReserveErrorCodeEnum.MANUALLY_INVALIDATE.name());
                reserveRepayReq.setErrorMsg(ReserveErrorCodeEnum.MANUALLY_INVALIDATE.getDesc());
            }else {
                reserveRepayReq.setErrorCode(ReserveErrorCodeEnum.MANUALLY_INVALIDATE_OTHER_OPERATOR.name());
                reserveRepayReq.setErrorMsg(ReserveErrorCodeEnum.MANUALLY_INVALIDATE_OTHER_OPERATOR.getDesc());
            }
            reserveRepayReq.setUid(reserveInfoItem.getUid());
            OfflineReserveRepayResp repayResp = offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(reserveRepayReq, invokeFlag);
            Checker.checkAndThrowException(!RespCode.isSuccess(repayResp.getRespCode()), "当前状态已不能置为失效!");

            OfflineRepayReserveProcessExample processExample = new OfflineRepayReserveProcessExample();
            processExample.createCriteria().andReserveNoEqualTo(req.getReserveNo());
            List<OfflineRepayReserveProcess> reserveProcessList = offlineReserveQueryService.queryOfflineRepayReserveProcess(processExample);
            if (CollectionUtils.isNotEmpty(reserveProcessList)) {
                OfflineRepayReserveProcess reserveProcess = reserveProcessList.get(0);
                OfflineRepayReserveProcess updateProcess = new OfflineRepayReserveProcess();
                updateProcess.setId(reserveProcess.getId());
                updateProcess.setReserveStatus(ReserveStatusEnum.INVALID.name());
                updateProcess.setErrorCode(reserveRepayReq.getErrorCode());
                updateProcess.setErrorMsg(reserveRepayReq.getErrorMsg());
                updateProcess.setUpdatedBy(operatorName);
                repayReserveProcessMapper.updateByPrimaryKeySelective(updateProcess);
            }
        } else {
            reserveRepayReq.setRemark(req.getRemark());
            offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(reserveRepayReq, invokeFlag);
        }
    }

    /**
     * 获取预约信息
     * @param reserveNo reserveNo
     * @return ReserveRepayDetail
     */
    public OfflineReserveRepayQueryResp.ReserveRepayDetail getReserveInfo(String reserveNo) {
        OfflineReserveRepayQueryReq repayQueryReq = new OfflineReserveRepayQueryReq();
        repayQueryReq.setReserveNo(reserveNo);
        OfflineReserveRepayQueryResp repayQueryResp = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(repayQueryReq);
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> details = repayQueryResp.getDetails();
        Checker.checkAndThrowException(CollectionUtils.isEmpty(details), "预约号不存在");
        return details.get(0);
    }

//    public String phoneDesensitization(String phone) {
//        return StringUtils.left(phone, 3).concat(StringUtils.removeStart(StringUtils.leftPad(StringUtils.right(phone, 4),
//                StringUtils.length(phone), "*"), "***"));
//    }

    public String bankNameENToCN(String bankName) {
        try {
            return BankEnum.valueOf(bankName).getBankName();
        } catch (Exception e) {
            return bankName;
        }
    }


    /**
     * 提交的分期是否包含逾期和非逾期
     *
     * @param req
     * @return
     */
    public boolean isOverdueSettle(ReserveInfoSaveReq req) {
        List<ReservePlanInfoDto> planInfos = req.getPlanInfos();
        Map<Boolean, String> hashMap = new HashMap<>();
        for (ReservePlanInfoDto reservePlanInfoDto : planInfos) {
            Boolean b = DateUtil.compareDate(reservePlanInfoDto.getRepayDate(), new Date()) <= 0;
            hashMap.put(b, "");
        }
        return hashMap.size() == 2;
    }


    /**
     * 校验：不支持提前结清非最后一期部分还款
     */
    private void checkSettleParRepayment(ReserveInfoSaveReq req) {
        String parRepaymentFlag = req.getParRepaymentFlag();
        List<ReservePlanInfoDto> planInfos = req.getPlanInfos();
        // 筛选出提前结清的分期
        List<ReservePlanInfoDto> settleCollect = planInfos.stream().filter(o -> DateUtil.compareDate(o.getRepayDate(), new Date()) > 0).collect(Collectors.toList());
        // 如果是部分还款且提前结清非最后一期，不支持部分还款
        boolean flag = ParRepaymentFlagEnum.Y.matches(parRepaymentFlag)
                && CollectionUtils.isNotEmpty(settleCollect)
                && settleCollect.size() > 1;
        if (flag) {
            throw new CjjClientException(9999, "提前结清订单暂不支持部分还款");
        }
    }

    /**
     * 校验：提交的订单数量不能超过阈值
     */
    private void checkOrderNumber(ReserveInfoSaveReq req) {
        Integer submitOrderNumber = configs.getRepayReserveConfigBo().getSubmitOrderNumber();
        List<String> orderCollect = req.getPlanInfos().stream().map(ReservePlanInfoDto::getOrderNo).distinct().collect(Collectors.toList());
        Checker.checkAndThrowException(orderCollect.size() > submitOrderNumber, String.format("提交的订单数量不能超过[%s]", submitOrderNumber));
    }


    /**
     * 分期重排序
     *
     * @param result
     * @return
     */
    private OfflineRepayReserveTrialResp orderByOfflineRepayReserveTrialResp(OfflineRepayReserveTrialResp result) {
        OfflineRepayReserveTrialResp offlineRepayReserveTrialResp = new OfflineRepayReserveTrialResp();
        // 返回结果
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> resultPlanInfoListResult = new ArrayList<>();
        // 需要排序的分期
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> resultPlanInfoList = result.getResultPlanInfoList();
        // 参数转换
        List<OrderNoPlanSortBo> orderNoPlanSortBoList = convertOrderNoPlanSortBo(result);
        // 排序
        List<OrderNoPlanSortBo> orderNoPlanSortResult = reserveCommonService.orderNoPlanSort(orderNoPlanSortBoList);
        for (OrderNoPlanSortBo orderNoPlanSortBo : orderNoPlanSortResult) {
            for (OfflineRepayReserveTrialResp.TrialResultPlanInfo trialResultPlanInfo : resultPlanInfoList) {
                if (orderNoPlanSortBo.getPlanNo().equals(trialResultPlanInfo.getPlanNo())) {
                    trialResultPlanInfo.setSort(orderNoPlanSortBo.getSort());
                    resultPlanInfoListResult.add(trialResultPlanInfo);
                    break;
                }
            }
        }
        Checker.checkAndThrowException(resultPlanInfoList.size() != resultPlanInfoListResult.size(), "排序转换异常");
        offlineRepayReserveTrialResp.setResultPlanInfoList(resultPlanInfoListResult);
        return offlineRepayReserveTrialResp;
    }

    /**
     * 参数转换
     *
     * @param result
     * @return
     */
    private List<OrderNoPlanSortBo> convertOrderNoPlanSortBo(OfflineRepayReserveTrialResp result) {
        List<OrderNoPlanSortBo> list = new ArrayList<>();
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> resultPlanInfoList = result.getResultPlanInfoList();

        for (OfflineRepayReserveTrialResp.TrialResultPlanInfo trialResultPlanInfo : resultPlanInfoList) {
            OrderNoPlanSortBo orderNoPlanSortBo = new OrderNoPlanSortBo();
            orderNoPlanSortBo.setOrderNo(trialResultPlanInfo.getOrderNo());
            orderNoPlanSortBo.setPlanNo(trialResultPlanInfo.getPlanNo());
            orderNoPlanSortBo.setRepayDate(trialResultPlanInfo.getRepayDate());
            list.add(orderNoPlanSortBo);
        }
        return list;
    }


    /**
     * 校验re返回结果是否需要重试
     *
     * @param submitResp 提交结果
     */
    public void checkRepayApplySubmitResp(RepayApplySubmitResp submitResp) {
        Checker.checkAndThrowException(Objects.isNull(submitResp), "提交RE失败");
        // 锁单-重试
        if (Constants.RE_CODE.equals(submitResp.getCode())) {
            throw Checker.bizFlowRetryException("锁单状态-等待重试");
        }
        String message = "";
        if (StringUtils.isBlank(submitResp.getRepayApplyNo())) {
            if (StringUtils.isNotBlank(submitResp.getDesc())) {
                message = EnjoyCommonService.standardErrorMsg(submitResp.getDesc());
                message = StringUtils.left(message, 100);
            }
            throw new CjjClientException(12001, "提交RE失败:" + message);
        }
    }


    /**
     * 校验金额，试算金额不能比页面提交金额大
     */
    private void checkTrialAmount(List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResultPlanInfos,
                                  OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail) {
        // 重新试算后的金额
        int trialAmount = trialResultPlanInfos.stream().mapToInt(OfflineRepayReserveTrialResp.TrialResultPlanInfo::getRepayAmount).sum();
        // 页面提交的金额
        Integer repayAmount = repayDetail.getOfflineRepayReserveInfoItem().getRepayAmount();
        Checker.checkAndThrowException(trialAmount > repayAmount, "试算金额不能比页面提交金额大");
    }


    /**
     * 重新更新调账预约单金额
     *
     * @param trialResultPlanInfos
     * @param repayDetail
     */
    private void updateAdjustAmount(List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResultPlanInfos,
                                    OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail,
                                    boolean adjust) {
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = repayDetail.getOfflineRepayReserveInfoItem();
        String reserveNo = offlineRepayReserveInfoItem.getReserveNo();
        log.info("当前是否调账 = {}", adjust);
        // 检查依赖预约单是否调账
        boolean superIsAdjust = reserveCommonService.checkSuperIsAdjust(offlineRepayReserveInfoItem.getSuperiorReserveNo());
        log.info("依赖预约单是否调账 = {}", superIsAdjust);
        // 如果当前预约单是调账或依赖预约单是调账，将最新试算的金额更新到核心
        if (adjust || superIsAdjust) {
            // 更新核心金额
            handleOfflineReserveRepayProcessService.updateReserveDetailRepayAmount(reserveNo, repayDetail, trialResultPlanInfos);
        }
    }


    /**
     * 校验订单是否锁单
     *
     * @param tnqBillRespFeign
     */
    public void checkTermIdPayFlag(TNQBillRespFeign tnqBillRespFeign) {
        boolean flag = queryTermIdPayFlag(tnqBillRespFeign);
        if (flag) {
            // 该异常会触发节点的异常处理策略，如重试
            throw Checker.bizFlowRetryException("重试查询分期支付结果");
        }
    }

    /**
     * 转换对象
     *
     * @param repayReserveProcess
     * @param repayDetail
     * @return
     */
    public ReserveInfoSaveReq convertReserveInfoSaveReq(OfflineRepayReserveProcess repayReserveProcess,
                                                        OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail) {
        List<OfflineRepayReserveDetailItem> detailItems = repayDetail.getOfflineRepayReserveDetailItems();
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = repayDetail.getOfflineRepayReserveInfoItem();
        ReserveInfoSaveReq saveReq = new ReserveInfoSaveReq();
        saveReq.setUid(repayReserveProcess.getUid());
        saveReq.setPlanInfos(org.apache.commons.compress.utils.Lists.newArrayList());
        saveReq.setAmount(offlineRepayReserveInfoItem.getAmount());
        saveReq.setRepayAmount(offlineRepayReserveInfoItem.getRepayAmount());
        detailItems.forEach(it -> {
            ReservePlanInfoDto infoDto = new ReservePlanInfoDto();
            infoDto.setOrderNo(it.getOrderNo());
            infoDto.setPlanNo(it.getStagePlanNo());
            infoDto.setStageNo(it.getStageNo());
            infoDto.setAmount(it.getAmount());
            infoDto.setRepayAmount(it.getRepayAmount());
            infoDto.setRepayDate(it.getRepayDate());
            saveReq.getPlanInfos().add(infoDto);
        });
        return saveReq;
    }


    /**
     * 查询提交的订单是否存在还款中状态
     *
     * @param tnqBillRespFeign
     * @return
     */
    private boolean queryTermIdPayFlag(TNQBillRespFeign tnqBillRespFeign) {
        List<LoanTermNewItemFeign> payFlagList = new ArrayList<>();
        // 如果分期处理还款中，需要继续等待
        tnqBillRespFeign.getLoanList().forEach(loanInfoNewItemFeign -> {
            List<LoanTermNewItemFeign> collect = loanInfoNewItemFeign.getTermList()
                    .stream().filter(o -> Constants.PAY_FLAG.equals(o.getPayFlag()))
                    .collect(Collectors.toList());
            payFlagList.addAll(collect);
        });
        log.info("payFlagList = {}", JSON.toJSONString(payFlagList));
        return CollectionUtils.isNotEmpty(payFlagList);
    }


    /**
     * 如果是锁单场景，redis记录异常重试次数，达到上限后，将预约单状态置为失败，
     * 如果是被repayfront校验返回：放款机构正在处理您的上一笔还款，进入bizflow自动重试机制，重试达到redis记录阈值将预约单状态置为失败
     */
    public boolean redisExceptionNumber(OfflineRepayReserveProcess repayReserveProcess, String msg) {
        String reserveNo = repayReserveProcess.getReserveNo();
        String redisKey = String.format(Constants.OFFLINE_REPAY_EXCEPTION, reserveNo);
        Long increment = cacheService.increment(redisKey, 1, Constants.OFFLINE_REPAY_EXCEPTION_TIME, TimeUnit.HOURS);
        log.info("increment = {}", increment);
        // 失败重试上限次数
        Long exceptionNum = configs.getRepayReserveConfigBo().getExceptionNum();
        log.info("increment = {}, exceptionNum = {} ", increment, exceptionNum);

        if (increment >= exceptionNum) {
            log.info("失败重试达到次数上限，将预约单置为失败状态");
            msg = "失败重试达到次数上限,系统自动置为失败，原因：" + msg;
            offlineRepayReserveStoreService.updateStatus(repayReserveProcess,
                    ReserveStatusEnum.FAIL, ReserveErrorCodeEnum.OFFLINE_SUBMIT_FAIL, msg);
            // 删除key
            cacheService.delete(redisKey);
            return true;
        }
        // 特殊异常处理，需要进入bizflow重试，repayfront返回：放款机构正在处理您的上一笔还款，请稍后再次提交或咨询在线客服
        if (StringUtils.isNotBlank(msg) && msg.contains(Constants.EXCEPTION_MSG)) {
            throw Checker.bizFlowRetryException(msg);
        }
        return false;
    }


    /**
     * 校验-订单制与账单制订单不支持打包还款
     *
     * @param tnqBillRespFeign
     */
    private void checkOrderType(TNQBillRespFeign tnqBillRespFeign) {
        // 产品组
        List<String> businessTypeCollect = tnqBillRespFeign.getLoanList().stream()
                .map(LoanInfoNewItemFeign::getProductGroupCd)
                .distinct()
                .collect(Collectors.toList());
        log.info("businessTypeCollect = {}", JSON.toJSONString(businessTypeCollect));
        if (businessTypeCollect.contains(Constants.PRODUCT_GROUP_CD)
                && businessTypeCollect.size() > 1) {
            throw new CjjClientException(9999, "订单制与账单制订单不支持打包还款");
        }
    }


    /**
     * 更新工单号
     *
     * @param reserveNo
     * @param workOrderNo
     */
    private void updateOfflineRepayWorkOrderNo(String reserveNo, String workOrderNo) {
        OfflineRepayReserveProcess record = new OfflineRepayReserveProcess();
        record.setOfflineRepayWorkNo(workOrderNo);

        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andReserveNoEqualTo(reserveNo);
        repayReserveProcessMapper.updateByExampleSelective(record, example);
    }

    /**
     * 是否成功提交到RE
     * 因为AO与RE接耦后，可能会出现提交RE超时场景，实际RE已经还款成功或入账了，所以出现提交RE异常了需要重新再查询一次RE做确认
     *
     * @param reserveNo 预约单号
     * @param ex
     * @return
     */
    public boolean isReSubmitSuccess(String reserveNo, Exception ex) {
        boolean flag = false;
        if (ex instanceof CjjClientException) {
            int code = ((CjjClientException) ex).getCode();
            log.info("code = {}", code);
            if (code != Constants.EXCEPTION_CODE) {
                return flag;
            }
            OfflineRepayReserveProcess offlineRepayReserveProcess = offlineRepayReserveStoreService.getOfflineRepayReserveProcess(reserveNo);
            String offlineRepayWorkNo = offlineRepayReserveProcess.getOfflineRepayWorkNo();
            log.info("isReSubmitSuccess offlineRepayWorkNo = {}", offlineRepayWorkNo);
            // 根据bizSeria先查询下RE，确认是否已经提交到RE
            RepayApplyResultResp repayApplyResultResp = repayFeignClientProxy.queryApplyResult(offlineRepayWorkNo);
            log.info("isReSubmitSuccess repayApplyResultResp = {}", JSON.toJSONString(repayApplyResultResp));
            // 提交RE成功的场景
            if (repayApplyResultResp != null) {
                flag = true;
            }
        }
        log.info("isReSubmitSuccess flag = {}", flag);
        return flag;
    }


    private OfflineRepayReserveProcess getAoOfflineRepayReserveInfo(ReserveInfoQueryReq req){
        String offlineRepayWorkNo = req.getOfflineRepayWorkNo();
        String accountAdjustWorkNo = req.getAccountAdjustWorkNo();
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        OfflineRepayReserveProcessExample.Criteria criteria = example.createCriteria();
        criteria.andCreatedAtBetween(req.getStartTime(), req.getEndTime());
        if(StringUtils.isNotBlank(offlineRepayWorkNo)){
            criteria.andOfflineRepayWorkNoEqualTo(offlineRepayWorkNo);
        }
        if(StringUtils.isNotBlank(accountAdjustWorkNo)){
            criteria.andAccountAdjustWorkNoEqualTo(accountAdjustWorkNo);
        }
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = repayReserveProcessMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(offlineRepayReserveProcesses)){
            return null;
        }
        return offlineRepayReserveProcesses.get(0);
    }

    /**
     * 预约线下还款，提交RE节点异常时处理，订单制和账单制
     * @param context
     * @param ex
     * @return  false-走向失败流程，true走向成功的流程
     */
    @SneakyThrows
    public boolean exceptionHandle(OfflineRepayReserveContext context, Exception ex){
        OfflineRepayReserveProcess repayReserveProcess = context.getRepayReserveProcess();
        String reserveNo = repayReserveProcess.getReserveNo();
        // 如果是锁单场景，redis记录异常重试次数，达到上限后，将预约单状态置为失败，
        // 如果repayfront校验返回：放款机构正在处理您的上一笔还款，进入bizflow自动重试机制，重试达到redis记录阈值将预约单状态置为失败
        boolean flag = redisExceptionNumber(repayReserveProcess, ex.getMessage());
        if(flag){
            log.info("redisExceptionNumber flag = {}", flag);
            return false;
        }

        // 流程异常，由节点配置的策略处理异常，是重试还是暂停
        if (ex instanceof BizFlowRetryException) {
            throw ex;
        }

        ReserveErrorCodeEnum codeEnum = ReserveErrorCodeEnum.OFFLINE_SUBMIT_FAIL;
        String message = ReserveErrorCodeEnum.OFFLINE_SUBMIT_FAIL.getDesc();
        if (ex instanceof CjjClientException) {
            if (org.apache.commons.lang3.StringUtils.isNotBlank(ex.getMessage())) {
                message = EnjoyCommonService.standardErrorMsg(ex.getMessage());
            }
        }
        message = org.apache.commons.lang3.StringUtils.left(message, 100);
        offlineRepayReserveStoreService.updateStatus(context.getRepayReserveProcess(),
                null, codeEnum, message);
        // 再次确认是否成功提交到RE
        return isReSubmitSuccess(reserveNo, ex);
    }

    /**
     * 生成工单号
     * @return
     */
    private String createWorkNo(){
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.OFFLINE_REPAY_RESERVE);
        log.info("生成新的工单号 = {}", workOrderNo);
        return workOrderNo;
    }

    /**
     * 预约单是否已经生成了线下还款工单号
     * @param reserveNo 预约单号
     * @return OfflineRepayReserveProcess
     */
    public OfflineRepayReserveProcess offlineWorkOrderNoExists(String reserveNo){
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andReserveNoEqualTo(reserveNo);
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = repayReserveProcessMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isNotEmpty(offlineRepayReserveProcesses)) {
            return offlineRepayReserveProcesses.get(0);
        }
        return null;
    }

    /**
     * 获取预约单信息
     * @param offlineRepayWorkNo 线下还款工单号
     * @return OfflineRepayReserveProcess
     */
    public List<OfflineRepayReserveProcess> getOfflineRepayReserveProcess(String offlineRepayWorkNo){
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andOfflineRepayWorkNoEqualTo(offlineRepayWorkNo);
        return repayReserveProcessMapper.selectByExample(example);
    }


    /**
     * 部门枚举转换
     *
     * @param pathLabel 部门路劲
     *                  例子："pathLabel":"数禾科技 / 上海总部 / 资产管理中心 / 贷后管理部 / 内催业务组 / 郑州催收组"
     * @return
     */
    public String convertOperatorGroup(String pathLabel) {
        if(StringUtils.isNotEmpty(pathLabel)) {
            String operatorGroup = manualDeductCommonService.convertOperatorGroup(pathLabel);
            if (OperatorGroupEnum.customer.name().equals(operatorGroup)) {
                return "客服";
            } else if (OperatorGroupEnum.collection.name().equals(operatorGroup)) {
                return "贷后";
            }
        }
        return null;
    }

}

