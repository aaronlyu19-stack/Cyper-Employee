package cn.caijiajia.loancore.component.service.cutday;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.OutAccountBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * desc:
 *出账
 * @author 1+7
 * @date 2024/11/8 10:18 AM
 */
@Component
public class OutAccountService {

    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private JoinMergeService joinMergeService;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;

    public static final LoanEventEnum OUT_ACCOUNT = LoanEventEnum.OUT_ACCOUNT;

    public CutDayResult outAccount(OutAccountBO outAccountBO) {
        String bizSerial = SimpleUUIDUtils.generator();
        LoanDO loanDO = outAccountBO.getLoanDO();
        if (loanDO.getGuarType() != null && loanDO.getGuarType().equals(GuaranteeType.UNSECURED)) {
            return executeOutAccountWithoutGuarantee(outAccountBO, bizSerial);
        }
        if (Indicator.isTrue(loanDO.getIsJointLoan())) {
            // ~ 联合贷处理
            return joinLoanOutAccount(outAccountBO, bizSerial);
        } else {
            // ~ 非联合贷
            return executeOutAccount(outAccountBO, bizSerial);
        }
    }

    /**
     * 联合贷处理
     *
     * @param outAccountBO 出账对象
     * @param bizSerial    流水号
     * @return 出账日切结果
     */
    private CutDayResult joinLoanOutAccount(OutAccountBO outAccountBO, String bizSerial) {
        // ~ 联合贷处理
        List<LoanDO> subLoanDos = outAccountBO.getSubLoanDos();
        List<CutDayResult> subCutDayResult = subLoanDos.stream()
                .map(subLoanDo -> {
                            OutAccountBO subOutAccountBO = buildSubOutAccountBO(outAccountBO, subLoanDo);
                            return executeOutAccount(subOutAccountBO, bizSerial);
                        }
                ).filter(cutDayResult -> Objects.nonNull(cutDayResult) && Objects.nonNull(cutDayResult.getLoanLogDO()))
                .collect(Collectors.toList());
        CutDayResult mianCutDayResult = new CutDayResult();
        if (CollectionUtils.isEmpty(subCutDayResult)) {
            return mianCutDayResult;
        }
        // ~ 执行主借据变更
        joinMergeService.mergeMainLoanAndTerm(mianCutDayResult, outAccountBO, bizSerial, subCutDayResult, OUT_ACCOUNT);
        // ~ 保存tc
        mianCutDayResult.setLoanCodeDOS(subCutDayResult, outAccountBO.getTermDOList(), outAccountBO.getLoanDO());
        mianCutDayResult.setSubLoanLogDOS(subCutDayResult);
        mianCutDayResult.setSubTermLogDOS(subCutDayResult);
        return mianCutDayResult;
    }

