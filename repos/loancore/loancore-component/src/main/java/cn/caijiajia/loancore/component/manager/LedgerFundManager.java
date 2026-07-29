package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.constant.Constants;
import cn.caijiajia.loancore.common.type.AdjustStatus;
import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.dal.dao.ILedgerSeqFundDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 资金账流水管理器
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/29
 */
@Component
public class LedgerFundManager {

    /**
     * 扣款入账类事件
     */
    private static final List<LoanEventEnum> REPAY_INCOME_EVENT_LIST = Lists.newArrayList(LoanEventEnum.SETTLEMENT, LoanEventEnum.SETTLEMENT_REVERSE);

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 根变更前后借据、分期对象生成基础变更流水对象，使用于抛息、结转等事件
     *
     * @param loanEventEnum      账务事件
     * @param preLoanFundDO      资金借据前值
     * @param preTermFundDOList  资金期供前值
     * @param ledgerSeqFundDO    事件变更序列
     * @param postLoanFundDO     资金借据后值
     * @param postTermFundDOList 资金期供后值
     * @param bizSerial          业务流水号
     * @return Pair<LoanFundLogDO, List < TermFundLogDO>>
     */
    public Pair<LoanFundLogDO, List<TermFundLogDO>> getChangeLogPair(String bizSerial,
                                                                     LoanEventEnum loanEventEnum,
                                                                     LoanFundDO preLoanFundDO,
                                                                     List<TermFundDO> preTermFundDOList,
                                                                     LedgerSeqFundDO ledgerSeqFundDO,
                                                                     LoanFundDO postLoanFundDO,
                                                                     List<TermFundDO> postTermFundDOList) {
        // 本次变更分期期数
        List<Integer> termNos = postTermFundDOList.stream().map(TermFundDO::getTermNo).collect(Collectors.toList());
        LoanFundLogDO loanFundLogDO = this.generateLoanFundLog(bizSerial, loanEventEnum, preLoanFundDO, postLoanFundDO, ledgerSeqFundDO, termNos);
        Map<String, TermFundDO> preTermFundDOMap = preTermFundDOList.stream().collect(Collectors.toMap(TermFundDO::getTermId, termDO -> termDO));
        List<TermFundLogDO> termFundLogDOS = postTermFundDOList.stream().map(postTermFund -> {
            TermFundDO preTermFundDO = preTermFundDOMap.get(postTermFund.getTermId());
            return this.generateTermFundLog(loanFundLogDO, preTermFundDO, postTermFund, null);
        }).collect(Collectors.toList());
        return Pair.of(loanFundLogDO, termFundLogDOS);
    }

    /**
     * 获取下一次流水变更事件序列
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return eventId自动加一
     */
    public LedgerSeqFundDO getNextLedgerSeq(String uid, String billNo) {
        LedgerSeqFundDO ledgerSeqFund = this.getCurrentLedgerSeqFund(uid, billNo);
        if (ledgerSeqFund == null) {
            return new LedgerSeqFundDO()
                    .setUid(uid)
                    .setBillNo(billNo)
                    .setEventId(Constants.DEFAULT_EVENT_ID);
        }
        plusEventId(ledgerSeqFund);
        return ledgerSeqFund;
    }

    /**
     * 获取当前流水变更事件序列
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return LedgerSeqFundDO
     */
    public LedgerSeqFundDO getCurrentLedgerSeqFund(String uid, String billNo) {
        final ILedgerSeqFundDao ledgerSeqFundDao = daoFactory.getDao(ILedgerSeqFundDao.class);
        List<LedgerSeqFundDO> ledgerSeqFundList = ledgerSeqFundDao.findLedgerSeqFund(uid, Lists.newArrayList(billNo));
        return CollectionUtils.isNotEmpty(ledgerSeqFundList) ? ledgerSeqFundList.get(0) : null;
    }

