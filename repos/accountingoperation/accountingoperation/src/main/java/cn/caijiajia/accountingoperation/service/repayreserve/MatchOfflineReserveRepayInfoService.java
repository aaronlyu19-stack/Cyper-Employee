package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.RepayAccountControlBo;
import cn.caijiajia.accountingoperation.bo.ReserveRepayControlConfigBo;
import cn.caijiajia.accountingoperation.bo.chargeup.DeductMatchInfoBo;
import cn.caijiajia.accountingoperation.bo.chargeup.MatchInfoContext;
import cn.caijiajia.accountingoperation.bo.chargeup.MatchInfoGroupBo;
import cn.caijiajia.accountingoperation.bo.chargeup.OrderMatchInfoBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineProcessExt;
import cn.caijiajia.accountingoperation.bo.offlinerepay.SelectedBo;
import cn.caijiajia.accountingoperation.bo.reserverepay.OrderNoPlanSortBo;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.ReserveErrorCodeEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ParRepaymentFlagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OverDueStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.suning.RepayResultEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayChargeRelation;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.exception.DefinedException;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.service.AccountBillWorkShopService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpTransactionService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.service.remittance.OrderInfoService;
import cn.caijiajia.accountingoperation.service.repayreserve.enjoy.EnjoyOfflineRepayService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.riskaccountengine.common.req.RiskAccountReq;
import cn.caijiajia.riskaccountengine.common.resp.RiskAccountResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.hutool.core.lang.UUID;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: ss
 * @author: xiajiyun
 * @createDate: 2021-07-03 1:34 下午
 */
@Slf4j
@Service
public class MatchOfflineReserveRepayInfoService {

    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Autowired
    private Configs configs;

    @Autowired
    @Setter
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;

    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;

    @Autowired
    private SendRepaySmsMsgService sendRepaySmsMsgService;

    @Autowired
    private HandleOfflineReserveRepayProcessService handleOfflineReserveRepayProcessService;

    @Autowired
    private ReserveCommonService reserveCommonService;

    @Autowired
    private EnjoyTrialService enjoyTrialService;

    @Autowired
    private EnjoyOfflineRepayService enjoyOfflineRepayService;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private AccountBillWorkShopService workShopService;

    @Autowired
    private ChargeUpService chargeUpService;

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private OfflineReserveRepayClientProxy reserveRepayClientProxy;

    @Autowired
    private ChargeUpTransactionService chargeUpTransactionService;

    /**
     * 维度默认值
     */
    public static final String DEFAULT_DIMENSION_VAL = "DEL";

    public static final String REPAY_METHOD_EARLY_SETTLE = "EARLY_SETTLE";

    public static final String REPAY_METHOD_ALL_REPAY = "ALL_REPAY";

    public static final String PAY_OFF = "S";


    /**
     * 处理预约还款
     * @param bo 预约单对象
     * @param invokeFlag invokeFlag
     * @param newMatchChargeUpLogSwitch 灰度开关
     * @return boolean
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public boolean handleReserveRepay(OfflineRepayReserveProcess bo, String invokeFlag, boolean newMatchChargeUpLogSwitch) {
        // 防止并发
        OfflineRepayReserveProcess reserveProcess = offlineRepayReserveProcessMapper.selectByPrimaryKey(bo.getId());
        String uid = reserveProcess.getUid();
        String reserveNo = reserveProcess.getReserveNo();
        if (!ReserveStatusEnum.SYNC.name().equals(reserveProcess.getReserveStatus())) {
            log.info("match:预约单:{},预约信息已被处理", reserveNo);
            return false;
        }
        if (StringUtils.isBlank(uid)) {
            log.warn("match:预约单:{},预约信息的uid为空,数据异常", reserveNo);
            return false;
        }
        // 查询核心预约信息
        OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(reserveNo);
        if (new Date().compareTo(configs.getRepayReserveConfigBo().expireTime()) > 0) {
            // 更新AO和核心状态
            updateOfflineRepayReserveInfoStatus(reserveProcess, ReserveStatusEnum.INVALID, ReserveStatusEnum.INVALID.getDesc(), invokeFlag);
            // 预约超时失效，发送短信通知
            sendFailSms(reserveProcess, reserveRepayDetail, ReserveStatusEnum.INVALID);
            return false;
        }
        if (reserveRepayDetail == null) {
            log.error("match:预约单:{},在loanCore没有找到预约信息", reserveNo);
            Checker.throwClientException(String.format("在loanCore没有找到预约信息:%s", reserveNo));
        }
        return matchReserve(bo, reserveRepayDetail, invokeFlag, newMatchChargeUpLogSwitch);
    }

    /**
     * 匹配预约结果
     *
     * @return MathReserveStatus
     */
    /**
     * 匹配预约结果
     *
     * @param reserveProcess            预约单
     * @param reserveRepayDetail        预约详情
     * @param invokeFlag                invokeFlag
     * @param newMatchChargeUpLogSwitch 开关
     * @return boolean
     */
    public boolean matchReserve(OfflineRepayReserveProcess reserveProcess, OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail, String invokeFlag, boolean newMatchChargeUpLogSwitch) {
        String reserveNo = reserveProcess.getReserveNo();
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = reserveRepayDetail.getOfflineRepayReserveInfoItem();
        int repayAmount = offlineRepayReserveInfoItem.getRepayAmount();
        // 获取可使用的溢缴款流水
        List<OverFlowPayment> overFlowPaymentList = getOverFlowPayment(reserveProcess, reserveRepayDetail, newMatchChargeUpLogSwitch);
        if (CollectionUtils.isEmpty(overFlowPaymentList)) {
            return false;
        }
        // 他人代还限制
        String uid = offlineRepayReserveInfoItem.getUid();
        UserApplyInfoResp userInfo = personasFeignClientProxy.findPersonas(uid);

        boolean isLimitFlag = validateOtherRepayLimit(uid, getReserveCustStatus(reserveProcess.getExtend()), reserveRepayDetail);
        if (isLimitFlag) {
            log.info("match:预约单:{},isLimitFlagUid:{} 符合他人代付校验逻辑", reserveNo, uid);
            overFlowPaymentList = getOwnFlowPaymentList(overFlowPaymentList, reserveNo, repayAmount, userInfo);
        }
        // 部分还款标识
        boolean parRepaymentFlag = ParRepaymentFlagEnum.Y.matches(reserveProcess.getParRepaymentFlag());
        if (parRepaymentFlag) {
            repayAmount = getParRepaymentAmount(reserveProcess, reserveRepayDetail, overFlowPaymentList);
            log.info("match:预约单:{},获取部分还款的金额:{}", reserveNo, repayAmount);
        }
        // 剩余可用溢缴纳款金额
        int totalAmount = getOverFlowAbleAmount(overFlowPaymentList);
        log.info("match:预约单:{},totalAmount:{},repayAmount:{}", reserveNo, totalAmount, repayAmount);
        if (repayAmount > 0 && totalAmount >= repayAmount) {
            List<SelectedBo> selected = new ArrayList<>();
            // 银行流水和线下还款match时，记录match时的备注内容
            StringBuilder matchColumnContent = new StringBuilder();
            int realTotalAmount = 0;
            if (newMatchChargeUpLogSwitch) {
                realTotalAmount = matchAmountAndFrozen(reserveNo, repayAmount, overFlowPaymentList, selected, matchColumnContent, userInfo);
            } else {
                realTotalAmount = matchAmount(reserveNo, repayAmount, overFlowPaymentList, selected, matchColumnContent, userInfo);
            }
            if (realTotalAmount >= repayAmount) {
                log.info("match:预约单:{},匹配成功:repayAmount{},realTotalAmount{},匹配流水:{}", reserveProcess.getReserveNo(), repayAmount, realTotalAmount, JSON.toJSONString(selected));
                // 匹配成功时，记录匹配时的相关信息,目前matchColumnContent只记录当时的repay_uid字段
                reserveProcess.setMatchColumn("repay_uid");
                String content = matchColumnContent.substring(0, matchColumnContent.length() - 1);
                reserveProcess.setMatchColumnContent(content.length() > 255 ? content.substring(0, 255) : content);
                updateReserveRecord(reserveProcess, selected, invokeFlag, false);
                // 更新流水管控状态
                if (!newMatchChargeUpLogSwitch) {
                    // 不在灰度的灰度内更新流水管控状态
                    updateOverflowStatus(reserveRepayDetail.getOfflineRepayReserveDetailItems(), selected);
                }
                return true;
            } else {
                log.warn("match:预约单:{},匹配金额不足,回滚挂帐流水表状态:{}", reserveNo, JSON.toJSONString(selected));
                throw new CjjClientException(9999, "匹配金额不足");
            }
        }
        return false;
    }


