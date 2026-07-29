package cn.sunline.cls.own.batch.subledger;

import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.standingbook.common.req.PushSelfStageOrderReq;
import cn.caijiajia.standingbook.common.req.SelfStageOrder;
import cn.caijiajia.standingbook.common.req.SelfStageOrder.SelfStagePlanData;
import cn.caijiajia.standingbook.common.resp.Response;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.migrate.LoanLogExtInfo;
import cn.sunline.cls.base.facility.query.LogInquirer;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsSubLoanLog;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.ledger.*;
import cn.sunline.cls.param.enums.RefundType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 调台账业务处理
 *
 * @author huyc
 */
@Component
public class SubPledgerBusiness implements ItemProcessor<LineItem<SubLedgerRecItem>, SubLedgerRecItem> {
    private final Logger logger = LoggerFactory.getLogger(SubPledgerBusiness.class);

    @Autowired
    private UnifiedParameterFacility parameterFacility;
    @Autowired
    private BatchStatusFacility batchFacility;

    @Autowired
    private StandingBookFeignClient standingBookFeignClient;

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private RClsSubLoanLog rClsSubLoanLog;
    @Autowired
    private ledgerBusinessRepair ledgerBusinessRepair;
    @Autowired
    private LogInquirer logInquirer;


    @Value("${antic.flag:false} ")
    private Boolean anticEnable;

    @Override
    public SubLedgerRecItem process(LineItem<SubLedgerRecItem> line) throws Exception {
        SubLedgerRecItem item = line.getLineObject();
        // 再处理未调用过台账数据

        if (CollectionUtils.isEmpty(item.getUnLedgerList())) {
            return null;
        }
        List<ClsSubLoanLog> unLedgerList = item.getUnLedgerList().stream()
                .sorted(Comparator.comparing(ClsSubLoanLog::getEventId))
                .collect(Collectors.toList());
        PushSelfStageOrderReq push = buildStandingBookReq(unLedgerList);
        executePush(push, unLedgerList,true);
        return null;

    }

    /**
     * 批量推送
     *
     * @param push         推送台账处理
     * @param unLedgerList 未调用台账数据
     */
    private void executePush(PushSelfStageOrderReq push, List<ClsSubLoanLog> unLedgerList,boolean retryFlag) {
        // 调用台账接口
        try {
            logger.debug("==========================台账请求报文{}：", push);
            Response resp = standingBookFeignClient.receiveOrderEvent(push);
            logger.debug("==========================台账返回报文{}：", resp);
            // 根据返回报文，更新台账记录表状态
            if (!anticEnable) {
                if (RespCodeConstants.isSuccess(resp.getCode())) {
                    // 根据返回报文，更新整个列表的台账记录状态
                    for (ClsSubLoanLog unledgerRec : unLedgerList) {
                        unledgerRec.setAdjustStatus("S");
                        rClsSubLoanLog.save(unledgerRec);
                    }
                } else {
                    if(retryFlag){
                        singlePush(push, unLedgerList);
                    }else{
                        for (ClsSubLoanLog unledgerRec : unLedgerList) {
                            unledgerRec.setAdjustStatus("F");
                            rClsSubLoanLog.save(unledgerRec);
                        }
                    }
                }
            } else {
                for (ClsSubLoanLog unledgerRec : unLedgerList) {
                    unledgerRec.setAdjustStatus("S");
                    rClsSubLoanLog.save(unledgerRec);
                }
            }

        } catch (Exception e) {
            if(retryFlag){
                singlePush(push, unLedgerList);
            }else{
                for (ClsSubLoanLog unledgerRec : unLedgerList) {
                    unledgerRec.setAdjustStatus("F");
                    rClsSubLoanLog.save(unledgerRec);
                }
                logger.error("批量执行步骤将此类异常catch住，不抛出异常，日志打印异常原因，批量程序继续往下执行,{}", e.getMessage());
            }
        }
    }

    /**
     * 单笔推送台账
     *
     * @param push         push
     * @param unLedgerList unLedgerList
     */
    public void singlePush(PushSelfStageOrderReq push, List<ClsSubLoanLog> unLedgerList) {
        List<SelfStageOrder> selfStageOrders = push.getSelfStageOrders();
        if (CollectionUtils.isEmpty(selfStageOrders)) {
            return;
        }
        Map<String, ClsSubLoanLog> clsSubLoanLogMap = unLedgerList.stream()
                .collect(Collectors.toMap(l -> l.getSubBillNo() + l.getEventId(), Function.identity()));
        selfStageOrders.forEach(
                selfStageOrder -> {
                    PushSelfStageOrderReq singlePush = new PushSelfStageOrderReq();
                    singlePush.setRequestSerial(UUID.randomUUID().toString());
                    singlePush.setSelfStageOrders(Lists.newArrayList(selfStageOrder));
                    ClsSubLoanLog clsSubLoanLog = clsSubLoanLogMap.get(selfStageOrder.getOrderNo() + selfStageOrder.getEventId());
                    ExceptionUtils.checkNotNull(clsSubLoanLog, "clsSubLoanLog is null");
                    executePush(singlePush,Lists.newArrayList(clsSubLoanLog),false);
                }
        );

    }

