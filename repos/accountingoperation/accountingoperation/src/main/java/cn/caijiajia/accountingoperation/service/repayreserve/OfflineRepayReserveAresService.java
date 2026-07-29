package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.dto.OfflineReserveInfoDto;
import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.ares.*;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepaySaveReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoQueryReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoSaveReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReservePlanInfoQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayPageQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.PlanInfoQueryByUserResp;
import cn.caijiajia.accountingoperation.common.resp.ReserveInfoQueryResp;
import cn.caijiajia.accountingoperation.common.resp.ReservePlanInfoQueryResp;
import cn.caijiajia.accountingoperation.common.resp.ares.*;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayTrialResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayPageQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ParRepaymentFlagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.service.repayreserve.enjoy.EnjoyOfflineRepayService;
import cn.caijiajia.accountingoperation.util.BeanCopyMapping;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountingoperation.util.RespAresUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.cls.param.enums.TradeType;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 贷后预约线下还款
 *
 * @author: wuqingwu
 * @create: 2025/09/19 14:03
 */
@Service
@Slf4j
public class OfflineRepayReserveAresService {

    @Autowired
    private OfflineRepayReserveService reserveService;
    @Autowired
    private EnjoyOfflineRepayService enjoyOfflineRepayService;
    @Autowired
    private OverFlowPaymentService overFlowPaymentService;
    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;
    @Autowired
    private OfflineRepayReserveProcessMapper repayReserveProcessMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private ReserveCommonService reserveCommonService;
    @Autowired
    private EnjoyTrialService enjoyTrialService;
    @Autowired
    private EnjoyCommonService enjoyCommonService;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    /**
     * 查询订单信息
     *
     * @param req 请求参数
     * @return 订单信息
     */
    public QueryOrderInfoResp queryOrderInfoByUser(QueryOrderInfoReq req) {
        PlanInfoQueryByUserResp planInfoQueryByUserResp = reserveService.queryPlanInfoByUser(BeanCopyMapping.INSTANCE.convertOrderInfoQuery(req));
        return RespAresUtil.createSuccessResp(BeanCopyMapping.INSTANCE.convertQueryOrderInfoResp(planInfoQueryByUserResp));
    }

    public AresOfflineRepayTrialResp repayTrial(AresOfflineRepayTrialReq trialReq) {
        OfflineRepayReserveTrialResp offlineRepayReserveTrialResp = reserveService.offlineRepayReserveTrialSplit(BeanCopyMapping.INSTANCE.convertOfflineRepayReserveTrialReq(trialReq));
        return RespAresUtil.createSuccessResp(AresOfflineRepayTrialResp.builder().resultPlanInfoList(offlineRepayReserveTrialResp.getResultPlanInfoList()).build());
    }

    public SaveReserveInfoResp saveReserveInfo(SaveReserveInfoReq req) {
        // 不支持提前结清非最后一期部分还款
        checkSettleParRepayment(req);
        // 提交的订单数量不能超过阈值
        checkOrderNumber(req);
        // 获取订单信息
        List<String> orderNoList = req.getPlanInfos().stream().map(ReservePlanInfoDto::getOrderNo).distinct().collect(Collectors.toList());
        TNQBillRespFeign tnqBillRespFeign = tnqBillClientProxy.findByUidOrOrder(req.getUid(), orderNoList, RangeType.T);
        // 订单制与账单制订单不支持打包还款
        checkOrderType(tnqBillRespFeign);
        // 跳单、重新试算、repayfront校验
        reserveService.checkRepay(ReserveInfoSaveReq.builder().uid(req.getUid()).planInfos(req.getPlanInfos()).build(), false, tnqBillRespFeign, null, null, null);
        // 保存预约
        List<String> reserveNos = reserveCommonService.saveAresReserveInfo(req, tnqBillRespFeign, Constants.OUTTER_INVOKE);
        return RespAresUtil.createSuccessResp(SaveReserveInfoResp.builder().reserveNos(reserveNos).build());
    }

