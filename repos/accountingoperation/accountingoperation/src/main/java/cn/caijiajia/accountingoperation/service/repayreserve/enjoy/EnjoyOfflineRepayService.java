package cn.caijiajia.accountingoperation.service.repayreserve.enjoy;

import cn.caijiajia.accountingoperation.bo.reserverepay.RepayReserveConfigBo;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.constants.ReserveAdjustTypeEnum;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepaySaveReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayTrialResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.BusinessTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ParRepaymentFlagEnum;
import cn.caijiajia.accountingoperation.constant.RepayFrontTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OverDueStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.constant.offlinerepay.EnjoyRepayStatusEnum;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.service.repayreserve.ReserveCommonService;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.TermListFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;

/**
 * @description: 还享花-线下还款service
 * @author: xiajiyun
 * @createDate: 2021-12-27 11:20 上午
 */
@Service
@Slf4j
public class EnjoyOfflineRepayService {

    @Autowired
    private EnjoyCommonService enjoyCommonService;
    @Autowired
    private EnjoyTrialService enjoyTrialService;
    @Autowired
    private ReserveCommonService reserveCommonService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private Configs configs;

    /**
     * 还享花-账单/订单-查询
     */
    public EnjoyOfflineRepayQueryResp enjoyQuery(EnjoyOfflineRepayQueryReq enjoyOfflineRepayQueryReq) {
        // 获取查询类型
        TradeTypeEnum tradeType = StringUtils.isBlank(enjoyOfflineRepayQueryReq.getTradeType()) ? TradeTypeEnum.STMT : TradeTypeEnum.valueOf(enjoyOfflineRepayQueryReq.getTradeType());
        // 入参校验
        checkEnjoyQueryParam(enjoyOfflineRepayQueryReq, tradeType);
        // 获取客户信息
        CustomerInfoRes customerResp = getCustomerInfo(enjoyOfflineRepayQueryReq, tradeType);
        String uid = customerResp.getUid();
        enjoyOfflineRepayQueryReq.setUid(uid);
        // 根据查询类型获取查询明细
        List<EnjoyOfflineRepayQueryResp.EnjoyInfo> enjoyQueryRespList = getEnjoyInfoList(enjoyOfflineRepayQueryReq, tradeType);
        // 排序
        enjoyQueryRespList.sort(Comparator.comparing(EnjoyOfflineRepayQueryResp.EnjoyInfo::getPmtDueDate));
        EnjoyOfflineRepayQueryResp enjoyOfflineRepayQueryResp = new EnjoyOfflineRepayQueryResp();
        enjoyOfflineRepayQueryResp.setUserName(customerResp.getName());
        enjoyOfflineRepayQueryResp.setPhoneNum(customerResp.getMobile());
        enjoyOfflineRepayQueryResp.setCustomerNo(customerResp.getCustomerNo());
        enjoyOfflineRepayQueryResp.setUid(uid);
        enjoyOfflineRepayQueryResp.setEnjoyInfoList(enjoyQueryRespList);
        return enjoyOfflineRepayQueryResp;
    }

    /**
     * 根据查询类型获取查询明细
     * @param enjoyOfflineRepayQueryReq
     * @param tradeType
     * @return
     */
    private List<EnjoyOfflineRepayQueryResp.EnjoyInfo> getEnjoyInfoList(EnjoyOfflineRepayQueryReq enjoyOfflineRepayQueryReq, TradeTypeEnum tradeType) {
        if (TradeTypeEnum.STMT.equals(tradeType)) {
            // 获取账期信息
            TNTStmtQueryRespFeign tntStmtQueryGroup = enjoyCommonService.getTntStmtQueryGroup(enjoyOfflineRepayQueryReq.getUid(), null);
            return convertToStmtEnjoyInfoList(tntStmtQueryGroup);
        }else if (TradeTypeEnum.ORDER.equals(tradeType)) {
            return convertToOrderEnjoyInfoList(enjoyOfflineRepayQueryReq);
        }
        return Lists.newArrayList();

    }