    /**
     * 执行非联合贷
     *
     * @param outAccountBO 出账对象
     * @param bizSerial    流水号
     * @return 出账日切结果
     */
    public CutDayResult executeOutAccountWithoutGuarantee(OutAccountBO outAccountBO, String bizSerial) {
        LoanDO loanDO = outAccountBO.getLoanDO();
        List<TermExtDO> termExtDOList = outAccountBO.getTermExtDOList();
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(termExtDOList, TermExtDO::getTermId);
        List<TermDO> outAccountTermList = outAccountBO.getTermDOList();
        outAccountTermList = outAccountTermList.stream()
                .filter(termDO -> !termDO.getTermStatus().isEnd())
                .filter(termDO -> outAccountBO.getBizDate().isAfter(termDO.getPmtDueDate()) && Indicator.Y != termDO.getOutAccount())
                .collect(Collectors.toList());
        ;
        if (CollectionUtils.isEmpty(outAccountTermList)) {
            return new CutDayResult();
        }

        // 构建上期分期BO列表（快照）
        List<TermBO> preTermBoList = convertTermBOS(outAccountTermList, termExtDOMap);
        LoanBO loanBO = LoanQueryMapper.INSTANCE.convertLoan(loanDO);


        // 复制上期数据
        List<TermBO> postTermBoList = LoanQueryMapper.INSTANCE.copyTermBoList(preTermBoList);
        postTermBoList.forEach(termBO -> {
            termBO.setOutAccount(Indicator.Y);
            termBO.setAcctingInterest(0);
            termBO.setOutAccountAt(outAccountBO.getBizDate());
        });
        LoanChangeBO loanChangeBO = LoanCodeServiceUtil.buildLoanChangeBO(loanBO, loanBO, preTermBoList, postTermBoList);
        LoanCodeInputBO loanCodeInputBO = buildLoanCodeInputBONew(outAccountBO, bizSerial, loanChangeBO);
        // 生成tc
        List<LoanCodeDO> loanCodeDOS = new LoanCodeGenerateService().loanCode(loanCodeInputBO);

        List<TermDO> preTermDos = LoanQueryMapper.INSTANCE.snapshotTermDOList(outAccountTermList);
        List<TermExtDO> preTermExtDOS = LoanQueryMapper.INSTANCE.snapshotTermExtDOList(termExtDOList);

        buildLoanWithCode(outAccountBO, loanDO, outAccountTermList, termExtDOMap, loanCodeDOS);

        outAccountTermList.forEach(termDO -> {
            termDO.setOutAccountAt(outAccountBO.getBizDate());
        });

        LedgerSeqDO ledgerSeq = ledgerManager.getNextLedgerSeq(loanDO.getUid(), loanDO.getBillNo());
        // 创建借据日志记录
        final LoanLogDO loanLog = ledgerManager.generateLoanLogWithSpecFiled(
                bizSerial,
                LoanEventEnum.OUT_ACCOUNT,
                loanDO,
                loanDO,
                ledgerSeq,
                null,
                ClsCollectionUtil.extractDistinctToList(loanCodeDOS, LoanCodeDO::getTermNo),LocalDateTime.now());
        // 创建分期日志记录
        Map<String, TermDO> preTermDOMap = ClsCollectionUtil.toMap(preTermDos, TermDO::getTermId);
        Map<String, TermExtDO> preTermExtDOMap = ClsCollectionUtil.toMap(preTermExtDOS, TermExtDO::getTermId);

        // 提取受账务码影响的期数，只生成受影响分期termLog
        List<Integer> affectedTermNos = ClsCollectionUtil.extractDistinctToList(loanCodeDOS, LoanCodeDO::getTermNo);
        List<TermLogDO> termLogs = outAccountTermList.stream()
                .filter(term -> affectedTermNos.contains(term.getTermNo()))
                .map(term -> ledgerManager.generateTermLog(
                        loanLog,
                        preTermDOMap.get(term.getTermId()),
                        term,
                        null,
                        preTermExtDOMap.get(term.getTermId()),
                        termExtDOMap.get(term.getTermId())
                )).collect(Collectors.toList());
        // 创建分期扩展日志记录
        List<TermExtLogDO> termExtLogs = termLogs.stream()
                .filter(Objects::nonNull)
                .map(termLog -> ledgerManager.generateTermExtLog(
                        preTermExtDOMap.get(termLog.getTermId()),
                        termExtDOMap.get(termLog.getTermId()),
                        termLog
                )).collect(Collectors.toList());
        return CutDayResult.builder()
                .loanCodeDOS(loanCodeDOS)
                .loanLogDO(loanLog)
                .termLogDOS(termLogs)
                .termExtLogDOList(termExtLogs)
                .build();
    }

    private void buildLoanWithCode(OutAccountBO outAccountBO, LoanDO loanDO, List<TermDO> outAccountTermList, Map<String, TermExtDO> preTermExtDOMap, List<LoanCodeDO> loanCodeDOS) {
        LoanWithCode loanWithAccountingCode = new LoanWithCode();
        loanWithAccountingCode.setClsLoan(loanDO);
        loanWithAccountingCode.setClsTermList(outAccountTermList);
        loanWithAccountingCode.setClsTermExtMap(preTermExtDOMap);
        loanWithAccountingCode.setLoanCodeDOS(loanCodeDOS);
        loanWithAccountingCode.setLoanCodeConfigMap(outAccountBO.getLoanCodeConfigMap());
        loanCodeOperationService.updateLoanByLoanCode(loanWithAccountingCode);
    }