    /**
     * 校验：不支持提前部分还款
     */
    private void checkSettleParRepayment(SaveReserveInfoReq req) {
        String partRepayFlag = req.getPartRepayFlag();
        List<ReservePlanInfoDto> planInfos = req.getPlanInfos();
        // 筛选出提前还款的分期
        List<ReservePlanInfoDto> settleCollect = planInfos.stream().filter(o -> DateUtil.compareDate(o.getRepayDate(), new Date()) > 0).collect(Collectors.toList());
        // 如果提前还款，则不支持部分还款
        boolean flag = ParRepaymentFlagEnum.Y.matches(partRepayFlag)
                && CollectionUtils.isNotEmpty(settleCollect);
        if (flag) {
            throw new CjjClientException(9999, "提前还款暂不支持部分还款");
        }
    }

    /**
     * 校验：提交的订单数量不能超过阈值
     */
    private void checkOrderNumber(SaveReserveInfoReq req) {
        Integer submitOrderNumber = configs.getRepayReserveConfigBo().getSubmitOrderNumber();
        List<String> orderCollect = req.getPlanInfos().stream().map(ReservePlanInfoDto::getOrderNo).distinct().collect(Collectors.toList());
        Checker.checkAndThrowException(orderCollect.size() > submitOrderNumber, String.format("提交的订单数量不能超过[%s]", submitOrderNumber));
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
     * 查询还享花订单信息
     * @param queryEnjoyOrderReq 请求对象
     * @return 还享花订单信息
     */
    public QueryEnjoyOrderResp queryEnjoyOrderByUser(QueryEnjoyOrderReq queryEnjoyOrderReq) {
        EnjoyOfflineRepayQueryResp enjoyOfflineRepayQueryResp = enjoyOfflineRepayService.enjoyQuery(BeanCopyMapping.INSTANCE.convertEnjoyOfflineRepayQueryReq(queryEnjoyOrderReq));
        return RespAresUtil.createSuccessResp(BeanCopyMapping.INSTANCE.convertQueryEnjoyOrderResp(enjoyOfflineRepayQueryResp));

    }


    public AresEnjoyOfflineTrialResp enjoyRepayTrial(@Valid EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq) {
        List<EnjoyOfflineRepayTrialResp> enjoyOfflineRepayTrialResps = enjoyOfflineRepayService.enjoyTrial(BeanCopyMapping.INSTANCE.convertEnjoyOfflineRepayTrialReq(enjoyOfflineRepayTrialReq));
        return RespAresUtil.createSuccessResp(AresEnjoyOfflineTrialResp.builder().enjoyOfflineRepayTrialRespList(enjoyOfflineRepayTrialResps).build());
    }

    public SaveReserveInfoResp enjoySaveReserveInfo(@Valid SaveEnjoyReserveInfoReq enjoyOfflineRepaySaveReq) {
        // 入参校验
        checkEnjoySaveParam(enjoyOfflineRepaySaveReq);
        String uid = enjoyOfflineRepaySaveReq.getUid();
        Integer repayAmount = enjoyOfflineRepaySaveReq.getRepayAmount();
        TradeTypeEnum tradeType = TradeTypeEnum.valueOf(enjoyOfflineRepaySaveReq.getTradeType());

        // 账期号格式处理
        List<String> stmtNoList = enjoyOfflineRepaySaveReq.getStmtNoList().stream().map(s -> s.replace("-", "")).collect(Collectors.toList());
        // 试算-传入还款金额
        List<EnjoyTrailBO> trailRepayAmountList = enjoyTrialService.handleBillRepayTrial(uid, stmtNoList, repayAmount, null);
        // 试算-不传金额
        List<EnjoyTrailBO> enjoyTrailBOS = enjoyTrialService.handleBillRepayTrial(uid, stmtNoList, null, null);


        // 试算结果比较
        enjoyCommonService.checkEnjoyTrail(trailRepayAmountList, enjoyTrailBOS, repayAmount, null);
        // 校验是否在预约中
        enjoyCommonService.checkIsOfflineReserving(uid, stmtNoList, tradeType);
        // 获取订单分期明细
        List<LoanInfoNewItemFeign> orderNoInfoTnqBill = enjoyCommonService.getOrderInfoByTrail(enjoyTrailBOS);
        //部分还款
        Checker.checkAndThrowException(ParRepaymentFlagEnum.Y.matches(enjoyOfflineRepaySaveReq.getParRepaymentFlag()) , "暂不支持还享花部分还款");
        // 校验不允许跨账单
        enjoyCommonService.checkSpanStmt(stmtNoList, uid);
        if (enjoyCommonService.grayRepayFrontCheck()) {
            //校验账单制下各订单还款规则
            enjoyOfflineRepayService.checkEnjoyRepay(uid, enjoyTrailBOS, repayAmount);
            // 打包校验
            enjoyCommonService.validPackgeRepapy(uid, stmtNoList, tradeType);
        }
        // 组装保存接口的提交参数
        OfflineReserveRepayReq offlineReserveRepayReq = buildOfflineReserveRepayReq(enjoyOfflineRepaySaveReq,
                orderNoInfoTnqBill,
                trailRepayAmountList);
        // 保存预约信息
        String reserveNo = reserveCommonService.callOfflineRepayReserveInfo(offlineReserveRepayReq, Constants.OUTTER_INVOKE);

        return RespAresUtil.createSuccessResp(SaveReserveInfoResp.builder().reserveNos(Lists.newArrayList(reserveNo)).build());
    }


    private OfflineReserveRepayReq buildOfflineReserveRepayReq(SaveEnjoyReserveInfoReq req,
                                                               List<LoanInfoNewItemFeign> orderNoInfoTnqBill,
                                                               List<EnjoyTrailBO> trailRepayAmountList) {
        OfflineReserveRepayReq repayReq = reserveCommonService.buildBase(req.getUid());
        repayReq.setOperator(req.getOperator());
        repayReq.setExtraOperator(req.getExtraOperator());
        repayReq.setReserveChannel(ReservePlatformEnum.ARES.name());
        repayReq.setCreatedId(innerssoVoFeignClientProxy.getUserIdByUsername(req.getOperator()));
        repayReq.setAmount(req.getLeftAmount());
        repayReq.setRepayAmount(req.getRepayAmount());
        repayReq.setIsAccountAdjust(ReserveAdjustTypeEnum.NO_ADJUST.name());
        repayReq.setParRepaymentFlag(req.getParRepaymentFlag());

        Map<String, LoanInfoNewItemFeign> orderMapCollect = orderNoInfoTnqBill.stream()
                .collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, Function.identity()));

