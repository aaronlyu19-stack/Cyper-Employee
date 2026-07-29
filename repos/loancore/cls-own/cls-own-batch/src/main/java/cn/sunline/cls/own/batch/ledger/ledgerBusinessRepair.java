package cn.sunline.cls.own.batch.ledger;

import cn.caijiajia.standingbook.common.req.PushSelfStageOrderReq;
import cn.caijiajia.standingbook.common.req.SelfStageOrder;
import cn.caijiajia.standingbook.common.req.SelfStageOrder.SelfStagePlanData;
import cn.caijiajia.standingbook.common.resp.Response;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.datafix.constants.AdjustStatus;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsTermLog;
import cn.sunline.cls.infrastructure.shared.model.QClsTermLog;
import cn.sunline.cls.param.enums.OverDueStage;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.jpa.impl.JPAQuery;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调台账业务处理
 * 数据修复
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/21
 */
@Component
public class ledgerBusinessRepair {
    private final Logger logger = LoggerFactory.getLogger(ledgerBusinessRepair.class);

    @Autowired
    private BatchStatusFacility batchFacility;
    @Autowired
    private StandingBookFeignClient standingBookFeignClient;
    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private RClsLoanLog rClsLoanLog;
    private QClsTermLog qClsTermLog = QClsTermLog.clsTermLog;
    @Value("${antic.flag:false} ")
    private Boolean anticEnable;

    /**
     * 推送台账数据修复
     *
     * @param repairLedgerList
     */
    public void pushRepairLedger(List<ClsLoanLog> repairLedgerList) {
        if (CollectionUtils.isEmpty(repairLedgerList)) {
            return;
        }
        // 构造台账请求
        List<SelfStageOrder> selfStageOrders = repairLedgerList.stream().map(this::order).collect(Collectors.toList());
        // 调台账接口
        StandingBookReq req = doRec(selfStageOrders);
        PushSelfStageOrderReq push = new PushSelfStageOrderReq();
        push.setRequestSerial(req.getRequestSerial());
        push.setSelfStageOrders(req.getSelfStageOrders());
        try {
            Response resp = standingBookFeignClient.receiveOrderEvent(push);
            // 根据返回报文，更新台账记录表状态
            if (!anticEnable && !RespCodeConstants.isSuccess(resp.getCode())) {
                updateAdjustStatus(repairLedgerList, AdjustStatus.F);
            }
            updateAdjustStatus(repairLedgerList, AdjustStatus.S);
        } catch (Exception e) {
            updateAdjustStatus(repairLedgerList, AdjustStatus.F);
            logger.error("调用台账接口请求数据修复失败,批量执行步骤将此类异常catch住，不抛出异常，日志打印异常原因，批量程序继续往下执行", e);
        }
    }

    /**
     * 更新台账推送状态
     *
     * @param clsLoanLogs
     */
    private void updateAdjustStatus(List<ClsLoanLog> clsLoanLogs, AdjustStatus adjustStatus) {
        for (ClsLoanLog clsLoanLog : clsLoanLogs) {
            clsLoanLog.setAdjustStatus(adjustStatus.name());
            rClsLoanLog.save(clsLoanLog);
        }
    }


