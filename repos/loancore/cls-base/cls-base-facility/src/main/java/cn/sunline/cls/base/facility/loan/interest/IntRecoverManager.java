package cn.sunline.cls.base.facility.loan.interest;

import cn.sunline.cls.base.facility.common.RepayCommonService;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 息费追回补记管理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/2/28
 */
@Slf4j
@Component
public class IntRecoverManager {

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private SystemStatusService globalManagementService;
    @Autowired
    private IntAcruManager intAcruManager;
    @Autowired
    private ParamManager paramService;
    @Autowired
    private AcctingManager acctingManager;
    @Autowired
    private ContrInquirer contrInquirer;
    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private RepayCommonService repayCommonService;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 罚息追回
     *
     * @param loan                   借据
     * @param clsTerms               借据下分期列表
     * @param lastIntCalculationDate 上次计算利息的日期
     */
    public void recoverPen(ClsLoan loan, List<ClsTerm> clsTerms, Date lastIntCalculationDate) {
        if (lastIntCalculationDate == null) {
            log.warn("recoverPen ignore by lastIntCalculationDate is null");
            return;
        }
        if (loan == null) {
            log.warn("recoverPen ignore by loan is null");
            return;
        }
        if (CollectionUtils.isEmpty(clsTerms)) {
            final List<ClsTerm> termByBillNo = loanInquirer.findTermByBillNo(loan.getBillNo());
            if (CollectionUtils.isEmpty(termByBillNo)) {
                log.warn("recoverPen ignore by clsTerms is null");
                return;
            }
            clsTerms = termByBillNo;
        }
        Date processDate = globalManagementService.getSystemStatus().getBizDateTime();
        int patchDays = KC.date.daysBetween(lastIntCalculationDate, processDate) + 1;
        if (patchDays > 0) {
            // 罚息补记
            LoanInfo loanInfo = loadLoanInfo(loan, clsTerms);
            intAcruManager.acruRevokePenTagRevert(loanInfo, patchDays, lastIntCalculationDate);
            // 更新订单分期状态
            if (loanInfo.getPreClsLoan() != null) {
                dealTermStatus(loanInfo);
                termManager.updateTerm(loanInfo);
                loanManager.statLoan(loanInfo);
                // 记账
                ClsLoan preClsLoan = loanInfo.getPreClsLoan();
                Map<Integer, ClsTerm> preTermMap = loanInfo.getPreTermMap();
                // 逾期结转
                shiftExceedStatus(preClsLoan, loanInfo.getLoan(), preTermMap);
                // 出息出费
                interestAndLateFee(preClsLoan, preTermMap);
            }
        }
    }

    /**
     * 兼容未逾期前停息停费的场景
     *
     * @param info
     */
    private void dealTermStatus(LoanInfo info) {
        for (ClsTerm term : info.getTermMap().values()) {
            // 超过应还日但未状态结转
            if (DateUtils.truncatedCompareTo(term.getPmtDueDate(), info.getProcessDate(), Calendar.DATE) <= 0
                    && Indicator.N.name().equals(term.getPayFlag()) && !term.getTermStatus().isEnd()) {
                if (!term.getTermStatus().isOverDue()) {
                    term.setTermStatus(TermStatus.O);
                }
            }
        }
    }

    /**
     * 出息出费
     *
     * @param preClsLoan
     * @param preTermMap
     */
    private void interestAndLateFee(ClsLoan preClsLoan, Map<Integer, ClsTerm> preTermMap) {
        String loanAdjustId = UUID.randomUUID().toString();
        List<Integer> termNos = Lists.newArrayList();
        ClsLoan loan = loanInquirer.findLoanByBillNo(preClsLoan.getBillNo());
        Collection<ClsTerm> values = preTermMap.values();
        values.forEach(preTerm -> {
            //获取补记后的term，防止从info中拿不到更新的值，从数据库重新查一遍
            ClsTerm postTerm = termManager.findClsTermByBillNoAndTermId(preTerm.getBillNo(), preTerm.getTermId());
            //调台账处理逻辑
            termNos.add(preTerm.getTermNo());
            standingBookCom.generateTermLog(preTerm, postTerm, AdjustType.INTEREST_AND_LATE_FEE, loanAdjustId, null, loanAdjustId);
        });
        standingBookCom.generateLoanLog(preClsLoan, loan, null, AdjustType.INTEREST_AND_LATE_FEE, loanAdjustId, null, loanAdjustId, null, termNos);// 联合贷拆分子借据
        jointLoanService.generateJointLoanSubLoan(loanAdjustId, loan);
    }