    /**
     * 订单制转换返回结果
     * @param enjoyOfflineRepayQueryReq
     * @return
     */
    private List<EnjoyOfflineRepayQueryResp.EnjoyInfo> convertToOrderEnjoyInfoList(EnjoyOfflineRepayQueryReq enjoyOfflineRepayQueryReq) {
        // 获取账期信息
        TNTStmtQueryRespFeign tntStmtQueryRespFeign = enjoyCommonService.getTntStmtQueryGroup(enjoyOfflineRepayQueryReq.getUid(), null);
        // 根据账期信息获取订单信息
        List<LoanInfoNewItemFeign> stmtInfoTnqBill = enjoyCommonService.getStmtInfoTnqBill(tntStmtQueryRespFeign);
        if (StringUtils.isNotBlank(enjoyOfflineRepayQueryReq.getOrderNo())) {
            stmtInfoTnqBill.removeIf(e -> !enjoyOfflineRepayQueryReq.getOrderNo().equals(e.getBillNo()));
        }
        log.info("stmtInfoTnqBill:{}", JSON.toJSONString(stmtInfoTnqBill));
        Checker.checkAndThrowException(CollectionUtils.isEmpty(stmtInfoTnqBill), "未找到待还的订单分期");
        // 将订单信息转换为查询返回信息
        return stmtInfoTnqBill.stream().map(this::convertToEnjoyInfoByOrder).collect(Collectors.toList());

    }

    /**
     * 根据订单信息组装查询返回信息
     * @param loanInfoNewItemFeign
     * @return
     */
    private EnjoyOfflineRepayQueryResp.EnjoyInfo convertToEnjoyInfoByOrder(LoanInfoNewItemFeign loanInfoNewItemFeign) {
        // 订单的最近到期日期
        LoanTermNewItemFeign minimumLoanTermByPmtDueDate = loanInfoNewItemFeign.getTermList().stream().min(comparing(LoanTermNewItemFeign::getPmtDueDate)).orElse(null);
        Date pmtDueDate = minimumLoanTermByPmtDueDate.getPmtDueDate();
        // 账单逾期状态
        String orderOverDue = ManualDeductCommonService.conversionIsOverDue(pmtDueDate);
        // 状态转化
        String status = convertOrderStatus(loanInfoNewItemFeign, orderOverDue);
        EnjoyOfflineRepayQueryResp.EnjoyInfo enjoyInfo = new EnjoyOfflineRepayQueryResp.EnjoyInfo();
        enjoyInfo.setOrderNo(loanInfoNewItemFeign.getBillNo());
        enjoyInfo.setStatus(status);
        enjoyInfo.setPmtDueDate(pmtDueDate);
        enjoyInfo.setOverdueDays(DateUtil.differenceDay(pmtDueDate.getTime()));
        enjoyInfo.setIsOverDue(orderOverDue);
        enjoyInfo.setLeftAmount(AmountUtil.bigDecimal2Int(loanInfoNewItemFeign.getUnpaidAmt()));
        return enjoyInfo;

    }

    /**
     * 转换订单状态
     * 还款中、待还、逾期
     * @param loanInfoNewItemFeign
     * @param orderOverDue
     * @return
     */
    private String convertOrderStatus(LoanInfoNewItemFeign loanInfoNewItemFeign, String orderOverDue) {
        // 还款处理中
        boolean anyMatch = loanInfoNewItemFeign.getTermList().stream().anyMatch(item -> Constants.Y.equals(item.getPayFlag()));
        if (anyMatch)
            return EnjoyRepayStatusEnum.LOCK.name();
        // 待还
        if (OverDueStatusEnum.N.name().equals(orderOverDue) || OverDueStatusEnum.U.name().equals(orderOverDue)) {
            return EnjoyRepayStatusEnum.STILL.name();
        } else if (OverDueStatusEnum.O.name().equals(orderOverDue)) {
            // 逾期
            return EnjoyRepayStatusEnum.OVERDUE.name();
        }
        return "";
    }

