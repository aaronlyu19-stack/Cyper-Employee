package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.bean.LoanLogSpecFiled;
import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.constant.Constants;
import cn.caijiajia.loancore.common.type.AdjustStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.dal.dao.ILedgerSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 客户账流水管理器
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/29
 */
@Slf4j
@Component
public class LedgerManager {

    /**
     * 扣款入账类事件
     */
    private static final List<LoanEventEnum> REPAY_INCOME_EVENT_LIST = Lists.newArrayList(LoanEventEnum.REPAY, LoanEventEnum.DEDUCT, LoanEventEnum.REPAY_COMPENSATE, LoanEventEnum.BUYBACK);

    @Autowired
    private DaoFactory daoFactory;

    private static final String COMMA = ",";

    /**
     * 根变更前后借据、分期对象生成基础变更流水对象，使用于抛息、结转等事件
     *
     * @param loanEventEnum  loanEventEnum
     * @param preLoanDO      preLoanDO
     * @param preTermDOList  preTermDOList
     * @param ledgerSeqDO    ledgerSeqDO
     * @param postLoanDO     postLoanDO
     * @param postTermDOList postTermDOList
     * @return LoanLogDO
     */
    public Pair<LoanLogDO, List<TermLogDO>> getChangeLogPair(String bizSerial,
                                                             LoanEventEnum loanEventEnum,
                                                             LoanDO preLoanDO,
                                                             List<TermDO> preTermDOList,
                                                             LedgerSeqDO ledgerSeqDO,
                                                             LoanDO postLoanDO,
                                                             List<TermDO> postTermDOList) {
        // 本次变更分期期数
        List<Integer> termNos = postTermDOList.stream().map(TermDO::getTermNo).collect(Collectors.toList());
        LoanLogDO loanLogDO = generateLoanLog(bizSerial, loanEventEnum, preLoanDO, postLoanDO, ledgerSeqDO, termNos, LocalDate.now());
        Map<String, TermDO> preTermDOMap = preTermDOList.stream().collect(Collectors.toMap(TermDO::getTermId, termDO -> termDO));
        List<TermLogDO> termLogDOS = postTermDOList.stream().map(postTerm -> {
            TermDO preTermDO = preTermDOMap.get(postTerm.getTermId());
            return generateTermLog(loanLogDO, preTermDO, postTerm, null, null, null);
        }).collect(Collectors.toList());
        return Pair.of(loanLogDO, termLogDOS);
    }

    /**
     * 获取下一次流水变更事件序列
     *
     * @param uid    uid
     * @param billNo billNo
     * @return eventId自动加一
     */
    public LedgerSeqDO getNextLedgerSeq(String uid, String billNo) {
        LedgerSeqDO ledgerSeq = getCurrentLedgerSeq(uid, billNo);
        if (ledgerSeq == null) {
            return new LedgerSeqDO()
                    .setUid(uid)
                    .setBillNo(billNo)
                    .setEventId(Constants.DEFAULT_EVENT_ID);
        }
        plusEventId(ledgerSeq);
        return ledgerSeq;
    }

    public LedgerSeqDO getCurrentLedgerSeq(String uid, String billNo) {
        final ILedgerSeqDao ledgerSeqDao = daoFactory.getDao(ILedgerSeqDao.class);
        List<LedgerSeqDO> ledgerSeqDOS = ledgerSeqDao.findLedgerSeq(uid, Lists.newArrayList(billNo));
        return CollectionUtils.isNotEmpty(ledgerSeqDOS) ? ledgerSeqDOS.get(0) : null;
    }

    public List<LedgerSeqDO> getCurrentLedgerSeq(String uid, List<String> billNos) {
        final ILedgerSeqDao ledgerSeqDao = daoFactory.getDao(ILedgerSeqDao.class);
        return ledgerSeqDao.findLedgerSeq(uid, billNos);
    }

    /**
     * 添加子序列信息
     *
     * @param subLoanDOS          子借据信息
     * @param loan                借据信息
     * @param currentLedgerSeqMap 当前序列信息
     */
    public void addSubLedgerSeq(List<SubLoanDO> subLoanDOS, LoanDO loan,
                                Map<String, LedgerSeqDO> currentLedgerSeqMap) {
        List<String> subBillNos = subLoanDOS.stream().map(SubLoanDO::getSubBillNo).collect(Collectors.toList());
        Map<String, LedgerSeqDO> subLedgerSeqMap = this.getCurrentLedgerSeqMap(loan.getUid(), subBillNos);
        subBillNos.forEach(
                subBillNo -> {
                    if (MapUtils.isNotEmpty(subLedgerSeqMap) && subLedgerSeqMap.get(subBillNo) != null) {
                        currentLedgerSeqMap.put(subBillNo, subLedgerSeqMap.get(subBillNo));
                        return;
                    }
                    LedgerSeqDO ledgerSeqDO = new LedgerSeqDO();
                    ledgerSeqDO.setBillNo(subBillNo);
                    ledgerSeqDO.setUid(loan.getUid());
                    Integer eventId = currentLedgerSeqMap.get(loan.getBillNo()).getEventId();
                    ledgerSeqDO.setEventId(eventId);
                    currentLedgerSeqMap.put(subBillNo, ledgerSeqDO);
                }
        );
    }

    /**
     * 获取下多个流水变更事件序列
     *
     * @param uid     uid
     * @param billNos billNos
     * @return 序列号
     */
    public Map<String, LedgerSeqDO> getCurrentLedgerSeqMap(String uid, List<String> billNos) {
        List<LedgerSeqDO> ledgerSeqDOS = getCurrentLedgerSeq(uid, billNos);
        if (CollectionUtils.isEmpty(ledgerSeqDOS)) {
            return Maps.newHashMap();
        }
        return ledgerSeqDOS.stream().collect(Collectors.toMap(LedgerSeqDO::getBillNo, val -> val));
    }

    /**
     * eventId加1
     *
     * @param ledgerSeq ledgerSeq
     */
    public static void plusEventId(LedgerSeqDO ledgerSeq) {
        ledgerSeq.setEventId(ledgerSeq.getEventId() + 1);
    }