    /**
     * 获取当前流水变更事件序列
     *
     * @param uid     用户id
     * @param billNos 订单号
     * @return List<LedgerSeqFundDO>
     */
    public List<LedgerSeqFundDO> getCurrentLedgerSeqFund(String uid, List<String> billNos) {
        final ILedgerSeqFundDao ledgerSeqFundDao = daoFactory.getDao(ILedgerSeqFundDao.class);
        return ledgerSeqFundDao.findLedgerSeqFund(uid, billNos);
    }

    /**
     * 获取当前流水变更事件序列
     *
     * @param uid     用户id
     * @param billNos 订单号
     * @return Map<String, LedgerSeqFundDO>
     */
    public Map<String, LedgerSeqFundDO> getCurrentLedgerSeqFundMap(String uid, List<String> billNos) {
        List<LedgerSeqFundDO> ledgerSeqFundList = getCurrentLedgerSeqFund(uid, billNos);
        return ClsCollectionUtil.toMap(ledgerSeqFundList, LedgerSeqFundDO::getBillNo);
    }

    /**
     * 事件序列自增
     *
     * @param ledgerSeqFund 事件序列
     */
    public void plusEventId(LedgerSeqFundDO ledgerSeqFund) {
        ledgerSeqFund.setEventId(ledgerSeqFund.getEventId() + 1);
    }

    /**
     * 【私有方法】，只用于生成基础loanLog对象，外部不能直接使用
     */
    private LoanFundLogDO generateBaseLoanLog(LoanEventEnum loanEventEnum,
                                              LoanFundDO preClsLoanFund,
                                              LoanFundDO postClsLoanFund,
                                              LedgerSeqFundDO ledgerSeqFund,
                                              List<Integer> termNos) {
        if (postClsLoanFund == null) {
            return null;
        }
        LoanFundLogDO loanFundLog = new LoanFundLogDO();
        loanFundLog.setUid(postClsLoanFund.getUid());
        loanFundLog.setBillNo(postClsLoanFund.getBillNo());
        loanFundLog.setEventId(ledgerSeqFund.getEventId());
        loanFundLog.setLogUnionId(SimpleUUIDUtils.generator());
        loanFundLog.setAdjustType(loanEventEnum);
        loanFundLog.setAdjustStatus(AdjustStatus.F);

        loanFundLog.setBank(postClsLoanFund.getBank());
        loanFundLog.setAssetId(postClsLoanFund.getAssetId());
        loanFundLog.setAdjustTerm(StringUtils.join(termNos, ","));
        // 设置前值
        if (null != preClsLoanFund) {
            loanFundLog.setPreLoanStatus(preClsLoanFund.getLoanStatus());
        }
        loanFundLog.setPostLoanStatus(postClsLoanFund.getLoanStatus());

        loanFundLog.setProductCd(postClsLoanFund.getProductCd());
        loanFundLog.setLoanTerm(postClsLoanFund.getLoanTerm());
        loanFundLog.setLoanPrin(postClsLoanFund.getLoanPrin());
        loanFundLog.setWithdrawDate(postClsLoanFund.getWithdrawDate());
        loanFundLog.setIntRate(postClsLoanFund.getIntRate());
        loanFundLog.setFundCostIntRate(postClsLoanFund.getFundCostIntRate());
        loanFundLog.setRealFundCostIntRate(postClsLoanFund.getRealFundCostIntRate());

        loanFundLog.setPaidOutType(postClsLoanFund.getPaidOutType());
        return loanFundLog;
    }