    /**
     * 逾期结转
     *
     * @param preClsLoan
     * @param postClsLoan
     * @param preTermMap
     */
    private void shiftExceedStatus(ClsLoan preClsLoan, ClsLoan postClsLoan, Map<Integer, ClsTerm> preTermMap) {
        String loanAdjustId = UUID.randomUUID().toString();
        List<ClsTerm> clsTerms = termManager.findAllTerms(postClsLoan.getBillNo());
        Map<Integer, ClsTerm> termMap = clsTerms.stream().collect(Collectors.toMap(ClsTerm::getTermNo, clsTerm -> clsTerm));
        if (repayCommonService.hasTermOverDueStageChange(termMap, preTermMap)) {
            // 调台账之前更新loan表的日切逾期状态
            postClsLoan.setCutOverDueStage(postClsLoan.getOverDueStage());
            String logUnionShiftId = UUID.randomUUID().toString();
            List<Integer> termNos = Lists.newArrayList();
            LoanLogSpecFiled filed = new LoanLogSpecFiled();
            Optional.ofNullable(postClsLoan.getSubComponentType()).filter(s -> s.contains(BucketConstants.GUARANTEE_FEE)).ifPresent(s -> filed.setUseDoubleGuarantee(true));

            // 在判断哪些分期的逾期阶段发生了变化，需一起传给台账系统
            Collection<ClsTerm> values = preTermMap.values();
            values.forEach(preTerm -> {
                //传给台账系统
                ClsTerm term = termMap.get(preTerm.getTermNo());
                if (!term.getTermStatus().isEnd()) {
                    standingBookCom.generateTermLog(preTerm, term, AdjustType.SHIFT_EXCEED_STATUS, loanAdjustId,
                            null, logUnionShiftId);
                    termNos.add(preTerm.getTermNo());
                }
            });
            standingBookCom.generateLoanLog(preClsLoan, postClsLoan, null, AdjustType.SHIFT_EXCEED_STATUS,
                    loanAdjustId, filed, logUnionShiftId, null, termNos);
            jointLoanService.generateJointLoanSubLoan(logUnionShiftId, postClsLoan);
        }
    }

    /**
     * 构建罚息追回上下文对象
     *
     * @param loan
     * @param clsTerms
     * @return
     */
    private LoanInfo loadLoanInfo(ClsLoan loan, List<ClsTerm> clsTerms) {
        LoanInfo info = new LoanInfo();
        info.setLoan(loan);
        KC.threadLocal.setCurrentOrg(loan.getOrg());

        info.setBatch(true);
        info.setProcessDate(globalManagementService.getSystemStatus().getBatchDate());

        // 合同信息
        ClsLoanAcct contr = contrInquirer.findContrByContrNo(loan.getLoanAcctNo());
        info.setContr(contr);
        //加载产品信息
        paramService.loadProduct(info.getLoan().getProductCd(), info);

        Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
        Map<Integer, BalSheet> balSheetMap = Maps.newHashMap();
        List<ClsTerm> termList = Lists.newArrayList();
        List<ClsTerm> paidOutTermList = new ArrayList<ClsTerm>();
        Integer currTerm = info.getLoan().getTermNo();

        List<String> revokeTermId = clsTerms.stream().map(ClsTerm::getTermId).collect(Collectors.toList());
        List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(loan.getBillNo());
        for (ClsTerm term : allTerms) {
            balSheetMap.put(term.getTermNo(), acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch()));
            termMap.put(term.getTermNo(), term);
            if (revokeTermId.contains(term.getTermId())) {
                termList.add(term);
            }
            if (term.getTermType().isXfrOut()) {
                info.setXfrOutTerm(term);
                continue;
            }
            if (term.getTermStatus().isEnd()) {
                paidOutTermList.add(term);
            }
        }
        termList.remove(info.getXfrOutTerm());
        termList.removeAll(paidOutTermList);

        info.setTermList(termList);
        info.setCurrTerm(termMap.get(currTerm));
        info.setTermMap(termMap);
        info.setBalSheetMap(balSheetMap);
        return info;
    }
}