    /**
     * eventId减1
     *
     * @param ledgerSeq ledgerSeq
     */
    public static void minusEventId(LedgerSeqDO ledgerSeq) {
        ledgerSeq.setEventId(ledgerSeq.getEventId() - 1);
    }

    /**
     * 【私有方法】，只用于生成基础loanLog对象，外部不能直接使用
     */
    private LoanLogDO generateBaseLoanLog(LoanEventEnum loanEventEnum, LoanDO preClsLoan, LoanDO postClsLoan, LedgerSeqDO ledgerSeq, List<Integer> termNos) {
        if (postClsLoan == null) {
            return null;
        }
        LoanLogDO loanLog = new LoanLogDO();
        loanLog.setBillNo(postClsLoan.getBillNo());
        loanLog.setAdjustType(loanEventEnum);
        loanLog.setLogUnionId(SimpleUUIDUtils.generator());
        loanLog.setAdjustStatus(AdjustStatus.F);
        loanLog.setPostOverdueStatus(postClsLoan.getOverDueStage());
        loanLog.setPostLoanStatus(postClsLoan.getLoanStatus());
        loanLog.setPostCutdayExceedStatus(postClsLoan.getCutOverDueStage());
        loanLog.setUid(postClsLoan.getUid());
        loanLog.setLoanPrin(postClsLoan.getLoanPrin());
        loanLog.setBizType(postClsLoan.getBusinessType());
        loanLog.setBank(postClsLoan.getBank());
        loanLog.setProductCd(postClsLoan.getProductCd());
        loanLog.setInitTerm(postClsLoan.getInitTerm());
        loanLog.setLoanTerm(postClsLoan.getLoanTerm());
        loanLog.setIntRate(postClsLoan.getIntRate());
        loanLog.setLendingDate(postClsLoan.getWithdrawDate());
        loanLog.setAssetId(postClsLoan.getAssetId());
        loanLog.setOverdueDays(postClsLoan.getOverdueDays());
        loanLog.setAdjustTerm(StringUtils.join(termNos, ","));
        loanLog.setEventId(ledgerSeq.getEventId());
        // 设置前值
        if (null != preClsLoan) {
            if (LoanEventEnum.ORDER_LEND_REVERSE.equals(loanEventEnum)) {
                loanLog.setCoupInfo(preClsLoan.getCoupInfo());
            }
            loanLog.setPreOverdueStatus(preClsLoan.getOverDueStage());
            loanLog.setPreLoanStatus(preClsLoan.getLoanStatus());
            loanLog.setPreCutdayExceedStatus(preClsLoan.getCutOverDueStage());
        }
        loanLog.setFundCostIntRate(postClsLoan.getFundCostIntRate());
        loanLog.setPaidOutType(postClsLoan.getPaidOutType());
        loanLog.setProductCd(postClsLoan.getProductCd());
        return loanLog;
    }

    /**
     * 【私有方法】，只用于生成基础loanLog对象，外部不能直接使用
     */
//    private SubLoanLogDO generateBaseLoanLog(LoanEventEnum loanEventEnum, SubLoanDO preClsLoan, SubLoanDO postClsLoan, LedgerSeqDO ledgerSeq, List<Integer> termNos) {
//        if (postClsLoan == null) {
//            return null;
//        }
//        SubLoanLogDO loanLog = new SubLoanLogDO();
//        loanLog.setBillNo(postClsLoan.getSubBillNo());
//        loanLog.setAdjustType(loanEventEnum);
//        loanLog.setLogUnionId(SimpleUUIDUtils.generator());
//        loanLog.setAdjustStatus(AdjustStatus.F);
//        loanLog.setPostLoanStatus(postClsLoan.getLoanStatus());
//        loanLog.setUid(postClsLoan.getUid());
//        loanLog.setBank(postClsLoan.getBank());
//        loanLog.setAssetId(postClsLoan.getAssetId());
//        loanLog.setAdjustTerm(StringUtils.join(termNos, ","));
//        loanLog.setEventId(String.valueOf(ledgerSeq.getEventId()));
//        // 设置前值
//        if (null != preClsLoan) {
//            loanLog.setPreLoanStatus(preClsLoan.getLoanStatus());
//        }
//        return loanLog;
//    }

    /**
     * 构建订单变更流水
     *
     * @param loanEventEnum loanEventEnum
     * @param preClsLoan    preClsLoan
     * @param postClsLoan   postClsLoan
     * @param ledgerSeq     ledgerSeq
     * @param clsOrder      clsOrder
     * @param termNos       termNos
     * @return LoanLogDO
     */
    public LoanLogDO generateLoanLog(LoanEventEnum loanEventEnum,
                                     LoanDO preClsLoan, LoanDO postClsLoan,
                                     LedgerSeqDO ledgerSeq, OrderDO clsOrder, List<Integer> termNos) {
        ExceptionUtils.checkNotNull(clsOrder, String.format("不支持的变更事件：%s", loanEventEnum));
        if (postClsLoan == null) {
            return null;
        }
        LoanLogDO loanLog = generateBaseLoanLog(loanEventEnum, preClsLoan, postClsLoan, ledgerSeq, termNos);
        loanLog.setOrderId(clsOrder.getOrderId());
        loanLog.setOrderCreateTime(clsOrder.getDealTime());
        if (clsOrder.getDealTime() != null) {
            loanLog.setTransDate(clsOrder.getDealTime().toLocalDate());
        }
        loanLog.setCoupInfo(clsOrder.getCoupInfo());
        loanLog.setAdjustId(ObjectUtils.defaultIfNull(clsOrder.getExtBizOrderId(), clsOrder.getOrigOrderId()));
        if (REPAY_INCOME_EVENT_LIST.contains(loanEventEnum)) {
            loanLog.setRepayAmount(clsOrder.getDealAmt());
            loanLog.setChannel(clsOrder.getPayChannel());
            loanLog.setInComeserial(clsOrder.getExtBizOrderId());
        }
        return loanLog;
    }