    /**
     * 构造台账请求报文
     *
     * @param unLedgerList 未调台账记录
     * @return StandingBookReq
     */
    private PushSelfStageOrderReq buildStandingBookReq(List<ClsSubLoanLog> unLedgerList) {
        List<SelfStageOrder> selfStageOrders = unLedgerList.stream()
                .map(this::buildSelfStageOrder)
                .collect(Collectors.toList());
        PushSelfStageOrderReq push = new PushSelfStageOrderReq();
        StandingBookReq req = doRec(selfStageOrders);
        push.setRequestSerial(req.getRequestSerial());
        push.setSelfStageOrders(req.getSelfStageOrders());
        return push;
    }

//    /**
//     * 处理失败的台账数据
//     *
//     * @param failLoanList 失败记录
//     */
//    private void pushFaileRecord(List<ClsSubLoanLog> failLoanList) {
//        if (CollectionUtils.isNotEmpty(failLoanList)) {
//
//            for (ClsSubLoanLog failledgerLog : failLoanList) {
//                // 获取该条数据记录，重新赋值请求id
//                // 调台账接口
//                List<SelfStageOrder> selfStageOrders = new ArrayList<>();
//                SelfStageOrder selfStageOrder = new SelfStageOrder();
//                AdjustType adjustType = AdjustType.valueOf(failledgerLog.getAdjustType());// 订单调整类型
//                selfStageOrders = buildSelfStageOrder(selfStageOrders);
//                StandingBookReq req = doRec(selfStageOrders);
//                PushSelfStageOrderReq push = new PushSelfStageOrderReq();
//                push.setRequestSerial(req.getRequestSerial());
//                push.setSelfStageOrders(req.getSelfStageOrders());
//                try {
//                    logger.debug("==========================单笔台账请求报文{}：", push);
//                    Response resp = standingBookFeignClient.receiveOrderEvent(push);
//                    logger.debug("==========================单笔台账返回报文{}：", resp);
//                    // 根据返回报文，更新台账记录表状态
//                    if (!anticEnable) {
//                        if (RespCodeConstants.isSuccess(resp.getCode())) {
//                            failledgerLog.setAdjustStatus("S");
//                        } else {
//                            failledgerLog.setAdjustStatus("F");
//                        }
//                    } else {
//                        failledgerLog.setAdjustStatus("S");
//                    }
//
//                    rClsSubLoanLog.save(failledgerLog);
//                } catch (Exception e) {
//                    failledgerLog.setAdjustStatus("F");
//                    rClsSubLoanLog.save(failledgerLog);
//                    logger.error("调用 台账接口请求失败,批量执行步骤将此类异常catch住，不抛出异常，日志打印异常原因，批量程序继续往下执行,e{}", e.getMessage());
//                }
//
//            }
//        }
//    }