    /**
     * 构建订单变更流水
     *
     * @param preClsLoanFund  资金借据前值
     * @param postClsLoanFund 资金借据后值
     * @param ledgerSeqFund   事件变更序列
     * @param clsOrderFund    借据交易流水
     * @param loanEventEnum   账务事件
     * @param termNos         影响分期
     * @return LoanFundLogDO
     */
    public LoanFundLogDO generateLoanFundLog(LoanEventEnum loanEventEnum, LoanFundDO preClsLoanFund, LoanFundDO postClsLoanFund, LedgerSeqFundDO ledgerSeqFund, OrderFundDO clsOrderFund, List<Integer> termNos) {
        ExceptionUtils.checkNotNull(clsOrderFund, String.format("不支持的变更事件：%s", loanEventEnum));
        if (postClsLoanFund == null) {
            return null;
        }
        LoanFundLogDO loanFundLog = this.generateBaseLoanLog(loanEventEnum, preClsLoanFund, postClsLoanFund, ledgerSeqFund, termNos);
        loanFundLog.setAdjustId(ObjectUtils.defaultIfNull(clsOrderFund.getExtBizOrderId(), clsOrderFund.getOrigOrderId()));
        loanFundLog.setTransDate(clsOrderFund.getDealTime());
        if (REPAY_INCOME_EVENT_LIST.contains(loanEventEnum)) {
            loanFundLog.setRepayAmount(clsOrderFund.getDealAmt());
            loanFundLog.setChannel(clsOrderFund.getPayChannel());
            loanFundLog.setInComeserial(clsOrderFund.getExtBizOrderId());
        }
        return loanFundLog;
    }

    /**
     * 根据log生成
     * @param adjustId 调整id
     * @param loanEventEnum 账务事件
     * @param preClsLoanFund 资金借据前值
     * @param postClsLoanFund 资金借据后值
     * @param ledgerSeqFund 事件变更序列
     * @param loanLogDO loanLogDO
     * @param termNos 影响分期
     * @return LoanFundLogDO
     */
    public LoanFundLogDO generateLoanFundLog(String adjustId, LoanEventEnum loanEventEnum, LoanFundDO preClsLoanFund,
                                             LoanFundDO postClsLoanFund, LedgerSeqFundDO ledgerSeqFund,
                                             LoanFundLogDO loanLogDO, List<Integer> termNos) {
        if (postClsLoanFund == null) {
            return null;
        }
        LoanFundLogDO loanFundLog = this.generateBaseLoanLog(loanEventEnum, preClsLoanFund, postClsLoanFund, ledgerSeqFund, termNos);
        loanFundLog.setAdjustId(adjustId);
        loanFundLog.setTransDate(loanLogDO.getTransDate());
        loanFundLog.setRepayAmount(loanLogDO.getRepayAmount());
        loanFundLog.setChannel(loanLogDO.getChannel());
        loanFundLog.setInComeserial(loanLogDO.getInComeserial());
        return loanFundLog;
    }

    /**
     * 构建订单变更流水
     *
     * @param bizSerial       业务流水号
     * @param loanEventEnum   账务事件
     * @param preClsLoanFund  资金借据前值
     * @param postClsLoanFund 资金借据后值
     * @param ledgerSeqFund   事件变更序列
     * @param termNos         影响分期
     * @return LoanFundLogDO
     */
    public LoanFundLogDO generateLoanFundLog(String bizSerial, LoanEventEnum loanEventEnum, LoanFundDO preClsLoanFund, LoanFundDO postClsLoanFund, LedgerSeqFundDO ledgerSeqFund, List<Integer> termNos) {
        LoanFundLogDO loanFundLog = this.generateBaseLoanLog(loanEventEnum, preClsLoanFund, postClsLoanFund, ledgerSeqFund, termNos);
        loanFundLog.setAdjustId(bizSerial);
        return loanFundLog;
    }

    /**
     * 生成分期变更流水
     *
     * @param loanFundLog     订单变更流水
     * @param preClsTermFund  资金期供前值
     * @param postClsTermFund 资金期供后值
     * @param filed           扩展字段
     * @return TermFundLogDO
     */
    public TermFundLogDO generateTermFundLog(LoanFundLogDO loanFundLog, TermFundDO preClsTermFund, TermFundDO postClsTermFund,
                                             TermLogSpecFiled filed) {
        return generateTermFundLog(loanFundLog, preClsTermFund, postClsTermFund, filed, LocalDateTime.now());
    }