    /**
     * 构建订单变更流水
     *
     * @param adjustId      adjustId
     * @param loanEventEnum loanEventEnum
     * @param preClsLoan    preClsLoan
     * @param postClsLoan   postClsLoan
     * @param ledgerSeq     ledgerSeq
     * @param loanLogDO     loanLogDO
     * @return LoanLogDO
     */
    public LoanLogDO generateLoanLog(String adjustId, LoanEventEnum loanEventEnum,
                                     LoanDO preClsLoan, LoanDO postClsLoan,
                                     LedgerSeqDO ledgerSeq, LoanLogDO loanLogDO) {
        if (postClsLoan == null) {
            return null;
        }
        String adjustTerm = loanLogDO.getAdjustTerm();
        List<Integer> termNoList = Lists.newArrayList();
        if (StringUtils.isNotEmpty(adjustTerm)) {
            termNoList = Arrays.stream(adjustTerm.split(COMMA))
                    .map(Integer::valueOf)
                    .collect(Collectors.toList());
        }
        LoanLogDO loanLog = generateBaseLoanLog(loanEventEnum, preClsLoan, postClsLoan, ledgerSeq, termNoList);
        loanLog.setOrderId(loanLogDO.getOrderId());
        loanLog.setOrderCreateTime(loanLogDO.getOrderCreateTime());
        loanLog.setTransDate(loanLogDO.getTransDate());
        loanLog.setCoupInfo(loanLog.getCoupInfo());
        loanLog.setAdjustId(adjustId);
        loanLog.setRepayAmount(loanLogDO.getRepayAmount());
        loanLog.setChannel(loanLogDO.getChannel());
        loanLog.setInComeserial(loanLogDO.getInComeserial());
        return loanLog;
    }

    /**
     * 构建订单变更流水
     *
     * @param preClsLoan
     * @param postClsLoan
     * @param ledgerSeq
     * @param clsOrder
     * @param loanEventEnum
     * @param termNos
     * @return
     */
//    public SubLoanLogDO generateLoanLog(LoanEventEnum loanEventEnum, SubLoanDO preClsLoan, SubLoanDO postClsLoan, LedgerSeqDO ledgerSeq, List<Integer> termNos) {
//        if (postClsLoan == null) {
//            return null;
//        }
//        SubLoanLogDO loanLog = generateBaseLoanLog(loanEventEnum, preClsLoan, postClsLoan, ledgerSeq, termNos);
//        loanLog.setAdjustId(ObjectUtils.defaultIfNull(clsOrder.getExtBizOrderId(), clsOrder.getOrigOrderId()));
//        if (REPAY_INCOME_EVENT_LIST.contains(loanEventEnum)) {
//            loanLog.setRepayAmount(clsOrder.getDealAmt());
//            loanLog.setChannel(clsOrder.getPayChannel());
//            loanLog.setInComeserial(clsOrder.getExtBizOrderId());
//        }
//        return loanLog;
//    }

    /**
     * 构建订单变更流水
     *
     * @param bizSerial     业务流水
     * @param loanEventEnum 订单变更事件枚举
     * @param preClsLoan    订单变更前值
     * @param postClsLoan   订单变更后值
     * @param ledgerSeq     账务流水
     * @param termNos       订单变更期数
     * @return 订单变更流水
     */
    public LoanLogDO generateLoanLog(String bizSerial, LoanEventEnum loanEventEnum, LoanDO preClsLoan,
                                     LoanDO postClsLoan, LedgerSeqDO ledgerSeq, List<Integer> termNos,
                                     LocalDate transTime) {
        LoanLogDO loanLog = generateBaseLoanLog(loanEventEnum, preClsLoan, postClsLoan, ledgerSeq, termNos);
        loanLog.setAdjustId(bizSerial);
        loanLog.setTransDate(transTime);
        return loanLog;
    }

    /**
     * 构建订单变更流水
     *
     * @param bizSerial     业务流水
     * @param loanEventEnum 订单变更事件枚举
     * @param preClsLoan    订单变更前值
     * @param postClsLoan   订单变更后值
     * @param ledgerSeq     账务流水
     * @param specFiled     订单变更字段
     * @param termNos       订单变更期数
     * @param transTime     订单变更时间
     * @return 订单变更流水
     */
    public LoanLogDO generateLoanLogWithSpecFiled(String bizSerial,
                                                  LoanEventEnum loanEventEnum,
                                                  LoanDO preClsLoan,
                                                  LoanDO postClsLoan,
                                                  LedgerSeqDO ledgerSeq,
                                                  LoanLogSpecFiled specFiled,
                                                  List<Integer> termNos,
                                                  LocalDateTime transTime) {
        LoanLogDO loanLogDO = generateLoanLog(bizSerial, loanEventEnum, preClsLoan, postClsLoan, ledgerSeq, termNos, transTime == null ? LocalDate.now() : transTime.toLocalDate());
        if (specFiled != null) {
            loanLogDO.setTransDate(DateUtil.toLocalDate(specFiled.getTransDate()));
            loanLogDO.setRefundChannel(specFiled.getRefundChannel());
            loanLogDO.setRefundType(specFiled.getRefundType());
            loanLogDO.setRebateDetails(specFiled.getRebateDetails());
            loanLogDO.setChannel(specFiled.getChannel());
            loanLogDO.setInComeserial(specFiled.getIncomeSerial());
            loanLogDO.setBatchNo(specFiled.getBatchNo());
            loanLogDO.setRepayAmount(IntegerUtil.null2Zero(specFiled.getRepayAmount()));
            // 应退事件
            if (LoanEventEnum.REFUND_AMOUNT.equals(loanEventEnum)) {
                loanLogDO.setRefundedAmount(specFiled.getSchRefundAmt());
            }
            // 实退事件
            if (LoanEventEnum.REFUNDED_AMOUNT.equals(loanEventEnum)) {
                loanLogDO.setRefundedAmount(specFiled.getRefundAmt());
                loanLogDO.setRefundChannel(specFiled.getRefundChannel());
            }
        }
        return loanLogDO;
    }