    /**
     * 构建SelfStageOrder
     *
     * @param log               子log
     * @param loanLog           主log
     * @param selfStagePlanData 分期信息
     * @param extraContent      借据扩展信息
     * @return SelfStageOrder
     */
    private SelfStageOrder buildSelfStageOrder(ClsSubLoanLog log,
                                               ClsLoanLog loanLog, List<SelfStagePlanData> selfStagePlanData,
                                               JSONObject extraContent) {
        SelfStageOrder selfStageOrder = new SelfStageOrder();
        selfStageOrder.setEventId(Integer.valueOf(log.getEventId()));// 订单变动流水号
        selfStageOrder.setAdjustType(log.getAdjustType());
        selfStageOrder.setOrderNo(log.getSubBillNo());
        selfStageOrder.setUid(log.getUid());
        if (CollectionUtils.isNotEmpty(selfStagePlanData)) {
            int pri = selfStagePlanData.stream()
                    .mapToInt(SelfStagePlanData::getOriginPrincipal).sum();
            selfStageOrder.setPrincipal(pri);
        }
        selfStageOrder.setBizType(loanLog.getBizType());
        selfStageOrder.setBank(log.getBank());
        selfStageOrder.setProduct(loanLog.getProductCd());
        selfStageOrder.setTotalStage(loanLog.getInitTerm());
        selfStageOrder.setOrderFeeRate(loanLog.getIntRate());
        selfStageOrder.setLendDate(loanLog.getLendingDate());
        if(Objects.nonNull(loanLog.getPreLoanStatus())){
            selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(loanLog.getPreLoanStatus(), null));
        }
        selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(loanLog.getPostLoanStatus(), null));
        selfStageOrder.setPreOverdueStatus(loanLog.getPreOverdueStatus());
        selfStageOrder.setPostOverdueStatus(loanLog.getPostOverdueStatus());
        selfStageOrder.setPreCutDayExceedStatus(loanLog.getPreCutdayExceedStatus());
        selfStageOrder.setPostCutDayExceedStatus(loanLog.getPostCutdayExceedStatus());
        selfStageOrder.setOccurrTime(ObjectUtils.defaultIfNull(log.getTransDate(), log.getCreatedAt()));
        selfStageOrder.setStagePlans(selfStagePlanData);
        selfStageOrder.setExtraContent(extraContent);
        return selfStageOrder;
    }

    // 获取还款状态
    private String getRepayStatus(String loanStatus, Date graceDate) {
        switch (loanStatus) {
            case "N":
            case "U":
            case "W":
            case "I":
            case "X":
                return "LENDING";
            case "T":
                return "EXCEED";
            case "S":
            case "C":
            case "A":
                return "PAY_OFF";
            case "R":
                return "LEND_FAIL";
            case "E":
                return "SOLD";
            case "O":
                if (null != graceDate) {
                    if (!(batchFacility.getSystemStatus().getBizDate().after(graceDate))) {
                        return "LENDING";
                    } else {
                        return "EXCEED";
                    }
                } else {
                    return "EXCEED";
                }
        }
        return null;
    }


    /**
     * 构建分期信息
     *
     * @param subTermLog     子分期日志
     * @param subTermExtLogs 子分期扩展日志
     * @param clsTermLogMap  父级分期日志
     * @return 分期 信息
     */
    private SelfStagePlanData buildSelfPlan(ClsSubTermLog subTermLog,
                                            Map<Integer, ClsSubTermExtLog> subTermExtLogs,
                                            Map<Integer, ClsTermLog> clsTermLogMap) {
        ClsTermLog termLog = clsTermLogMap.get(subTermLog.getTermNo());
        ExceptionUtils.checkArgument(termLog != null, "termLog is null");
        SelfStagePlanData selfStagePlanData = new SelfStagePlanData();
        selfStagePlanData.setSelfStagePlanNo(subTermLog.getTermId());// 分期号
        selfStagePlanData.setStage(subTermLog.getTermNo());// 期数
        selfStagePlanData.setAdjustType(subTermLog.getAdjustType());// 调整类型
        selfStagePlanData.setRepaymentDate(termLog.getPmtDueDate());// 原始还款日期
        selfStagePlanData.setPrePrincipal(subTermLog.getPreSchdTotalPrin());
        selfStagePlanData.setAdjustPrincipal(adjustValue(subTermLog.getPreSchdTotalPrin(), subTermLog.getPostSchdTotalPrin()));
        selfStagePlanData.setPostPrincipal(subTermLog.getPostSchdTotalPrin());
        selfStagePlanData.setPreLeftPrincipal(subTermLog.getPreUnpaidPrin());
        selfStagePlanData.setAdjustLeftPrincipal(adjustValue(subTermLog.getPreUnpaidPrin(), subTermLog.getPostUnpaidPrin()));
        selfStagePlanData.setPostLeftPrincipal(subTermLog.getPostUnpaidPrin());
        selfStagePlanData.setPreFee(subTermLog.getPreSchdTotalInt());
        selfStagePlanData.setAdjustFee(adjustValue(subTermLog.getPreSchdTotalInt(), subTermLog.getPostSchdTotalInt()));
        selfStagePlanData.setPostFee(subTermLog.getPostSchdTotalInt());
        selfStagePlanData.setPreLeftFee(subTermLog.getPreUnpaidInt());
        selfStagePlanData.setAdjustLeftFee(adjustValue(subTermLog.getPreUnpaidInt(), subTermLog.getPostUnpaidInt()));
        selfStagePlanData.setPostLeftFee(subTermLog.getPostUnpaidInt());
        selfStagePlanData.setPreWarrantyFee(subTermLog.getPreSchdTotalGuarFee());
        selfStagePlanData.setAdjustWarrantyFee(adjustValue(subTermLog.getPreSchdTotalGuarFee(), subTermLog.getPostSchdTotalGuarFee()));
        selfStagePlanData.setPostWarrantyFee(subTermLog.getPostSchdTotalGuarFee());
        selfStagePlanData.setPreLeftWarrantyFee(subTermLog.getPreUnpaidGuarFee());
        selfStagePlanData.setAdjustLeftWarrantyFee(adjustValue(subTermLog.getPreUnpaidGuarFee(), subTermLog.getPostUnpaidGuarFee()));
        selfStagePlanData.setPostLeftWarrantyFee(subTermLog.getPostUnpaidGuarFee());
        selfStagePlanData.setPreInterest(subTermLog.getPreSchdTotalPen());
        selfStagePlanData.setAdjustInterest(adjustValue(subTermLog.getPreSchdTotalPen(), subTermLog.getPostSchdTotalPen()));
        selfStagePlanData.setPostInterest(subTermLog.getPostSchdTotalPen());
        selfStagePlanData.setPreLeftInterest(subTermLog.getPreUnpaidPen());
        selfStagePlanData.setAdjustLeftInterest(adjustValue(subTermLog.getPreUnpaidPen(), subTermLog.getPostUnpaidPen()));
        selfStagePlanData.setPostLeftInterest(subTermLog.getPostUnpaidPen());
        selfStagePlanData.setPrePrepaymentFee(subTermLog.getPreSchdTotalPreFee());
        selfStagePlanData.setAdjustPrepaymentFee(adjustValue(subTermLog.getPreSchdTotalPreFee(), subTermLog.getPostSchdTotalPreFee()));
        selfStagePlanData.setPostPrepaymentFee(subTermLog.getPostSchdTotalPreFee());
        selfStagePlanData.setPreLeftPrepaymentFee(subTermLog.getPreUnpaidPreFee());
        selfStagePlanData.setAdjustLeftPrepaymentFee(adjustValue(subTermLog.getPreUnpaidPreFee(), subTermLog.getPostUnpaidPreFee()));
        selfStagePlanData.setPostLeftPrepaymentFee(subTermLog.getPostUnpaidPreFee());
        if (AdjustType.REPAY_REVERSE.name().equals(subTermLog.getAdjustType())) {
            selfStagePlanData.setAdjustCouponFeeReverse(adjustValue(subTermLog.getPreCoupInt(), subTermLog.getPostCoupInt()));
            selfStagePlanData.setAdjustCouponWarrantyFeeReverse(adjustValue(subTermLog.getPreCoupGuarFee(), subTermLog.getPostCoupGuarFee()));
        }
        if(termLog.getPreTermStatus() != null){
            selfStagePlanData.setPreRepaymentStatus(this.getRepayStatus(termLog.getPreTermStatus().toString(), termLog.getGraceDate()));// 原始分期还款状态
        }
        selfStagePlanData.setPostRepaymentStatus(this.getRepayStatus(termLog.getPostTermStatus().toString(), termLog.getGraceDate()));// 当前分期还款状态
        selfStagePlanData.setPreOverdueStatus(termLog.getPreOverdueStatus());// 原始分期逾期状态
        selfStagePlanData.setPostOverdueStatus(termLog.getPostOverdueStatus());// 当前分期逾期状态);
        // ~ 联合贷无退货
//		selfStagePlanData.setRefundPrincipal();
//		selfStagePlanData.setRefundFee();
//		selfStagePlanData.setRefundWarrantyFee();
//		selfStagePlanData.setRefundInterest();
//		selfStagePlanData.setRefundLateFee();
//		selfStagePlanData.setOverPaymentPrincipal();
        // 设置返现金额
        setRebateAmt(selfStagePlanData, subTermExtLogs.get(subTermLog.getTermNo()));
        setCoupAmt(selfStagePlanData, subTermLog);

        selfStagePlanData.setOriginPrincipal(subTermLog.getPostOrigSchdPrin());
        selfStagePlanData.setOriginFee(subTermLog.getPostOrigSchdInt());
        selfStagePlanData.setOriginWarrantyFee(subTermLog.getPostOrigSchdGuarFee());
        selfStagePlanData.setOriginInterest(subTermLog.getPostOrigSchdPen());
        selfStagePlanData.setOriginPrepaymentFee(subTermLog.getPostOrigSchdPreFee());
        selfStagePlanData.setExtraContent(buildPlanExt(subTermLog, AdjustType.valueOf(subTermLog.getAdjustType()), termLog));
        return selfStagePlanData;
    }

    /**
     * 设置返现相关
     *
     * @param data
     * @param term
     */
    private void setClsTermExtLog(SelfStagePlanData data, ClsSubTermLog term, Map<String, ClsTermExtLog> clsTermExtLogMap) {
        Optional<ClsTermExtLog> termExtLogOptional = MapUtil.getOptional(term.getTermId() + term.getLogUnionId(), clsTermExtLogMap);
        termExtLogOptional.ifPresent(clsTermExtLog -> {
            data.setOrigSchdGuarFeeIn(clsTermExtLog.getOrigSchdGuarFeeIn());
            data.setOrigSchdGuarFeeOut(clsTermExtLog.getOrigSchdGuarFeeOut());
            data.setPreSchdTotalGuarFeeIn(clsTermExtLog.getPreSchdTotalGuarFeeIn());
            data.setPostSchdTotalGuarFeeIn(clsTermExtLog.getPostSchdTotalGuarFeeIn());
            data.setSchdTotalGuarFeeInAdj(MathUtil.subtract(clsTermExtLog.getPostSchdTotalGuarFeeIn(), clsTermExtLog.getPreSchdTotalGuarFeeIn()));
            data.setPreSchdTotalGuarFeeOut(clsTermExtLog.getPreSchdTotalGuarFeeOut());
            data.setPostSchdTotalGuarFeeOut(clsTermExtLog.getPostSchdTotalGuarFeeOut());
            data.setSchdTotalGuarFeeOutAdj(MathUtil.subtract(clsTermExtLog.getPostSchdTotalGuarFeeOut(), clsTermExtLog.getPreSchdTotalGuarFeeOut()));
            data.setPreCoupGuarFeeIn(clsTermExtLog.getPreCoupGuarFeeIn());
            data.setPostCoupGuarFeeIn(clsTermExtLog.getPostCoupGuarFeeIn());
            data.setCoupGuarFeeInAdj(MathUtil.subtract(clsTermExtLog.getPostCoupGuarFeeIn(), clsTermExtLog.getPreCoupGuarFeeIn()));
            data.setPreCoupGuarFeeOut(clsTermExtLog.getPreCoupGuarFeeOut());
            data.setPostCoupGuarFeeOut(clsTermExtLog.getPostCoupGuarFeeOut());
            data.setCoupGuarFeeOutAdj(MathUtil.subtract(clsTermExtLog.getPostCoupGuarFeeOut(), clsTermExtLog.getPreCoupGuarFeeOut()));
            data.setPreUnpaidGuarFeeIn(clsTermExtLog.getPreUnpaidGuarFeeIn());
            data.setPostUnpaidGuarFeeIn(clsTermExtLog.getPostUnpaidGuarFeeIn());
            data.setUnpaidGuarFeeInAdj(MathUtil.subtract(clsTermExtLog.getPostUnpaidGuarFeeIn(), clsTermExtLog.getPreUnpaidGuarFeeIn()));
            data.setPreUnpaidGuarFeeOut(clsTermExtLog.getPreUnpaidGuarFeeOut());
            data.setPostUnpaidGuarFeeOut(clsTermExtLog.getPostUnpaidGuarFeeOut());
            data.setUnpaidGuarFeeOutAdj(MathUtil.subtract(clsTermExtLog.getPostUnpaidGuarFeeOut(), clsTermExtLog.getPreUnpaidGuarFeeOut()));
        });
    }

    /**
     * 设置优惠券相关前值后值
     *
     * @param data 目标只
     * @param term 分期日志
     */
    private void setCoupAmt(SelfStagePlanData data, ClsSubTermLog term) {
        data.setPreCouponPrincipal(term.getPreCoupPrin());
        data.setPostCouponPrincipal(term.getPostCoupPrin());
        data.setPreCouponFee(term.getPreCoupInt());
        data.setPostCouponFee(term.getPostCoupInt());
        data.setPreCouponWarrantyFee(term.getPreCoupGuarFee());
        data.setPostCouponWarrantyFee(term.getPostCoupGuarFee());
        data.setPreCouponInterest(term.getPreCoupPen());
        data.setPostCouponInterest(term.getPostCoupPen());
        data.setPreCouponPrepaymentFee(term.getPreCoupPreFee());
        data.setPostCouponPrepaymentFee(term.getPostCoupPreFee());
        data.setCouponAdjustPrincipal(term.getCoupPrinAdjust());
        data.setCouponAdjustFee(term.getCoupIntAdjust());
        data.setCouponAdjustWarrantyFee(term.getCoupGuarFeeAdjust());
        data.setCouponAdjustInterest(term.getCoupPenAdjust());
        data.setCouponAdjustPrepaymentFee(term.getCoupPreFeeAdjust());
    }

    /**
     * /**
     * 设置返现金额
     *
     * @param data          分期数据
     * @param subTermExtLog 日志
     */
    private void setRebateAmt(SelfStagePlanData data, ClsSubTermExtLog subTermExtLog) {
        if (Objects.isNull(subTermExtLog)) {
            return;
        }
        data.setPreRebateAmt(subTermExtLog.getPreSchdTotalRebateAmt());
        data.setPostRebateAmt(subTermExtLog.getPostSchdTotalRebateAmt());
        data.setAdjustRebateAmt(adjustValue(subTermExtLog.getPreSchdTotalRebateAmt(), subTermExtLog.getPostSchdTotalRebateAmt()));
        data.setPreRebatedAmt(subTermExtLog.getPreRebatedAmt());
        data.setPostRebatedAmt(subTermExtLog.getPostRebatedAmt());
        data.setAdjustRebatedAmt(adjustValue(subTermExtLog.getPreRebatedAmt(), subTermExtLog.getPostRebatedAmt()));

        data.setPreRebatePrincipal(subTermExtLog.getPreSchdTotalRebatePrin());
        data.setPostRebatePrincipal(subTermExtLog.getPostSchdTotalRebatePrin());
        data.setAdjustRebatePrincipal(adjustValue(subTermExtLog.getPreSchdTotalRebatePrin(), subTermExtLog.getPostSchdTotalRebatePrin()));

        data.setPreRebatedPrincipal(subTermExtLog.getPreRebatedPrin());
        data.setPostRebatedPrincipal(subTermExtLog.getPostRebatedPrin());
        data.setAdjustRebatedPrincipal(adjustValue(subTermExtLog.getPreRebatedPrin(), subTermExtLog.getPostRebatedPrin()));

        data.setPreRebateInterest(subTermExtLog.getPreSchdTotalRebateInt());
        data.setPostRebateInterest(subTermExtLog.getPostSchdTotalRebateInt());
        data.setAdjustRebateInterest(adjustValue(subTermExtLog.getPreSchdTotalRebateInt(), subTermExtLog.getPostSchdTotalRebateInt()));

        data.setPreRebatedInterest(subTermExtLog.getPreRebatedInt());
        data.setPostRebatedInterest(subTermExtLog.getPostRebatedInt());
        data.setAdjustRebatedInterest(adjustValue(subTermExtLog.getPreRebatedInt(), subTermExtLog.getPostRebatedInt()));

        data.setPreRebateWarrantyFee(subTermExtLog.getPreSchdTotalRebateGuarFee());
        data.setPostRebateWarrantyFee(subTermExtLog.getPostSchdTotalRebateGuarFee());
        data.setAdjustRebateWarrantyFee(adjustValue(subTermExtLog.getPreSchdTotalRebateGuarFee(), subTermExtLog.getPostSchdTotalRebateGuarFee()));

        data.setPreRebatedWarrantyFee(subTermExtLog.getPreRebatedGuarFee());
        data.setPostRebatedWarrantyFee(subTermExtLog.getPostRebatedGuarFee());
        data.setAdjustRebatedWarrantyFee(adjustValue(subTermExtLog.getPreRebatedGuarFee(), subTermExtLog.getPostRebatedGuarFee()));

        data.setPreRebatePreFee(subTermExtLog.getPreSchdTotalRebatePreFee());
        data.setPostRebatePreFee(subTermExtLog.getPostSchdTotalRebatePreFee());
        data.setAdjustRebatePreFee(adjustValue(subTermExtLog.getPreSchdTotalRebatePreFee(), subTermExtLog.getPostSchdTotalRebatePreFee()));

        data.setPreRebatedPreFee(subTermExtLog.getPreRebatedPreFee());
        data.setPostRebatedPreFee(subTermExtLog.getPostRebatedPreFee());
        data.setAdjustRebatedPreFee(adjustValue(subTermExtLog.getPreRebatedPreFee(), subTermExtLog.getPostRebatedPreFee()));

    }

    /**
     * 调整值
     *
     * @param pre  前值
     * @param post 后值
     * @return 差值
     */
    private Integer adjustValue(Integer pre, Integer post) {
        return MathUtil.subtract(post, pre);
    }

    /**
     * 分期数据请求报文
     *
     * @param log 分期log
     * @return 分期数据
     */
    public List<SelfStagePlanData> stagePlan(ClsSubLoanLog log) {
        List<ClsSubTermLog> subTermLogs = logInquirer.findSubTermLogsByLogUnionId(log.getLogUnionId());
        Map<Integer, ClsSubTermExtLog> subTermExtLogs = logInquirer.findSubTermExtLogsByLogUnionId(log.getLogUnionId());
        Map<Integer, ClsTermLog> termLogMap = logInquirer.findTermLogByLogUnionId(log.getMainLogUnionId());
        if (CollectionUtils.isEmpty(subTermLogs)) {
            return Lists.newArrayList();
        }
        return subTermLogs.stream()
                .map(clsSubTermLog -> buildSelfPlan(clsSubTermLog, subTermExtLogs, termLogMap))
                .collect(Collectors.toList());

    }

    /**
     * 构建计划扩展信息
     *
     * @param subTerm    子分期
     * @param adjustType 调整类型
     * @param term       主分期
     * @return SelfStagePlanData
     */
    public JSONObject buildPlanExt(ClsSubTermLog subTerm, AdjustType adjustType, ClsTermLog term) {
        ExtraPlanContent cont = new ExtraPlanContent();
        switch (adjustType) {
            case REPAY:
                cont.setAdjustId(subTerm.getAdjustId());
                cont.setAmount(subTerm.getTermRepayAmt() == null ? null : subTerm.getTermRepayAmt().toString());
                break;
            case TAG:
                cont.setAdjustId(subTerm.getAdjustId());
                cont.setTagType(term.getTagType());
                cont.setTagTime(term.getTagTime());
                if (null != term.getTagContent()) {
                    cont.setTagContent(JSONObject.parseObject(term.getTagContent()));
                } else {
                    cont.setTagContent(new JSONObject());
                }
                break;
            case REPAY_REVERSE:
            case ADJUST:
            case ORDER_LEND_REVERSE:
            case REFUND:
                cont.setAdjustId(subTerm.getAdjustId());
                break;
            default:
                break;
        }
        return (JSONObject) JSONObject.toJSON(cont);
    }

    // 订单拓展信息请求报文
    public JSONObject extr(ClsLoanLog loanLog, ClsSubLoanLog subLog, AdjustType adjustType) {
        ExtraContent extraContent = new ExtraContent();
        // 将优惠券id传给台账系统
        String coupInfo = loanLog.getCoupInfo();
        JSONObject copuJson = new JSONObject();
        if (KC.string.isNotBlank(coupInfo)) {
            copuJson = JSONObject.parseObject(coupInfo);
        }
        //JSONObject logExtJson = new JSONObject();
        LoanLogExtInfo logExtJson = new LoanLogExtInfo();
        if (KC.string.isNotBlank(loanLog.getExtInfo())) {
            logExtJson = KC.json.reSerializerNoType(loanLog.getExtInfo(), LoanLogExtInfo.class);
        }
        switch (adjustType) {
            case CREATION:
                extraContent.setAssetId(subLog.getAssetId());// 资金包（创建事件必传）
                extraContent.setLendFundCode(loanLog.getLendFundId());
                extraContent.setOrderCreateTime(loanLog.getOrderCreateTime());// 订单创建时间
                extraContent.setFirstInterestDate(loanLog.getLendingDate());// 首息日
                extraContent.setOverdueStage("M0");// 截止当前逾期阶段
                extraContent.setCoupon(copuJson);
                extraContent.setTransSerial(subLog.getAdjustId());
                if (logExtJson.getInstantDiscountUse() != null) {
                    extraContent.setInstantDiscountUse(logExtJson.getInstantDiscountUse());
                }
                extraContent.setCollaborativeEntity(logExtJson.getCollaborativeEntity());
                extraContent.setReverseGuaranteeEntity(logExtJson.getReverseGuaranteeEntity());
                extraContent.setUnionMasterReverseGuaranteeEntity(logExtJson.getUnionMasterReverseGuaranteeEntity());
                extraContent.setUnionUnionReverseGuaranteeEntity(logExtJson.getUnionUnionReverseGuaranteeEntity());
                break;
            case REFUND_AMOUNT:
                extraContent.setRefundAmount(BigDecimal.valueOf(adjustValue(subLog.getPreSchRefundAmt(),subLog.getPostSchRefundAmt())));
                extraContent.setRefundType(loanLog.getRefundType());
                extraContent.setRefundSerial(subLog.getAdjustId());
                extraContent.setAdjustId(subLog.getAdjustId());
                break;
            case REFUNDED_AMOUNT:
                if (!RefundType.REFUNDED_REBATE.name().equals(loanLog.getRefundType())) {
                    extraContent.setRefundedAmount(BigDecimal.valueOf(adjustValue(subLog.getPreTotRefundAmt(),subLog.getPostTotRefundAmt())));
                }else{
                    Map<Integer, ClsSubTermExtLog> subTermExtLogs = logInquirer.findSubTermExtLogsByLogUnionId(subLog.getLogUnionId());
                    if(MapUtils.isNotEmpty(subTermExtLogs)){
                        int sum = subTermExtLogs.values().stream()
                                .mapToInt(clsSubTermExtLog -> adjustValue(clsSubTermExtLog.getPreRebatedAmt(), clsSubTermExtLog.getPostRebatedAmt()))
                                .sum();
                        extraContent.setRefundedAmount(BigDecimal.valueOf(sum));
                        extraContent.setRebateDetails(getRebateDetails(subLog.getLogUnionId(),subTermExtLogs));
                    }

                }
                extraContent.setRefundChannel(loanLog.getRefundChannel());// 退款成功渠道
                extraContent.setRefundType(loanLog.getRefundType());

                extraContent.setRefundSerial(subLog.getAdjustId());
                extraContent.setAdjustId(subLog.getAdjustId());
                break;
            case REPAY:
                extraContent.setChannel(subLog.getChannel());
                extraContent.setRepayAmount(BigDecimal.valueOf(subLog.getRepayAmount()));
                extraContent.setIncomeSerial(subLog.getInComeserial());
                extraContent.setWorkOrderType(loanLog.getWorkOrderType());
                extraContent.setCoupon(copuJson);
                extraContent.setAdjustId(subLog.getAdjustId());
                if (logExtJson != null && logExtJson.getFinalOrderRepaymentStatus() != null) {
                    extraContent.setFinalOrderRepaymentStatus(this.getRepayStatus(logExtJson.getFinalOrderRepaymentStatus(), null));
                }
                break;
            case REPAY_REVERSE:
                extraContent.setChannel(subLog.getChannel());
                extraContent.setRepayAmount(BigDecimal.valueOf(subLog.getRepayAmount()));
                extraContent.setIncomeSerial(subLog.getInComeserial());
                extraContent.setWorkOrderType(loanLog.getWorkOrderType());
                extraContent.setAdjustId(subLog.getAdjustId());
                extraContent.setCoupon(copuJson);
                break;
            case ORDER_LEND_REVERSE:
                extraContent.setCoupon(copuJson);
                extraContent.setAdjustId(subLog.getAdjustId());
                break;
            case REFUND:
                extraContent.setTransSerial(subLog.getAdjustId());
                if (logExtJson.getMarketingRefundAmt() != null) {
                    extraContent.setInstantDiscountReverse(logExtJson.getMarketingRefundAmt());
                }
                if (StringUtils.isNotBlank(logExtJson.getRefundType())) {
                    ExtraRefundContent refundContent = new ExtraRefundContent();
                    refundContent.setRefundType(logExtJson.getRefundType());
                    extraContent.setRefund(refundContent);
                }
                break;
            case TAG:
            case ADJUST:
                extraContent.setAdjustId(subLog.getAdjustId());
                break;
        }
        extraContent.setLoanType(LoanTypeEnum.JOINT_LOAN_SUB);
        extraContent.setMainOrderNo(loanLog.getBillNo());
        return (JSONObject) JSONObject.toJSON(extraContent);

    }

    // 拼装台账请求报文
    public StandingBookReq doRec(List<SelfStageOrder> selfStageOrders) {
        String requestSerial = UUID.randomUUID().toString();
        StandingBookReq req = new StandingBookReq();
        req.setRequestSerial(requestSerial);
        req.setSelfStageOrders(selfStageOrders);
        return req;
    }

    /**
     * 获取返息详情
     * @param logUnionId 关联id
     * @return 返现明细
     */
    private String getRebateDetails(String logUnionId,Map<Integer, ClsSubTermExtLog> subTermExtLogs) {

        if(MapUtils.isEmpty(subTermExtLogs)){
            return null;
        }
        List<JSONObject> jsonObjects = subTermExtLogs.values().stream().map(clsSubTermExtLog -> {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("termNo", clsSubTermExtLog.getTermNo());
            jsonObject.put("rebateAmt", adjustValue(clsSubTermExtLog.getPreRebatedAmt(), clsSubTermExtLog.getPostRebatedAmt()));
            return jsonObject;
        }).collect(Collectors.toList());
        return JSONObject.toJSONString(jsonObjects);
    }

    /**
     * 构建台账请求报文
     *
     * @param log 子借据日志
     * @return SelfStageOrder
     */
    public SelfStageOrder buildSelfStageOrder(ClsSubLoanLog log) {
        AdjustType adjustType = AdjustType.valueOf(log.getAdjustType());// 订单调整类型
        // ~ 添加订单信息
        ClsLoanLog loanLog = logInquirer.findLoanLogByLogUnionId(log.getMainLogUnionId());
        // ~ 添加分期信息
        List<SelfStagePlanData> selfStagePlanData = stagePlan(log);

        // ~ 添加订单扩展信息
        JSONObject extr = extr(loanLog, log, adjustType);

        return buildSelfStageOrder(log, loanLog, selfStagePlanData, extr);

    }

    /**
     * BigDecimal转Integer
     */
    public Integer bigD2Int(BigDecimal bigDecimal) {
        Integer inte = 0;
        if (null == bigDecimal) {
            return inte;
        }
        return bigDecimal.intValue();
    }

    /**
     * 计算调账调账值
     *
     * @param pre
     * @param post
     */
    public Integer adjustValue(BigDecimal pre, BigDecimal post) {
        Integer preint = bigD2Int(pre);
        Integer postint = bigD2Int(post);
        return postint - preint;
    }

}