    /**
     * 订单信息请求报文
     *
     * @param log
     * @return
     */
    private SelfStageOrder order(ClsLoanLog log) {
        SelfStageOrder selfStageOrder = new SelfStageOrder();
        // 订单变动流水号
        selfStageOrder.setEventId(Integer.valueOf(log.getEventId()));
        // 订单号
        selfStageOrder.setOrderNo(log.getBillNo());
        // 用户ID
        selfStageOrder.setUid(log.getUid());
        // 原始总本金
        selfStageOrder.setPrincipal(bigD2Int(log.getLoanPrin()));
        // 产品业务类型
        selfStageOrder.setBizType(log.getBizType());
        // 资方
        selfStageOrder.setBank(log.getBank());
        // 产品
        selfStageOrder.setProduct(log.getProductCd());
        // 总期数
        selfStageOrder.setTotalStage(log.getInitTerm());
        // 年化利率
        selfStageOrder.setOrderFeeRate(log.getIntRate());
        // 借款日期
        selfStageOrder.setLendDate(log.getLendingDate());
        // 事件发生时间
        selfStageOrder.setOccurrTime(ObjectUtils.defaultIfNull(log.getTransDate(), log.getCreatedAt()));
        // 订单调整类型
        selfStageOrder.setAdjustType(log.getAdjustType().name());
        // 订单还款状态
        selfStageOrder.setPreRepaymentStatus(this.getRepayStatus(log.getPreLoanStatus(), null));
        selfStageOrder.setPostRepaymentStatus(this.getRepayStatus(log.getPostLoanStatus(), null));
        // 订单逾期状态
        selfStageOrder.setPreOverdueStatus(log.getPreOverdueStatus());
        selfStageOrder.setPostOverdueStatus(ObjectUtils.defaultIfNull(log.getPostOverdueStatus(), OverDueStage.M0.name()));
        // 订单日切逾期状态
        selfStageOrder.setPreCutDayExceedStatus(log.getPreCutdayExceedStatus());
        selfStageOrder.setPostCutDayExceedStatus(ObjectUtils.defaultIfNull(log.getPostCutdayExceedStatus(), OverDueStage.M0.name()));
        // 分期明细
        selfStageOrder.setStagePlans(this.stagePlan(log));
        // 扩展参数
        if (StringUtils.isNotBlank(log.getExtInfo())) {
            selfStageOrder.setExtraContent(JSONObject.parseObject(log.getExtInfo()));
        }
        return selfStageOrder;
    }

    /**
     * 分期数据请求报文
     *
     * @param log
     * @return
     */
    private List<SelfStagePlanData> stagePlan(ClsLoanLog log) {
        List<SelfStagePlanData> stagePlans = Lists.newArrayList();
        List<ClsTermLog> clsTermLogs = new JPAQuery<>(em).select(qClsTermLog).from(qClsTermLog)
                .where(qClsTermLog.logUnionId.eq(log.getLogUnionId())).fetch();
        if (CollectionUtils.isNotEmpty(clsTermLogs)) {
            clsTermLogs.forEach(term -> stagePlans.add(getStagePlan(term)));
        }
        return stagePlans;
    }