    /**
     * 重载记录分期日志方法
     *
     * @param loanLog     账务流水
     * @param preClsTerm  前值
     * @param postClsTerm 后值
     * @param filed       日志字段
     * @param preTermExt  前值
     * @param postTermExt 后值
     * @return 账务日志
     */
    public TermLogDO generateTermLog(LoanLogDO loanLog, TermDO preClsTerm, TermDO postClsTerm,
                                     TermLogSpecFiled filed, TermExtDO preTermExt, TermExtDO postTermExt) {
        return generateTermLog(loanLog, preClsTerm, postClsTerm, filed, preTermExt, postTermExt, LocalDateTime.now());
    }

    /**
     * 重载记录分期日志方法
     *
     * @param loanLog     账务流水
     * @param preClsTerm  前值
     * @param postClsTerm 后值
     * @param filed       日志字段
     * @param preTermExt  前值
     * @param postTermExt 后值
     * @param transTime   交易时间
     * @return 账务日志
     */
    public TermLogDO generateTermLog(LoanLogDO loanLog, TermDO preClsTerm, TermDO postClsTerm,
                                     TermLogSpecFiled filed, TermExtDO preTermExt, TermExtDO postTermExt,
                                     LocalDateTime transTime) {
        if (postClsTerm == null) {
            return null;
        }
        final LoanEventEnum adjustType = loanLog.getAdjustType();
        TermLogDO termLog = new TermLogDO();
        termLog.setUid(loanLog.getUid());
        termLog.setAdjustId(loanLog.getAdjustId());
        termLog.setLogUnionId(loanLog.getLogUnionId());
        termLog.setAdjustType(adjustType);
        termLog.setTransTime(transTime == null ? LocalDateTime.now() : transTime);
        termLog.setLogId(SimpleUUIDUtils.generator());

        // 前值赋值
        this.fillTermPre(preClsTerm, preTermExt, termLog);
        // 后值赋值
        this.fillTermPost(postClsTerm, postTermExt, termLog);
        // 调整值赋值
        this.fillTermAdjust(preTermExt, postTermExt, termLog);
        // 特殊交易map赋值
        if (null != filed) {
            if (REPAY_INCOME_EVENT_LIST.contains(adjustType)) {
                termLog.setTermRepayAmt(filed.getAmount());
                termLog.setRepayScene(RepaySceneEnum.safeName(filed.getRepayScene()));
                // 还款渠道赋值
                termLog.setPayChannel(filed.getPayChannel());
            }
            if (LoanEventEnum.TAG.equals(adjustType)) {
                if (filed.getTagType() != null) {
                    termLog.setTagType(filed.getTagType().name());
                }
                if (filed.getTagTime() != null) {
                    termLog.setTagTime(DateUtil.toLocalDateTime(filed.getTagTime()));
                }
                termLog.setTagContent(filed.getTagContent());
            }
        }
        termLog.setPaidOutType(postClsTerm.getPaidOutType());
        return termLog;
    }