        List<OfflineReserveRepayReq.ReserveTerm> reserveTermList = Lists.newArrayList();
        trailRepayAmountList.forEach(enjoyTrailBO -> {
            String orderNo = enjoyTrailBO.getOrderNo();
            LoanInfoNewItemFeign loanInfoNewItemFeign1 = orderMapCollect.get(orderNo);
            LoanTermNewItemFeign termNewItemFeign = loanInfoNewItemFeign1.getTermList().stream()
                    .filter(o -> enjoyTrailBO.getTermId().equals(o.getTermId()))
                    .findFirst().orElse(null);

            OfflineReserveRepayReq.ReserveTerm reserveTerm = new OfflineReserveRepayReq.ReserveTerm();
            reserveTerm.setOrderNo(orderNo);
            reserveTerm.setStagePlanNo(enjoyTrailBO.getTermId());
            reserveTerm.setStageNo(enjoyTrailBO.getTermNo());
            reserveTerm.setAmount(enjoyTrailBO.getAmount());
            reserveTerm.setRepayAmount(enjoyTrailBO.getRepayAmount());
            reserveTerm.setRepayDate(termNewItemFeign != null ? termNewItemFeign.getPmtDueDate() : null);
            reserveTerm.setStmtNo(enjoyTrailBO.getStmtNo());
            reserveTermList.add(reserveTerm);
        });