    private List<OrderMatchInfoBo> getOrderMatchInfoBoList(String reserveNo) {
        OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail
                = reserveRepayClientProxy.queryOfflineRepayReserveInfo(reserveNo);
        Map<String, Integer> orderAmountMap = repayDetail.getOfflineRepayReserveDetailItems().stream()
                .collect(Collectors.groupingBy(
                        OfflineRepayReserveDetailItem::getOrderNo,
                        Collectors.summingInt(OfflineRepayReserveDetailItem::getRepayAmount)
                ));
        return orderAmountMap.entrySet().stream()
                .map(e -> new OrderMatchInfoBo(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }


    // 若订单打了"诉讼中"标签,则更新匹配到的流水为"诉讼管制"
    private void updateOverflowStatus(List<OfflineRepayReserveDetailItem> detailItems, List<SelectedBo> selected) {
        List<String> orderNos = detailItems.stream().map(OfflineRepayReserveDetailItem::getOrderNo).distinct().collect(Collectors.toList());
        List<LoanInfoNewItemFeignV2> loanList = orderInfoService.tnqBillByBillNos(orderNos, "T");
        boolean isLitigTag = loanList.stream().anyMatch(loan -> TagTypeEnum.LITIGATION.name().equals(loan.getProcessTagType()));
        if (isLitigTag) {
            List<String> bankSerials = selected.stream().map(SelectedBo::getBankSerial).distinct().collect(Collectors.toList());
            overFlowPaymentService.updateFlowStatus(bankSerials, Constants.CONTROL_TYPE_SSGZ);
        }
    }

    /**
     * 获取本人转账流水
     * @return
     */
    private List<OverFlowPayment> getOwnFlowPaymentList(List<OverFlowPayment> overFlowPaymentList, String reserveNo, int repayAmount, UserApplyInfoResp userInfo) {
        // 筛选自己转账的挂账流水
        List<OverFlowPayment> ownPaymentList = overFlowPaymentList.stream().filter(f -> chargeUpService.isSelfRepay(userInfo, f)).collect(Collectors.toList());
        // 剩余可用溢缴纳款金额
        int totalAmount = getOverFlowAbleAmount(ownPaymentList);
        // 他人代还银行流水
        List<String> bankSerialList = overFlowPaymentList.stream().filter(f -> !chargeUpService.isSelfRepay(userInfo, f))
                .map(OverFlowPayment::getBankSerial).collect(Collectors.toList());
        log.info("match:预约单:{},notSelfbankSerialList:{}", reserveNo, JSON.toJSONString(bankSerialList));
        if (totalAmount < repayAmount && CollectionUtils.isNotEmpty(bankSerialList)) {
            throw new DefinedException(422, ReserveErrorCodeEnum.SELF_NOT_ENOUGH.getCode(), ReserveErrorCodeEnum.SELF_NOT_ENOUGH.getDesc(), JSON.toJSONString(bankSerialList));
        }
        return ownPaymentList;
    }

    /**
     * 获取溢缴款可用金额
     * @param overFlowPaymentList
     * @return
     */
    private int getOverFlowAbleAmount(List<OverFlowPayment> overFlowPaymentList) {
        return calcOverFlowAmt(overFlowPaymentList);
    }

    /**
     * 获取预约还款时客户的状态
     * @param extend
     * @return
     */
    private String getReserveCustStatus(String extend) {
        OfflineProcessExt ext = JSONObject.parseObject(extend, OfflineProcessExt.class);
        return ext != null ? ext.getCustSatus() : null;
    }

    /**
     * 判断本次还款是否需管控他人代还
     * @param uid
     * @param reserveCustStatus
     * @param reserveRepayDetail
     * @return
     */
    private boolean validateOtherRepayLimit(String uid, String reserveCustStatus, OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail) {
        ReserveRepayControlConfigBo controlConfig = configs.getReserveRepayControlConfig();
        // 白名单内用户完全跳过他人代还管控
        if (CollectionUtils.isNotEmpty(controlConfig.getOtherRepayWhitelist()) && controlConfig.getOtherRepayWhitelist().contains(uid)) {
            return false;
        }
        CommonRuleElementObject commonRule = workShopService.queryCommonRule();
        if (commonRule != null && commonRule.getIsOtherPay()) {
            List<OfflineRepayReserveDetailItem> repayReserveDetailItems = reserveRepayDetail.getOfflineRepayReserveDetailItems();
            Map<String, List<OfflineRepayReserveDetailItem>> orderNoMap = repayReserveDetailItems.stream().collect(Collectors.groupingBy(OfflineRepayReserveDetailItem::getOrderNo));
            List<LoanInfoNewItemFeignV2> loanList = orderInfoService.tnqBillByBillNos(new ArrayList<>(orderNoMap.keySet()), "T");
            // 逾期状态限制
            if (statusMatchFlag(reserveCustStatus, commonRule.getCustExceedStatus(), commonRule.getLastOverDays(), loanList)) {
                log.info("match:预约单{},客户逾期状态:{},配置状态:{}", reserveRepayDetail.getReserveNo(), reserveCustStatus, JSON.toJSONString(commonRule.getCustExceedStatus()));
                // 超过入账金额则不支持他人代还
                if (overIncomeAmtLimit(reserveRepayDetail.getOfflineRepayReserveInfoItem().getRepayAmount(), commonRule.getIncomeAmt())) {
                    // 提前结清
                    // 全结清逻辑
                    if (REPAY_METHOD_EARLY_SETTLE.equals(commonRule.getRepayMethod())) {
                        return isSettleDayLimit(reserveRepayDetail.getReserveNo(), reserveRepayDetail.getOfflineRepayReserveDetailItems(), commonRule.getSettleDays());
                    } else return REPAY_METHOD_ALL_REPAY.equals(commonRule.getRepayMethod());
                }
            }
        }
        return false;
    }

    /**
     * 是否超过入账限制金额
     * @param repayAmount 分转元
     * @param incomeAmt
     * @return
     */
    private boolean overIncomeAmtLimit(Integer repayAmount, BigDecimal incomeAmt) {
        BigDecimal repayAmt = new BigDecimal(repayAmount).divide(new BigDecimal(100)).setScale(2);
        return repayAmt.compareTo(incomeAmt) >= 0;
    }

    /**
     * 结清天数限制
     * 任意一笔预约被限制则返回
     * 放款T日不算,如限制3天,6-1放款,6-4日内不支持他人代付,6-5支持
     * @param reserveNo
     * @param repayReserveDetailItems
     * @param days
     * @return
     */
    private boolean isSettleDayLimit(String reserveNo, List<OfflineRepayReserveDetailItem> repayReserveDetailItems, int days) {
        Map<String, List<OfflineRepayReserveDetailItem>> orderNoMap = repayReserveDetailItems.stream().collect(Collectors.groupingBy(OfflineRepayReserveDetailItem::getOrderNo));
        List<LoanInfoNewItemFeignV2> loanList = orderInfoService.tnqBillByBillNos(new ArrayList<>(orderNoMap.keySet()), "T");
        for (Map.Entry<String, List<OfflineRepayReserveDetailItem>> entry : orderNoMap.entrySet()) {
            String orderNo = entry.getKey();
            List<OfflineRepayReserveDetailItem> plans = entry.getValue();
            LoanInfoNewItemFeignV2 orderInfo = loanList.stream().filter(order -> order.getBillNo().equals(orderNo)).findFirst().orElse(null);
            if (orderInfo == null) {
                throw new DefinedException(ReserveErrorCodeEnum.ORDER_NOT_EXIST.getCode(), ReserveErrorCodeEnum.ORDER_NOT_EXIST.getDesc());
            }
            Integer loanTerm = orderInfo.getLoanTerm();
            Date withdrawDate = orderInfo.getWithdrawDate();
            // 是否限制天数内代付
            boolean dayLimit = DateUtil.getDiffDays(withdrawDate, DateUtil.getStartOfToday()) <= days;
            // 最后一期还款日预约还款-不算提前结清,逾期也不算提前结清
            boolean isLastPmtDate = orderInfo.getTermList().stream().filter(p -> p.getTermNo().equals(loanTerm.toString())).allMatch(p -> DateUtil.compareDate(DateUtil.getStartOfToday(), p.getPmtDueDate()) >= 0);
            // 是否预约结清操作
            boolean isSettle = plans.stream().anyMatch(p -> p.getStageNo().compareTo(loanTerm) == 0 && dayLimit && !isLastPmtDate);
            log.info("match:预约单:{},他人代还校验-是否限制天内还款:{},是否最后一期到日期或逾期还款:{},是否提前结清:{}", reserveNo, dayLimit, isLastPmtDate, isSettle);
            if (isSettle) {
                return true;
            }
        }
        return false;
    }

    /**
     * 逾期状态限制,ture:表示限制,继续判断其他条件
     * @return
     */
    private boolean statusMatchFlag(String uid, String reserveCustStatus, List<String> status) {
        if (CollectionUtils.isNotEmpty(status)) {
            if (StringUtils.isNotEmpty(reserveCustStatus)) {
                return status.contains(reserveCustStatus);
            }
            // 兜底逻辑
            List<RiskAccountResp> riskAccountList = creditAccountFeignClient.riskAccountList(RiskAccountReq.builder().uid(uid).build());
            if (CollectionUtils.isNotEmpty(riskAccountList)) {
                boolean isAllMatch = riskAccountList.stream().allMatch(risk -> risk.getExceedStatus().equals(Constants.EXCEED_STATUS_M0));
                // U：非逾期｜O：逾期
                if (status.contains(OverDueStatusEnum.U.name()) && isAllMatch) {
                    return true;
                } else if (status.contains(OverDueStatusEnum.O.name()) && !isAllMatch) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 逾期状态限制,ture:表示限制,继续判断其他条件
     * @return
     */
    private boolean statusMatchFlag(String reserveCustStatus, List<String> status, Integer lastOverDays, List<LoanInfoNewItemFeignV2> loanList) {
        if (CollectionUtils.isNotEmpty(status)) {
            if (status.contains(OverDueStatusEnum.U.name()) && status.contains(OverDueStatusEnum.O.name())) {
                return true;
            }
            if (StringUtils.isNotEmpty(reserveCustStatus)) {
                // 只有配置单选非逾期时,校验:订单x天内有逾期状态允许他人代还(不包含t0,配置3天,如6.1日结清,6.4号允许代还,6.5不允许)
                if (status.contains(reserveCustStatus) && OverDueStatusEnum.U.name().equals(reserveCustStatus)) {
                    boolean isAllMatch = loanList.stream().allMatch(l -> lastOverDay(l.getBillNo(), l.getTermList(), lastOverDays));
                    if (isAllMatch) {
                        return false;
                    }
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 订单x天内有逾期状态
     * 分期上的最大逾期状态判断,取最近一次逾期还款时间到当天的天数
     * @param billNo
     * @param termList
     * @return
     */
    private boolean lastOverDay(String billNo, List<LoanTermNewItemFeignV2> termList, Integer lastOverDays) {
        LoanTermNewItemFeignV2 plan = termList.stream().filter(p -> !Constants.EXCEED_STATUS_M0.equals(p.getExceedStatus()) && PAY_OFF.equals(p.getTermStatus().name()))
                .sorted(Comparator.comparing(LoanTermNewItemFeignV2::getTermId).reversed()).findFirst().orElse(null);
        if (plan == null) {
            return false;
        }
        // 默认天数为0,都会被限制
        lastOverDays = lastOverDays == null ? 0 : lastOverDays;
        int days = DateUtil.getDiffDays(plan.getPaidOutDate(), DateUtil.getStartOfToday());
        log.info("billNo:{},{}天内有逾期状态", billNo, days);
        return days <= lastOverDays;
    }

    private void updateReserveRecord(OfflineRepayReserveProcess reserveProcess, List<SelectedBo> selected, String invokeFlag, boolean newMatchChargeUpLogSwitch) {
        // 更新本地表状态
        OfflineRepayReserveProcessExample tagBatchExample = new OfflineRepayReserveProcessExample();
        tagBatchExample.createCriteria()
                .andIdEqualTo(reserveProcess.getId())
                .andReserveStatusEqualTo(ReserveStatusEnum.SYNC.name());
        OfflineRepayReserveProcess updateProcess = new OfflineRepayReserveProcess();

        String matchBankSerial = "";
        String matchBankSerialInfo = "";
        if (CollectionUtils.isNotEmpty(selected)) {
            matchBankSerial = selected.stream().map(SelectedBo::getBankSerial).collect(Collectors.joining(","));
            matchBankSerialInfo = JSON.toJSONString(selected);
        }
        updateProcess.setMatchBankSerial(matchBankSerial);
        updateProcess.setReserveStatus(ReserveStatusEnum.MATCH.name());
        updateProcess.setMatchTime(new Date());
        updateProcess.setErrorMsg("");
        updateProcess.setErrorCode(ReserveErrorCodeEnum.APPOINTMENT_PROCESSING.name());
        updateProcess.setMatchBankSerialInfo(matchBankSerialInfo);
        updateProcess.setMatchColumnContent(reserveProcess.getMatchColumnContent());
        updateProcess.setMatchColumn(reserveProcess.getMatchColumn());
        OfflineProcessExt offlineProcessExt = HandleOfflineReserveRepayProcessService.getOfflineProcessExt(reserveProcess.getExtend());
        offlineProcessExt.setNewMatchChargeUpLogSwitch(newMatchChargeUpLogSwitch);
        updateProcess.setExtend(JSON.toJSONString(offlineProcessExt));
        int flag = offlineRepayReserveProcessMapper.updateByExampleSelective(updateProcess, tagBatchExample);
        Checker.checkAndThrowException(flag != 1, "更新失败");

        // 更新核心状态
        OfflineReserveRepayReq offlineReserveRepayReq = new OfflineReserveRepayReq();
        offlineReserveRepayReq.setUid(reserveProcess.getUid());
        offlineReserveRepayReq.setReserveNo(reserveProcess.getReserveNo());
        offlineReserveRepayReq.setCurrentReserveStatus(ReserveStatus.SYNC.name());
        offlineReserveRepayReq.setReserveStatus(ReserveStatus.MATCH.name());
        OfflineReserveRepayResp offlineReserveRepayResp = offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(offlineReserveRepayReq, invokeFlag);
        if (!RespCode.isSuccess(offlineReserveRepayResp.getRespCode())) {
            log.info("match:预约单:{},匹配成功后更新loanCore失败解锁：{}", reserveProcess.getReserveNo(), offlineReserveRepayResp.getRespDesc());
            throw new CjjClientException(9999, "匹配成功后更新loanCore失败，回滚");
        }
    }

    private int matchAmount(String reserveNo, int repayAmount, List<OverFlowPayment> overFlowPaymentList, List<SelectedBo> selected, StringBuilder matchColumnContent, UserApplyInfoResp userInfo) {
        List<String> status = ChargeUpStatusEnum.getStatus();
        // 剩余要匹配流水的金额
        int repayAmountLast = repayAmount;
        // 累计匹配流水成功的金额
        int realTotalAmount = 0;
        for (OverFlowPayment payment : overFlowPaymentList) {
            if (realTotalAmount == repayAmount && repayAmountLast == 0) {
                log.warn("match:预约单:{},银行流水:{},realTotalAmount == repayAmount && repayAmountLast == 0 匹配结束", reserveNo, payment.getBankSerial());
                break;
            }
            // 溢缴款
            int overFlowAmount = IntegerUtil.nullToZeroInt(payment.getOverFlowAmount());
            // 已冻结金额
            int frozenAmount = IntegerUtil.nullToZeroInt(payment.getFrozenAmount());
            // 当前流水剩余可用金额 = 溢缴款 - 已冻结金额
            int amount = (overFlowAmount - frozenAmount);
            // 当前这笔流水应冻结的金额
            int currentAmount = 0;
            if (amount >= repayAmountLast) { // 50000 >= 50001
                currentAmount = repayAmountLast;
            } else {
                currentAmount = amount;
            }
            if (currentAmount <= 0) {
                continue;
            }

            OverFlowPayment example = new OverFlowPayment();
            example.setId(payment.getId());
            example.setFrozenAmount(currentAmount);

            OverFlowPayment record = new OverFlowPayment();
            record.setStatus(ChargeUpStatusEnum.CHARGE_UP_DOING.name());
            record.setFrozenAmount(currentAmount);
            int num = overFlowPaymentMapper.updateByMatch(record, example, status);
            if (num == 1) {
                realTotalAmount += currentAmount;
                repayAmountLast -= currentAmount;
                SelectedBo selectedBo = new SelectedBo();
                selectedBo.setBankSerial(payment.getBankSerial());
                selectedBo.setRepayAmount(currentAmount);
                selectedBo.setChannel(payment.getChannel());
                selectedBo.setPaymentName(payment.getPaymentName());
                selectedBo.setPaymentNo(payment.getPaymentAccount());
                selectedBo.setTransDate(payment.getTransDate());
                selectedBo.setRepayName(userInfo != null ? userInfo.getName() : null);
                selectedBo.setSelfPay(chargeUpService.isSelfRepay(userInfo, payment));
                selected.add(selectedBo);
            }
            // 对匹配的字段及内容进行记录
            matchColumnContent.append(payment.getRepayUid()).append(";");
        }
        if (realTotalAmount == repayAmount) {
            return realTotalAmount;
        }
        log.warn("match:预约单:{},realTotalAmount != repayAmount,{},{}", reserveNo, realTotalAmount, repayAmount);
        return -1;
    }


    /**
     *订单流水匹配和锁定
     * @param reserveNo reserveNo
     * @param repayAmount repayAmount
     * @param overFlowPaymentList overFlowPaymentList
     * @param selected selected
     * @param matchColumnContent matchColumnContent
     * @param userInfo userInfo
     * @return 匹配金额
     */
    public int matchAmountAndFrozen(String reserveNo, int repayAmount, List<OverFlowPayment> overFlowPaymentList, List<SelectedBo> selected, StringBuilder matchColumnContent, UserApplyInfoResp userInfo) {
        // 查询预约订单明细
        List<OrderMatchInfoBo> orderMatchInfoBoList = getOrderMatchInfoBoList(reserveNo);
        // 获取匹配信息
        List<OfflineRepayChargeRelation> offlineRepayChargeRelations = getOfflineRepayChargeRelations(orderMatchInfoBoList, overFlowPaymentList, reserveNo, null);
        // 根据匹配信息冻结对应流水，并且输出selected和matchColumnContent
        return frozenAmount(reserveNo, repayAmount, overFlowPaymentList, selected, matchColumnContent, userInfo, offlineRepayChargeRelations);
    }

    private int frozenAmount(String reserveNo, int repayAmount, List<OverFlowPayment> overFlowPaymentList, List<SelectedBo> selected, StringBuilder matchColumnContent, UserApplyInfoResp userInfo, List<OfflineRepayChargeRelation> offlineRepayChargeRelations) {
        Map<String, Integer> bankSerialAmountSumMap = offlineRepayChargeRelations.stream()
                .collect(Collectors.groupingBy(
                        OfflineRepayChargeRelation::getBankSerial,
                        Collectors.summingInt(OfflineRepayChargeRelation::getDeductAmount)
                ));
        int realTotalAmount = bankSerialAmountSumMap.values().stream().mapToInt(Integer::intValue).sum();
        if (realTotalAmount != repayAmount) {
            log.warn("match:预约单:{},realTotalAmount != repayAmount,{},{}", reserveNo, realTotalAmount, repayAmount);
            return -1;
        }
        // 锁定流水
        List<String> status = ChargeUpStatusEnum.getStatus();
        Map<String, OverFlowPayment> bankSerialOverFlowPaymentMap = overFlowPaymentList.stream().collect(Collectors.toMap(OverFlowPayment::getBankSerial, Function.identity()));
        for (Map.Entry<String, Integer> entry : bankSerialAmountSumMap.entrySet()) {
            String bankSerial = entry.getKey();
            Integer deductAmount = entry.getValue();
            OverFlowPayment payment = bankSerialOverFlowPaymentMap.get(bankSerial);
            OverFlowPayment record = new OverFlowPayment();
            record.setStatus(ChargeUpStatusEnum.CHARGE_UP_DOING.name());
            record.setFrozenAmount(deductAmount);
            OverFlowPayment example = new OverFlowPayment();
            example.setId(payment.getId());
            example.setFrozenAmount(deductAmount);
            int num = overFlowPaymentMapper.updateByMatch(record, example, status);
            if (num != 1) {
                log.warn("match:预约单:{},realTotalAmount != repayAmount,{},{}", reserveNo, realTotalAmount, repayAmount);
                return -1;
            }
            SelectedBo selectedBo = new SelectedBo();
            selectedBo.setBankSerial(payment.getBankSerial());
            selectedBo.setRepayAmount(deductAmount);
            selectedBo.setChannel(payment.getChannel());
            selectedBo.setPaymentName(payment.getPaymentName());
            selectedBo.setPaymentNo(payment.getPaymentAccount());
            selectedBo.setTransDate(payment.getTransDate());
            selectedBo.setRepayName(userInfo != null ? userInfo.getName() : null);
            selectedBo.setSelfPay(chargeUpService.isSelfRepay(userInfo, payment));
            selected.add(selectedBo);
            // 对匹配的字段及内容进行记录
            matchColumnContent.append(payment.getRepayUid()).append(";");
        }
        return realTotalAmount;
    }

    /**
     * 获取匹配信息
     * @param orderMatchInfoBoList orderMatchInfoBoList
     * @param overFlowPaymentList overFlowPaymentList
     * @param reserveNo reserveNo
     * @param workOrderNo workOrderNo
     * @return list
     */
    public List<OfflineRepayChargeRelation> getOfflineRepayChargeRelations(List<OrderMatchInfoBo> orderMatchInfoBoList, List<OverFlowPayment> overFlowPaymentList, String reserveNo, String workOrderNo) {
        Map<String, Integer> bankSerialAvailableAmountMap = overFlowPaymentList.stream().collect(Collectors.toMap(OverFlowPayment::getBankSerial, this::getAvailableAmount));
        List<MatchInfoGroupBo> matchInfoGroupBoList = getMatchInfoGroupBoList(orderMatchInfoBoList, overFlowPaymentList, bankSerialAvailableAmountMap, workOrderNo);
        return getOfflineRepayChargeRelation(matchInfoGroupBoList, workOrderNo, reserveNo);
    }

    /**
     * 将匹配信息转换为OfflineRepayChargeRelation（分配到订单维度）
     *
     * @param matchInfoGroupBoList matchInfoGroupBoList
     * @param workOrderNo workOrderNo
     * @param reserveNo reserveNo
     * @return list
     */
    public List<OfflineRepayChargeRelation> getOfflineRepayChargeRelation(List<MatchInfoGroupBo> matchInfoGroupBoList, String workOrderNo, String reserveNo) {
        return matchInfoGroupBoList.stream().map(e -> transferOfflineRepayChargeRelation(e, workOrderNo, reserveNo)).flatMap(Collection::stream).collect(Collectors.toList());
    }

    private List<OfflineRepayChargeRelation> transferOfflineRepayChargeRelation(MatchInfoGroupBo matchInfoGroupBo, String workOrderNo, String reserveNo) {
        return matchInfoGroupBo.getDeductMatchInfoBoList().stream()
                .map(e -> getOfflineRepayChargeRelation(e, matchInfoGroupBo, workOrderNo, reserveNo))
                .collect(Collectors.toList());
    }

    private OfflineRepayChargeRelation getOfflineRepayChargeRelation(DeductMatchInfoBo deductMatchInfoBo, MatchInfoGroupBo matchInfoGroupBo, String workOrderNo, String reserveNo) {
        OfflineRepayChargeRelation offlineRepayChargeRelation = new OfflineRepayChargeRelation();
        offlineRepayChargeRelation.setWorkOrderNo(workOrderNo);
        offlineRepayChargeRelation.setReserveNo(reserveNo);
        offlineRepayChargeRelation.setGroupNo(matchInfoGroupBo.getGroupNo());
        offlineRepayChargeRelation.setDeductNo(deductMatchInfoBo.getDeductNo());
        offlineRepayChargeRelation.setSequence(deductMatchInfoBo.getSequence());
        offlineRepayChargeRelation.setBankSerial(deductMatchInfoBo.getBankSerial());
        offlineRepayChargeRelation.setStatus(RepayResultEnum.PROCESSING.name());
        offlineRepayChargeRelation.setDeductAmount(deductMatchInfoBo.getAmount());
        return offlineRepayChargeRelation;
    }

    /**
     * 将匹配信息转换为MatchInfoGroupBo（分配到组维度）
     * @param orderMatchInfoBoList  orderMatchInfoBoList
     * @param overFlowPaymentList overFlowPaymentList
     * @param bankSerialAvailableAmountMap bankSerialAvailableAmountMap
     * @param workOrderNo workOrderNo
     * @return List<MatchInfoGroupBo>
     */
    public List<MatchInfoGroupBo> getMatchInfoGroupBoList(List<OrderMatchInfoBo> orderMatchInfoBoList, List<OverFlowPayment> overFlowPaymentList, Map<String, Integer> bankSerialAvailableAmountMap, String workOrderNo) {
        // 挂账流水排序
        sortOverFlowPaymentList(overFlowPaymentList);
        // 指定订单挂账流水
        List<OverFlowPayment> specificRepayOrderOverFlowPayments = overFlowPaymentList.stream().filter(e -> StringUtils.isNotBlank(e.getRepayOrderNo())).collect(Collectors.toList());
        // 非指定订单挂账流水
        List<OverFlowPayment> notSpecificRepayOrderOverFlowPayments = overFlowPaymentList.stream().filter(e -> StringUtils.isBlank(e.getRepayOrderNo())).collect(Collectors.toList());
        // 非指定订单挂账流水 打了诉讼管制不能使用
        notSpecificRepayOrderOverFlowPayments.removeIf(this::isLitigationControlled);
        // 指定订单列表
        List<String> specificRepayOrders = specificRepayOrderOverFlowPayments.stream().map(OverFlowPayment::getRepayOrderNo).distinct().collect(Collectors.toList());
        List<OrderMatchInfoBo> specificOrderMatchInfoBoList = orderMatchInfoBoList.stream().filter(e -> specificRepayOrders.contains(e.getOrderNo())).collect(Collectors.toList());
        List<OrderMatchInfoBo> notSpecificOrderMatchInfoBoList = orderMatchInfoBoList.stream().filter(e -> !specificRepayOrders.contains(e.getOrderNo())).collect(Collectors.toList());
        // 指定订单的每个订单分成一个组
        List<MatchInfoGroupBo> specificmatchInfoGroupBoList = getSpecificMatchInfoGroupBoList(specificOrderMatchInfoBoList, specificRepayOrderOverFlowPayments, notSpecificRepayOrderOverFlowPayments, bankSerialAvailableAmountMap, workOrderNo);
        // 其余订单分成一个组
        MatchInfoGroupBo notSpecificMatchInfoGroupBo = getNotSpecificMatchInfoGroup(notSpecificOrderMatchInfoBoList, notSpecificRepayOrderOverFlowPayments, bankSerialAvailableAmountMap, workOrderNo);
        return mergeMatchInfoGroupBoList(specificmatchInfoGroupBoList, notSpecificMatchInfoGroupBo);
    }


    private MatchInfoGroupBo getNotSpecificMatchInfoGroup(List<OrderMatchInfoBo> notSpecificOrderMatchInfoBoList, List<OverFlowPayment> notSpecificRepayOrderOverFlowPayments, Map<String, Integer> bankSerialAvailableAmountMap, String workOrderNo) {
        return getMatchInfoGroupBo(notSpecificOrderMatchInfoBoList, bankSerialAvailableAmountMap, null, notSpecificRepayOrderOverFlowPayments, workOrderNo);
    }

    private List<MatchInfoGroupBo> mergeMatchInfoGroupBoList(List<MatchInfoGroupBo> specificmatchInfoGroupBoList, MatchInfoGroupBo matchInfoGroupBo) {
        List<MatchInfoGroupBo> matchInfoGroupBoList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(specificmatchInfoGroupBoList)) {
            matchInfoGroupBoList.addAll(specificmatchInfoGroupBoList);
        }
        if (matchInfoGroupBo != null) {
            matchInfoGroupBoList.add(matchInfoGroupBo);
        }
        return matchInfoGroupBoList;
    }

    private List<MatchInfoGroupBo> getSpecificMatchInfoGroupBoList(List<OrderMatchInfoBo> specificOrderMatchInfoBoList, List<OverFlowPayment> specificRepayOrderOverFlowPayments, List<OverFlowPayment> notSpecificRepayOrderOverFlowPayments, Map<String, Integer> bankSerialAvailableAmountMap, String workOrderNo) {
        List<MatchInfoGroupBo> specificMatchInfoGroupBoList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(specificOrderMatchInfoBoList)) {
            return specificMatchInfoGroupBoList;
        }
        Map<String, List<OverFlowPayment>> orderOverFlowPaymentMap = specificRepayOrderOverFlowPayments.stream().collect(Collectors.groupingBy(OverFlowPayment::getRepayOrderNo));
        return specificOrderMatchInfoBoList.stream().map(e -> this.getMatchInfoGroupBo(Collections.singletonList(e), bankSerialAvailableAmountMap, orderOverFlowPaymentMap.get(e.getOrderNo()), notSpecificRepayOrderOverFlowPayments, workOrderNo)).collect(Collectors.toList());
    }

    private MatchInfoGroupBo getMatchInfoGroupBo(List<OrderMatchInfoBo> orderMatchInfoBo, Map<String, Integer> bankSerialAvailableAmountMap, List<OverFlowPayment> specificRepayOrderOverFlowPayments, List<OverFlowPayment> notSpecificRepayOrderOverFlowPayments, String workOrderNo) {
        if (CollectionUtils.isEmpty(orderMatchInfoBo)) {
            return null;
        }
        List<DeductMatchInfoBo> deductMatchInfoBoList = Lists.newArrayList();
        MatchInfoContext matchInfoContext = getMatchInfoContext(orderMatchInfoBo);
        // 先消费订单流水
        getDeductMatchInfoBo(bankSerialAvailableAmountMap, specificRepayOrderOverFlowPayments, deductMatchInfoBoList, matchInfoContext);
        // 再消费普通流水
        getDeductMatchInfoBo(bankSerialAvailableAmountMap, notSpecificRepayOrderOverFlowPayments, deductMatchInfoBoList, matchInfoContext);
        if (matchInfoContext.getRepayAmount() != matchInfoContext.getRealTotalAmount() || matchInfoContext.getRepayAmountLast() != 0) {
            log.warn("匹配失败 matchInfoContext:{},orderMatchInfoBo：{},bankSerialAvailableAmountMap：{}", JSON.toJSONString(matchInfoContext), JSON.toJSONString(orderMatchInfoBo), JSON.toJSONString(bankSerialAvailableAmountMap));
            throw new CjjClientException(9999, "匹配金额不足");
        }
        return buildMatchInfoGroupBo(orderMatchInfoBo, specificRepayOrderOverFlowPayments, workOrderNo, matchInfoContext, deductMatchInfoBoList);
    }

    private MatchInfoGroupBo buildMatchInfoGroupBo(List<OrderMatchInfoBo> orderMatchInfoBo, List<OverFlowPayment> specificRepayOrderOverFlowPayments, String workOrderNo, MatchInfoContext matchInfoContext, List<DeductMatchInfoBo> deductMatchInfoBoList) {
        if (CollectionUtils.isEmpty(deductMatchInfoBoList)) {
            return null;
        }
        MatchInfoGroupBo matchInfoGroupBo = new MatchInfoGroupBo();
        matchInfoGroupBo.setGroupNo(getGroupNo(orderMatchInfoBo, workOrderNo, specificRepayOrderOverFlowPayments));
        matchInfoGroupBo.setAmount(matchInfoContext.getRepayAmount());
        matchInfoGroupBo.setOrderMatchInfoBoList(orderMatchInfoBo);
        matchInfoGroupBo.setDeductMatchInfoBoList(deductMatchInfoBoList);
        return matchInfoGroupBo;
    }

    private String getGroupNo(List<OrderMatchInfoBo> orderMatchInfoBos, String workOrderNo, List<OverFlowPayment> specificRepayOrderOverFlowPayments) {
        if (CollectionUtils.isNotEmpty(specificRepayOrderOverFlowPayments) && orderMatchInfoBos.size() == 1) {
            return Strings.concat(workOrderNo, "_", orderMatchInfoBos.get(0).getOrderNo());
        }
        return Strings.concat(workOrderNo, "_", "RE");
    }

    private void getDeductMatchInfoBo(Map<String, Integer> bankSerialAvailableAmountMap, List<OverFlowPayment> orderOverFlowPayments, List<DeductMatchInfoBo> deductMatchInfoBoList, MatchInfoContext matchInfoContext) {
        int sequence = matchInfoContext.getSequence();
        int repayAmount = matchInfoContext.getRepayAmount();
        int realTotalAmount = matchInfoContext.getRealTotalAmount();
        int repayAmountLast = matchInfoContext.getRepayAmountLast();
        // 再消费普通流水
        if (CollectionUtils.isNotEmpty(orderOverFlowPayments)) {
            for (OverFlowPayment orderOverFlowPayment : orderOverFlowPayments) {
                if (realTotalAmount == repayAmount && repayAmountLast == 0) {
                    log.info("realTotalAmount == repayAmount && repayAmountLast == 0 匹配结束");
                    break;
                }
                String bankSerial = orderOverFlowPayment.getBankSerial();
                int lastAmount = bankSerialAvailableAmountMap.get(bankSerial);
                // 当前这笔流水应冻结的金额
                int currentAmount = 0;
                if (lastAmount >= repayAmountLast) { // 50000 >= 50001
                    currentAmount = repayAmountLast;
                } else {
                    currentAmount = lastAmount;
                }
                if (currentAmount <= 0) {
                    continue;
                }
                // 使用该流水
                DeductMatchInfoBo deductMatchInfoBo = getDeductMatchInfoBo(bankSerial, currentAmount, sequence, orderOverFlowPayment);
                deductMatchInfoBoList.add(deductMatchInfoBo);
                // 减少可用金额
                bankSerialAvailableAmountMap.put(bankSerial, lastAmount - currentAmount);
                repayAmountLast -= currentAmount;
                realTotalAmount += currentAmount;
                sequence++;
            }
        }
        // 更新匹配上下文
        matchInfoContext.setSequence(sequence);
        matchInfoContext.setRepayAmount(repayAmount);
        matchInfoContext.setRepayAmountLast(repayAmountLast);
        matchInfoContext.setRealTotalAmount(realTotalAmount);

    }

    private static MatchInfoContext getMatchInfoContext(List<OrderMatchInfoBo> orderMatchInfoBo) {
        MatchInfoContext matchInfoContext = new MatchInfoContext();
        int sequence = 1;
        // 改组合需要的还款金额
        int repayAmount = orderMatchInfoBo.stream().mapToInt(OrderMatchInfoBo::getAmount).sum();
        // 累计匹配流水成功的金额
        int realTotalAmount = 0;
        matchInfoContext.setSequence(sequence);
        matchInfoContext.setRepayAmount(repayAmount);
        matchInfoContext.setRepayAmountLast(repayAmount);
        matchInfoContext.setRealTotalAmount(realTotalAmount);
        return matchInfoContext;
    }


    /**
     * 是否诉讼管制中
     * @param overFlowPayment
     * @return
     */
    private boolean isLitigationControlled(OverFlowPayment overFlowPayment) {
        return Constants.CONTROL_TYPE_SSGZ.equals(overFlowPayment.getFlowStatus());
    }

    /**
     * 排序
     * @param overFlowPaymentList 待排序的列表
     */
    public void sortOverFlowPaymentList(List<OverFlowPayment> overFlowPaymentList) {
        Comparator<OverFlowPayment> comparator = (o1, o2) -> {
            // 1. 比较 repayOrderNo（字符串字段）
            if (StringUtils.isNoneBlank(o1.getRepayOrderNo(), o2.getRepayOrderNo())) {
                return compareTransDate(o1, o2);  // 双方都有非空字符串，按日期排序
            } else if (StringUtils.isNotBlank(o1.getRepayOrderNo())) {
                return -1; // 仅o1有非空字符串，排前面
            } else if (StringUtils.isNotBlank(o2.getRepayOrderNo())) {
                return 1;  // 仅o2有非空字符串，排后面
            }

            // 2. 比较 repayUid
            if (StringUtils.isNoneBlank(o1.getRepayUid(), o2.getRepayUid())) {
                return compareTransDate(o1, o2);  // 双方都有非空值，按日期排序
            } else if (StringUtils.isNotBlank(o1.getRepayUid())) {
                return -1; // 仅o1有值，排前面
            } else if (StringUtils.isNotBlank(o2.getRepayUid())) {
                return 1;  // 仅o2有值，排后面
            }

            // 3. 比较 uid
            if (StringUtils.isNoneBlank(o1.getUid(), o2.getUid())) {
                return compareTransDate(o1, o2);  // 双方都有非空值，按日期排序
            } else if (StringUtils.isNotBlank(o1.getUid())) {
                return -1; // 仅o1有值，排前面
            } else if (StringUtils.isNotBlank(o2.getUid())) {
                return 1;  // 仅o2有值，排后面
            }

            // 4. 兜底逻辑：所有字段都为空时，直接按日期排序
            return compareTransDate(o1, o2);
        };
        // 对列表进行排序
        overFlowPaymentList.sort(comparator);
    }

    // 日期比较方法（null值排最后）
    private static int compareTransDate(OverFlowPayment o1, OverFlowPayment o2) {
        if (o1.getTransDate() == null && o2.getTransDate() == null) return 0;
        if (o1.getTransDate() == null) return 1;    // o1是null，排后面
        if (o2.getTransDate() == null) return -1;   // o2是null，排后面
        return o1.getTransDate().compareTo(o2.getTransDate()); // 自然顺序比较
    }

    private int getAvailableAmount(OverFlowPayment payment) {
        // 溢缴款
        int overFlowAmount = IntegerUtil.nullToZeroInt(payment.getOverFlowAmount());
        // 已冻结金额
        int frozenAmount = IntegerUtil.nullToZeroInt(payment.getFrozenAmount());
        // 当前流水剩余可用金额 = 溢缴款 - 已冻结金额
        int amount = (overFlowAmount - frozenAmount);
        return Math.max(amount, 0);
    }

    /**
     * 更新状态
     *
     * @param reserveProcess
     * @param reserveStatusEnum
     * @param errorDesc         错误信息描述
     */
    private void updateOfflineRepayReserveInfoStatus(OfflineRepayReserveProcess reserveProcess,
                                                     ReserveStatusEnum reserveStatusEnum,
                                                     String errorDesc,
                                                     String invokeFlag) {
        OfflineRepayReserveProcessExample tagBatchExample = new OfflineRepayReserveProcessExample();
        tagBatchExample.createCriteria()
                .andIdEqualTo(reserveProcess.getId())
                .andReserveStatusEqualTo(ReserveStatus.SYNC.name());
        OfflineRepayReserveProcess updateProcess = new OfflineRepayReserveProcess();
        updateProcess.setReserveStatus(reserveStatusEnum.name());
        updateProcess.setErrorCode(reserveStatusEnum.name());
        updateProcess.setErrorMsg(errorDesc);
        int flag = offlineRepayReserveProcessMapper.updateByExampleSelective(updateProcess, tagBatchExample);
        Checker.checkAndThrowException(flag != 1, "更新本地状态失败");

        OfflineReserveRepayReq offlineReserveRepayReq = new OfflineReserveRepayReq();
        offlineReserveRepayReq.setUid(reserveProcess.getUid());
        offlineReserveRepayReq.setReserveNo(reserveProcess.getReserveNo());
        offlineReserveRepayReq.setCurrentReserveStatus(ReserveStatus.SYNC.name());
        offlineReserveRepayReq.setReserveStatus(reserveStatusEnum.name());
        OfflineReserveRepayResp offlineReserveRepayResp = offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(offlineReserveRepayReq, invokeFlag);
        if (!RespCode.isSuccess(offlineReserveRepayResp.getRespCode())) {
            throw new CjjClientException(9999, "更新核心状态失败");
        }
    }


    /**
     * 预约超时失效，发送短信通知
     *
     * @param reserveProcess
     * @param reserveRepayDetail
     * @param reserveStatusEnum
     */
    public void sendFailSms(OfflineRepayReserveProcess reserveProcess,
                            OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail,
                            ReserveStatusEnum reserveStatusEnum) {
        try {
            OfflineRepayReserveInfoItem item = reserveRepayDetail == null ? null : reserveRepayDetail.getOfflineRepayReserveInfoItem();
            reserveProcess.setErrorMsg(reserveStatusEnum.getDesc());
            reserveProcess.setReserveStatus(reserveStatusEnum.name());
            sendRepaySmsMsgService.sendSms(reserveProcess, item);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("match:预约单:{},预约超时失效，发送短信通知失败", reserveProcess.getReserveNo());
        }
    }


    /**
     * 过滤待匹配的挂帐流水
     *
     * @param overFlowPaymentList
     */
    private List<OverFlowPayment> filterOverFlowPayment(List<OverFlowPayment> overFlowPaymentList) {
        if (CollectionUtils.isEmpty(overFlowPaymentList)) {
            return null;
        }

        // status = CHARGING_UP 或者 (reserve_status = CHARGE_UP_DOING 且  冻结金额 > 0)，且冻结金额不能大于溢缴款
        return overFlowPaymentList.stream().filter(overFlowPayment -> {
            String status = overFlowPayment.getStatus();
            // 溢缴款
            int overFlowAmount = IntegerUtil.nullToZeroInt(overFlowPayment.getOverFlowAmount());
            // 冻结金额
            int frozenAmount = IntegerUtil.nullToZeroInt(overFlowPayment.getFrozenAmount());
            // 初始化状态的数据
            if (ChargeUpStatusEnum.checkInit(status)) {
                return true;
            } else if (ChargeUpStatusEnum.checkLock(status)
                    && frozenAmount > 0
                    && frozenAmount < overFlowAmount) {
                return true;
            }
            return false;
        }).collect(Collectors.toList());
    }


    /**
     * 校验依赖预约单
     */
    public boolean checkSuperiorReserveNoStatus(OfflineRepayReserveProcess reserveProcess, String invokeFlag) {
        String superiorReserveNo = reserveProcess.getSuperiorReserveNo();
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andReserveNoEqualTo(superiorReserveNo);
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = offlineRepayReserveProcessMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(offlineRepayReserveProcesses)) {
            log.info("match:预约单:{},未找到依赖的预约单信息:{}", reserveProcess.getReserveNo(), reserveProcess.getSuperiorReserveNo());
            return false;
        }

        OfflineRepayReserveProcess superOfflineRepayReserveProcess = offlineRepayReserveProcesses.get(0);
        String reserveStatus1 = superOfflineRepayReserveProcess.getReserveStatus();
        ReserveStatusEnum reserveStatusEnum1 = ReserveStatusEnum.valueOf(reserveStatus1);
        if (!reserveStatusEnum1.isFinalStatus()) {
            log.info("match:预约单:{},依赖的预约单号状态非终态:{},流程终止", reserveProcess.getReserveNo(), reserveStatusEnum1.name());
            return false;
        }
        boolean success = ReserveStatusEnum.isSuccess(reserveStatus1);
        if (success) {
            return true;
        } else {
            log.info("match:预约单:{},依赖的预约单号状态非SUCCESS:{},流程终止", reserveProcess.getReserveNo(), reserveStatusEnum1.name());
            // 更新当前预约单状态为INVALID
            updateOfflineRepayReserveInfoStatus(reserveProcess, ReserveStatusEnum.INVALID, "依赖的预约单还款失败：" + superOfflineRepayReserveProcess.getErrorMsg(), invokeFlag);
            return false;
        }
    }

    /**
     * 获取部分还款金额
     *
     * @param reserveRepayDetail
     * @param overFlowPaymentList
     * @return
     */
    private int getParRepaymentAmount(OfflineRepayReserveProcess reserveProcess,
                                      OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail,
                                      List<OverFlowPayment> overFlowPaymentList) {
        String reserveNo = reserveProcess.getReserveNo();
        // 1.匹配部分还款金额
        int repayAmount;
        // 账期制
        if (TradeTypeEnum.STMT.name().equals(reserveRepayDetail.getOfflineRepayReserveInfoItem().getTradeType())) {
            repayAmount = matchBillParRepaymentAmount(reserveRepayDetail, overFlowPaymentList);
        } else {
            // 分期制
            repayAmount = matchParRepaymentAmount(reserveRepayDetail, overFlowPaymentList);
        }
        log.info("match:预约单:{},匹配部分还款金额:{}", reserveNo, repayAmount);
        if (repayAmount <= 0) {
            return -1;
        }

        // 2.重新试算部分还款金额
        // 3.更新核心分期明细金额
        if (TradeTypeEnum.ORDER.name().equals(reserveRepayDetail.getOfflineRepayReserveInfoItem().getTradeType())) {
            // 根据订单号重新试算部分还款金额
            List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult = handleOfflineReserveRepayProcessService.getTrialResult(reserveProcess.getUid(), reserveRepayDetail, repayAmount);
            log.info("match:预约单:{},订单制部分还款的金额重新试算:{}", reserveNo, JSON.toJSONString(trialResult));
            // 更新核心分期明细金额-订单制
            repayAmount = handleOfflineReserveRepayProcessService.updateReserveDetailRepayAmount(reserveNo, reserveRepayDetail, trialResult);
        } else if (TradeTypeEnum.STMT.name().equals(reserveRepayDetail.getOfflineRepayReserveInfoItem().getTradeType()) && enjoyOfflineRepayService.grayBillPart(reserveProcess.getUid())) {
            List<String> stmtNoCollect = reserveRepayDetail.getOfflineRepayReserveDetailItems().stream().map(OfflineRepayReserveDetailItem::getStmtNo).collect(Collectors.toList());
            // 根据账单号重新试算部分还款金额
            List<EnjoyTrailBO> enjoyTrailBOS = enjoyTrialService.handleBillRepayTrial(reserveProcess.getUid(), stmtNoCollect, repayAmount, null);
            log.info("match:预约单:{},账单制部分还款的金额重新试算:{}", reserveNo, JSON.toJSONString(enjoyTrailBOS));
            // 更新核心分期明细金额-账单制
            repayAmount = handleOfflineReserveRepayProcessService.updateReserveDetailRepayAmountByEnjoy(reserveNo, reserveRepayDetail, enjoyTrailBOS);
        }

        return repayAmount;
    }


    /**
     * 匹配部分还款金额
     * 逻辑：
     * 1.预约分期笔数N=1，则判断客户挂销账溢缴款大于0，则视为匹配成功
     * 2.预约分期笔数N>1 ，则客户挂销账溢缴款≥(1至N-1)笔分期还款总金额，则视为匹配成功
     */
    private int matchParRepaymentAmount(OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail,
                                        List<OverFlowPayment> overFlowPaymentList) {
        // 可用溢缴款金额
        int overFlowAmount = calcOverFlowAmt(overFlowPaymentList);
        // 预约信息
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = reserveRepayDetail.getOfflineRepayReserveInfoItem();
        String reserveNo = offlineRepayReserveInfoItem.getReserveNo();
        // 预约分期明细
        List<OfflineRepayReserveDetailItem> result = reserveRepayDetail.getOfflineRepayReserveDetailItems();
        Checker.checkAndThrowException(CollectionUtils.isEmpty(result), "预约分期明细不存在");
        // 分期重排序，保持和还款试算一致
        List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems = orderByOfflineRepayReserveDetailItem(result);
        log.info("match:预约单:{},匹配部分还款金额,预约分期重排序:{}", reserveNo, JSON.toJSONString(offlineRepayReserveDetailItems));

        int size = offlineRepayReserveDetailItems.size();
        // 预约单总还款金额
        Integer reserveAmount = offlineRepayReserveInfoItem.getRepayAmount();
        log.info("match:预约单:{},可用溢缴款金额:{},预约分期明细数量:{},预约还款金额:{}", reserveNo, overFlowAmount, size, reserveAmount);

        // 1.预约分期笔数N=1
        if (size == 1 && overFlowAmount > 0 && reserveAmount > 0) {
            if (reserveAmount > overFlowAmount) {
                return overFlowAmount;
            }
            return reserveAmount;
        }
        // 2.预约分期笔数N>1
        if (size > 1) {
            // 最后一个分期的还款金额
            Integer lastRepayAmount = offlineRepayReserveDetailItems.get(size - 1).getRepayAmount();
            // 部分还款的最低金额 = 预约单总还款金额 - 最后一个分期的还款金额
            int minRepayAmount = reserveAmount - IntegerUtil.nullToZeroInt(lastRepayAmount) + 1;
            if (overFlowAmount >= minRepayAmount) {
                // 部分还款金额
                int parRepayAmount = overFlowAmount;
                // 部分还款金额 > 预约单总还款金额，则取预约单总还款金额
                if (parRepayAmount > reserveAmount) {
                    return reserveAmount;
                }
                return parRepayAmount;
            }
            return -1;
        }
        return -1;
    }


    /**
     * 匹配账期制部分还款金额
     * 逻辑：
     * 1.预约分期笔数N=1，则判断客户挂销账溢缴款大于0，则视为匹配成功
     * 2.预约分期笔数N>1 ，则客户挂销账溢缴款≥(1至N-1)笔分期还款总金额，则视为匹配成功
     */
    private int matchBillParRepaymentAmount(OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail,
                                            List<OverFlowPayment> overFlowPaymentList) {
        // 可用溢缴款金额
        int overFlowAmount = calcOverFlowAmt(overFlowPaymentList);
        // 预约信息
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = reserveRepayDetail.getOfflineRepayReserveInfoItem();
        String reserveNo = offlineRepayReserveInfoItem.getReserveNo();
        // 预约分期明细
        List<OfflineRepayReserveDetailItem> result = reserveRepayDetail.getOfflineRepayReserveDetailItems();
        Checker.checkAndThrowException(CollectionUtils.isEmpty(result), "预约分期明细不存在");
        //
        Map<String, List<OfflineRepayReserveDetailItem>> map = result.stream().collect(Collectors.groupingBy(OfflineRepayReserveDetailItem::getStmtNo));
        String maxStmtNo = map.keySet().stream().max(String::compareTo).orElseThrow(CjjServerException::new);
        List<OfflineRepayReserveDetailItem> lastDetails = map.get(maxStmtNo);

        int size = map.size();
        // 预约单总还款金额
        Integer reserveAmount = offlineRepayReserveInfoItem.getRepayAmount();
        // 最后一个账期的还款金额
        int lastRepayAmount = lastDetails.stream().mapToInt(OfflineRepayReserveDetailItem::getRepayAmount).sum();
        log.info("match:预约单:{},可用溢缴款金额:{},预约分期明细数量:{},预约还款金额:{}，最后账期：{}，最后账期待还金额：{}", reserveNo, overFlowAmount, size, reserveAmount, maxStmtNo, lastRepayAmount);
        // 最小部分还款金额
        int minRepayAmount = reserveAmount - IntegerUtil.nullToZeroInt(lastRepayAmount) + 1;
        // 能覆盖到最后一个账期，允许部分还款
        if (overFlowAmount >= minRepayAmount) {
            return Math.min(overFlowAmount, reserveAmount);
        }
        return -1;
    }

    private static int calcOverFlowAmt(List<OverFlowPayment> overFlowPaymentList) {
        return overFlowPaymentList.stream().mapToInt(overFlowPayment ->
                        IntegerUtil.nullToZeroInt(overFlowPayment.getOverFlowAmount()) - IntegerUtil.nullToZeroInt(overFlowPayment.getFrozenAmount()))
                .sum();
    }

    /**
     * 分期重排序
     *
     * @param result
     * @return
     */
    private List<OfflineRepayReserveDetailItem> orderByOfflineRepayReserveDetailItem(List<OfflineRepayReserveDetailItem> result) {
        // 返回结果
        List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems = new ArrayList<>();
        // 参数转换
        List<OrderNoPlanSortBo> orderNoPlanSortBoList = convertOrderNoPlanSortBo(result);
        // 排序
        List<OrderNoPlanSortBo> orderNoPlanSortResult = reserveCommonService.orderNoPlanSort(orderNoPlanSortBoList);
        for (OrderNoPlanSortBo orderNoPlanSortBo : orderNoPlanSortResult) {
            for (OfflineRepayReserveDetailItem detailItem : result) {
                if (orderNoPlanSortBo.getPlanNo().equals(detailItem.getStagePlanNo())) {
                    offlineRepayReserveDetailItems.add(detailItem);
                    break;
                }
            }
        }
        Checker.checkAndThrowException(result.size() != offlineRepayReserveDetailItems.size(), "排序转换异常");
        return offlineRepayReserveDetailItems;
    }

    /**
     * 参数转换
     *
     * @param offlineRepayReserveDetailItems
     * @return
     */
    private List<OrderNoPlanSortBo> convertOrderNoPlanSortBo(List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems) {
        List<OrderNoPlanSortBo> list = new ArrayList<>();
        for (OfflineRepayReserveDetailItem reserveDetailItem : offlineRepayReserveDetailItems) {
            OrderNoPlanSortBo orderNoPlanSortBo = new OrderNoPlanSortBo();
            orderNoPlanSortBo.setOrderNo(reserveDetailItem.getOrderNo());
            orderNoPlanSortBo.setPlanNo(reserveDetailItem.getStagePlanNo());
            orderNoPlanSortBo.setRepayDate(reserveDetailItem.getRepayDate());
            list.add(orderNoPlanSortBo);
        }
        return list;
    }

    /**
     * repay_uid、repay_order_no、uid，3个字段做匹配流水
     *
     * @param reserveProcess
     * @param reserveRepayDetail
     * @return
     */
    public List<OverFlowPayment> getOverFlowPayment(OfflineRepayReserveProcess reserveProcess,
                                                    OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail, boolean newMatchChargeUpLogSwitch) {
        List<OverFlowPayment> resultOverFlowPaymentList = Lists.newArrayList();
        String uid = reserveProcess.getUid();
        List<String> orderNoCollect = reserveRepayDetail.getOfflineRepayReserveDetailItems().stream().map(OfflineRepayReserveDetailItem::getOrderNo).distinct().collect(Collectors.toList());
        List<String> status = ChargeUpStatusEnum.getStatus();
        boolean uidNotBlank = StringUtils.isNotBlank(uid);
        // repay_uid、repay_order_no、uid，3个字段顺序做匹配
        if (uidNotBlank) {
            resultOverFlowPaymentList.addAll(overFlowPaymentMapper.selectByRepayUid(uid, null, null, status));
        }
        if (CollectionUtils.isNotEmpty(orderNoCollect)) {
            List<OverFlowPayment> newOverFlowPayments = overFlowPaymentMapper.selectByRepayUid(null, orderNoCollect, null, status);
            filterOverFlowPaymentDistinct(resultOverFlowPaymentList, newOverFlowPayments);
        }
        if (uidNotBlank) {
            List<OverFlowPayment> newOverFlowPayments = overFlowPaymentMapper.selectByRepayUid(null, null, uid, status);
            filterOverFlowPaymentDistinct(resultOverFlowPaymentList, newOverFlowPayments);
        }
        log.info("match:预约单:{},查询到的挂帐流水记录-未过滤：{}", reserveProcess.getReserveNo(), JSON.toJSONString(resultOverFlowPaymentList));
        // 过滤被管控的流水
        // todo 灰度通过诉讼管制
        List<String> controlTypes = configs.getControlTypeEnumsConfig();
        if (newMatchChargeUpLogSwitch) {
            // 去除诉讼管制
            controlTypes.removeIf(Constants.CONTROL_TYPE_SSGZ::equals);
        }
        List<OverFlowPayment> filterControlOverFlowPaymentList = resultOverFlowPaymentList.stream().filter(f -> !controlTypes.contains(f.getFlowStatus())).collect(Collectors.toList());
        log.info("match:预约单:{},查询到的挂帐流水记录-管控过滤：{}", reserveProcess.getReserveNo(), JSON.toJSONString(filterControlOverFlowPaymentList));
        // 非指定的入金账户不允许被匹配
        List<OverFlowPayment> filterAccountOverFlowPayments = filterOverFlowByAccts(filterControlOverFlowPaymentList);
        log.info("match:预约单:{},查询到的挂帐流水记录-非指定入金账户过滤：{}", reserveProcess.getReserveNo(), JSON.toJSONString(filterAccountOverFlowPayments));
        // 过滤待匹配的挂帐流水
        List<OverFlowPayment> overFlowPaymentList = filterOverFlowPayment(filterAccountOverFlowPayments);
        log.info("match:预约单:{},过滤待匹配的挂帐流水:{}", reserveProcess.getReserveNo(), JSON.toJSONString(overFlowPaymentList));
        // 过滤待匹配的挂帐流水
        if (newMatchChargeUpLogSwitch) {
            // 去除repayOrder有值但是不在还款订单列表中的流水
            overFlowPaymentList = filterOverFlowPaymentByRepayOrder(filterAccountOverFlowPayments, orderNoCollect);
            log.info("match:预约单:{},去除repayOrder有值但是不在还款订单列表中的流水:{}", reserveProcess.getReserveNo(), JSON.toJSONString(overFlowPaymentList));
        }
        return overFlowPaymentList;
    }

    /**
     * 去除repayOrder有值但是不在还款订单列表中的流水
     * 若流水为SSGZ流水，剔除repay_order_no为空的流水
     * @param filterAccountOverFlowPayments  filterAccountOverFlowPayments
     * @param orderNoCollect orderNoCollect
     * @return List<OverFlowPayment>
     */
        private List<OverFlowPayment> filterOverFlowPaymentByRepayOrder(List<OverFlowPayment> filterAccountOverFlowPayments, List<String> orderNoCollect) {
        filterAccountOverFlowPayments.removeIf(e -> StringUtils.isNotBlank(e.getRepayOrderNo()) && !orderNoCollect.contains(e.getRepayOrderNo()));
        // 若流水为SSGZ流水，剔除repay_order_no为空的流水
        filterAccountOverFlowPayments.removeIf(e -> Constants.CONTROL_TYPE_SSGZ.equals(e.getFlowStatus()) && StringUtils.isBlank(e.getRepayOrderNo()));
        return filterAccountOverFlowPayments;
    }

    /**
     * 过滤管控流水
     * 诉讼管控中流水，可以匹配诉讼中订单
     *
     * @param resultOverFlowPaymentList
     * @param reserveRepayDetail
     * @return
     */
    private List<OverFlowPayment> filterControlOverFlow(List<OverFlowPayment> resultOverFlowPaymentList, OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail) {
        List<String> controlTypes = configs.getControlTypeEnumsConfig();
        // 过滤管控流水 不包含诉讼管控中流水
        List<OverFlowPayment> filterControlOverFlowPaymentList = resultOverFlowPaymentList.stream().filter(f -> !(controlTypes.contains(f.getFlowStatus()) && !Constants.CONTROL_TYPE_SSGZ.equals(f.getFlowStatus()))).collect(Collectors.toList());
        log.info("过滤待匹配的挂帐流水:{}", JSON.toJSONString(filterControlOverFlowPaymentList));
        // 诉讼管控中流水，可以匹配诉讼中订单
        filterControlOverFlowPaymentList.removeIf(e -> {
            if (Constants.CONTROL_TYPE_SSGZ.equals(e.getFlowStatus())) {
                List<OfflineRepayReserveDetailItem> detailItems = reserveRepayDetail.getOfflineRepayReserveDetailItems();
                List<String> orderNos = detailItems.stream().map(OfflineRepayReserveDetailItem::getOrderNo).distinct().collect(Collectors.toList());
                List<LoanInfoNewItemFeignV2> loanList = orderInfoService.tnqBillByBillNos(orderNos, "T");
                boolean isLitigTag = loanList.stream().anyMatch(loan -> TagTypeEnum.LITIGATION.name().equals(loan.getProcessTagType()));
                return !isLitigTag;
            } else {
                return false;
            }
        });
        return filterControlOverFlowPaymentList;
    }

    private List<OverFlowPayment> filterOverFlowByAccts(List<OverFlowPayment> overFlowPaymentList) {
        List<OverFlowPayment> resultList = new ArrayList<>();
        overFlowPaymentList.forEach(it -> {
            if (!isEffectAccount(it.getChannel(), it.getTransDate())) {
                resultList.add(it);
            }
        });
        return resultList;
    }

    /**
     * 非指定入金账户管控
     * 有效期判断,从配置时间开始(包含)不允许入账
     * @param account
     * @return
     */
    private boolean isEffectAccount(String account, Date endDate) {
        ReserveRepayControlConfigBo config = configs.getReserveRepayControlConfig();
        List<RepayAccountControlBo> repayAccts = config.getRepayAcct();
        return repayAccts.stream().filter(r -> r.getAccount().equals(account)).anyMatch(r -> DateUtil.compareDate(endDate, r.getEffectDate()) >= 0);
    }

    /**
     * 过滤去重复，保持顺序
     * @param resultOverFlowPaymentList
     * @param newOverFlowPayments
     */
    private void filterOverFlowPaymentDistinct(List<OverFlowPayment> resultOverFlowPaymentList, List<OverFlowPayment> newOverFlowPayments) {
        if (CollectionUtils.isEmpty(newOverFlowPayments)) {
            return;
        }
        if (CollectionUtils.isEmpty(resultOverFlowPaymentList)) {
            resultOverFlowPaymentList.addAll(newOverFlowPayments);
            return;
        }
        List<String> resultBankSerial = resultOverFlowPaymentList.stream().map(OverFlowPayment::getBankSerial).distinct().collect(Collectors.toList());
        List<OverFlowPayment> collect = newOverFlowPayments.stream().filter(overFlowPayment -> !resultBankSerial.contains(overFlowPayment.getBankSerial())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(collect)) {
            resultOverFlowPaymentList.addAll(collect);
        }
    }

    private DeductMatchInfoBo getDeductMatchInfoBo(String bankSerial, int currentAmount, int sequence, OverFlowPayment orderOverFlowPayment) {
        DeductMatchInfoBo deductMatchInfoBo = new DeductMatchInfoBo();
        deductMatchInfoBo.setDeductNo(UUID.randomUUID().toString());
        deductMatchInfoBo.setBankSerial(bankSerial);
        deductMatchInfoBo.setAmount(currentAmount);
        deductMatchInfoBo.setSequence(sequence);
        deductMatchInfoBo.setChargeUpChannel(orderOverFlowPayment.getChannel());
        String chargeUpChannelType = chargeUpService.geChargeUpChannelType(orderOverFlowPayment.getChannel());
        deductMatchInfoBo.setChargeUpChannelType(chargeUpChannelType);
        return deductMatchInfoBo;

    }


}