    /**
     * 重载记录分期日志方法
     * 增加分期扩展信息
     */
//    public SubTermLogDO generateTermLog(SubLoanLogDO loanLog, SubTermDO preClsTerm, SubTermDO postClsTerm, TermLogSpecFiled filed) {
//        if (postClsTerm == null) {
//            return null;
//        }
//        final LoanEventEnum adjustType = loanLog.getAdjustType();
//        TermLogDO termLog = new TermLogDO();
//        termLog.setUid(loanLog.getUid());
//        termLog.setAdjustId(loanLog.getAdjustId());
//        termLog.setLogUnionId(loanLog.getLogUnionId());
//        termLog.setAdjustType(adjustType);
//        termLog.setTransTime(LocalDateTime.now());
//        termLog.setLogId(SimpleUUIDUtils.generator());
//        // 前值赋值
//        this.fillTermPre(preClsTerm, preTermExt, termLog);
//        // 后值赋值
//        this.fillTermPost(postClsTerm, postTermExt, termLog);
//        // 调整值赋值
//        this.fillTermAdjust(preTermExt, postTermExt, termLog);
//        // 特殊交易map赋值
//        if (null != filed) {
//            if (LoanEventEnum.REPAY.equals(adjustType)) {
//                termLog.setTermRepayAmt(filed.getAmount());
//                termLog.setRepayScene(RepaySceneEnum.safeName(filed.getRepayScene()));
//                // 还款渠道赋值
//                termLog.setPayChannel(filed.getPayChannel());
//            }
//        }
//        return termLog;
//    }
    private void fillTermAdjust(TermExtDO preTermExt, TermExtDO postTermExt, TermLogDO termLog) {
        // 原始应还调整值
        termLog.setOrigSchdCompAdjust(adjustValue(termLog.getPostOrigSchdComp(), termLog.getPreOrigSchdComp()));
        termLog.setOrigSchdGuarFeeAdjust(
                adjustValue(termLog.getPostOrigSchdGuarFee(), termLog.getPreOrigSchdGuarFee()));
        termLog.setOrigSchdIntAdjust(adjustValue(termLog.getPostOrigSchdInt(), termLog.getPreOrigSchdInt()));
        termLog.setOrigSchdLateFeeAdjust(
                adjustValue(termLog.getPostOrigSchdLateFee(), termLog.getPreOrigSchdLateFee()));
        termLog.setOrigSchdPenAdjust(adjustValue(termLog.getPostOrigSchdPen(), termLog.getPreOrigSchdPen()));
        termLog.setOrigSchdPrinAdjust(adjustValue(termLog.getPostOrigSchdPrin(), termLog.getPreOrigSchdPrin()));
        termLog.setOrigSchdPreFeeAdjust(
                adjustValue(termLog.getPostOrigSchdPreFee(), termLog.getPreOrigSchdPreFee()));
        // 应还调整值
        termLog.setSchdTotalCompAdjust(adjustValue(termLog.getPostSchdTotalComp(), termLog.getPreSchdTotalComp()));
        termLog.setSchdTotalGuarFeeAdjust(
                adjustValue(termLog.getPostSchdTotalGuarFee(), termLog.getPreSchdTotalGuarFee()));
        termLog.setSchdTotalIntAdjust(adjustValue(termLog.getPostSchdTotalInt(), termLog.getPreSchdTotalInt()));
        termLog.setSchdTotalLateFeeAdjust(
                adjustValue(termLog.getPostSchdTotalLateFee(), termLog.getPreSchdTotalLateFee()));
        termLog.setSchdTotalPenAdjust(adjustValue(termLog.getPostSchdTotalPen(), termLog.getPreSchdTotalPen()));
        termLog.setSchdTotalPrinAdjust(adjustValue(termLog.getPostSchdTotalPrin(), termLog.getPreSchdTotalPrin()));
        termLog.setSchdTotalPreFeeAdjust(
                adjustValue(termLog.getPostSchdTotalPreFee(), termLog.getPreSchdTotalPreFee()));
        // 已还调整值
        termLog.setPaidCompAdjust(adjustValue(termLog.getPostPaidComp(), termLog.getPrePaidComp()));
        termLog.setPaidGuarFeeAdjust(adjustValue(termLog.getPostPaidGuaranteeFee(), termLog.getPrePaidGuarFee()));
        termLog.setPaidIntAdjust(adjustValue(termLog.getPostPaidInt(), termLog.getPrePaidInt()));
        termLog.setPaidLateFeeAdjust(adjustValue(termLog.getPostPaidLateFee(), termLog.getPrePaidLateFee()));
        termLog.setPaidPenAdjust(adjustValue(termLog.getPostPaidPen(), termLog.getPrePaidPen()));
        termLog.setPaidPrinAdjust(adjustValue(termLog.getPostPaidPrin(), termLog.getPrePaidPrin()));
        termLog.setPaidPreFeeAdjust(adjustValue(termLog.getPostPaidPreFee(), termLog.getPrePaidPreFee()));
        // 未还调整值
        termLog.setUnpaidCompAdjust(adjustValue(termLog.getPostUnpaidComp(), termLog.getPreUnpaidComp()));
        termLog.setUnpaidGuarFeeAdjust(adjustValue(termLog.getPostUnpaidGuarFee(), termLog.getPreUnpaidGuarFee()));
        termLog.setUnpaidIntAdjust(adjustValue(termLog.getPostUnpaidInt(), termLog.getPreUnpaidInt()));
        termLog.setUnpaidLateFeeAdjust(adjustValue(termLog.getPostUnpaidLateFee(), termLog.getPreUnpaidLateFee()));
        termLog.setUnpaidPenAdjust(adjustValue(termLog.getPostUnpaidPen(), termLog.getPreUnpaidPen()));
        termLog.setUnpaidPrinAdjust(adjustValue(termLog.getPostUnpaidPrin(), termLog.getPreUnpaidPrin()));
        termLog.setUnpaidPreFeeAdjust(adjustValue(termLog.getPostUnpaidPreFee(), termLog.getPreUnpaidPreFee()));
        // 优惠调整值
        termLog.setCoupCompAdjust(adjustValue(termLog.getPostCoupComp(), termLog.getPreCoupComp()));
        termLog.setCoupGuarFeeAdjust(adjustValue(termLog.getPostCoupGuarFee(), termLog.getPreCoupGuarFee()));
        termLog.setCoupIntAdjust(adjustValue(termLog.getPostCoupInt(), termLog.getPreCoupInt()));
        termLog.setCoupLateFeeAdjust(adjustValue(termLog.getPostCoupLateFee(), termLog.getPreCoupLateFee()));
        termLog.setCoupPenAdjust(adjustValue(termLog.getPostCoupPen(), termLog.getPreCoupPen()));
        termLog.setCoupPrinAdjust(adjustValue(termLog.getPostCoupPrin(), termLog.getPreCoupPrin()));
        termLog.setCoupPreFeeAdjust(adjustValue(termLog.getPostCoupPreFee(), termLog.getPreCoupPreFee()));
        // 调整调整值
        termLog.setAdjCompAdjust(adjustValue(termLog.getPostAdjComp(), termLog.getPreAdjComp()));
        termLog.setAdjGuarFeeAdjust(adjustValue(termLog.getPostAdjGuarFee(), termLog.getPreAdjGuarFee()));
        termLog.setAdjIntAdjust(adjustValue(termLog.getPostAdjInt(), termLog.getPreAdjInt()));
        termLog.setAdjLateFeeAdjust(adjustValue(termLog.getPostAdjLateFee(), termLog.getPreAdjLateFee()));
        termLog.setAdjPenAdjust(adjustValue(termLog.getPostAdjPen(), termLog.getPreAdjPen()));
        termLog.setAdjPrinAdjust(adjustValue(termLog.getPostAdjPrin(), termLog.getPreAdjPrin()));
        termLog.setAdjPreFeeAdjust(adjustValue(termLog.getPostAdjPreFee(), termLog.getPreAdjPreFee()));
        // 退货调整值
        termLog.setRefundCompAdjust(adjustValue(termLog.getPostRefundComp(), termLog.getPreRefundComp()));
        termLog.setRefundGuarFeeAdjust(adjustValue(termLog.getPostRefundGuarFee(), termLog.getPreRefundGuarFee()));
        termLog.setRefundIntAdjust(adjustValue(termLog.getPostRefundInt(), termLog.getPreRefundInt()));
        termLog.setRefundLateFeeAdjust(adjustValue(termLog.getPostRefundLateFee(), termLog.getPreRefundLateFee()));
        termLog.setRefundPenAdjust(adjustValue(termLog.getPostRefundPen(), termLog.getPreRefundPen()));
        termLog.setRefundPrinAdjust(adjustValue(termLog.getPostRefundPrin(), termLog.getPreRefundPrin()));
        termLog.setRefundPreFeeAdjust(adjustValue(termLog.getPostRefundPreFee(), termLog.getPreRefundPreFee()));
        termLog.setRefundDepBalAdjust(adjustValue(termLog.getPostRefundDepBal(), termLog.getPreRefundDepBal()));

        termLog.setSchdTotalAmtAdjust(adjustValue(termLog.getPostSchdTotalAmt(), termLog.getPreSchdTotalAmt()));
        termLog.setPaidAmtAdjust(adjustValue(termLog.getPostPaidAmt(), termLog.getPrePaidAmt()));
        termLog.setUnpaidAmtAdjust(adjustValue(termLog.getPostUnpaidAmt(), termLog.getPreUnpaidAmt()));

        // 分期扩展参数调整值
        if (preTermExt != null || postTermExt != null) {
            termLog.setSchdTotalRebateAmtAdj(adjustValue(termLog.getPostSchdTotalRebateAmt(), termLog.getPreSchdTotalRebateAmt()));
            termLog.setRebatedAmtAdj(adjustValue(termLog.getPostRebatedAmt(), termLog.getPreRebatedAmt()));
            termLog.setSchdTotalRebatePrinAdj(adjustValue(termLog.getPostSchdTotalRebatePrin(), termLog.getPreSchdTotalRebatePrin()));
            termLog.setRebatedPrinAdj(adjustValue(termLog.getPostRebatedPrin(), termLog.getPreRebatedPrin()));
            termLog.setSchdTotalRebateIntAdj(adjustValue(termLog.getPostSchdTotalRebateInt(), termLog.getPreSchdTotalRebateInt()));
            termLog.setRebatedIntAdj(adjustValue(termLog.getPostRebatedInt(), termLog.getPreRebatedInt()));
            termLog.setSchdTotalRebateGuarFeeAdj(adjustValue(termLog.getPostSchdTotalRebateGuarFee(), termLog.getPreSchdTotalRebateGuarFee()));
            termLog.setRebatedGuarFeeAdj(adjustValue(termLog.getPostRebatedGuarFee(), termLog.getPreRebatedGuarFee()));
            termLog.setSchdTotalRebatePreFeeAdj(adjustValue(termLog.getPostSchdTotalRebatePreFee(), termLog.getPreSchdTotalRebatePreFee()));
            termLog.setRebatedPreFeeAdj(adjustValue(termLog.getPostRebatedPreFee(), termLog.getPreRebatedPreFee()));
        }
    }