    /**
     * 还享花-账单-试算
     *
     * @param enjoyOfflineRepayTrialReq
     * @return
     */
    public List<EnjoyOfflineRepayTrialResp> enjoyTrial(EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq) {
        // 获取查询类型
        TradeTypeEnum tradeType = StringUtils.isBlank(enjoyOfflineRepayTrialReq.getTradeType()) ? TradeTypeEnum.STMT : TradeTypeEnum.valueOf(enjoyOfflineRepayTrialReq.getTradeType());
        // 入参校验
        checkEnjoyTrailParam(enjoyOfflineRepayTrialReq, tradeType);
        // 返回试算结果
        return getEnjoyOfflineRepayTrialResp(enjoyOfflineRepayTrialReq, tradeType);

    }

    /**
     * 根据订单/账单获取试算结果
     * @param enjoyOfflineRepayTrialReq
     * @param tradeType
     * @return
     */
    private List<EnjoyOfflineRepayTrialResp> getEnjoyOfflineRepayTrialResp(EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq, TradeTypeEnum tradeType) {
        List<EnjoyOfflineRepayTrialResp> resultList = Lists.newArrayList();
        List<String> stmtNoList = new ArrayList<>();
        List<EnjoyTrailBO> trailBOList = new ArrayList<>();
        if (TradeTypeEnum.STMT.equals(tradeType)) {
            // 格式处理
            stmtNoList = enjoyOfflineRepayTrialReq.getStmtNo().stream().map(s -> s.replace("-", "")).collect(Collectors.toList());
            // 还享花试算
            trailBOList = enjoyTrialService.handleBillRepayTrial(enjoyOfflineRepayTrialReq.getUid(),
                    stmtNoList,
                    null, null);

            Map<String, List<EnjoyTrailBO>> collect = trailBOList.stream().collect(Collectors.groupingBy(EnjoyTrailBO::getStmtNo));
            collect.forEach((s, enjoyTrailBOS) -> {
                EnjoyOfflineRepayTrialResp enjoyOfflineRepayTrialResp = new EnjoyOfflineRepayTrialResp();
                int repayAmount = enjoyTrailBOS.stream().mapToInt(value -> IntegerUtil.nullToZeroInt(value.getRepayAmount())).sum();
                enjoyOfflineRepayTrialResp.setStmtNo(EnjoyCommonService.convertStmtNo(s));
                enjoyOfflineRepayTrialResp.setRepayAmount(repayAmount);
                resultList.add(enjoyOfflineRepayTrialResp);
            });

        }else if (TradeTypeEnum.ORDER.equals(tradeType)) {
            List<String> orderNoList = enjoyOfflineRepayTrialReq.getOrderInfoList().stream().map(EnjoyOfflineRepayTrialReq.OrderInfo::getOrderNo).collect(Collectors.toList());
            // 查询订单
            List<LoanInfoNewItemFeign> orderNoInfoTnqBill = enjoyCommonService.getOrderNoInfoTnqBill(orderNoList);
            // 过滤已经结清的订单
            enjoyCommonService.filterPayOffOrder(orderNoInfoTnqBill);
            // 过滤已经出让的订单
            enjoyCommonService.filterSoldedOrder(orderNoInfoTnqBill);
            // 过滤已经预出让的订单
            enjoyCommonService.filterPreSoldedOrder(orderNoInfoTnqBill);
            // 根据条件过滤结清分期或者逾期分期
            enjoyCommonService.filterTermByDeductTag(orderNoInfoTnqBill, enjoyOfflineRepayTrialReq.getDeductTag());
            // 获取账单信息
            stmtNoList = enjoyCommonService.getStmtNoListFromOrderNoInfo(orderNoInfoTnqBill);
            // 参加试算的分期信息
            List<TrailOrderInfo> trailOrderInfos = enjoyCommonService.getTrailOrderInfo(orderNoInfoTnqBill);
            // 还享花试算
            trailBOList = enjoyTrialService.handleBillRepayTrial(enjoyOfflineRepayTrialReq.getUid(),
                    stmtNoList,
                    null, trailOrderInfos);
            // 获取订单结果
            Map<String, List<EnjoyTrailBO>> collect = trailBOList.stream().collect(Collectors.groupingBy(EnjoyTrailBO::getOrderNo));
            collect.forEach((s, enjoyTrailBOS) -> {
                EnjoyOfflineRepayTrialResp enjoyOfflineRepayTrialResp = new EnjoyOfflineRepayTrialResp();
                int repayAmount = enjoyTrailBOS.stream().mapToInt(value -> IntegerUtil.nullToZeroInt(value.getRepayAmount())).sum();
                enjoyOfflineRepayTrialResp.setOrderNo(s);
                enjoyOfflineRepayTrialResp.setRepayAmount(repayAmount);
                resultList.add(enjoyOfflineRepayTrialResp);
            });

        }
        Integer repayAmount = trailBOList.stream().mapToInt(value -> IntegerUtil.nullToZeroInt(value.getRepayAmount())).sum();
        // 账期校验
        enjoyCommonService.checkPackgeRepapy(stmtNoList, enjoyOfflineRepayTrialReq.getUid(), tradeType, trailBOList, repayAmount);
        // 返回试算结果
        return resultList;

    }