    /**
     * 转换分期数据
     *
     * @param term
     * @return
     */
    private SelfStagePlanData getStagePlan(ClsTermLog term) {
        SelfStagePlanData data = new SelfStagePlanData();
        // 分期号
        data.setSelfStagePlanNo(term.getTermId());
        // 期数
        data.setStage(term.getTermNo());
        // 调整类型
        data.setAdjustType(term.getAdjustType().name());
        // 还款日期
        data.setRepaymentDate(term.getPmtDueDate());
        // 分期还款状态
        data.setPreRepaymentStatus(this.getRepayStatus(term.getPreTermStatus().toString(), term.getGraceDate()));
        data.setPostRepaymentStatus(this.getRepayStatus(term.getPostTermStatus().toString(), term.getGraceDate()));
        // 分期逾期状态
        data.setPreOverdueStatus(term.getPreOverdueStatus());
        data.setPostOverdueStatus(ObjectUtils.defaultIfNull(term.getPostOverdueStatus(), OverDueStage.M0.name()));
        // 分期本金
        data.setPrePrincipal(bigD2Int(term.getPreSchdTotalPrin()));
        data.setPostPrincipal(bigD2Int(term.getPostSchdTotalPrin()));
        data.setAdjustPrincipal(adjustValue(term.getPreSchdTotalPrin(), term.getPostSchdTotalPrin()));
        data.setPostLeftPrincipal(bigD2Int(term.getPostUnpaidPrin()));
        data.setPreLeftPrincipal(bigD2Int(term.getPreUnpaidPrin()));
        data.setAdjustLeftPrincipal(adjustValue(term.getPreUnpaidPrin(), term.getPostUnpaidPrin()));
        // 分期手续费
        data.setPostFee(bigD2Int(term.getPostSchdTotalInt()));
        data.setPreFee(bigD2Int(term.getPreSchdTotalInt()));
        data.setAdjustFee(adjustValue(term.getPreSchdTotalInt(), term.getPostSchdTotalInt()));
        data.setPreLeftFee(bigD2Int(term.getPreUnpaidInt()));
        data.setPostLeftFee(bigD2Int(term.getPostUnpaidInt()));
        data.setAdjustLeftFee(adjustValue(term.getPreUnpaidInt(), term.getPostUnpaidInt()));
        // 分期担保费
        data.setPostWarrantyFee(bigD2Int(term.getPostSchdTotalGuarFee()));
        data.setPreWarrantyFee(bigD2Int(term.getPreSchdTotalGuarFee()));
        data.setAdjustWarrantyFee(adjustValue(term.getPreSchdTotalGuarFee(), term.getPostSchdTotalGuarFee()));
        data.setPreLeftWarrantyFee(bigD2Int(term.getPreUnpaidGuarFee()));
        data.setPostLeftWarrantyFee(bigD2Int(term.getPostUnpaidGuarFee()));
        data.setAdjustLeftWarrantyFee(adjustValue(term.getPreUnpaidGuarFee(), term.getPostUnpaidGuarFee()));
        // 分期复利
        data.setPreCompoundInterest(bigD2Int(term.getPreSchdTotalComp()));
        data.setPostCompoundInterest(bigD2Int(term.getPostSchdTotalComp()));
        data.setAdjustCompoundInterest(adjustValue(term.getPreSchdTotalComp(), term.getPostSchdTotalComp()));
        data.setPreLeftCompoundInterest(bigD2Int(term.getPreUnpaidComp()));
        data.setPostLeftCompoundInterest(bigD2Int(term.getPostUnpaidComp()));
        data.setAdjustLeftCompoundInterest(adjustValue(term.getPreUnpaidComp(), term.getPostUnpaidComp()));
        // 分期罚息
        data.setPreInterest(bigD2Int(term.getPreSchdTotalPen()));
        data.setPostInterest(bigD2Int(term.getPostSchdTotalPen()));
        data.setAdjustInterest(adjustValue(term.getPreSchdTotalPen(), term.getPostSchdTotalPen()));
        data.setPreLeftInterest(bigD2Int(term.getPreUnpaidPen()));
        data.setPostLeftInterest(bigD2Int(term.getPostUnpaidPen()));
        data.setAdjustLeftInterest(adjustValue(term.getPreUnpaidPen(), term.getPostUnpaidPen()));
        // 分期滞纳金
        data.setPreLateFee(bigD2Int(term.getPreSchdTotalLateFee()));
        data.setPostLateFee(bigD2Int(term.getPostSchdTotalLateFee()));
        data.setAdjustLateFee(adjustValue(term.getPreSchdTotalLateFee(), term.getPostSchdTotalLateFee()));
        data.setPreLeftLateFee(bigD2Int(term.getPreUnpaidLateFee()));
        data.setPostLeftLateFee(bigD2Int(term.getPostUnpaidLateFee()));
        data.setAdjustLeftLateFee(adjustValue(term.getPreUnpaidLateFee(), term.getPostUnpaidLateFee()));
        // 分期提前结清手续费
        data.setPrePrepaymentFee(bigD2Int(term.getPreSchdTotalPreFee()));
        data.setPostPrepaymentFee(bigD2Int(term.getPostSchdTotalPreFee()));
        data.setAdjustPrepaymentFee(adjustValue(term.getPreSchdTotalPreFee(), term.getPostSchdTotalPreFee()));
        data.setPreLeftPrepaymentFee(bigD2Int(term.getPreUnpaidPreFee()));
        data.setPostLeftPrepaymentFee(bigD2Int(term.getPostUnpaidPreFee()));
        data.setAdjustLeftPrepaymentFee(adjustValue(term.getPreUnpaidPreFee(), term.getPostUnpaidPreFee()));
        // 设置分期优惠金额
        setCoupAmt(term, data);
        // 设置分期退货金额
        setRefundAmt(term, data);
        // 设置分期返现金额
        setRebateAmt(data, term);
        return data;
    }

    /**
     * 设置分期优惠金额
     *
     * @param term
     * @param data
     */
    private void setCoupAmt(ClsTermLog term, SelfStagePlanData data) {
        // 优惠券抵用手续费金额
        data.setCouponAdjustFee(bigD2Int(term.getCoupIntAdjust()));
        // 优惠券抵用担保费金额
        data.setCouponAdjustWarrantyFee(bigD2Int(term.getCoupGuarFeeAdjust()));
        // 优惠券抵用手续费冲销
        data.setAdjustCouponFeeReverse(bigD2Int(term.getAdjustCouponFeeReverse()));
        // 优惠券抵用担保费冲销
        data.setAdjustCouponWarrantyFeeReverse(bigD2Int(term.getAdjustCouponWarrantyFeeReverse()));
    }