    private void fillTermPost(TermDO postClsTerm, TermExtDO postTermExt, TermLogDO termLog) {
        termLog.setTermId(postClsTerm.getTermId());
        termLog.setTermNo(postClsTerm.getTermNo());
        termLog.setBillNo(postClsTerm.getBillNo());
        termLog.setPmtDueDate(postClsTerm.getPmtDueDate());
        termLog.setGraceDate(postClsTerm.getGraceDate());
        termLog.setOverdueDays(postClsTerm.getOverdueDays());
        termLog.setPostDueBal(postClsTerm.getDueBal());
        // 状态类字段
        termLog.setPostTermStatus(postClsTerm.getTermStatus());
        termLog.setPostOverdueStatus(postClsTerm.getOverdueStage());
        termLog.setPostTermCompensatory(postClsTerm.getCompensated());
        termLog.setPostTermBuyback(postClsTerm.getBuyback());
        termLog.setPostTermOutAccount(postClsTerm.getOutAccount());
        termLog.setPostOwnedOrg(postClsTerm.getOwnedOrg());
        // 原始应还后值
        termLog.setPostOrigSchdComp(postClsTerm.getOrigSchdComp());
        termLog.setPostOrigSchdGuarFee(postClsTerm.getOrigSchdGuarFee());
        termLog.setPostOrigSchdInt(postClsTerm.getOrigSchdInt());
        termLog.setPostOrigSchdLateFee(postClsTerm.getOrigSchdLateFee());
        termLog.setPostOrigSchdPen(postClsTerm.getOrigSchdPen());
        termLog.setPostOrigSchdPrin(postClsTerm.getOrigSchdPrin());
        termLog.setPostOrigSchdPreFee(postClsTerm.getOrigSchdPreFee());
        // 应还后值
        termLog.setPostSchdTotalPrin(postClsTerm.getSchdTotalPrin());
        termLog.setPostSchdTotalInt(postClsTerm.getSchdTotalInt());
        termLog.setPostSchdTotalGuarFee(postClsTerm.getSchdTotalGuarFee());
        termLog.setPostSchdTotalPen(postClsTerm.getSchdTotalPen());
        termLog.setPostSchdTotalLateFee(postClsTerm.getSchdTotalLateFee());
        termLog.setPostSchdTotalComp(postClsTerm.getSchdTotalComp());
        termLog.setPostSchdTotalPreFee(postClsTerm.getSchdTotalPreFee());
        // 未还后值
        termLog.setPostUnpaidPrin(postClsTerm.getUnpaidPrin());
        termLog.setPostUnpaidInt(postClsTerm.getUnpaidInt());
        termLog.setPostUnpaidGuarFee(postClsTerm.getUnpaidGuarFee());
        termLog.setPostUnpaidPen(postClsTerm.getUnpaidPen());
        termLog.setPostUnpaidComp(postClsTerm.getUnpaidComp());
        termLog.setPostUnpaidLateFee(postClsTerm.getUnpaidLateFee());
        termLog.setPostUnpaidPreFee(postClsTerm.getUnpaidPreFee());
        // 已还后值
        termLog.setPostPaidPrin(postClsTerm.getPaidPrin());
        termLog.setPostPaidInt(postClsTerm.getPaidInt());
        termLog.setPostPaidGuaranteeFee(postClsTerm.getPaidGuaranteeFee());
        termLog.setPostPaidPen(postClsTerm.getPaidPen());
        termLog.setPostPaidComp(postClsTerm.getPaidComp());
        termLog.setPostPaidLateFee(postClsTerm.getPaidLateFee());
        termLog.setPostPaidPreFee(postClsTerm.getPaidPreFee());
        // 优惠后值
        termLog.setPostCoupPrin(postClsTerm.getCoupPrin());
        termLog.setPostCoupInt(postClsTerm.getCoupInt());
        termLog.setPostCoupGuarFee(postClsTerm.getCoupGuarFee());
        // 调整后值
        termLog.setPostAdjPrin(postClsTerm.getAdjPrin());
        termLog.setPostAdjInt(postClsTerm.getAdjInt());
        termLog.setPostAdjGuarFee(postClsTerm.getAdjGuarFee());
        termLog.setPostAdjPen(postClsTerm.getAdjPen());
        termLog.setPostAdjComp(postClsTerm.getAdjComp());
        termLog.setPostAdjLateFee(postClsTerm.getAdjLateFee());
        termLog.setPostAdjPreFee(postClsTerm.getAdjPreFee());
        // 退货后值
        termLog.setPostRefundPrin(postClsTerm.getRefundPrin());
        termLog.setPostRefundInt(postClsTerm.getRefundInt());
        termLog.setPostRefundGuarFee(postClsTerm.getRefundGuarFee());
        termLog.setPostRefundDepBal(postClsTerm.getReturnDepositBal());
        // 计提后值
        termLog.setPostAcctingInt(postClsTerm.getAcctingInt());

        //总金额
        termLog.setPostSchdTotalAmt(postClsTerm.getSchdTotalAmt());
        termLog.setPostPaidAmt(postClsTerm.getPaidAmt());
        termLog.setPostUnpaidAmt(postClsTerm.getUnpaidAmt());
        // 分期扩展信息后值
        if (postTermExt != null) {
            termLog.setPostSchdTotalRebateAmt(postTermExt.getSchdTotalRebateAmt());
            termLog.setPostRebatedAmt(postTermExt.getRebatedAmt());
            termLog.setPostSchdTotalRebatePrin(postTermExt.getSchdTotalRebatePrin());
            termLog.setPostRebatedPrin(postTermExt.getRebatedPrin());
            termLog.setPostSchdTotalRebateInt(postTermExt.getSchdTotalRebateInt());
            termLog.setPostRebatedInt(postTermExt.getRebatedInt());
            termLog.setPostSchdTotalRebateGuarFee(postTermExt.getSchdTotalRebateGuarFee());
            termLog.setPostRebatedGuarFee(postTermExt.getRebatedGuarFee());
            termLog.setPostSchdTotalRebatePreFee(postTermExt.getSchdTotalRebatePreFee());
            termLog.setPostRebatedPreFee(postTermExt.getRebatedPreFee());
        }
    }