        repayReq.setReserveTerms(reserveTermList);
        repayReq.setStmtNos(trailRepayAmountList.stream().map(EnjoyTrailBO::getStmtNo).distinct().collect(Collectors.toList()));
        // 保存预约信息
        repayReq.setTradeType(TradeTypeEnum.STMT.name());
        return repayReq;
    }


    private void checkEnjoySaveParam(@Valid SaveEnjoyReserveInfoReq enjoyOfflineRepaySaveReq) {
        Checker.checkAndThrowException(!TradeTypeEnum.STMT.name().equals(enjoyOfflineRepaySaveReq.getTradeType()), "只支持账期制还款");
        Checker.checkAndThrowException(CollectionUtils.isEmpty(enjoyOfflineRepaySaveReq.getStmtNoList()), "账单号不能为空");
    }


    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public BaseResp updateReserveInfo(AresUpdateReserveInfoReq req) {

        OfflineReserveRepayReq reserveRepayReq = new OfflineReserveRepayReq();
        reserveRepayReq.setReserveNo(req.getReserveNo());
        if (req.isSetAsInvalid()) {
            OfflineReserveRepayQueryResp.ReserveRepayDetail reserveInfo = getReserveInfo(req.getReserveNo());
            OfflineRepayReserveInfoItem reserveInfoItem = reserveInfo.getOfflineRepayReserveInfoItem();
            if(!ReservePlatformEnum.ARES.name().equals(reserveInfoItem.getReserveChannel())){
                throw new CjjClientException(AresErrorCodeEnum.RESERVE_CHANNEL_ERROR.getCode(), AresErrorCodeEnum.RESERVE_CHANNEL_ERROR.getMsg());
            }
            if(!req.getExtraOperator().equals(reserveInfoItem.getExtraOperator())){
                throw new CjjClientException(AresErrorCodeEnum.RESERVE_OPERATOR_ERROR.getCode(), AresErrorCodeEnum.RESERVE_OPERATOR_ERROR.getMsg());
            }

            List<String> statusList = Arrays.asList(ReserveStatus.INIT.name(), ReserveStatus.SYNC.name());
            Checker.checkAndThrowException(!statusList.contains(reserveInfoItem.getReserveStatus()), "当前状态已不能置为失效！");

            reserveRepayReq.setReserveStatus(ReserveStatus.INVALID.name());
            reserveRepayReq.setCurrentReserveStatus(reserveInfoItem.getReserveStatus());
            reserveRepayReq.setErrorCode(ReserveErrorCodeEnum.MANUALLY_INVALIDATE.name());
            reserveRepayReq.setErrorMsg(ReserveErrorCodeEnum.MANUALLY_INVALIDATE.getDesc());

            reserveRepayReq.setUid(reserveInfoItem.getUid());
            OfflineReserveRepayResp repayResp = offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(reserveRepayReq, Constants.OUTTER_INVOKE);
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
                updateProcess.setUpdatedBy(req.getExtraOperator());
                repayReserveProcessMapper.updateByPrimaryKeySelective(updateProcess);
            }
        } else {
            reserveRepayReq.setRemark(req.getRemark());
            offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(reserveRepayReq, Constants.OUTTER_INVOKE);
        }
        return RespAresUtil.createBaseSuccessResp();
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
        return details.get(0);
    }

    /**
     * 查询预约信息
     * @param req 查询预约信息请求
     * @return 查询预约信息响应
     */
    public QueryAresReserveInfoResp queryReserveInfo(QueryAresReserveInfoReq req) {

        QueryAresReserveInfoResp reserveInfoQueryResp = new QueryAresReserveInfoResp();


        OfflineReserveRepayPageQueryReq repayPageQueryReq = getOfflineReserveRepayPageQueryReq(req);
        // 查询loancore预约信息
        OfflineReserveRepayPageQueryResp repayPageQueryResp = offlineReserveRepayClientProxy.reserveRepayPageQuery(repayPageQueryReq);

        reserveInfoQueryResp.setRecordCount(repayPageQueryResp.getTotalRecord());
        reserveInfoQueryResp.setPageCount(repayPageQueryResp.getTotalPageNum());
        reserveInfoQueryResp.setPage(req.getPageNum());
        reserveInfoQueryResp.setPageSize(req.getPageSize());

        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> details = repayPageQueryResp.getDetails();
        List<OfflineReserveInfoDto> reserveInfoDtoList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(details)) {
            List<String> reserveNoList = details.stream().map(OfflineReserveRepayQueryResp.ReserveRepayDetail::getReserveNo).collect(Collectors.toList());
            OfflineRepayReserveProcessExample processExample = new OfflineRepayReserveProcessExample();
            processExample.createCriteria().andReserveNoIn(reserveNoList);
            List<OfflineRepayReserveProcess> reserveProcessList = offlineReserveQueryService.queryOfflineRepayReserveProcess(processExample);
            Map<String, OfflineRepayReserveProcess> processMap = reserveProcessList.stream().collect(Collectors.toMap(OfflineRepayReserveProcess::getReserveNo, Function.identity()));


            for (OfflineReserveRepayQueryResp.ReserveRepayDetail detail : details) {
                OfflineRepayReserveInfoItem reserveInfoItem = detail.getOfflineRepayReserveInfoItem();
                OfflineReserveInfoDto reserveInfo = BeanCopyMapping.INSTANCE.convertOfflineReserveInfoDto(reserveInfoItem);
                reserveInfo.setOrderNo(TradeType.STMT.name().equals(reserveInfo.getTradeType()) ? detail.getOfflineRepayReserveDetailItems().get(0).getStmtNo() : detail.getOfflineRepayReserveDetailItems().get(0).getOrderNo());

                Set<String> failStatus = Sets.newHashSet(ReserveStatus.FAIL.name(), ReserveStatus.INVALID.name());
                if (failStatus.contains(reserveInfoItem.getReserveStatus())) {
                    reserveInfo.setFailMsg(reserveInfoItem.getErrorMsg());
                }
                ReserveStatusEnum reserveStatusEnum = ReserveStatusEnum.valueOf(reserveInfoItem.getReserveStatus());
                OfflineRepayReserveProcess reserveProcess = processMap.get(detail.getReserveNo());
                if (reserveProcess != null) {
                    reserveInfo.setOfflineRepayWorkOrderNo(reserveProcess.getOfflineRepayWorkNo());
                    reserveStatusEnum = ReserveStatusEnum.valueOf(reserveProcess.getReserveStatus());
                    if (ReserveStatus.SUCCESS.name().equals(reserveInfoItem.getReserveStatus())) {
                        reserveInfo.setIncomeTime(reserveProcess.getEntryTime());
                    }
                    if (failStatus.contains(reserveInfoItem.getReserveStatus())) {
                        reserveInfo.setFailMsg(reserveProcess.getErrorMsg());
                    }
                }
                reserveInfo.setStatus(reserveStatusEnum.name());
                // 是否部分还款
                reserveInfo.setParRepaymentFlag(reserveInfoItem.getParRepaymentFlag());
                reserveInfoDtoList.add(reserveInfo);
            }
        }
        reserveInfoQueryResp.setReserveInfoDtoList(reserveInfoDtoList);
        return RespAresUtil.createSuccessResp(reserveInfoQueryResp);
    }

    private OfflineReserveRepayPageQueryReq getOfflineReserveRepayPageQueryReq(QueryAresReserveInfoReq req) {

        OfflineReserveRepayPageQueryReq repayPageQueryReq = BeanCopyMapping.INSTANCE.convertOfflineReserveRepayPageQueryReq(req);
        repayPageQueryReq.setReserveChannel(ReservePlatformEnum.ARES.name());

        if (StringUtils.isAllBlank(req.getUid(), req.getReserveNo())) {
            if (req.getStartTime() == null || req.getEndTime() == null) {
                repayPageQueryReq.setReserveStartDate(DateUtil.getStartOfToday());
                repayPageQueryReq.setReserveEndDate(DateUtil.getEndOfToday());
            }
        }
        List<String> statusList = reserveService.getStatusList(req.getType());
        //按查询条件过滤
        if (CollectionUtils.isNotEmpty(req.getReserveStatus())) {
            statusList = statusList.stream().filter(it -> req.getReserveStatus().contains(it)).collect(Collectors.toList());
        }
        //强制过滤查询不到结果
        if (CollectionUtils.isEmpty(statusList)) {
            statusList.add("");
        }
        repayPageQueryReq.setReserveStatus(statusList);
        return repayPageQueryReq;
    }

    public QueryReserveDetailQueryResp queryReserveDetail(QueryReserveDetailReq req) {
        ReservePlanInfoQueryResp reservePlanInfoQueryResp = reserveService.queryReservePlanInfo(ReservePlanInfoQueryReq.builder().reserveNo(req.getReserveNo()).build());
        return RespAresUtil.createSuccessResp(QueryReserveDetailQueryResp.builder().reserveNo(req.getReserveNo()).reservePlanInfoList(reservePlanInfoQueryResp.getReservePlanInfoList()).build());
    }

    /**
     *  查询挂账流水信息
     * @param aresQueryChargeDetailsReq 请求参数
     * @return 挂账流水列表
     */
    public AresQueryChargeDetailsResp queryChargeDetails(AresQueryChargeDetailsReq aresQueryChargeDetailsReq) {
        checkReqParam(aresQueryChargeDetailsReq);
        AresQueryChargeDetailsResp aresQueryChargeDetailsResp = overFlowPaymentService.aresQueryChargeDetails(aresQueryChargeDetailsReq);
        return RespAresUtil.createSuccessResp(aresQueryChargeDetailsResp);
    }

    private void checkReqParam(AresQueryChargeDetailsReq req){
        checkDateParam(req.getChargeOffDateStart(),req.getChargeOffDateEnd());
        checkDateParam(req.getChargeUpDateStart(),req.getChargeUpDateEnd());
        checkDateParam(req.getTransDateStart(),req.getTransDateEnd());
        if (StringUtils.isAllBlank(req.getChargeOffDateStart(), req.getChargeUpDateStart(), req.getTransDateStart())) {

            throw new CjjClientException(ChargeUpConstants.DATE_NOT_ALL_EMPTY_CODE, ChargeUpConstants.DATE_NOT_ALL_EMPTY_MESSAGE);
        }
        if (req.getTransMinAmount() != null && req.getTransMaxAmount() != null) {
            Checker.checkAndThrowException(req.getTransMinAmount() > req.getTransMaxAmount(), "溢缴款最大值不能小于最小值！");
        }

        boolean allBlank = StringUtils.isAllBlank(req.getBankSerial(), req.getPaymentName(), req.getPaymentAccount(), req.getAbstr(), req.getUid(), req.getMatchRemark());
        Checker.checkAndThrowException(allBlank, "筛选条件其一必填：流水号、付方姓名、付方名称、摘要、客户UID、流水备注");
    }

    private void checkDateParam(String startDate, String endDate) {
        if (StringUtils.isNotEmpty(startDate) && StringUtils.isEmpty(endDate)) {
            throw new CjjClientException(ChargeUpConstants.END_DATE_NOT_ALL_EMPTY_CODE, ChargeUpConstants.END_DATE_NOT_ALL_EMPTY_MESSAGE);
        }
    }


}