    /**
     * 生成分期变更流水
     *
     * @param loanFundLog     订单变更流水
     * @param preClsTermFund  资金期供前值
     * @param postClsTermFund 资金期供后值
     * @param filed           扩展字段
     * @return TermFundLogDO
     */
    public TermFundLogDO generateTermFundLog(LoanFundLogDO loanFundLog, TermFundDO preClsTermFund, TermFundDO postClsTermFund,
                                             TermLogSpecFiled filed, LocalDateTime transTime) {
        if (postClsTermFund == null) {
            return null;
        }
        final LoanEventEnum adjustType = loanFundLog.getAdjustType();
        TermFundLogDO termFundLog = new TermFundLogDO();
        termFundLog.setUid(loanFundLog.getUid());
        termFundLog.setAdjustId(loanFundLog.getAdjustId());
        termFundLog.setLogUnionId(loanFundLog.getLogUnionId());
        termFundLog.setAdjustType(adjustType);
        termFundLog.setTransTime(transTime == null ? LocalDateTime.now() : transTime);
        termFundLog.setLogId(SimpleUUIDUtils.generator());
        // 前值赋值
        this.fillTermFundPre(preClsTermFund, termFundLog);
        // 后值赋值
        this.fillTermFundPost(postClsTermFund, termFundLog);
        // 调整值赋值
        this.fillTermFundAdjust(termFundLog);
        // 特殊交易map赋值
        if (null != filed) {
            if (LoanEventEnum.SETTLEMENT.equals(adjustType) || LoanEventEnum.SETTLEMENT_REVERSE.equals(adjustType)) {
                termFundLog.setTermRepayAmt(filed.getAmount());
                termFundLog.setRepayScene(RepaySceneEnum.safeName(filed.getRepayScene()));
                // 还款渠道赋值
                termFundLog.setPayChannel(filed.getPayChannel());
            }
        }

        termFundLog.setPaidOutType(postClsTermFund.getPaidOutType());
        termFundLog.setPaidOutTime(postClsTermFund.getPaidOutTime());
        return termFundLog;
    }

    /**
     * 分期变更流水调整值赋值
     *
     * @param termFundLog 资金期供变更记录
     */
    private void fillTermFundAdjust(TermFundLogDO termFundLog) {
        // 原始应还调整值
        termFundLog.setOrigSchdPrinAdjust(adjustValue(termFundLog.getPostOrigSchdPrin(), termFundLog.getPreOrigSchdPrin()));
        termFundLog.setOrigSchdIntAdjust(adjustValue(termFundLog.getPostOrigSchdInt(), termFundLog.getPreOrigSchdInt()));
        termFundLog.setOrigSchdPenAdjust(adjustValue(termFundLog.getPostOrigSchdPen(), termFundLog.getPreOrigSchdPen()));
        // 应还调整值
        termFundLog.setSchdTotalPrinAdjust(adjustValue(termFundLog.getPostSchdTotalPrin(), termFundLog.getPreSchdTotalPrin()));
        termFundLog.setSchdTotalIntAdjust(adjustValue(termFundLog.getPostSchdTotalInt(), termFundLog.getPreSchdTotalInt()));
        termFundLog.setSchdTotalPenAdjust(adjustValue(termFundLog.getPostSchdTotalPen(), termFundLog.getPreSchdTotalPen()));
        // 实结调整值
        termFundLog.setPaidPrinAdjust(adjustValue(termFundLog.getPostPaidPrin(), termFundLog.getPrePaidPrin()));
        termFundLog.setPaidIntAdjust(adjustValue(termFundLog.getPostPaidInt(), termFundLog.getPrePaidInt()));
        termFundLog.setPaidPenAdjust(adjustValue(termFundLog.getPostPaidPen(), termFundLog.getPrePaidPen()));
        // 应结调整值
        termFundLog.setSchdActualPrinAdjust(adjustValue(termFundLog.getPostSchdActualPrin(), termFundLog.getPreSchdActualPrin()));
        termFundLog.setSchdActualIntAdjust(adjustValue(termFundLog.getPostSchdActualInt(), termFundLog.getPreSchdActualInt()));
        termFundLog.setSchdActualPenAdjust(adjustValue(termFundLog.getPostSchdActualPen(), termFundLog.getPreSchdActualPen()));
        // 未还调整值
        termFundLog.setUnpaidPrinAdjust(adjustValue(termFundLog.getPostUnpaidPrin(), termFundLog.getPreUnpaidPrin()));
        termFundLog.setUnpaidIntAdjust(adjustValue(termFundLog.getPostUnpaidInt(), termFundLog.getPreUnpaidInt()));
        termFundLog.setUnpaidPenAdjust(adjustValue(termFundLog.getPostUnpaidPen(), termFundLog.getPreUnpaidPen()));
        // 调整调整值
        termFundLog.setAdjPrinAdjust(adjustValue(termFundLog.getPostAdjPrin(), termFundLog.getPreAdjPrin()));
        termFundLog.setAdjIntAdjust(adjustValue(termFundLog.getPostAdjInt(), termFundLog.getPreAdjInt()));
        termFundLog.setAdjPenAdjust(adjustValue(termFundLog.getPostAdjPen(), termFundLog.getPreAdjPen()));
        // 总金额调整值
        termFundLog.setSchdTotalAmtAdjust(adjustValue(termFundLog.getPostSchdTotalAmt(), termFundLog.getPreSchdTotalAmt()));
        termFundLog.setPaidAmtAdjust(adjustValue(termFundLog.getPostPaidAmt(), termFundLog.getPrePaidAmt()));
        termFundLog.setUnpaidAmtAdjust(adjustValue(termFundLog.getPostUnpaidAmt(), termFundLog.getPreUnpaidAmt()));
        termFundLog.setSchdActualAmtAdjust(adjustValue(termFundLog.getPostSchdActualAmt(), termFundLog.getPreSchdActualAmt()));

    }