    private static List<TermBO> convertTermBOS(List<TermDO> preTermDOList, Map<String, TermExtDO> preTermExtDOMap) {
        return preTermDOList.stream()
                .map(preTerm -> LoanQueryMapper.INSTANCE.convertTerm(preTerm, preTermExtDOMap.get(preTerm.getTermId())))
                .collect(Collectors.toList());
    }


    /**
     * 执行出账
     *
     * @param outAccountBO 出账对象
     * @param bizSerial    流水号
     * @return 出账日切结果
     */
    private CutDayResult executeOutAccount(OutAccountBO outAccountBO, String bizSerial) {
        List<TermDO> outAccountTermList = outAccountBO.getTermDOList().stream().filter(termDO -> !termDO.getTermStatus().isEnd())
                .filter(termDO -> outAccountBO.getBizDate().isAfter(termDO.getPmtDueDate()) && Indicator.Y != termDO.getOutAccount()).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(outAccountTermList)) {
            return new CutDayResult();
        }

        // 记录变更前借据分期快照
        LoanDO preLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(outAccountBO.getLoanDO());
        List<TermDO> preTermDOList = LoanQueryMapper.INSTANCE.snapshotTermDOList(outAccountTermList);


        // 出账数据更新
        outAccountTermList.forEach(termDO -> {
            termDO.setOutAccount(Indicator.Y);
            termDO.setAcctingInt(0);
            termDO.setOutAccountAt(outAccountBO.getBizDate());
        });
        LoanCodeInputBO loanCodeInputBO = buildLoanCodeInputBO(bizSerial, outAccountBO, preTermDOList, outAccountTermList);
        List<LoanCodeDO> loanCodeDOS = new LoanCodeGenerateService().loanCode(loanCodeInputBO).stream()
                .peek(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.NORMAL.name()))
                .collect(Collectors.toList());
        // 更新借据变更序列号
        LedgerSeqDO ledgerSeqDO = outAccountBO.getCurrentLedgerSeqMap().get(outAccountBO.getLoanDO().getBillNo());
        LedgerManager.plusEventId(ledgerSeqDO);
        // 生成变更log
        Pair<LoanLogDO, List<TermLogDO>> pair = ledgerManager.getChangeLogPair(bizSerial, OUT_ACCOUNT, preLoanDO, preTermDOList,
                ledgerSeqDO, outAccountBO.getLoanDO(), outAccountTermList);
        return CutDayResult.builder().loanCodeDOS(loanCodeDOS).loanLogDO(pair.getLeft()).termLogDOS(pair.getRight()).build();
    }


    private static LoanCodeInputBO buildLoanCodeInputBO(String bizSerial, OutAccountBO outAccountBO, List<TermDO> preAccountTermList, List<TermDO> outAccountTermList) {
        List<TermChangeBO> termChangeBOS = buildTermChangeBOS(preAccountTermList, outAccountTermList);
        LoanDO loanDO = outAccountBO.getLoanDO();
        LoanChangeBO loanChangeBO = LoanChangeBO.builder()
                .termChangeBOS(termChangeBOS)
                .billNo(loanDO.getBillNo())
                .assetId(loanDO.getAssetId())
                .productCd(loanDO.getProductCd())
                .channel(loanDO.getChannel())
                .preCutDayExceedStatus(OverDueStage.safeName(loanDO.getCutOverDueStage()))
                .postCutDayExceedStatus(OverDueStage.safeName(loanDO.getCutOverDueStage()))
                .build();
        return LoanCodeInputBO.builder()
                .loanChangeBO(loanChangeBO)
                .loanCodeConfigMap(outAccountBO.getLoanCodeConfigMap())
                .loanEventEnum(OUT_ACCOUNT)
                .uid(loanDO.getUid())
                .loanEventMappingConfig(outAccountBO.getLoanEventMappingConfig())
                .bizSerial(bizSerial)
                .incomeDate(LocalDateTime.now())
                .transDate(LocalDateUtil.nowWithTargetDate(outAccountBO.getBizDate()))
                .build();
    }

    private static List<TermChangeBO> buildTermChangeBOS(List<TermDO> preAccountTermList, List<TermDO> outAccountTermList) {
        return outAccountTermList.stream().map(postTermDO -> {
            TermDO preTerm = preAccountTermList.stream()
                    .filter(e -> e.getTermNo().equals(postTermDO.getTermNo()))
                    .findFirst().orElseThrow(RuntimeException::new);
            List<TermComponentChangeBO> changeBOS = LoanAmtReflectionUtil.buildNewTermChangeBO(preTerm, postTermDO);
            return TermChangeBO.builder()
                    .termNo(postTermDO.getTermNo())
                    .billNo(postTermDO.getBillNo())
                    .termId(postTermDO.getTermId())
                    .termComponentChangeBOS(changeBOS)
                    .preOutAccountStatus(Indicator.N)
                    .postOutAccountStatus(postTermDO.getOutAccount())
                    .preCompensatedStatus(postTermDO.getCompensated())
                    .postCompensatedStatus(postTermDO.getCompensated())
                    .preBuybackStatus(postTermDO.getBuyback())
                    .postBuybackStatus(postTermDO.getBuyback())
                    .preOwnedOrg(preTerm.getOwnedOrg())
                    .postOwnedOrg(postTermDO.getOrg())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 构建子出账对象
     *
     * @param mainOutAccountingBo 出账对象
     * @param subLoanDO           子借据
     * @return 子出账对象
     */
    private static OutAccountBO buildSubOutAccountBO(OutAccountBO mainOutAccountingBo, LoanDO subLoanDO) {
        OutAccountBO outAccountBO = new OutAccountBO();
        Map<String, List<TermDO>> subTemMap = mainOutAccountingBo.getSubTemMap();
        outAccountBO.setBizDate(mainOutAccountingBo.getBizDate());
        outAccountBO.setLoanDO(subLoanDO);
        outAccountBO.setTermDOList(subTemMap.get(subLoanDO.getBillNo()));
        outAccountBO.setLoanCodeConfigMap(mainOutAccountingBo.getLoanCodeConfigMap());
        outAccountBO.setLoanEventMappingConfig(mainOutAccountingBo.getLoanEventMappingConfig());
        outAccountBO.setCurrentLedgerSeqMap(mainOutAccountingBo.getCurrentLedgerSeqMap());
        return outAccountBO;
    }

    /**
     * 构建出账入账入参
     *
     * @param outAccountBO 出账对象
     * @param adjustId     调整单号
     * @param loanChangeBO 账务事件变更明细
     * @return 出账入参
     */
    private LoanCodeInputBO buildLoanCodeInputBONew(OutAccountBO outAccountBO, String adjustId, LoanChangeBO loanChangeBO) {
        LoanCodeInputBO accountingCodeInput = new LoanCodeInputBO();
        accountingCodeInput.setBizSerial(adjustId);
        accountingCodeInput.setUid(outAccountBO.getLoanDO().getUid());
        accountingCodeInput.setTransDate(LocalDateTime.now());
        accountingCodeInput.setIncomeDate(LocalDateTime.now());
        accountingCodeInput.setLoanEventEnum(LoanEventEnum.OUT_ACCOUNT);
        accountingCodeInput.setLoanEventMappingConfig(outAccountBO.getLoanEventMappingConfig());
        accountingCodeInput.setLoanCodeConfigMap(outAccountBO.getLoanCodeConfigMap());
        // 账务事件变更明细
        accountingCodeInput.setLoanChangeBO(loanChangeBO);
        return accountingCodeInput;
    }

}
