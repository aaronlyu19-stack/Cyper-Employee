package cn.sunline.cls.base.service.tnm.assetTagging;

import cn.sunline.cls.base.facility.common.RepayCommonService;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.interest.IntAcruManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingResp;
import cn.sunline.cls.base.service.context.tag.ClsAssetTagContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.TagKind;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 资产撤标罚息追回
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/12/2
 */
public class TNMAssetTaggingAcruRevokePenFilter extends AbstractProcessFilter<ClsAssetTagContext<TNMAssetTaggingReq, TNMAssetTaggingResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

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
    private TermManager termManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private RepayCommonService repayCommonService;
    @Autowired
    private JointLoanService jointLoanService;

    @Override
    public ExecuteStatus process(ClsAssetTagContext<TNMAssetTaggingReq, TNMAssetTaggingResp> context) {
        TNMAssetTaggingReq req = context.getReqInfo();
        TNMAssetTaggingResp rep = context.getRespInfo();

        ClsLoan loan = context.getClsLoan();
        TagType tagType = context.getTagType();
        ClsLoanTag preClsLoanTag = context.getPreClsLoanTag();
        List<ClsTerm> revokePenTerms = context.getRevokePenTerms();

        try {
            if (CollectionUtils.isNotEmpty(revokePenTerms)) {
                LoanInfo loanInfo = acruRevokePen(tagType, preClsLoanTag, loan, revokePenTerms);
                // 更新订单分期状态
                if (loanInfo != null && loanInfo.getPreClsLoan() != null) {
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
        } catch (Exception e) {
            logger.error(String.format("批次号%s-打标失败,%s", req.getBatchNo(), e.getMessage()), e);
            throw e;
        }

        return ExecuteStatus.CONTINUE;
    }

    /**
     * 兼容未逾期前打出让标的场景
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
        standingBookCom.generateLoanLog(preClsLoan, loan, null, AdjustType.INTEREST_AND_LATE_FEE, loanAdjustId, null, loanAdjustId, null,termNos);
        // 联合贷拆分子借据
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
                    loanAdjustId, filed, logUnionShiftId, null,termNos);
            // 联合贷拆分子借据
            jointLoanService.generateJointLoanSubLoan(logUnionShiftId, postClsLoan);
        }
    }

    /**
     * 罚息追回
     *
     * @param tagType
     * @param preClsLoanTag
     * @param loan
     * @param revokePenTerms
     */
    private LoanInfo acruRevokePen(TagType tagType, ClsLoanTag preClsLoanTag, ClsLoan loan, List<ClsTerm> revokePenTerms) {
        Date lastTagDate = getLastTagDate(tagType, preClsLoanTag);
        if (lastTagDate != null) {
            Date processDate = globalManagementService.getSystemStatus().getBizDateTime();
            int patchDays = KC.date.daysBetween(lastTagDate, processDate) + 1;
            if (patchDays > 0) {
                // 罚息补记
                LoanInfo info = loadLoanInfo(loan, revokePenTerms);
                intAcruManager.acruRevokePenTagRevert(info, patchDays, lastTagDate);
                return info;
            }
        }
        return null;
    }

    /**
     * 获取前一次打标时间
     *
     * @param tagType
     * @param clsLoanTag
     * @return
     */
    private Date getLastTagDate(TagType tagType, ClsLoanTag clsLoanTag) {
        TagKind tagKind = tagType.getTagKind();
        switch (tagKind) {
            case P:
                return Optional.ofNullable(clsLoanTag.getProcessTagTime()).orElse(null);
            case H:
                return Optional.ofNullable(clsLoanTag.getHandleTagTime()).orElse(null);
            default:
                return null;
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