    /**
     * 还享花-账单-预约信息保存
     *
     * @param enjoyOfflineRepaySaveReq
     */
    public void enjoySave(EnjoyOfflineRepaySaveReq enjoyOfflineRepaySaveReq, String invokeFlag) {
        // 获取查询类型
        TradeTypeEnum tradeType = StringUtils.isBlank(enjoyOfflineRepaySaveReq.getTradeType()) ? TradeTypeEnum.STMT : TradeTypeEnum.valueOf(enjoyOfflineRepaySaveReq.getTradeType());
        // 入参校验
        checkEnjoySaveParam(enjoyOfflineRepaySaveReq, tradeType);
        String uid = enjoyOfflineRepaySaveReq.getUid();
        Integer repayAmount = Integer.parseInt(enjoyOfflineRepaySaveReq.getRepayAmount());
        List<String> stmtNoList = null;
        // 试算-传入还款金额
        List<EnjoyTrailBO> trailRepayAmountList = null;
        // 试算-不传金额
        List<EnjoyTrailBO> enjoyTrailBOS = null;
        if (TradeTypeEnum.STMT.equals(tradeType)) {
            // 格式处理
            stmtNoList = enjoyOfflineRepaySaveReq.getStmtNoList().stream().map(s -> s.replace("-", "")).collect(Collectors.toList());
            trailRepayAmountList = enjoyTrialService.handleBillRepayTrial(uid, stmtNoList, repayAmount, null);
            enjoyTrailBOS = enjoyTrialService.handleBillRepayTrial(uid, stmtNoList, null, null);
        }else if (TradeTypeEnum.ORDER.equals(tradeType)) {
            List<String> orderNoList = enjoyOfflineRepaySaveReq.getOrderInfoList().stream().map(EnjoyOfflineRepaySaveReq.OrderInfo::getOrderNo).collect(Collectors.toList());
            // 查询订单
            List<LoanInfoNewItemFeign> orderNoInfoTnqBill = enjoyCommonService.getOrderNoInfoTnqBill(orderNoList);
            // 过滤已经结清的订单
            enjoyCommonService.filterPayOffOrder(orderNoInfoTnqBill);
            // 过滤已经出让的订单
            enjoyCommonService.filterSoldedOrder(orderNoInfoTnqBill);
            enjoyCommonService.filterPreSoldedOrder(orderNoInfoTnqBill);
            // 根据条件过滤结清分期或者逾期分期
            enjoyCommonService.filterTermByDeductTag(orderNoInfoTnqBill, enjoyOfflineRepaySaveReq.getDeductTag());
            // 获取账单信息
            stmtNoList = enjoyCommonService.getStmtNoListFromOrderNoInfo(orderNoInfoTnqBill);
            // 参加试算的分期信息
            List<TrailOrderInfo> trailOrderInfos = enjoyCommonService.getTrailOrderInfo(orderNoInfoTnqBill);
            // 还享花试算
            trailRepayAmountList = enjoyTrialService.handleBillRepayTrial(uid, stmtNoList, repayAmount, trailOrderInfos);
            enjoyTrailBOS = enjoyTrialService.handleBillRepayTrial(uid, stmtNoList, null, trailOrderInfos);
        }

        // 试算结果比较
        enjoyCommonService.checkEnjoyTrail(trailRepayAmountList, enjoyTrailBOS, repayAmount, null);
        // 校验是否在预约中
        enjoyCommonService.checkIsOfflineReserving(uid, stmtNoList, tradeType);
        // 获取订单分期明细
        List<LoanInfoNewItemFeign> orderNoInfoTnqBill = enjoyCommonService.getOrderInfoByTrail(enjoyTrailBOS);
        //部分还款
        Checker.checkAndThrowException(ParRepaymentFlagEnum.Y.matches(enjoyOfflineRepaySaveReq.getParRepaymentFlag()) && !grayBillPart(uid), "暂不支持还享花部分还款");
        // 校验不允许跨账单
        enjoyCommonService.checkSpanStmt(stmtNoList, uid);
        if (enjoyCommonService.grayRepayFrontCheck()) {
            //校验账单制下各订单还款规则
            checkEnjoyRepay(uid, enjoyTrailBOS, repayAmount);
            if (enjoyCommonService.grayPackageCheck(uid)) {
                // 打包校验
                enjoyCommonService.validPackgeRepapy(uid, stmtNoList, tradeType);
            }
        } else {
            if (ParRepaymentFlagEnum.Y.matches(enjoyOfflineRepaySaveReq.getParRepaymentFlag()) && grayBillPart(uid)){
                //校验账单制下各订单还款规则
                checkEnjoyRepay(uid, enjoyTrailBOS, repayAmount);
            }
        }
        // 组装保存接口的提交参数
        OfflineReserveRepayReq offlineReserveRepayReq = buildOfflineReserveRepayReq(enjoyOfflineRepaySaveReq,
                orderNoInfoTnqBill,
                trailRepayAmountList);
        // 保存预约信息
        reserveCommonService.callOfflineRepayReserveInfo(offlineReserveRepayReq, invokeFlag);
    }