    /**
     * 分期变更流水后值赋值
     *
     * @param postClsTermFund 资金期供后值
     * @param termFundLog     资金期供变更记录
     */
    private void fillTermFundPost(TermFundDO postClsTermFund, TermFundLogDO termFundLog) {
        // 状态类后值
        termFundLog.setPostTermStatus(postClsTermFund.getTermStatus());
        termFundLog.setPostTermCompensatory(CompensateStatus.valueFrom(postClsTermFund.getCompensated()));
        termFundLog.setPostDueLabel(postClsTermFund.getDueLabel());
        termFundLog.setPostActualLabel(postClsTermFund.getActualLabel());
        // 原始应还后值
        termFundLog.setPostOrigSchdPrin(postClsTermFund.getOrigSchdPrin());
        termFundLog.setPostOrigSchdInt(postClsTermFund.getOrigSchdInt());
        termFundLog.setPostOrigSchdPen(postClsTermFund.getOrigSchdPen());
        // 应还后值
        termFundLog.setPostSchdTotalPrin(postClsTermFund.getSchdTotalPrin());
        termFundLog.setPostSchdTotalInt(postClsTermFund.getSchdTotalInt());
        termFundLog.setPostSchdTotalPen(postClsTermFund.getSchdTotalPen());
        // 实结后值
        termFundLog.setPostPaidPrin(postClsTermFund.getPaidPrin());
        termFundLog.setPostPaidInt(postClsTermFund.getPaidInt());
        termFundLog.setPostPaidPen(postClsTermFund.getPaidPen());
        // 实结后值
        termFundLog.setPostSchdActualPrin(postClsTermFund.getSchdActualPrin());
        termFundLog.setPostSchdActualInt(postClsTermFund.getSchdActualInt());
        termFundLog.setPostSchdActualPen(postClsTermFund.getSchdActualPen());
        // 未还后值
        termFundLog.setPostUnpaidPrin(postClsTermFund.getUnpaidPrin());
        termFundLog.setPostUnpaidInt(postClsTermFund.getUnpaidInt());
        termFundLog.setPostUnpaidPen(postClsTermFund.getUnpaidPen());
        // 调整后值
        termFundLog.setPostAdjPrin(postClsTermFund.getAdjPrin());
        termFundLog.setPostAdjInt(postClsTermFund.getAdjInt());
        termFundLog.setPostAdjPen(postClsTermFund.getAdjPen());
        // 通用字段
        termFundLog.setTermId(postClsTermFund.getTermId());
        termFundLog.setTermNo(postClsTermFund.getTermNo());
        termFundLog.setBillNo(postClsTermFund.getBillNo());
        termFundLog.setPmtDueDate(postClsTermFund.getPmtDueDate());
        termFundLog.setGraceDate(postClsTermFund.getGraceDate());

        //总金额
        termFundLog.setPostSchdTotalAmt(postClsTermFund.getSchdTotalAmt());
        termFundLog.setPostPaidAmt(postClsTermFund.getPaidAmt());
        termFundLog.setPostUnpaidAmt(postClsTermFund.getUnpaidAmt());
        termFundLog.setPostSchdActualAmt(postClsTermFund.getSchdActualAmt());

    }