    /**
     * 设置分期退货金额
     *
     * @param term
     * @param data
     */
    private void setRefundAmt(ClsTermLog term, SelfStagePlanData data) {
        // 分期退货本金金额
        data.setRefundPrincipal(bigD2Int(term.getRefundPrinAdjust()));
        // 分期退货手续费金额
        data.setRefundFee(bigD2Int(term.getRefundIntAdjust()));
        // 分期退货担保费金额
        data.setRefundWarrantyFee(bigD2Int(term.getRefundGuarFeeAdjust()));
        // 退货溢缴款
        data.setOverPaymentPrincipal(bigD2Int(term.getRefundDepBalAdjust()));
        // 分期退货罚息金额
        data.setRefundInterest(bigD2Int(term.getRefundPenAdjust()));
        // 分期退货滞纳金金额
        data.setRefundLateFee(bigD2Int(term.getRefundLateFeeAdjust()));
    }

    /**
     * 设置分期返现金额
     *
     * @param data
     * @param term
     */
    private void setRebateAmt(SelfStagePlanData data, ClsTermLog term) {
        // 返现总金额
        data.setPreRebateAmt(term.getPreSchdTotalRebateAmt());
        data.setPostRebateAmt(term.getPostSchdTotalRebateAmt());
        data.setAdjustRebateAmt(term.getSchdTotalRebateAmtAdj());
        data.setPreRebatedAmt(term.getPreRebatedAmt());
        data.setPostRebatedAmt(term.getPostRebatedAmt());
        data.setAdjustRebatedAmt(term.getRebatedAmtAdj());
        // 返现本金
        data.setPreRebatePrincipal(term.getPreSchdTotalRebatePrin());
        data.setPostRebatePrincipal(term.getPostSchdTotalRebatePrin());
        data.setAdjustRebatePrincipal(term.getSchdTotalRebatePrinAdj());
        data.setPreRebatedPrincipal(term.getPreRebatedPrin());
        data.setPostRebatedPrincipal(term.getPostRebatedPrin());
        data.setAdjustRebatedPrincipal(term.getRebatedPrinAdj());
        // 返现利息
        data.setPreRebateInterest(term.getPreSchdTotalRebateInt());
        data.setPostRebateInterest(term.getPostSchdTotalRebateInt());
        data.setAdjustRebateInterest(term.getSchdTotalRebateIntAdj());
        data.setPreRebatedInterest(term.getPreRebatedInt());
        data.setPostRebatedInterest(term.getPostRebatedInt());
        data.setAdjustRebatedInterest(term.getRebatedIntAdj());
        // 返现担保费
        data.setPreRebateWarrantyFee(term.getPreSchdTotalRebateGuarFee());
        data.setPostRebateWarrantyFee(term.getPostSchdTotalRebateGuarFee());
        data.setAdjustRebateWarrantyFee(term.getSchdTotalRebateGuarFeeAdj());
        data.setPreRebatedWarrantyFee(term.getPreRebatedGuarFee());
        data.setPostRebatedWarrantyFee(term.getPostRebatedGuarFee());
        data.setAdjustRebatedWarrantyFee(term.getRebatedGuarFeeAdj());
        // 返现提前结清手续费
        data.setPreRebatePreFee(term.getPreSchdTotalRebatePreFee());
        data.setPostRebatePreFee(term.getPostSchdTotalRebatePreFee());
        data.setAdjustRebatePreFee(term.getSchdTotalRebatePreFeeAdj());
        data.setPreRebatedPreFee(term.getPreRebatedPreFee());
        data.setPostRebatedPreFee(term.getPostRebatedPreFee());
        data.setAdjustRebatedPreFee(term.getRebatedPreFeeAdj());
    }

    /**
     * 拼装台账请求报文
     *
     * @param selfStageOrders
     * @return
     */
    public StandingBookReq doRec(List<SelfStageOrder> selfStageOrders) {
        String requestSerial = UUID.randomUUID().toString();
        StandingBookReq req = new StandingBookReq();
        req.setRequestSerial(requestSerial);
        req.setSelfStageOrders(selfStageOrders);
        return req;
    }

    /**
     * 获取还款状态
     *
     * @param loanStatus
     * @param graceDate
     * @return
     */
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
            default:
                return null;
        }
    }

    /**
     * BigDecimal转Integer
     */
    public Integer bigD2Int(BigDecimal bigDecimal) {
        if (null == bigDecimal) {
            return 0;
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
        return bigD2Int(post) - bigD2Int(pre);
    }

}