    private void checkEnjoySaveParam(EnjoyOfflineRepaySaveReq enjoyOfflineRepaySaveReq, TradeTypeEnum tradeType) {
        Checker.checkAndThrowException(Objects.isNull(tradeType), "交易类型错误");
        if (TradeTypeEnum.ORDER.equals(tradeType)) {
            Checker.checkAndThrowException(CollectionUtils.isEmpty(enjoyOfflineRepaySaveReq.getOrderInfoList()), "订单号不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(enjoyOfflineRepaySaveReq.getDeductTag()), "查询标签不能为空");
            DeductTagEnum deductTagEnum = EnumUtils.getEnum(DeductTagEnum.class, enjoyOfflineRepaySaveReq.getDeductTag());
            Checker.checkAndThrowException(Objects.isNull(deductTagEnum), "查询标签类型错误");
        } else if (TradeTypeEnum.STMT.equals(tradeType)) {
            Checker.checkAndThrowException(CollectionUtils.isEmpty(enjoyOfflineRepaySaveReq.getStmtNoList()), "账单号不能为空");
        }
    }

    /**
     * 账单部分还款灰度开关
     * @param uid
     * @return
     */
    public boolean grayBillPart(String uid){
        RepayReserveConfigBo repayReserveConfigBo = configs.getRepayReserveConfigBo();
        return repayReserveConfigBo.getGrayBillUidList().contains(uid) || Constants.OPEN.equals(repayReserveConfigBo.getIsBillPart());
    }

    /**
     * repayfront校验
     * @param uid
     * @param enjoyTrailBOS
     * @param repayAmount
     */
    public void checkEnjoyRepay(String uid, List<EnjoyTrailBO> enjoyTrailBOS, Integer repayAmount){
        List<String> orderNoList = enjoyTrailBOS.stream().map(EnjoyTrailBO::getOrderNo).distinct().collect(Collectors.toList());
        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUidOrOrder(uid, orderNoList, RangeType.T);
        List<String> planNoList = enjoyTrailBOS.stream().map(EnjoyTrailBO::getTermId).distinct().collect(Collectors.toList());
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult = enjoyCommonService.getTrialResult(enjoyTrailBOS, uid, respFeign, planNoList, repayAmount);
        //repayfront进行校验
        reserveCommonService.repayFrontCheck(respFeign, trialResult, RepayFrontTypeEnum.OFFLINE_REPAY);
    }


    /**
     * 账单制转换返回结果
     *
     * @param tntStmtQueryGroup 账单信息
     * @return
     */
    private List<EnjoyOfflineRepayQueryResp.EnjoyInfo> convertToStmtEnjoyInfoList(TNTStmtQueryRespFeign tntStmtQueryGroup) {
        // 根据账单信息获取分期信息
        List<LoanInfoNewItemFeign> orderNoInfoTnqBill = enjoyCommonService.getStmtInfoTnqBill(tntStmtQueryGroup);
        List<EnjoyOfflineRepayQueryResp.EnjoyInfo> enjoyInfoList = Lists.newArrayList();
        tntStmtQueryGroup.getStmtList().forEach(stmtListFeign -> {
            // 账单逾期状态
            String stmtOverDue = ManualDeductCommonService.conversionIsOverDue(stmtListFeign.getPmtDueDate());
            // 状态转化
            String status = convertStmtStatus(orderNoInfoTnqBill, stmtOverDue, stmtListFeign.getTermList());

            EnjoyOfflineRepayQueryResp.EnjoyInfo enjoyInfo = new EnjoyOfflineRepayQueryResp.EnjoyInfo();
            enjoyInfo.setStmtNo(EnjoyCommonService.convertStmtNo(stmtListFeign.getStmtNo()));
            enjoyInfo.setStatus(status);
            enjoyInfo.setPmtDueDate(stmtListFeign.getPmtDueDate());
            enjoyInfo.setOverdueDays(DateUtil.differenceDay(stmtListFeign.getPmtDueDate().getTime()));
            enjoyInfo.setIsOverDue(stmtOverDue);
            enjoyInfo.setLeftAmount(IntegerUtil.nullToZeroInt(stmtListFeign.getStmtLeftAmt()));
            enjoyInfoList.add(enjoyInfo);
        });
        return enjoyInfoList;
    }

    /**
     * 账单状态转换
     *
     * @param orderNoInfoTnqBill loancore订单信息
     * @param stmtOverDue        账单逾期状态，O:逾期, N:当天到期，U:未到期
     * @param termList           订单分期
     * @return EnjoyRepayStatusEnum
     */
    private String convertStmtStatus(List<LoanInfoNewItemFeign> orderNoInfoTnqBill,
                                     String stmtOverDue,
                                     List<TermListFeign> termList) {
        // 账单号下的分期号
        List<String> termCollect = termList.stream().map(TermListFeign::getTermId).collect(Collectors.toList());
        List<LoanTermNewItemFeign> payFlagList = Lists.newArrayList();

        // 分期还款中（锁单状态的）
        orderNoInfoTnqBill.forEach(loanInfoNewItemFeign -> {
            List<LoanTermNewItemFeign> collect = loanInfoNewItemFeign.getTermList()
                    .stream().filter(o -> Constants.Y.equals(o.getPayFlag()))
                    .collect(Collectors.toList());
            payFlagList.addAll(collect);
        });

        // 还款处理中
        if (CollectionUtils.isNotEmpty(payFlagList)) {
            for (LoanTermNewItemFeign termNewItemFeign : payFlagList) {
                if (termCollect.contains(termNewItemFeign.getTermId())) {
                    return EnjoyRepayStatusEnum.LOCK.name();
                }
            }
        }

        // 待还
        if (OverDueStatusEnum.N.name().equals(stmtOverDue) || OverDueStatusEnum.U.name().equals(stmtOverDue)) {
            return EnjoyRepayStatusEnum.STILL.name();
        } else if (OverDueStatusEnum.O.name().equals(stmtOverDue)) {
            // 逾期
            return EnjoyRepayStatusEnum.OVERDUE.name();
        }
        return "";
    }

    /**
     * 组装保存接口的提交参数
     *
     * @param req
     * @param orderNoInfoTnqBill   分期信息
     * @param trailRepayAmountList 试算后的
     * @return
     */
    private OfflineReserveRepayReq buildOfflineReserveRepayReq(EnjoyOfflineRepaySaveReq req,
                                                               List<LoanInfoNewItemFeign> orderNoInfoTnqBill,
                                                               List<EnjoyTrailBO> trailRepayAmountList) {
        OfflineReserveRepayReq repayReq = reserveCommonService.buildBase(req.getUid());
        repayReq.setAmount(Integer.parseInt(req.getLeftAmount()));
        repayReq.setRepayAmount(Integer.parseInt(req.getRepayAmount()));
        repayReq.setIsAccountAdjust(ReserveAdjustTypeEnum.NO_ADJUST.name());
        if (grayBillPart(req.getUid())){
            repayReq.setParRepaymentFlag(req.getParRepaymentFlag());
        }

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

    /**
     * 参数校验
     *
     * @param enjoyOfflineRepayQueryReq
     * @param tradeType
     */
    private void checkEnjoyQueryParam(EnjoyOfflineRepayQueryReq enjoyOfflineRepayQueryReq, TradeTypeEnum tradeType) {
        Checker.checkAndThrowException(Objects.isNull(tradeType), "交易类型错误");
        if (TradeTypeEnum.ORDER.equals(tradeType)) {
            if (!ObjectUtils.anyNotNull(enjoyOfflineRepayQueryReq.getCustomerNo(), enjoyOfflineRepayQueryReq.getUid(), enjoyOfflineRepayQueryReq.getOrderNo())) {
                throw new CjjClientException(9999, "客户号、UID、订单号必须选填一项");
            }
            if (StringUtils.isNotBlank(enjoyOfflineRepayQueryReq.getOrderNo())) {
                enjoyCommonService.checkBusinessType(BusinessTypeEnum.ENJOY_PAY, enjoyOfflineRepayQueryReq.getOrderNo(), "当前页面仅支持还享花订单查询");
            }
        } else if (TradeTypeEnum.STMT.equals(tradeType)) {
            // 客户号、UID必须选填一项
            if (!ObjectUtils.anyNotNull(enjoyOfflineRepayQueryReq.getCustomerNo(), enjoyOfflineRepayQueryReq.getUid())) {
                throw new CjjClientException(9999, "客户号、UID必须选填一项");
            }
        }
    }

    /**
     * 检查用户信息
     *
     * @param enjoyOfflineRepayQueryReq
     * @param tradeType
     * @return
     */
    private CustomerInfoRes getCustomerInfo(EnjoyOfflineRepayQueryReq enjoyOfflineRepayQueryReq, TradeTypeEnum tradeType) {
        String uid = enjoyOfflineRepayQueryReq.getUid();
        String customerNo = enjoyOfflineRepayQueryReq.getCustomerNo();
        String mobileNo = enjoyOfflineRepayQueryReq.getPhoneNum();
        if (TradeTypeEnum.ORDER.equals(tradeType) && StringUtils.isNotBlank(enjoyOfflineRepayQueryReq.getOrderNo())) {
            // 1.检验uid和订单号匹配 2. 获取订单号对应的uid
            uid = tnqBillClientProxy.findByUidBill(uid, enjoyOfflineRepayQueryReq.getOrderNo(), RangeType.L).getUid();
        }
        // 获取客户信息
        return enjoyCommonService.getCustomerInfo(uid, customerNo, mobileNo);

    }

    /**
     * 参数校验
     * @param enjoyOfflineRepayTrialReq
     * @param tradeType
     */
    private void checkEnjoyTrailParam(EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq, TradeTypeEnum tradeType) {
        Checker.checkAndThrowException(Objects.isNull(tradeType), "交易类型错误");
        if (TradeTypeEnum.ORDER.equals(tradeType)) {
            Checker.checkAndThrowException(CollectionUtils.isEmpty(enjoyOfflineRepayTrialReq.getOrderInfoList()), "订单不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(enjoyOfflineRepayTrialReq.getDeductTag()), "扣款标识不能为空");
            DeductTagEnum deductTagEnum = EnumUtils.getEnum(DeductTagEnum.class, enjoyOfflineRepayTrialReq.getDeductTag());
            Checker.checkAndThrowException(Objects.isNull(deductTagEnum), "扣款标识类型错误");
        } else if (TradeTypeEnum.STMT.equals(tradeType)) {
            Checker.checkAndThrowException(CollectionUtils.isEmpty(enjoyOfflineRepayTrialReq.getStmtNo()), "账单号不能为空");
        }
    }
}