    /**
     * 分期变更流水前值赋值
     *
     * @param preClsTermFund 资金期供前值
     * @param termFundLog    资金期供变更记录
     */
    private void fillTermFundPre(TermFundDO preClsTermFund, TermFundLogDO termFundLog) {
        if (null != preClsTermFund) {
            // 状态类前值
            termFundLog.setPreTermStatus(preClsTermFund.getTermStatus());
            termFundLog.setPreTermCompensatory(CompensateStatus.valueFrom(preClsTermFund.getCompensated()));
            termFundLog.setPreDueLabel(preClsTermFund.getDueLabel());
            termFundLog.setPreActualLabel(preClsTermFund.getActualLabel());
            // 原始应还前值
            termFundLog.setPreOrigSchdPrin(preClsTermFund.getOrigSchdPrin());
            termFundLog.setPreOrigSchdInt(preClsTermFund.getOrigSchdInt());
            termFundLog.setPreOrigSchdPen(preClsTermFund.getOrigSchdPen());
            // 应还前值
            termFundLog.setPreSchdTotalPrin(preClsTermFund.getSchdTotalPrin());
            termFundLog.setPreSchdTotalInt(preClsTermFund.getSchdTotalInt());
            termFundLog.setPreSchdTotalPen(preClsTermFund.getSchdTotalPen());
            // 实结前值
            termFundLog.setPrePaidPrin(preClsTermFund.getPaidPrin());
            termFundLog.setPrePaidInt(preClsTermFund.getPaidInt());
            termFundLog.setPrePaidPen(preClsTermFund.getPaidPen());
            // 实结前值
            termFundLog.setPreSchdActualPrin(preClsTermFund.getSchdActualPrin());
            termFundLog.setPreSchdActualInt(preClsTermFund.getSchdActualInt());
            termFundLog.setPreSchdActualPen(preClsTermFund.getSchdActualPen());
            // 未还前值
            termFundLog.setPreUnpaidPrin(preClsTermFund.getUnpaidPrin());
            termFundLog.setPreUnpaidInt(preClsTermFund.getUnpaidInt());
            termFundLog.setPreUnpaidPen(preClsTermFund.getUnpaidPen());
            // 调整前值
            termFundLog.setPreAdjPrin(preClsTermFund.getAdjPrin());
            termFundLog.setPreAdjInt(preClsTermFund.getAdjInt());
            termFundLog.setPreAdjPen(preClsTermFund.getAdjPen());

            //总金额
            termFundLog.setPreSchdTotalAmt(preClsTermFund.getSchdTotalAmt());
            termFundLog.setPrePaidAmt(preClsTermFund.getPaidAmt());
            termFundLog.setPreUnpaidAmt(preClsTermFund.getUnpaidAmt());
            termFundLog.setPreSchdActualAmt(preClsTermFund.getSchdActualAmt());

        }
    }


    /**
     * 计算调整值
     *
     * @param pre  前值
     * @param post 后值
     * @return 调整值
     */
    public Integer adjustValue(Integer post, Integer pre) {
        return IntegerUtil.minus(post, pre);
    }
}