    /**
     * 分期变更流水前值赋值
     *
     * @param preClsTerm
     * @param preTermExt
     * @param termLog
     */
    private void fillTermPre(TermDO preClsTerm, TermExtDO preTermExt, TermLogDO termLog) {
        if (null != preClsTerm) {
            // 状态类字段
            termLog.setPreTermStatus(preClsTerm.getTermStatus());
            termLog.setPreOverdueStatus(preClsTerm.getOverdueStage());
            termLog.setPreTermCompensatory(preClsTerm.getCompensated());
            termLog.setPreTermBuyback(preClsTerm.getBuyback());
            termLog.setPreTermOutAccount(preClsTerm.getOutAccount());
            termLog.setPreOwnedOrg(preClsTerm.getOwnedOrg());
            // 原始应还前值
            termLog.setPreOrigSchdComp(preClsTerm.getOrigSchdComp());
            termLog.setPreOrigSchdGuarFee(preClsTerm.getOrigSchdGuarFee());
            termLog.setPreOrigSchdInt(preClsTerm.getOrigSchdInt());
            termLog.setPreOrigSchdLateFee(preClsTerm.getOrigSchdLateFee());
            termLog.setPreOrigSchdPen(preClsTerm.getOrigSchdPen());
            termLog.setPreOrigSchdPrin(preClsTerm.getOrigSchdPrin());
            termLog.setPreOrigSchdPreFee(preClsTerm.getOrigSchdPreFee());
            // 应还前值
            termLog.setPreSchdTotalPrin(preClsTerm.getSchdTotalPrin());
            termLog.setPreSchdTotalInt(preClsTerm.getSchdTotalInt());
            termLog.setPreSchdTotalGuarFee(preClsTerm.getSchdTotalGuarFee());
            termLog.setPreSchdTotalPen(preClsTerm.getSchdTotalPen());
            termLog.setPreSchdTotalLateFee(preClsTerm.getSchdTotalLateFee());
            termLog.setPreSchdTotalComp(preClsTerm.getSchdTotalComp());
            termLog.setPreSchdTotalPreFee(preClsTerm.getSchdTotalPreFee());
            // 未还前值
            termLog.setPreUnpaidPrin(preClsTerm.getUnpaidPrin());
            termLog.setPreUnpaidInt(preClsTerm.getUnpaidInt());
            termLog.setPreUnpaidGuarFee(preClsTerm.getUnpaidGuarFee());
            termLog.setPreUnpaidPen(preClsTerm.getUnpaidPen());
            termLog.setPreUnpaidComp(preClsTerm.getUnpaidComp());
            termLog.setPreUnpaidLateFee(preClsTerm.getUnpaidLateFee());
            termLog.setPreUnpaidPreFee(preClsTerm.getUnpaidPreFee());
            // 已还前值
            termLog.setPrePaidPrin(preClsTerm.getPaidPrin());
            termLog.setPrePaidInt(preClsTerm.getPaidInt());
            termLog.setPrePaidGuarFee(preClsTerm.getPaidGuaranteeFee());
            termLog.setPrePaidPen(preClsTerm.getPaidPen());
            termLog.setPrePaidComp(preClsTerm.getPaidComp());
            termLog.setPrePaidLateFee(preClsTerm.getPaidLateFee());
            termLog.setPrePaidPreFee(preClsTerm.getPaidPreFee());
            // 优惠前值
            termLog.setPreCoupPrin(preClsTerm.getCoupPrin());
            termLog.setPreCoupInt(preClsTerm.getCoupInt());
            termLog.setPreCoupGuarFee(preClsTerm.getCoupGuarFee());
            // 调整前值
            termLog.setPreAdjPrin(preClsTerm.getAdjPrin());
            termLog.setPreAdjInt(preClsTerm.getAdjInt());
            termLog.setPreAdjGuarFee(preClsTerm.getAdjGuarFee());
            termLog.setPreAdjPen(preClsTerm.getAdjPen());
            termLog.setPreAdjComp(preClsTerm.getAdjComp());
            termLog.setPreAdjLateFee(preClsTerm.getAdjLateFee());
            termLog.setPreAdjPreFee(preClsTerm.getAdjPreFee());
            // 退货前值
            termLog.setPreRefundPrin(preClsTerm.getRefundPrin());
            termLog.setPreRefundInt(preClsTerm.getRefundInt());
            termLog.setPreRefundGuarFee(preClsTerm.getRefundGuarFee());
            termLog.setPreRefundDepBal(preClsTerm.getReturnDepositBal());
            // 计提前值
            termLog.setPreAcctingInt(preClsTerm.getAcctingInt());

            //总金额
            termLog.setPreSchdTotalAmt(preClsTerm.getSchdTotalAmt());
            termLog.setPrePaidAmt(preClsTerm.getPaidAmt());
            termLog.setPreUnpaidAmt(preClsTerm.getUnpaidAmt());

            // 分期扩展信息前值
            if (preTermExt != null) {
                termLog.setPreSchdTotalRebateAmt(preTermExt.getSchdTotalRebateAmt());
                termLog.setPreRebatedAmt(preTermExt.getRebatedAmt());
                termLog.setPreSchdTotalRebatePrin(preTermExt.getSchdTotalRebatePrin());
                termLog.setPreRebatedPrin(preTermExt.getRebatedPrin());
                termLog.setPreSchdTotalRebateInt(preTermExt.getSchdTotalRebateInt());
                termLog.setPreRebatedInt(preTermExt.getRebatedInt());
                termLog.setPreSchdTotalRebateGuarFee(preTermExt.getSchdTotalRebateGuarFee());
                termLog.setPreRebatedGuarFee(preTermExt.getRebatedGuarFee());
                termLog.setPreSchdTotalRebatePreFee(preTermExt.getSchdTotalRebatePreFee());
                termLog.setPreRebatedPreFee(preTermExt.getRebatedPreFee());
            }
        }
    }

