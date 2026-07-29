//package cn.caijiajia.loancore.component.service;
//
//import cn.caijiajia.loancore.common.type.LoanEventEnum;
//import cn.caijiajia.loancore.common.type.OverDueStage;
//import cn.caijiajia.loancore.common.type.TermStatus;
//import cn.caijiajia.loancore.common.util.DateUtil;
//import cn.caijiajia.loancore.component.bo.common.LoanBO;
//import cn.caijiajia.loancore.component.bo.common.TermBO;
//import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
//import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
//import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
//import cn.caijiajia.loancore.component.config.Configs;
//import cn.caijiajia.loancore.component.manager.FeeCalculateManager;
//import cn.caijiajia.loancore.component.manager.LedgerManager;
//import cn.caijiajia.loancore.component.manager.LoanManager;
//import cn.caijiajia.loancore.component.manager.TermManager;
//import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
//import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
//import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
//import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
//import cn.caijiajia.loancore.config.parameter.bean.PenParameter;
//import cn.caijiajia.loancore.dal.dao.domain.*;
//import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
//import cn.caijiajia.loancore.function.util.IntegerUtil;
//import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
//import com.google.common.collect.Lists;
//import org.apache.commons.collections4.CollectionUtils;
//import org.apache.commons.lang3.tuple.Pair;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.util.List;
//import java.util.Map;
//import java.util.function.Function;
//
///**
// * <pre>
// * 日切相关服务
// * </pre>
// *
// * @author wangtaotao
// * @date 2024/10/12
// */
//public class DailyService {
//
//    @Autowired
//    private FeeCalculateManager feeCalculateManager;
//    @Autowired
//    private Configs configs;
//    @Autowired
//    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
//    @Autowired
//    private RepayMapperProxy repayMapperProxy;
//    @Autowired
//    private LoanManager loanManager;
//    @Autowired
//    private LedgerManager ledgerManager;
//    @Autowired
//    private TermManager termManager;
//
//    /**
//     * 订单计提
//     */
//    public void loanAccrual(LoanBO loan,
//                            List<TermBO> termList,
//                            LocalDate startTime,
//                            LocalDate endTime,
//                            PenParameter penParameter,
//                            String bizSerial,
//                            LoanDO loanDO,
//                            List<TermDO> termDOList) {
//        // 计算待计提罚息
//        final List<TermBO> originTermList = LoanQueryMapper.INSTANCE.snapshotTermBOList(termList);
//        final Map<String, TermBO> originTermMap = ClsCollectionUtil.toMap(originTermList, TermBO::getTermId);
//
//        List<TermBO> accrualTermList = Lists.newArrayList();
//        termList.forEach(term -> {
//            final Integer accrualPen = feeCalculateManager.calculatorAccrualPen(term, startTime, endTime, penParameter);
//            if (accrualPen > 0) {
//                term.setAcruPen(IntegerUtil.sum(term.getAcruPen(), accrualPen));
//                accrualTermList.add(term);
//            }
//        });
//
//        if (CollectionUtils.isNotEmpty(accrualTermList)) {
//            final LoanBO originLoan = LoanQueryMapper.INSTANCE.snapshotLoan(loan);
//            // 账务码配置
//            final List<LoanCodeConfigDO> loanCodeConfigList = loanCodeRepositoryProxy.queryLoanCodeConfig();
//            final Map<String, LoanCodeConfigDO> loanCodeConfigMap = ClsCollectionUtil.toMap(loanCodeConfigList, LoanCodeConfigDO::getLoanCode, Function.identity());
//            final Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = configs.getLoanEventMappingConfigMap();
//            // 生成账务码
//            LoanCodeInputBO accountingCodeInput = new LoanCodeInputBO();
//            accountingCodeInput.setBizSerial(bizSerial);
//            accountingCodeInput.setUid(loan.getUid());
//            accountingCodeInput.setTransDate(LocalDateTime.of(endTime, LocalTime.now()));
//            accountingCodeInput.setIncomeDate(LocalDateTime.of(endTime, LocalTime.now()));
//            accountingCodeInput.setLoanEventEnum(LoanEventEnum.ACCTING);
//            accountingCodeInput.setLoanEventMappingConfig(loanEventMappingConfigMap.get(LoanEventEnum.ACCTING));
//            accountingCodeInput.setLoanCodeConfigMap(loanCodeConfigMap);
//            accountingCodeInput.setLoanChangeBO(repayMapperProxy.buildLoanChangeBO(originLoan, loan, originTermMap, accrualTermList));
//            final List<LoanCodeDO> loanCodeList = new LoanCodeGenerateService().loanCode(accountingCodeInput);
//            // 根据账务码入账
//            if (CollectionUtils.isNotEmpty(loanCodeList)) {
//                final LoanDO originLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(loanDO);
//                final List<TermDO> originTermDOList = LoanQueryMapper.INSTANCE.snapshotTermDOList(termDOList);
//                final Map<String, TermDO> originTermDOMap = ClsCollectionUtil.toMap(originTermDOList, TermDO::getTermId);
//                LoanCodeOperationService accountingCodeOperationService = new LoanCodeOperationService();
//                LoanWithCode loanWithAccountingCode = new LoanWithCode();
//                loanWithAccountingCode.setClsLoan(loanDO);
//                loanWithAccountingCode.setClsTermList(termDOList);
//                loanWithAccountingCode.setLoanCodeDOS(loanCodeList);
//                loanWithAccountingCode.setLoanCodeConfigMap(loanCodeConfigMap);
//                accountingCodeOperationService.updateLoanByLoanCode(loanWithAccountingCode);
//                // 重新统计分期和订单
//                termDOList.forEach(term -> termManager.statTerm(term, endTime));
//                loanManager.statLoan(loanDO, termDOList);
//                // 产台账
//                final Pair<LoanLogDO, List<TermLogDO>> loanLogDOListPair = ledgerManager.interestAndLateFee(null, originLoanDO, loanDO, originTermDOMap, termDOList);
//            }
//        }
//    }
//
//    /**
//     * 订单出息出费
//     */
//    public void loanAccrualTransfer(LoanBO loan,
//                                    List<TermBO> termList,
//                                    LocalDate endTime,
//                                    String bizSerial,
//                                    LoanDO loanDO,
//                                    List<TermDO> termDOList) {
//        // 计算待计提罚息
//        final List<TermBO> originTermList = LoanQueryMapper.INSTANCE.snapshotTermBOList(termList);
//        final Map<String, TermBO> originTermMap = ClsCollectionUtil.toMap(originTermList, TermBO::getTermId);
//
//        List<TermBO> accrualTermList = Lists.newArrayList();
//        termList.forEach(term -> {
//            if (term.getGraceDate().compareTo(endTime) < 0 && term.getAcruPen() > 0) {
//                final Integer acruPen = term.getAcruPen();
//                // 宽限期外acru结转到ctd
//                term.setCtdPen(IntegerUtil.sum(term.getCtdPen(), acruPen));
//                // 宽限期外ctd结转到还款计划
//                term.setOriginPenalty(IntegerUtil.sum(term.getOriginPenalty(), acruPen));
//                term.setPenalty(IntegerUtil.sum(term.getPenalty(), acruPen));
//                term.setUnpaidPenalty(IntegerUtil.sum(term.getUnpaidPenalty(), acruPen));
//                term.setDueBal(IntegerUtil.sum(term.getDueBal(), acruPen));
//                term.setAcruPen(IntegerUtil.ZERO);
//                if (!term.getTermStatus().isOverdue()) {
//                    final Integer overdueDays = DateUtil.betweenDays(term.getPmtDueDate(), endTime);
//                    term.setTermStatus(TermStatus.O);
//                    term.setOverdueDays(overdueDays);
//                    term.setOverdueStage(OverDueStage.calOverDueStage(overdueDays));
//
//                }
//                accrualTermList.add(term);
//            }
//        });
//
//        if (CollectionUtils.isNotEmpty(accrualTermList)) {
//            final LoanBO originLoan = LoanQueryMapper.INSTANCE.snapshotLoan(loan);
//            // 账务码配置
//            final List<LoanCodeConfigDO> loanCodeConfigList = loanCodeRepositoryProxy.queryLoanCodeConfig();
//            final Map<String, LoanCodeConfigDO> loanCodeConfigMap = ClsCollectionUtil.toMap(loanCodeConfigList, LoanCodeConfigDO::getLoanCode, Function.identity());
//            final Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = configs.getLoanEventMappingConfigMap();
//            // 生成账务码
//            LoanCodeInputBO accountingCodeInput = new LoanCodeInputBO();
//            accountingCodeInput.setBizSerial(bizSerial);
//            accountingCodeInput.setUid(loan.getUid());
//            accountingCodeInput.setTransDate(LocalDateTime.of(endTime, LocalTime.now()));
//            accountingCodeInput.setIncomeDate(LocalDateTime.of(endTime, LocalTime.now()));
//            accountingCodeInput.setLoanEventEnum(LoanEventEnum.ACCTING);
//            accountingCodeInput.setLoanEventMappingConfig(loanEventMappingConfigMap.get(LoanEventEnum.ACCTING));
//            accountingCodeInput.setLoanCodeConfigMap(loanCodeConfigMap);
//            accountingCodeInput.setLoanChangeBO(repayMapperProxy.buildLoanChangeBO(originLoan, loan, originTermMap, accrualTermList));
//            final List<LoanCodeDO> loanCodeList = new LoanCodeGenerateService().loanCode(accountingCodeInput);
//            // 根据账务码入账
//            if (CollectionUtils.isNotEmpty(loanCodeList)) {
//                final LoanDO originLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(loanDO);
//                final List<TermDO> originTermDOList = LoanQueryMapper.INSTANCE.snapshotTermDOList(termDOList);
//                final Map<String, TermDO> originTermDOMap = ClsCollectionUtil.toMap(originTermDOList, TermDO::getTermId);
//                LoanCodeOperationService accountingCodeOperationService = new LoanCodeOperationService();
//                LoanWithCode loanWithAccountingCode = new LoanWithCode();
//                loanWithAccountingCode.setClsLoan(loanDO);
//                loanWithAccountingCode.setClsTermList(termDOList);
//                loanWithAccountingCode.setLoanCodeDOS(loanCodeList);
//                loanWithAccountingCode.setLoanCodeConfigMap(loanCodeConfigMap);
//                accountingCodeOperationService.updateLoanByLoanCode(loanWithAccountingCode);
//                // 重新统计分期和订单
//                termDOList.forEach(term -> termManager.statTerm(term, endTime));
//                loanManager.statLoan(loanDO, termDOList);
//                // 产台账
//                ledgerManager.interestAndLateFee(null, originLoanDO, loanDO, originTermDOMap, termDOList);
//            }
//        }
//    }
//}