    /**
     * 新建分期扩展日志
     *
     * @param preTermExt  扩展信息前值
     * @param postTermExt 扩展信息后值
     * @param termLog     分期日志
     * @return TermExtLogDO
     */
    public TermExtLogDO generateTermExtLog(TermExtDO preTermExt, TermExtDO postTermExt, TermLogDO termLog) {
        if (postTermExt == null) {
            return null;
        }
        TermExtLogDO clsTermExtLog = new TermExtLogDO();
        clsTermExtLog.setUid(termLog.getUid());
        clsTermExtLog.setBillNo(termLog.getBillNo());
        clsTermExtLog.setTermId(termLog.getTermId());
        clsTermExtLog.setAdjustType(termLog.getAdjustType().toString());
        clsTermExtLog.setAdjustId(termLog.getAdjustId());
        clsTermExtLog.setLogUnionId(termLog.getLogUnionId());
        clsTermExtLog.setPostSchdTotalGuarFeeIn(postTermExt.getSchdTotalGuarFeeIn());
        clsTermExtLog.setPostSchdTotalGuarFeeOut(postTermExt.getSchdTotalGuarFeeOut());
        clsTermExtLog.setPostCoupGuarFeeIn(postTermExt.getCoupGuarFeeIn());
        clsTermExtLog.setPostCoupGuarFeeOut(postTermExt.getCoupGuarFeeOut());
        clsTermExtLog.setPostUnpaidGuarFeeIn(postTermExt.getUnpaidGuarFeeIn());
        clsTermExtLog.setPostUnpaidGuarFeeOut(postTermExt.getUnpaidGuarFeeOut());
        clsTermExtLog.setOrigSchdGuarFeeIn(postTermExt.getOrigSchdGuarFeeIn());
        clsTermExtLog.setOrigSchdGuarFeeOut(postTermExt.getOrigSchdGuarFeeOut());
        clsTermExtLog.setPostOriAcctingInt(postTermExt.getOriAcctingInt());
        clsTermExtLog.setPostOriUnAcctingInt(postTermExt.getOriUnAcctingInt());
        clsTermExtLog.setPostAdjAcctingInt(postTermExt.getAdjAcctingInt());
        clsTermExtLog.setPostAdjUnAcctingInt(postTermExt.getAdjUnAcctingInt());
        clsTermExtLog.setPostUnAcctingInt(postTermExt.getUnAcctingInt());
        clsTermExtLog.setTermLogId(termLog.getLogId());
        // 分期扩展信息前值
        if (preTermExt != null) {
            clsTermExtLog.setPreSchdTotalGuarFeeIn(preTermExt.getSchdTotalGuarFeeIn());
            clsTermExtLog.setPreSchdTotalGuarFeeOut(preTermExt.getSchdTotalGuarFeeOut());
            clsTermExtLog.setPreCoupGuarFeeIn(preTermExt.getCoupGuarFeeIn());
            clsTermExtLog.setPreCoupGuarFeeOut(preTermExt.getCoupGuarFeeOut());
            clsTermExtLog.setPreUnpaidGuarFeeIn(preTermExt.getUnpaidGuarFeeIn());
            clsTermExtLog.setPreUnpaidGuarFeeOut(preTermExt.getUnpaidGuarFeeOut());
        }
        clsTermExtLog.setPreOriAcctingInt(
                Optional.ofNullable(preTermExt)
                        .map(TermExtDO::getOriAcctingInt)
                        .orElse(0)
        );
        clsTermExtLog.setPreOriUnAcctingInt(
                Optional.ofNullable(preTermExt)
                        .map(TermExtDO::getOriUnAcctingInt)
                        .orElse(0)
        );
        clsTermExtLog.setPreAdjAcctingInt(
                Optional.ofNullable(preTermExt)
                        .map(TermExtDO::getAdjAcctingInt)
                        .orElse(0)
        );
        clsTermExtLog.setPreAdjUnAcctingInt(
                Optional.ofNullable(preTermExt)
                        .map(TermExtDO::getAdjUnAcctingInt)
                        .orElse(0)
        );
        clsTermExtLog.setPreUnAcctingInt(
                Optional.ofNullable(preTermExt)
                        .map(TermExtDO::getUnAcctingInt)
                        .orElse(0)
        );
        return clsTermExtLog;
    }

    /**
     * 计算调账调账值
     *
     * @param pre
     * @param post
     */
    public Integer adjustValue(Integer post, Integer pre) {
        return IntegerUtil.minus(post, pre);
    }
}
