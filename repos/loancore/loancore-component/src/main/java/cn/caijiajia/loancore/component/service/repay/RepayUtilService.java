package cn.caijiajia.loancore.component.service.repay;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.trial.RepayTrialType;
import cn.caijiajia.loancore.component.util.AssetTagReflection;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.config.parameter.bean.JointLoanConfig;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import cn.caijiajia.loancore.repository.dto.SubRepayDTO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.loancore.function.util.ClsCollectionUtil.addAllIfNotNull;

/**
 * 还款工具类
 *
 * @author yinjiaqi
 */
@Service
public class RepayUtilService {

    @Autowired
    private RepayMapperProxy repayMapperProxy;
    @Autowired
    private OrderManager orderManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private LoanCodeServiceUtil loanCodeServiceUtil;

    /**
     * 提前结清回灌
     *
     * @param originLoanBOList 待回灌的
     * @return 提前结清回灌
     */
    public List<RepayLoanBO> rechargeRepayLoan(List<RepayLoanBO> originLoanBOList) {
        return originLoanBOList.stream().filter(it -> it.getRecharge() == Indicator.Y).collect(Collectors.toList());
    }

    /**
     * @param originLoanBOList originLoanBOList
     * @param originLoanBOList 待回灌的
     * @return List<RepayLoanBO>
     * @return 非提前结清回灌
     */
    public List<RepayLoanBO> noneRechargeRepayLoan(List<RepayLoanBO> originLoanBOList) {
        return originLoanBOList.stream().filter(it -> it.getRecharge() != Indicator.Y).collect(Collectors.toList());
    }

    /**
     * 订单还款
     *
     * @param originLoanBOList 待还款的
     * @return 订单还款
     */
    public static Map<RepaySceneEnum, List<RepayLoanBO>> orderRepayLoan(List<RepayLoanBO> originLoanBOList) {
        Map<RepaySceneEnum, List<RepayLoanBO>> resultMap = Maps.newHashMap();
        for (RepayLoanBO repayLoanBO : originLoanBOList) {
            Map<RepaySceneEnum, List<RepayTermBO>> groupMap = repayLoanBO.getRepayTermList().stream().collect(Collectors.groupingBy(RepayTermBO::getRepaySceneEnum));
            for (Map.Entry<RepaySceneEnum, List<RepayTermBO>> entry : groupMap.entrySet()) {
                final RepaySceneEnum key = entry.getKey();
                RepayLoanBO newRepayLoanBO = RepayMapper.INSTANCE.copyRepayLoanBO(repayLoanBO);
                newRepayLoanBO.setRepayTermList(entry.getValue());
                resultMap.putIfAbsent(key, Lists.newArrayList());
                resultMap.get(key).add(newRepayLoanBO);
            }
        }
        return resultMap;
    }

    /**
     * 还款试算类型
     *
     * @param repayOrderContext 订单还款上下文
     * @return 还款试算类型
     */
    public static RepayTrialType repayTrialType(RepayOrderContext repayOrderContext) {
        RepayLoanBO repayLoanBO = repayOrderContext.getRepayLoanBO();
        if (repayLoanBO.getRecharge() == Indicator.Y) {
            return RepayTrialType.ALL_RECHARGE;
        }
        //已经按照模式分组，所以获取第一个就可以
        RepaySceneEnum repaySceneEnum = repayLoanBO.getRepayTermList().get(0).getRepaySceneEnum();
        //灵活还款&&提前结清 修改成灵活还款
        if (repayOrderContext.getLoanBO().getFreeRepay() == Indicator.Y && repaySceneEnum == RepaySceneEnum.EARLY_SETTLE) {
            return RepayTrialType.FREE_REPAY;
        }
        return RepayTrialType.instance(repaySceneEnum);
    }

    /**
     * 获取还款试算类型
     *
     * @param repayTermBOList 还款计划
     * @param termBOS         账单信息
     * @param repayDate       还款日期
     * @return 还款试算类型
     */
    public static Map<RepaySceneEnum, Set<Integer>> repaySceneEnum(List<RepayTermBO> repayTermBOList,
                                                                   List<TermBO> termBOS,
                                                                   LocalDate repayDate) {
        Map<Integer, TermBO> termBOMap = termBOS.stream().filter(it -> LoanAmtReflectionUtil.totalUnpaidAmt(it) > 0).collect(Collectors.toMap(TermBO::getTermNo, Function.identity()));
        repayTermBOList.forEach(it -> ExceptionUtils.checkArgument(termBOMap.containsKey(it.getTermNo()), "分期已结清"));
        Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = Maps.newHashMap();
        //第一优先级 计算逾期
        Set<Integer> overdueTerms = overdueTerms(repayTermBOList, termBOMap, repayDate);
        if (CollectionUtils.isNotEmpty(overdueTerms)) {
            repaySceneEnumSetMap.put(RepaySceneEnum.OVERDUE_REPAY, overdueTerms);
        }
        //第二优先级 计算提前结清
        Set<Integer> earlySettleTerms = earlySettle(repayTermBOList, termBOMap, repayDate);
        if (CollectionUtils.isNotEmpty(earlySettleTerms)) {
            repaySceneEnumSetMap.put(RepaySceneEnum.EARLY_SETTLE, earlySettleTerms);
            return repaySceneEnumSetMap;
        }

        //到期还款
        repaySceneEnumSetMap.put(RepaySceneEnum.DUE_REPAY, dueRepay(repayTermBOList, termBOMap, repayDate));

        //排序
        repayTermBOList.sort(Comparator.comparingInt(RepayTermBO::getTermNo));
        Optional<TermBO> currentOpt = termBOS.stream().filter(it -> it.getPmtDueDate().isAfter(repayDate) || it.getPmtDueDate().isEqual(repayDate)).findFirst();
        if (currentOpt.isPresent()) {
            //提前还当期
            repaySceneEnumSetMap.put(RepaySceneEnum.EARLY_REPAY, earlyRepay(repayTermBOList, termBOMap, repayDate, currentOpt.get()));
            //提前还未来期
            repaySceneEnumSetMap.put(RepaySceneEnum.AFTER_EARLY_REPAY, afterEarlyRepay(repayTermBOList, termBOMap, repayDate, currentOpt.get()));
        }
        return repaySceneEnumSetMap;

    }

    /**
     * 校验订单是否都存在
     * 校验订单状态是否已结清
     * 校验分期是否都存在
     * 校验是否跳期还款
     * 校验是否存在已结清分期
     * 校验回灌明细金额
     *
     * @param loanMap 订单
     * @param termMap 分期
     * @param repayBO 还款
     */
    public static void repayCommonCheck(Map<String, LoanBO> loanMap, Map<String, List<TermBO>> termMap, RepayBO repayBO) {
        List<RepayLoanBO> repayLoanBOList = repayBO.getRepayLoanList();
        String repaySerialNo = repayBO.getRepaySerialNo();
        List<String> billNoList = repayLoanBOList.stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        // 校验订单
        List<String> notExistBills = billNoList.stream().filter(e -> !loanMap.containsKey(e)).collect(Collectors.toList());
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(loanMap) && CollectionUtils.isEmpty(notExistBills), String.format("还款流水:%s, 订单%s 不存在", repaySerialNo, notExistBills));
        loanMap.values().forEach(loanBO -> ExceptionUtils.checkArgument(!loanBO.getLoanStatus().isEnd(), String.format("还款流水:%s, 订单%s, 订单已结清", repaySerialNo, loanBO.getBillNo())));
        // 校验分期
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(termMap), String.format("还款流水:%s, 分期不存在", repaySerialNo));
        final List<String> allTermIdList = termMap.values().stream().flatMap(Collection::stream).map(TermBO::getTermId).collect(Collectors.toList());
        List<String> termIdList = repayLoanBOList.stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream).map(RepayTermBO::getTermId).distinct().collect(Collectors.toList());
        termIdList.forEach(termId -> ExceptionUtils.checkArgument(allTermIdList.contains(termId), String.format("还款流水:%s, 分期%s 不存在", repaySerialNo, termId)));
        // 结清校验
        RepayUtilService.settleCheck(termMap, termIdList, repayLoanBOList, repaySerialNo);
        // 跳期校验
        RepayUtilService.repaySkipCheck(termMap, repayLoanBOList, repaySerialNo, repayBO.getTrial());
        //回灌校验
        RepayUtilService.repayRechargeCheck(termMap, repayLoanBOList, repaySerialNo);
        // 回灌明细金额校验
        RepayUtilService.validateRechargeAmount(repaySerialNo, repayBO.getRepayAmount(), repayBO.getRepayLoanList());
    }

    /**
     * 校验回灌的分期入账明细是否存在。
     *
     * @param termMap         分期
     * @param repayLoanBOList 还款
     * @param repaySerialNo   还款流水
     */
    private static void repayRechargeCheck(Map<String, List<TermBO>> termMap, List<RepayLoanBO> repayLoanBOList, String repaySerialNo) {
        repayLoanBOList.forEach(repayLoanBO -> {
            List<RepayTermRechargeBO> repayTermRechargeList = repayLoanBO.getRepayTermRechargeList();
            if (CollectionUtils.isNotEmpty(repayTermRechargeList)) {
                List<TermBO> termBOS = termMap.get(repayLoanBO.getBillNo());
                repayTermRechargeList.forEach(repayTermRecharge -> {
                    final TermBO termBO = termBOS.stream().filter(it -> repayTermRecharge.getTermNo().equals(it.getTermNo())).findFirst().orElse(null);
                    ExceptionUtils.checkArgument(termBO != null, String.format("还款流水:%s, 订单号:%s, 回灌分期不存在", repaySerialNo, repayLoanBO.getBillNo()));
                });
            }
        });
    }

    /**
     * 校验跳期还款
     *
     * @param termMap         分期
     * @param repayLoanBOList 还款
     * @param repaySerialNo   还款流水
     * @param trial           是否试算
     */
    private static void repaySkipCheck(Map<String, List<TermBO>> termMap, List<RepayLoanBO> repayLoanBOList, String repaySerialNo, Indicator trial) {
        repayLoanBOList.forEach(repayLoanBO -> {
            final String billNo = repayLoanBO.getBillNo();
            final List<TermBO> currentTermBOList = termMap.get(billNo);
            ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(currentTermBOList), String.format("还款流水:%s, 订单号:%s, 分期不存在", repaySerialNo, billNo));
            // 总分期1、2、3，还1、3期
            repayTermContinuousCheck(repaySerialNo, repayLoanBO, currentTermBOList);
            if (!Indicator.Y.equals(trial)) {
                // 总分期1、2、3，还2、3期(试算场景允许)
                repayTermSkipCheck(repaySerialNo, repayLoanBO, currentTermBOList);
            }
        });
    }

    /**
     * 校验跳期还款,总分期1、2、3，还1、3期
     *
     * @param repaySerialNo 还款流水
     * @param repayLoanBO   订单
     */
    private static void repayTermContinuousCheck(String repaySerialNo, RepayLoanBO repayLoanBO, List<TermBO> currentTermBOList) {
        // 本次还款分期
        List<String> repayTermNos = repayLoanBO.getRepayTermList().stream().map(RepayTermBO::getTermId).collect(Collectors.toList());
        final String minRepayTermId = repayTermNos.stream().min(String::compareTo)
                .orElseThrow(() -> new LoanBizException(ErrorResponseEnum.REPAY_LOAN_ERROR, String.format("还款流水:%s, 订单号:%s, 还款分期非法", repaySerialNo, repayLoanBO.getBillNo())));
        final String maxRepayTermId = repayTermNos.stream().max(String::compareTo)
                .orElseThrow(() -> new LoanBizException(ErrorResponseEnum.REPAY_LOAN_ERROR, String.format("还款流水:%s, 订单号:%s, 还款分期非法", repaySerialNo, repayLoanBO.getBillNo())));
        List<TermBO> allNoSettleTerms = currentTermBOList.stream()
                .filter(term -> !term.getTermStatus().isEnd())
                .filter(term -> term.getTermId().compareTo(minRepayTermId) >= 0 && term.getTermId().compareTo(maxRepayTermId) <= 0).collect(Collectors.toList());
        boolean repaySkip = allNoSettleTerms.size() != repayLoanBO.getRepayTermList().size();
        ExceptionUtils.checkArgument(!repaySkip, String.format("还款流水:%s, 订单号:%s, 还款分期不连续,还款分期：%s", repaySerialNo, repayLoanBO.getBillNo(), repayTermNos));
    }

    /**
     * 校验跳期还款,总分期1、2、3，还2、3期
     *
     * @param repaySerialNo     还款流水
     * @param repayLoanBO       订单
     * @param currentTermBOList 当前订单的分期
     */
    private static void repayTermSkipCheck(String repaySerialNo, RepayLoanBO repayLoanBO, List<TermBO> currentTermBOList) {
        String minRepayTermId = repayLoanBO.getRepayTermList().stream().map(RepayTermBO::getTermId).min(String::compareTo).orElseThrow(() -> new LoanBizException(ErrorResponseEnum.REPAY_LOAN_ERROR, String.format("还款流水:%s, 订单号:%s, 还款分期非法", repaySerialNo, repayLoanBO.getBillNo())));
        String minTerm = currentTermBOList.stream().filter(termBO -> !termBO.getTermStatus().isEnd()).map(TermBO::getTermId).min(String::compareTo).orElseThrow(() -> new LoanBizException(ErrorResponseEnum.REPAY_LOAN_ERROR, String.format("还款流水:%s, 订单号:%s, 还款分期非法", repaySerialNo, repayLoanBO.getBillNo())));
        ExceptionUtils.checkArgument(minTerm.equals(minRepayTermId), String.format("还款流水:%s, 订单号:%s, 跳期还款", repaySerialNo, repayLoanBO.getBillNo()));
    }

    /**
     * 校验结清
     *
     * @param termMap         分期
     * @param termIdList      待结清的期数
     * @param repayLoanBOList 还款
     * @param repaySerialNo   还款流水
     */
    private static void settleCheck(Map<String, List<TermBO>> termMap, List<String> termIdList, List<RepayLoanBO> repayLoanBOList, String repaySerialNo) {
        repayLoanBOList.forEach(repayLoanBO -> {
            final List<TermBO> currentTermBOList = termMap.get(repayLoanBO.getBillNo());
            List<String> settleTermList = currentTermBOList.stream()
                    .filter(termBO -> termIdList.contains(termBO.getTermId()))
                    .filter(termBO -> termBO.getTermStatus().isEnd())
                    .map(TermBO::getTermId)
                    .collect(Collectors.toList());

            ExceptionUtils.checkArgument(CollectionUtils.isEmpty(settleTermList), String.format("还款流水:%s, 订单号:%s, 存在已结清分期 %s", repaySerialNo, repayLoanBO.getBillNo(), settleTermList));
        });
    }

    /**
     * 校验回灌明细金额
     *
     * @param repaySerialNo 还款流水号
     * @param repayAmount   还款总金额
     * @param repayLoanList 还款订单列表
     */
    public static void validateRechargeAmount(String repaySerialNo,
                                              Integer repayAmount,
                                              List<RepayLoanBO> repayLoanList) {
        // 非回灌订单无需校验
        if (Objects.isNull(repayAmount) || CollectionUtils.isEmpty(repayLoanList)) {
            return;
        }

        // 1. 过滤出有回灌明细的还款订单
        List<RepayLoanBO> validRepayLoans = repayLoanList.stream()
                .filter(loan -> CollectionUtils.isNotEmpty(loan.getRepayTermRechargeList()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(validRepayLoans)) {
            return;
        }

        // 2. 计算回灌明细总金额
        int totalRechargeAmount = calculateTotalRechargeAmount(validRepayLoans);

        // 3. 校验金额是否一致
        ExceptionUtils.checkArgument(repayAmount == totalRechargeAmount,
                String.format("还款流水:%s, 回灌订单还款总金额:%s, 回灌分期还款总金额:%s", repaySerialNo, repayAmount, totalRechargeAmount));
    }

    /**
     * 计算回灌明细总金额
     */
    private static int calculateTotalRechargeAmount(List<RepayLoanBO> validRepayLoans) {
        return validRepayLoans.stream()
                .map(RepayLoanBO::getRepayTermRechargeList)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .mapToInt(RepayTermRechargeBO::getAmounts)
                .sum();
    }

    /**
     * 获取逾期的期数
     *
     * @param repayTermBOList 待还款的期数
     * @param termBOMap       当前订单的期数
     * @param repayDate       还款日期
     * @return 逾期的期数
     */
    private static Set<Integer> overdueTerms(List<RepayTermBO> repayTermBOList,
                                             Map<Integer, TermBO> termBOMap,
                                             LocalDate repayDate) {
        return repayTermBOList.stream().map(RepayTermBO::getTermNo).filter(termNo -> {
            TermBO termBO = termBOMap.get(termNo);
            return termBO.getPmtDueDate().isBefore(repayDate);
        }).collect(Collectors.toSet());
    }

    /**
     * 获取提前结清的期数
     *
     * @param repayTermBOList 待还款的期数
     * @param termBOMap       当前订单的期数
     * @param repayDate       还款日期
     * @return 提前结清的期数
     */
    private static Set<Integer> earlySettle(List<RepayTermBO> repayTermBOList,
                                            Map<Integer, TermBO> termBOMap,
                                            LocalDate repayDate) {
        //最后一期的到期还款
        if (repayTermBOList.size() == 1 && termBOMap.get(repayTermBOList.get(0).getTermNo()).getPmtDueDate().equals(repayDate)) {
            return Sets.newHashSet();
        }
        boolean allTermRepay = termBOMap.size() == repayTermBOList.size();
        if (allTermRepay) {
            return repayTermBOList.stream().map(RepayTermBO::getTermNo).filter(termNo -> {
                TermBO termBO = termBOMap.get(termNo);
                return termBO.getPmtDueDate().isAfter(repayDate) || termBO.getPmtDueDate().isEqual(repayDate);
            }).collect(Collectors.toSet());
        }
        return Sets.newHashSet();

    }

    /**
     * 获取提前还款的期数
     *
     * @param repayTermBOList 待还款的期数
     * @param termBOMap       当前订单的期数
     * @param repayDate       还款日期
     * @param current         当前期数
     * @return 提前还款的期数
     */
    private static Set<Integer> earlyRepay(List<RepayTermBO> repayTermBOList,
                                           Map<Integer, TermBO> termBOMap,
                                           LocalDate repayDate,
                                           TermBO current) {
        for (RepayTermBO repayItem : repayTermBOList) {
            TermBO termBO = termBOMap.get(repayItem.getTermNo());
            if (current.getTermNo().equals(repayItem.getTermNo()) && repayDate.isBefore(termBO.getPmtDueDate())) {
                return Sets.newHashSet(termBO.getTermNo());
            }
        }
        return Sets.newHashSet();
    }

    /**
     * 获取到期还款的期数
     *
     * @param repayTermBOList 待还款的期数
     * @param termBOMap       当前订单的期数
     * @param repayDate       还款日期
     * @return 到期还款的期数
     */
    private static Set<Integer> dueRepay(List<RepayTermBO> repayTermBOList,
                                         Map<Integer, TermBO> termBOMap,
                                         LocalDate repayDate) {
        for (RepayTermBO repayItem : repayTermBOList) {
            TermBO termBO = termBOMap.get(repayItem.getTermNo());
            if (termBO.getPmtDueDate().equals(repayDate)) {
                return Sets.newHashSet(termBO.getTermNo());
            }
        }
        return Sets.newHashSet();
    }

    /**
     * 获取提前还款的期数
     *
     * @param repayTermBOList 待还款的期数
     * @param termBOMap       当前订单的期数
     * @param repayDate       还款日期
     * @param current         当前期数
     * @return 提前还款的期数
     */
    private static Set<Integer> afterEarlyRepay(List<RepayTermBO> repayTermBOList,
                                                Map<Integer, TermBO> termBOMap,
                                                LocalDate repayDate,
                                                TermBO current) {
        return repayTermBOList.stream().filter(it -> {
            TermBO termBO = termBOMap.get(it.getTermNo());
            return it.getTermNo().compareTo(current.getTermNo()) > 0 && repayDate.isBefore(termBO.getPmtDueDate());
        }).map(RepayTermBO::getTermNo).collect(Collectors.toSet());
    }

    /**
     * 基于变更前、后分期，产生
     *
     * @param loanMap     loanMap
     * @param preTermMap  preTermMap
     * @param postTermMap postTermMap
     * @param repayBO     还款对象
     * @param termTagMap   termTagMap
     * @return LoanChangeBO
     */
    public List<LoanChangeBO> transferChangeBOMap(Map<String, LoanBO> loanMap, Map<String, List<TermBO>> preTermMap,
                                                  Map<String, List<TermBO>> postTermMap, RepayBO repayBO,
                                                  Map<String, List<TermTagBo>> termTagMap) {
        // 原始分期对象，按termId分组
        Map<String, TermBO> origTermsMap = preTermMap.values().stream().flatMap(List::stream).collect(Collectors.toMap(TermBO::getTermId, val -> val));
        Map<String, TermBO> origCurrentTermsMap = postTermMap.values().stream().flatMap(List::stream).collect(Collectors.toMap(TermBO::getTermId, val -> val));
        Map<String, TermTagBo> termTagBoMap = Maps.newHashMap();
        if(MapUtils.isNotEmpty(termTagMap)){
            termTagBoMap.putAll(termTagMap.values()
                    .stream().flatMap(List::stream)
                    .collect(Collectors.toMap(TermTagBo::getTermId, Function.identity())));
        }
        if (repayBO != null) {
            // 本次实际还款分期
            List<String> repayTermIds = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream).map(RepayTermBO::getTermId).collect(Collectors.toList());
            // 出账/代偿 处理
            origTermsMap.values().stream().filter(term -> repayTermIds.contains(term.getTermId())).forEach(term -> updateTermStatusData(origCurrentTermsMap.get(term.getTermId()), repayBO.getLoanEventEnum()));
        }

        Map<String, List<TermChangeBO>> termChangeBoMap = origTermsMap.values().stream().map(preTerm -> {
            TermBO postTerm = origCurrentTermsMap.get(preTerm.getTermId());
//            updateTermStatusData(postTerm, repayBO.getLoanEventEnum());
            List<TermComponentChangeBO> changeBOS = LoanAmtReflectionUtil.buildNewTermChangeBO(preTerm, postTerm);
            TermChangeBO termChangeBO = TermChangeBO.builder()
                    .termNo(preTerm.getTermNo())
                    .billNo(preTerm.getBillNo())
                    .termId(preTerm.getTermId())
                    .termComponentChangeBOS(changeBOS)
                    .preOutAccountStatus(ObjectUtils.defaultIfNull(preTerm.getOutAccount(), Indicator.N))
                    .postOutAccountStatus(postTerm.getOutAccount())
                    .preCompensatedStatus(ObjectUtils.defaultIfNull(preTerm.getCompensated(), CompensateStatus.N))
                    .postCompensatedStatus(ObjectUtils.defaultIfNull(postTerm.getCompensated(), CompensateStatus.N))
                    .preBuybackStatus(ObjectUtils.defaultIfNull(preTerm.getBuyback(), BuybackStatus.N))
                    .postBuybackStatus(ObjectUtils.defaultIfNull(postTerm.getBuyback(), BuybackStatus.N))
                    .preDueLabel(preTerm.getDueLabel())
                    .preActualLabel(preTerm.getActualLabel())
                    .postDueLabel(postTerm.getDueLabel())
                    .postActualLabel(postTerm.getActualLabel())
                    .preOwnedOrg(preTerm.getOwnedOrg())
                    .postOwnedOrg(postTerm.getOwnedOrg())
                    .build();
            TermTagBo termTagBo = termTagBoMap.get(preTerm.getTermId());
            if(Objects.nonNull(termTagBo)){
                List<TagChangeBO> tagChangeBOS = AssetTagReflection.buildTagChangeBO(termTagBo, termTagBo);
                termChangeBO.setTermTagChangeBOS(tagChangeBOS);
            }
            preTerm.setOutAccount(postTerm.getOutAccount());
            preTerm.setCompensated(postTerm.getCompensated());
            preTerm.setBuyback(postTerm.getBuyback());
            preTerm.setDueLabel(postTerm.getDueLabel());
            preTerm.setActualLabel(postTerm.getActualLabel());
            return termChangeBO;
        }).collect(Collectors.groupingBy(TermChangeBO::getBillNo));
        return repayMapperProxy.copyTermChangeBOMap(loanMap, termChangeBoMap);
    }


    /**
     * 合并子订单还款结果
     *
     * @param subRepayIncomeResult 子订单还款结果
     * @param loanMap              loanMap
     * @param termMap              termMap
     * @return 合并后的订单还款结果
     */
    public static Map<String, List<LoanChangeBO>> transferMainIncomeResult(Map<String, List<LoanChangeBO>> subRepayIncomeResult,
                                                                           Map<String, LoanBO> loanMap,
                                                                           Map<String, List<TermBO>> termMap) {
        return subRepayIncomeResult.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entryResult -> {
            List<LoanChangeBO> subLoanChangeBos = entryResult.getValue();
            return mergeLoanChangeBOS(subLoanChangeBos, loanMap, termMap);
        }));
    }

    /**
     * 合并子订单还款结果
     *
     * @param subLoanChangeBos 子订单还款结果
     * @param loanMap          loanMap
     * @param termMap          termMap
     * @return 订单还款结果
     */
    public static List<LoanChangeBO> mergeLoanChangeBOS(List<LoanChangeBO> subLoanChangeBos, Map<String, LoanBO> loanMap, Map<String, List<TermBO>> termMap) {
        Map<String, List<LoanChangeBO>> subLoanChangeBOS = subLoanChangeBos.stream().collect(Collectors.groupingBy(LoanChangeBO::getMainBillNo));
        return subLoanChangeBOS.entrySet().stream()
                .map(entry -> mergeLoanChangeBO(entry.getValue(), loanMap.get(entry.getKey()), termMap.get(entry.getKey()))).collect(Collectors.toList());
    }

    /**
     * 合并子订单还款结果
     *
     * @param subLoanChangeBOS 子订单还款结果
     * @param loanBO           loanBO
     * @param mainTermBOS      主订单的期数
     * @return 订单还款结果
     */
    private static LoanChangeBO mergeLoanChangeBO(List<LoanChangeBO> subLoanChangeBOS, LoanBO loanBO, List<TermBO> mainTermBOS) {
        LoanChangeBO loanChangeBO = new LoanChangeBO();
        subLoanChangeBOS.forEach(subLoanChangeBO -> mergeLoanChangeBO(loanChangeBO, loanBO, subLoanChangeBO, mainTermBOS));
        return loanChangeBO;
    }

    /**
     * 合并子订单还款结果
     *
     * @param mainLoanChangeBO 主订单还款结果
     * @param loanBO           loanBO
     * @param subLloanChangeBO 子订单还款结果
     * @param mainTermBOS      主订单的期数
     */
    private static void mergeLoanChangeBO(LoanChangeBO mainLoanChangeBO, LoanBO loanBO, LoanChangeBO subLloanChangeBO, List<TermBO> mainTermBOS) {
        mainLoanChangeBO.setBillNo(subLloanChangeBO.getMainBillNo());
        mainLoanChangeBO.setMainBillNo(null);
        mainLoanChangeBO.setAssetId(loanBO.getAssetId());
        mainLoanChangeBO.setChannel(loanBO.getChannel());
        mainLoanChangeBO.setProductCd(loanBO.getProductCd());
        mainLoanChangeBO.setPreCutDayExceedStatus(subLloanChangeBO.getPreCutDayExceedStatus());
        mainLoanChangeBO.setPostCutDayExceedStatus(subLloanChangeBO.getPostCutDayExceedStatus());
        mainLoanChangeBO.setLoanComponentChangeBOS(mergeLoanComponentChangeBO(mainLoanChangeBO.getLoanComponentChangeBOS(), subLloanChangeBO.getLoanComponentChangeBOS()));
        mainLoanChangeBO.setTermChangeBOS(mergeTermChangeBO(mainLoanChangeBO.getTermChangeBOS(), subLloanChangeBO.getTermChangeBOS(), mainTermBOS));
    }

    /**
     * 合并子订单还款结果
     *
     * @param mainTermChangeBOS 主订单还款结果
     * @param subTermChangeBOS  子订单还款结果
     * @param mainTermBOS       主订单的期数
     * @return 订单还款结果
     */
    private static List<TermChangeBO> mergeTermChangeBO(List<TermChangeBO> mainTermChangeBOS, List<TermChangeBO> subTermChangeBOS, List<TermBO> mainTermBOS) {
        if (mainTermChangeBOS == null) {
            mainTermChangeBOS = Lists.newArrayList();
        }
        List<TermChangeBO> finalMainTermChangeBOS = mainTermChangeBOS;
        return subTermChangeBOS.stream().map(subTermChangeBO -> {
            TermBO mainTermBO = mainTermBOS.stream().filter(mainTerm -> mainTerm.getTermNo() == subTermChangeBO.getTermNo())
                    .findFirst().orElseThrow(() -> new LoanBizException(ErrorResponseEnum.LEND_JOINT_LOAN_DATA_ERROR, String.format("无对应主分期，%s", subTermChangeBO.getTermId())));
            TermChangeBO mainTermChangeBO = finalMainTermChangeBOS.stream().filter(mainTerm -> mainTerm.getTermNo() == subTermChangeBO.getTermNo()).findFirst().orElse(null);
            if (mainTermChangeBO == null) {
                return transferTermChangeBO(subTermChangeBO, mainTermBO);
            }
            mainTermChangeBO.setTermComponentChangeBOS(mergeTermComponentChangeBO(mainTermChangeBO.getTermComponentChangeBOS(), subTermChangeBO.getTermComponentChangeBOS()));
            return mainTermChangeBO;
        }).collect(Collectors.toList());
    }

    /**
     * 合并子订单还款结果
     *
     * @param mainLoans 主借据
     * @param subLoans  子借据
     * @return 合并结果
     */
    private static List<TermComponentChangeBO> mergeTermComponentChangeBO(List<TermComponentChangeBO> mainLoans, List<TermComponentChangeBO> subLoans) {
        if (mainLoans == null) {
            return RepayMapper.INSTANCE.copyTermComponentChangeList(subLoans);
        }
        return subLoans.stream().map(subComponent -> {
            TermComponentChangeBO mainLoan = mainLoans.stream()
                    .filter(mainLoanComponentChangeBO ->
                            mainLoanComponentChangeBO.getComponentAmountType() == subComponent.getComponentAmountType()
                                    && mainLoanComponentChangeBO.getTermComponentType() == subComponent.getTermComponentType()).findFirst().orElse(null);
            if (mainLoan == null) {
                return RepayMapper.INSTANCE.copy(subComponent);
            }
            mergeAmountBO(mainLoan.getAmountBO(), subComponent.getAmountBO());
            return mainLoan;
        }).collect(Collectors.toList());
    }

    /**
     * 合并子订单还款结果
     *
     * @param subTermChangeBO 子订单还款结果
     * @param mainTermBO      主订单的期数
     * @return 订单还款结果
     */
    private static TermChangeBO transferTermChangeBO(TermChangeBO subTermChangeBO, TermBO mainTermBO) {
        TermChangeBO mainTermChangeBO = RepayMapper.INSTANCE.copy(subTermChangeBO);
        mainTermChangeBO.setBillNo(mainTermBO.getBillNo());
        mainTermChangeBO.setTermId(mainTermBO.getTermId());
        return mainTermChangeBO;
    }


    /**
     * 合并子订单还款结果
     *
     * @param mainLoans 主借据
     * @param subLoans  子借据
     * @return 订单还款结果
     */
    private static List<LoanComponentChangeBO> mergeLoanComponentChangeBO(List<LoanComponentChangeBO> mainLoans, List<LoanComponentChangeBO> subLoans) {
        if (mainLoans == null) {
            return RepayMapper.INSTANCE.copyLoanComponentChangeList(subLoans);
        }
        return subLoans.stream().map(subComponent -> {
            LoanComponentChangeBO mainLoan = mainLoans.stream()
                    .filter(mainLoanComponentChangeBO ->
                            mainLoanComponentChangeBO.getComponentType().equals(subComponent.getComponentType())).findFirst().orElse(null);
            if (mainLoan == null) {
                return RepayMapper.INSTANCE.copy(subComponent);
            }
            mergeAmountBO(mainLoan.getAmountBO(), subComponent.getAmountBO());
            return mainLoan;
        }).collect(Collectors.toList());
    }

    /**
     * 合并金额
     *
     * @param mainAmountBO 主金额
     * @param subAamountBO 子金额
     */
    private static void mergeAmountBO(AmountBO mainAmountBO, AmountBO subAamountBO) {
        mainAmountBO.setPreVal(mainAmountBO.getPreVal() + subAamountBO.getPreVal());
        mainAmountBO.setPostVal(mainAmountBO.getPostVal() + subAamountBO.getPostVal());
    }

    /**
     * 分期状态处理
     *
     * @param termBO    期数
     * @param eventEnum 代偿
     */
    private void updateTermStatusData(TermBO termBO, LoanEventEnum eventEnum) {
        // 重算出账状态，分期实还金额大于0，则一定已出账
        boolean postOutAccountStatus = calcOutAccountStatus(termBO);
        termBO.setOutAccount(postOutAccountStatus ? Indicator.Y : Indicator.N);
        if (postOutAccountStatus) {
            termBO.setAcctingInterest(0);
        }
        // 代偿处理
        if (LoanEventEnum.REPAY_COMPENSATE == eventEnum) {
            termBO.setCompensated(CompensateStatus.Y);
        }
        if (LoanEventEnum.BUYBACK == eventEnum) {
            termBO.setBuyback(BuybackStatus.Y);
        }
        if(LoanAmtReflectionUtil.totalUnpaidAmt(termBO) <= 0){
            // ~ 设置实结标
            if (LoanEventEnum.COMPENSATION_SETTLEMENT == eventEnum) {
                termBO.setCompensated(CompensateStatus.Y);
                termBO.setActualLabel(ActualLabelEnum.compensatory);
            }
            if (LoanEventEnum.BUYBACK_SETTLEMENT == eventEnum) {
                termBO.setBuyback(BuybackStatus.Y);
                termBO.setActualLabel(ActualLabelEnum.buyback);
            }
            if (LoanEventEnum.SETTLEMENT == eventEnum) {
                termBO.setActualLabel(ActualLabelEnum.benefit);
            }
        }
        if(LoanAmtReflectionUtil.totalSchPaidAmt(termBO) > 0){
        // ~ 设置应结标
        if (LoanEventEnum.REPAY_COMPENSATE == eventEnum) {
            termBO.setDueLabel(ActualLabelEnum.compensatory);
        }
        if (LoanEventEnum.BUYBACK == eventEnum) {
            termBO.setDueLabel(ActualLabelEnum.buyback);
        }
        if (LoanEventEnum.REPAY == eventEnum){
            termBO.setDueLabel(ActualLabelEnum.benefit);
        }
        }

    }

    /**
     * 计算是否已出账
     *
     * @param termBO 分期
     * @return 是否已出账
     */
    private boolean calcOutAccountStatus(TermBO termBO) {
        return Indicator.isTrue(termBO.getOutAccount()) || LoanAmtReflectionUtil.totalUnpaidAmt(termBO) <= 0;
    }


    /**
     * 生成还款code
     *
     * @param loanChangeBO      借据还款结果
     * @param context           上下文
     * @param loanCodeConfigMap 代码配置
     * @param mappingConfig     映射配置
     * @param extraInfoBO       额外信息
     * @return 代码
     */
    public static List<LoanCodeDO> generateRepayLoanCodes(LoanChangeBO loanChangeBO, RepayIncomeContext context,
                                                          Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                                          LoanEventMappingConfig mappingConfig,
                                                          LoanCodeExtraInfoBO extraInfoBO) {
        LoanCodeInputBO inputBO = buildLoanCodeInputBO(loanChangeBO, extraInfoBO, context, loanCodeConfigMap,
                mappingConfig);
        return new LoanCodeGenerateService().loanCode(inputBO);
    }

    /**
     * 构建入参
     *
     * @param loanChangeBO      借据还款结果
     * @param extraInfoBO       额外信息
     * @param context           上下文
     * @param loanCodeConfigMap 代码配置
     * @param mappingConfig     映射配置
     * @return 入参
     */
    private static LoanCodeInputBO buildLoanCodeInputBO(LoanChangeBO loanChangeBO, LoanCodeExtraInfoBO extraInfoBO,
                                                        RepayIncomeContext context, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                                        LoanEventMappingConfig mappingConfig) {
        Date rechargeRepayTime = context.getRepayBO().getRechargeRepayTime();
        return LoanCodeInputBO.builder()
                .loanChangeBO(loanChangeBO)
                // 入账流水号 or 扣款流水号
                .bizSerial(extraInfoBO.getDeductBizSerialNo())
                .loanEventEnum(mappingConfig.getLoanEventEnum())
                .incomeDate(LocalDateTime.now())
                .transDate(rechargeRepayTime == null ? LocalDateUtil.nowWithTargetDate(context.getRepayBO().getRepayDay()) : DateUtil.toLocalDateTime(rechargeRepayTime))
                .uid(context.getRepayBO().getUid())
                .loanCodeConfigMap(loanCodeConfigMap)
                .loanEventMappingConfig(mappingConfig)
                .extraInfoBO(extraInfoBO)
                .build();
    }

    /**
     * 分组
     *
     * @param lendConfigMap 配置
     * @return 分组
     */
    public static Map<LoanTypeEnum, List<String>> groupBillByType(Map<String, LendConfig> lendConfigMap) {
        Map<LoanTypeEnum, List<String>> billMapByLoanType = Maps.newHashMap();
        for (Map.Entry<String, LendConfig> entry : lendConfigMap.entrySet()) {
            JointLoanConfig jointLoanConfig = entry.getValue().getJointLoanConfig();
            LoanTypeEnum loanTypeEnum = jointLoanConfig == null || !jointLoanConfig.isJointLoan() ? LoanTypeEnum.NORMAL : LoanTypeEnum.JOINT_LOAN_MAIN;
            if (billMapByLoanType.containsKey(loanTypeEnum)) {
                billMapByLoanType.get(loanTypeEnum).add(entry.getKey());
            } else {
                billMapByLoanType.put(loanTypeEnum, Lists.newArrayList(entry.getKey()));
            }
        }
        return billMapByLoanType;
    }

    /**
     * 还款入账处理
     *
     * @param repayBO           还款对象
     * @param allLoanCodes      本次全量账务码
     * @param repayIncomeResult 入账结果
     * @param businessDate      业务日期
     * @param businessDateTime  业务时间
     * @param loanCodeConfigMap 账务码配置
     * @return repayDTO，还款入账相关对象
     */
    public RepayDTO repayIncome(RepayBO repayBO, List<LoanCodeDO> allLoanCodes, Map<String, List<LoanChangeBO>> repayIncomeResult,
                                LocalDate businessDate, LocalDateTime businessDateTime, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap) {
        // 本次实际变更借据、分期
        List<String> allRepayBillNos = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        // 加载最新借据、分期数据、变更序列号
        Map<String, LoanDO> incomeLoanDOMap = loanQueryService.loadLoanDOMap(repayBO.getUid(), allRepayBillNos);
        Map<String, List<TermDO>> termDOMap = termQueryService.loadTermBOByBillNosMap(repayBO.getUid(), allRepayBillNos);
        Map<String, LedgerSeqDO> ledgerSeqDOMap = ledgerManager.getCurrentLedgerSeqMap(repayBO.getUid(), allRepayBillNos);

        return income(repayBO, allLoanCodes, repayIncomeResult, businessDate, businessDateTime, loanCodeConfigMap, incomeLoanDOMap, termDOMap, ledgerSeqDOMap);
    }


    /**
     * 子借据还款入账处理
     *
     * @param repayBO           还款对象
     * @param allLoanCodes      本次全量账务码
     * @param repayIncomeResult 入账结果
     * @param businessDate      业务日期
     * @param businessDateTime  业务时间
     * @param loanCodeConfigMap 账务码配置
     * @return subRepayDTO，子借据还款入账相关对象
     */
    public SubRepayDTO subRepayIncome(RepayBO repayBO, List<LoanCodeDO> allLoanCodes, Map<String, List<LoanChangeBO>> repayIncomeResult,
                                      LocalDate businessDate, LocalDateTime businessDateTime, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap) {
        // 本次实际变更借据、分期
        List<String> allRepayBillNos = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        // 加载最新借据、分期数据、变更序列号
//        Map<String, LoanDO> incomeLoanDOMap = getLoanDOBySub(repayBO, allRepayBillNos);
        Map<String, SubLoanDO> origSubLoanDOS = loanQueryService.findLoanBySubBillNosMap(repayBO.getUid(), allRepayBillNos);
        Map<String, LoanDO> incomeLoanDOMap = origSubLoanDOS.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> LoanMapper.INSTANCE.convertLoanDO(entry.getValue())));

        Map<String, List<TermDO>> termDOMap = getTermDOBySub(repayBO, allRepayBillNos);
        Map<String, LedgerSeqDO> ledgerSeqDOMap = buildSubLedgerSeqMap(repayBO,origSubLoanDOS);

        RepayDTO repayDTO = income(repayBO, allLoanCodes, repayIncomeResult, businessDate, businessDateTime, loanCodeConfigMap, incomeLoanDOMap, termDOMap, ledgerSeqDOMap);

        List<SubTermDO> termList = TermMapper.INSTANCE.convertSubTermDOList(repayDTO.getTermList());
        List<SubLoanDO> subLoanList = transferSubLoanDO(repayDTO.getLoanList(), termList, origSubLoanDOS);
        return new SubRepayDTO()
                .setRepaySerialNo(repayBO.getRepaySerialNo())
                .setLedgerSeqDOMap(ledgerSeqDOMap)
                .setLoanList(subLoanList)
                .setTermList(termList)
                .setLoanLogDOS(LoanMapper.INSTANCE.convertSubLoanLogDOList(repayDTO.getLoanLogDOS()))
                .setTermLogList(TermMapper.INSTANCE.convertSubTermLogDOList(repayDTO.getTermLogList()))
                .setLoanCodeDOS(repayDTO.getLoanCodeDOS().stream().peek(code -> code.setLoanType(LoanTypeEnum.JOINT_LOAN_SUB.name())).collect(Collectors.toList()));
    }

    /**
     * 入账处理
     *
     * @param repayBO           还款对象
     * @param allLoanCodes      本次全量账务码
     * @param repayIncomeResult 入账结果
     * @param businessDate      业务日期
     * @param businessDateTime  业务时间
     * @param loanCodeConfigMap 账务码配置
     * @param incomeLoanDOMap   最新借据数据
     * @param termDOMap         最新分期数据
     * @param ledgerSeqDOMap    变更序列
     * @return repayDTO，入账相关对象
     */
    private RepayDTO income(RepayBO repayBO, List<LoanCodeDO> allLoanCodes, Map<String, List<LoanChangeBO>> repayIncomeResult,
                            LocalDate businessDate, LocalDateTime businessDateTime, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                            Map<String, LoanDO> incomeLoanDOMap, Map<String, List<TermDO>> termDOMap, Map<String, LedgerSeqDO> ledgerSeqDOMap) {
        // 中间态数据处理
        extraHandle(repayBO.getRepayLoanList(), termDOMap);
        String repaySerialNo = repayBO.getRepaySerialNo();
        LoanEventEnum loanEventEnum = ObjectUtils.defaultIfNull(repayBO.getLoanEventEnum(), LoanEventEnum.REPAY);
        List<RepayDeductBO> repayDeductList = repayBO.getRepayDeductList();
        // 构建入账流水 key：扣款流水号分组 改由loanCode生成？
        Map<String, List<OrderDO>> incomeOrderMap = buildIncomeOrder(repayBO, repayDeductList, repayIncomeResult, incomeLoanDOMap, businessDateTime);
        // 按顺序执行扣款单进行入账处理
        List<RepayDeductBO> repayDeductSortList = repayDeductList.stream()
                .sorted(Comparator.comparingInt(RepayDeductBO::getOrder)).collect(Collectors.toList());
        // 所有流水合并，合并所有账务码一次性更新还款计划并产出log。扣款信息先默认取第一个，后续台账改造后去掉
        RepayDeductBO repayDeductBO = repayDeductSortList.get(0);
        // 暂存初始对象
        Map<String, LoanDO> preLoanDOMap = LoanQueryMapper.INSTANCE.snapshotLoanDOMap(incomeLoanDOMap);
        Map<String, List<TermDO>> preTermMap = LoanQueryMapper.INSTANCE.snapshotTermDOByBillNoMap(termDOMap);
        // 更新DO数据
        loanCodeServiceUtil.updateLoanDataByLoanCode(allLoanCodes, loanCodeConfigMap, businessDate, incomeLoanDOMap, termDOMap, repayBO.getRechargeRepayTime());
        // 订单维度本次变更分期
        Map<String, List<Integer>> incomeTermNosByBill = LoanCodeUtils.getChangeTermNos(allLoanCodes);
        // 基于变更前、后DO，生成loan_log\term_log
        List<LoanLogDO> loanLogDOS = buildRepayLoanLogs(preLoanDOMap, incomeLoanDOMap, ledgerSeqDOMap,
                incomeOrderMap.get(repayDeductBO.getDeductBizSerialNo()), incomeTermNosByBill, loanEventEnum);
        List<TermLogDO> termLogsByBill = buildRepayTermLogs(preTermMap, termDOMap, loanLogDOS,
                incomeTermNosByBill, repayDeductBO, repayBO.getRepayLoanList(), repayBO.getRechargeRepayTime() == null ? LocalDateTime.now() : DateUtil.toLocalDateTime(repayBO.getRechargeRepayTime()));

        // 本次总tc
        // 过滤出本次实际变更term
        List<TermDO> dbTermList = LoanCodeUtils.filterChangeTermList(allLoanCodes, termDOMap);
        // 还款入账数据库对象
        return new RepayDTO()
                .setRepaySerialNo(repaySerialNo)
                .setLoanList(new ArrayList<>(incomeLoanDOMap.values()))
                .setTermList(dbTermList)
                .setOrderList(incomeOrderMap.values().stream().flatMap(List::stream).collect(Collectors.toList()))
                .setLoanLogDOS(loanLogDOS)
                .setTermLogList(termLogsByBill)
                .setLoanCodeDOS(allLoanCodes)
                .setLedgerSeqDOMap(ledgerSeqDOMap);
    }

    private static void extraHandle(List<RepayLoanBO> repayLoanBOList, Map<String, List<TermDO>> allTermMap) {
        repayLoanBOList.forEach(loanBO -> loanBO.getRepayTermList().forEach(repayTermBO -> {
            TermDO termBO = allTermMap.get(loanBO.getBillNo()).stream().filter(term -> repayTermBO.getTermId().equals(term.getTermId())).findFirst().orElseThrow(() -> new IllegalArgumentException("对应的订单号和分期号有误"));
            if (termBO.getCompensated() == CompensateStatus.P) {
                termBO.setCompensated(CompensateStatus.N);// 代偿状态重新更新为N，防止脏数据
            }
            if (termBO.getBuyback() == BuybackStatus.P) {
                termBO.setBuyback(BuybackStatus.N);// 回购状态重新更新为N，防止脏数据
            }
        }));
    }

    /**
     * 转换子借据
     *
     * @param loanList       借据
     * @param termList       分期
     * @param origSubLoanDOS
     * @return 子借据
     */
    private static List<SubLoanDO> transferSubLoanDO(List<LoanDO> loanList, List<SubTermDO> termList, Map<String, SubLoanDO> origSubLoanDOS) {
        List<SubLoanDO> subLoanDOS = LoanMapper.INSTANCE.convertSubLoanDOs(loanList);
        return subLoanDOS.stream()
                .peek(loan -> loan.setLoanType(LoanTypeEnum.JOINT_LOAN_SUB))
                .map(subLoanDO -> {
                    // 子借据表新增结清时间字段
                    if (subLoanDO.getPaidOutTime() != null) {
                        LocalDateTime maxPaidOutTime = termList.stream()
                                .filter(termDO -> termDO.getSubBillNo().equals(subLoanDO.getSubBillNo()))
                                .map(SubTermDO::getPaidOutTime)
                                .max(LocalDateTime::compareTo).orElseThrow(() -> new RuntimeException("error term paid_out_time"));
                        subLoanDO.setPaidOutTime(maxPaidOutTime);
                    }
                    SubLoanDO origSubLoan = origSubLoanDOS.get(subLoanDO.getSubBillNo());
                    LoanMapper.INSTANCE.mergeSubLoanDO(subLoanDO, origSubLoan);
                    return origSubLoan;
                })
                .collect(Collectors.toList());
    }

    /**
     * 构建子借据序列号
     * @param repayBO 还款对象
     * @param origSubLoanDOS   子借据
     * @return 子借据序列号
     */
    private  Map<String, LedgerSeqDO> buildSubLedgerSeqMap(RepayBO repayBO, Map<String, SubLoanDO> origSubLoanDOS) {
        List<String> jointBillNos = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getBillNo).collect(Collectors.toList());
        Map<String, LedgerSeqDO> ledgerSeqDOMap = ledgerManager.getCurrentLedgerSeqMap(repayBO.getUid(), jointBillNos);
        return jointBillNos.stream().collect(Collectors.toMap(k->k, v->{
            if(Objects.isNull(ledgerSeqDOMap.get( v))){
                SubLoanDO subLoanDO = origSubLoanDOS.get(v);
                LedgerSeqDO currentLedgerSeq = ledgerManager.getCurrentLedgerSeq(repayBO.getUid(), subLoanDO.getMainBillNo());
                return new LedgerSeqDO(repayBO.getUid(),v, currentLedgerSeq.getEventId());
            }
            return ledgerSeqDOMap.get(v);
        }));
    }


    /**
     * 获取子借据
     *
     * @param repayBO         还款对象
     * @param allRepayBillNos 批量还款账单号
     * @return 子借据
     */
    private Map<String, LoanDO> getLoanDOBySub(RepayBO repayBO, List<String> allRepayBillNos) {
        List<SubLoanDO> subLoanDOS = loanQueryService.findLoanBySubBillNos(repayBO.getUid(), allRepayBillNos);
        return subLoanDOS.stream().collect(Collectors.toMap(SubLoanDO::getSubBillNo, LoanMapper.INSTANCE::convertLoanDO));
    }

    /**
     * 获取子借据对应的分期
     *
     * @param repayBO         还款对象
     * @param allRepayBillNos 批量还款账单号
     * @return 子借据对应的分期
     */
    private Map<String, List<TermDO>> getTermDOBySub(RepayBO repayBO, List<String> allRepayBillNos) {
        List<SubTermDO> subTermDOList = termQueryService.findSubTerms(repayBO.getUid(), allRepayBillNos);
        return subTermDOList.stream().map(TermMapper.INSTANCE::transferTermBySub).collect(Collectors.groupingBy(TermDO::getBillNo));
    }

    /**
     * 过滤出本次实际变更term
     *
     * @param loanCodeDOS 账务码
     * @param termDOMap   分期
     * @return 本次实际变更term
     */
    private static List<TermDO> filterChangeTermList(List<LoanCodeDO> loanCodeDOS, Map<String, List<TermDO>> termDOMap) {
        List<String> repayTermIds = loanCodeDOS.stream().map(LoanCodeDO::getTermId)
                .distinct().collect(Collectors.toList());
        return termDOMap.values().stream().flatMap(List::stream).filter(e -> repayTermIds.contains(e.getTermId()))
                .collect(Collectors.toList());
    }

    /**
     * 获取本次变更term nos
     *
     * @param loanCodeDOS 账务码
     * @return 本次变更term nos
     */
    private static Map<String, List<Integer>> getChangeTermNos(List<LoanCodeDO> loanCodeDOS) {
        return loanCodeDOS.stream().collect(Collectors.groupingBy(LoanCodeDO::getBillNo))
                .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> entry.getValue().stream().map(LoanCodeDO::getTermNo).distinct().collect(Collectors.toList())));
    }


    /**
     * 构建还款流水
     *
     * @param loanLogDOS         账务流水
     * @param preTermMap         账务码前期
     * @param postTermDOMap      账务码后期
     * @param repayTermNosByBill 账务码还款期号
     * @param repayDeductBO      账务码还款抵扣信息
     * @param repayLoanList      账务码还款信息
     * @return 还款流水
     */
    private List<TermLogDO> buildRepayTermLogs(Map<String, List<TermDO>> preTermMap, Map<String, List<TermDO>> postTermDOMap,
                                               List<LoanLogDO> loanLogDOS,
                                               Map<String, List<Integer>> repayTermNosByBill,
                                               RepayDeductBO repayDeductBO, List<RepayLoanBO> repayLoanList,
                                               LocalDateTime transTime
    ) {
        // 各分期本次还款场景
        Map<String, RepaySceneEnum> repaySceneEnumMap = repayLoanList.stream().map(RepayLoanBO::getRepayTermList)
                .flatMap(List::stream).collect(Collectors.toMap(RepayTermBO::getTermId, RepayTermBO::getRepaySceneEnum));
        List<TermLogDO> termLogDOS = loanLogDOS.stream().map(loanLogDO -> {
            List<TermDO> preTermList = preTermMap.get(loanLogDO.getBillNo());
            List<Integer> repayTermNos = repayTermNosByBill.get(loanLogDO.getBillNo());
            return postTermDOMap.get(loanLogDO.getBillNo()).stream().filter(term -> repayTermNos.contains(term.getTermNo())).map(postTerm -> {
                TermDO preTerm = preTermList.stream().filter(term -> term.getTermNo().equals(postTerm.getTermNo())).findFirst().orElseThrow(() -> new RuntimeException("not found pre term"));
                TermLogSpecFiled termLogSpecFiled = new TermLogSpecFiled();
                termLogSpecFiled.setAmount(IntegerUtil.minus(postTerm.getPaidAmt(), preTerm.getPaidAmt()));
                termLogSpecFiled.setPayChannel(repayDeductBO.getDeductChannel());
                termLogSpecFiled.setRepayScene(repaySceneEnumMap.get(preTerm.getTermId()));
                return ledgerManager.generateTermLog(loanLogDO, preTerm, postTerm, termLogSpecFiled, null, null, transTime);
            }).collect(Collectors.toList());
        }).flatMap(Collection::stream).collect(Collectors.toList());
        unionDealTerm(termLogDOS);
        return termLogDOS;
    }

    /**
     * <<<<<<< HEAD
     * 多扣款单的处理
     *
     * @param collect collect
     */
    private void unionDealTerm(List<TermLogDO> collect) {
        if (CollectionUtils.isNotEmpty(collect)) {
            return;
        }
        Map<String, PaidOutType> paidOutTypeMap = collect.stream().filter(it -> it.getPaidOutType() != null)
                .collect(Collectors.toMap(TermLogDO::getTermId, TermLogDO::getPaidOutType));
        collect.forEach(it -> it.setPaidOutType(paidOutTypeMap.get(it.getTermId())));
    }

    /**
     * 构建还款账务流水
     *
     * @param preLoanDOMap       借据
     * @param postLoanDOMap      借据
     * @param ledgerSeqDOMap     账务流水
     * @param incomeOrderList    锁单
     * @param repayTermNosByBill 账务码还款期号
     * @param loanEventEnum      事件
     * @return 账务流水
     */
    private List<LoanLogDO> buildRepayLoanLogs(Map<String, LoanDO> preLoanDOMap, Map<String, LoanDO> postLoanDOMap,
                                               Map<String, LedgerSeqDO> ledgerSeqDOMap, List<OrderDO> incomeOrderList,
                                               Map<String, List<Integer>> repayTermNosByBill, LoanEventEnum loanEventEnum) {
        List<LoanLogDO> collect = repayTermNosByBill.keySet().stream().filter(billNo -> incomeOrderList.stream().map(OrderDO::getBillNo).collect(Collectors.toSet()).
                contains(billNo)).map(billNo -> {
            OrderDO incomeOrder = incomeOrderList.stream().filter(order -> order.getBillNo().equals(billNo)).findFirst().orElse(null);
            ExceptionUtils.checkNotNull(incomeOrder, String.format("%s参数校验失败 incomeOrder", billNo));
            ExceptionUtils.checkNotNull(preLoanDOMap.get(billNo), String.format("%s参数校验失败 preLoanDO", billNo));
            ExceptionUtils.checkNotNull(postLoanDOMap.get(billNo), String.format("%s参数校验失败 postLoanDO", billNo));
            LedgerSeqDO ledgerSeqDO = ledgerSeqDOMap.get(billNo);
            LedgerManager.plusEventId(ledgerSeqDO);
            return ledgerManager.generateLoanLog(loanEventEnum, preLoanDOMap.get(billNo), postLoanDOMap.get(billNo),
                    ledgerSeqDO, incomeOrder, repayTermNosByBill.get(billNo));
        }).collect(Collectors.toList());
        unionDeal(collect);
        return collect;
    }

    /**
     * 多扣款单的处理
     *
     * @param collect collect
     */
    private void unionDeal(List<LoanLogDO> collect) {
        if (CollectionUtils.isNotEmpty(collect)) {
            return;
        }
        Map<String, PaidOutType> paidOutTypeMap = collect.stream().filter(it -> it.getPaidOutType() != null)
                .collect(Collectors.toMap(LoanLogDO::getBillNo, LoanLogDO::getPaidOutType));
        collect.forEach(it -> it.setPaidOutType(paidOutTypeMap.get(it.getBillNo())));
    }

    /**
     * 构建锁单
     *
     * @param repayBO           还款
     * @param repayDeductList   账务码
     * @param repayIncomeResult 账务码入账
     * @param loanMap           借据
     * @param businessDateTime  业务时间
     * @return 锁单
     */
    private Map<String, List<OrderDO>> buildIncomeOrder(RepayBO repayBO, List<RepayDeductBO> repayDeductList, Map<String, List<LoanChangeBO>> repayIncomeResult,
                                                        Map<String, LoanDO> loanMap, LocalDateTime businessDateTime) {
        Map<String, RepayDeductBO> repayDeductBOMap = repayDeductList.stream().collect(Collectors.toMap(RepayDeductBO::getDeductBizSerialNo, Function.identity()));
        return repayIncomeResult.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entryResult -> {
            List<LoanChangeBO> loanChangeBOS = filterUnChangeChangeBOS(entryResult.getValue());
            // 订单维度本次实际入账金额
            Map<String, Integer> incomeAmtByBill = loanChangeBOS.stream().collect(Collectors.toMap(LoanChangeBO::getBillNo, RepayUtilService::calcIncomeAmt));
            return loanChangeBOS.stream()
                    .map(loanChangeBO -> orderManager.newRepayIncomeOrder(repayBO, loanMap.get(loanChangeBO.getBillNo()),
                            repayBO.getRechargeRepayTime() != null ? DateUtil.toLocalDateTime(repayBO.getRechargeRepayTime()) : businessDateTime,
                            repayDeductBOMap.get(entryResult.getKey()), incomeAmtByBill.get(loanChangeBO.getBillNo()), loanChangeBO))
                    .collect(Collectors.toList());
        }));
    }

    /**
     * 过滤未变更的成分
     *
     * @param loanChangeBOS 借据变更
     * @return 借据变更
     */
    public static List<LoanChangeBO> filterUnChangeChangeBOS(List<LoanChangeBO> loanChangeBOS) {
        List<LoanChangeBO> copyLoanChangeBOS = loanChangeBOS.stream().map(RepayMapper.INSTANCE::copy).collect(Collectors.toList());
        // 过滤掉未变更的成分，减少数据存储
        List<LoanChangeBO> changeLoanBO = copyLoanChangeBOS.stream().filter(LoanChangeBO::isLoanChange).collect(Collectors.toList());
        changeLoanBO.forEach(loanChangeBO -> {
            List<TermChangeBO> changeBOS = loanChangeBO.getTermChangeBOS().stream().filter(TermChangeBO::isTermChange).collect(Collectors.toList());
            changeBOS.forEach(termChangeBO -> {
                List<TermComponentChangeBO> amtChangeBOS = termChangeBO.getTermComponentChangeBOS().stream()
                        .filter(TermComponentChangeBO::isAmountChange).collect(Collectors.toList());
                termChangeBO.setTermComponentChangeBOS(amtChangeBOS);
            });
            loanChangeBO.setTermChangeBOS(changeBOS);
        });
        return changeLoanBO;
    }

    /**
     * 计算入账金额
     *
     * @param loanChangeBO 借据变更
     * @return 入账金额
     */
    private static int calcIncomeAmt(LoanChangeBO loanChangeBO) {
        return loanChangeBO.getTermChangeBOS().stream().map(TermChangeBO::getTermComponentChangeBOS).
                flatMap(List::stream).filter(e -> ComponentAmountType.PAID == e.getComponentAmountType()).
                mapToInt(e -> e.getAmountBO().getChangeVal()).sum();
    }

    /**
     * 合并还款入账结果
     *
     * @param repayDTO 还款
     * @param postDTO  还款
     * @return 合并后的还款
     */
    public static RepayDTO mergeRepayDTO(RepayDTO repayDTO, RepayDTO postDTO) {
        if (repayDTO == null) {
            return postDTO;
        }
        repayDTO.setRepaySerialNo(postDTO.getRepaySerialNo());
        repayDTO.setLoanList(addAllIfNotNull(repayDTO.getLoanList(), postDTO.getLoanList()));
        repayDTO.setTermList(addAllIfNotNull(repayDTO.getTermList(), postDTO.getTermList()));
        repayDTO.setOrderList(addAllIfNotNull(repayDTO.getOrderList(), postDTO.getOrderList()));
        repayDTO.setLoanLogDOS(addAllIfNotNull(repayDTO.getLoanLogDOS(), postDTO.getLoanLogDOS()));
        repayDTO.setTermLogList(addAllIfNotNull(repayDTO.getTermLogList(), postDTO.getTermLogList()));
        repayDTO.setLoanCodeDOS(addAllIfNotNull(repayDTO.getLoanCodeDOS(), postDTO.getLoanCodeDOS()));
        repayDTO.setLedgerSeqDOMap(addAllIfNotNull(repayDTO.getLedgerSeqDOMap(), postDTO.getLedgerSeqDOMap()));

        return repayDTO;
    }

    /**
     * 回灌配置
     *
     * @param repayBO        还款
     * @param repayConfigMap 还款配置
     */
    public static void rechargeConfig(RepayBO repayBO, Map<String, RepayConfig> repayConfigMap) {
        //只有入账才处理回灌
        if (repayBO.getInterfaceType() == RepayBO.RepayInterfaceType.INCOME) {
            repayBO.getRepayLoanList()
                    .forEach(loan -> {
                        RepayConfig repayConfig = repayConfigMap.get(loan.getBillNo());
                        List<String> repayModes = loan.getRepayTermList().stream()
                                .filter(it -> it.getRepaySceneEnum() != null)
                                .map(it -> it.getRepaySceneEnum().name())
                                .collect(Collectors.toList());
                        if (CollectionUtils.isNotEmpty(repayConfig.getIncomeWithBankCondition())
                                && new HashSet<>(repayConfig.getIncomeWithBankCondition()).containsAll(repayModes)) {
                            ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loan.getRepayTermRechargeList()), "账务是回灌没有回灌入账明细");
                            loan.setRecharge(Indicator.Y);
                        }
                    });
        }
    }

    /**
     * debug查询有多少变动的成份
     *
     * @param changeBOList changeBOList
     * @return Map<String, List < TermComponentChangeBO>>
     */
    public static Map<String, List<TermComponentChangeBO>> filterChangeBO(List<LoanChangeBO> changeBOList) {
        Map<String, List<TermComponentChangeBO>> map = Maps.newHashMap();
        for (LoanChangeBO changeBO : changeBOList) {
            List<TermChangeBO> termChangeBOS = changeBO.getTermChangeBOS();
            for (TermChangeBO termChangeBO : termChangeBOS) {
                List<TermComponentChangeBO> componentChangeBOS = termChangeBO.getTermComponentChangeBOS()
                        .stream().filter(TermComponentChangeBO::isAmountChange)
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(componentChangeBOS)) {
                    map.put(termChangeBO.getTermId(), componentChangeBOS);
                }
            }
        }
        return map;
    }

    /**
     * buildRepayLoanBO
     *
     * @param repayFileDO       repayFileDO
     * @param repayDetailDOList repayDetailDOList
     * @param termBOS           termBOS
     * @param rechargeBOList    rechargeBOList
     * @return RepayLoanBO
     */
    public static RepayLoanBO buildRepayLoanBO(LoanRepayFileDO repayFileDO,
                                        List<LoanRepayDetailDO> repayDetailDOList,
                                        List<TermBO> termBOS,
                                        List<RepayTermRechargeBO> rechargeBOList) {
        Map<Integer, String> termIdMap = termBOS.stream().collect(Collectors.toMap(TermBO::getTermNo, TermBO::getTermId));
        RepayLoanBO repayLoanBO = new RepayLoanBO();
        repayLoanBO.setBillNo(termBOS.get(0).getBillNo());
        List<RepayTermBO> repayTermBOS = repayDetailDOList.stream()
                .map(it -> buildRepayTermBo(it.getTermNo(), termIdMap))
                .collect(Collectors.toList());
        List<RepayTermBO> termBOList = buildRepayTermBoByRechargeBo(rechargeBOList, repayTermBOS, termIdMap);
        if (CollectionUtils.isNotEmpty(termBOList)) {
            repayTermBOS.addAll(termBOList);
        }
        repayLoanBO.setRepayTermList(repayTermBOS);
        Map<RepaySceneEnum, Set<Integer>> repaySceneMap = RepayUtilService.repaySceneEnum(repayTermBOS, termBOS, repayFileDO.getRepayTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        //如果外部没有传递还款模式，则自己计算
        repayTermBOS.forEach(it -> {
            it.setRepaySceneEnum(buildRepayScene(repayFileDO, it, repaySceneMap));
        });
        repayLoanBO.setRepayTermRechargeList(rechargeBOList);
        return repayLoanBO;
    }

    /**
     * 根据回灌还款计划构建还款明细
     * buildRepayTermBoByRechargeBo
     *
     * @param rechargeBOList rechargeBOList
     * @param termBOMap      repayTermBOS
     * @param termIdMap      termIdMap
     * @return List<RepayTermBO>
     */
    public static List<RepayTermBO> buildRepayTermBoByRechargeBo(List<RepayTermRechargeBO> rechargeBOList,
                                                                  List<RepayTermBO> repayTermBOS,
                                                                  Map<Integer, String> termIdMap) {
        Map<Integer, RepayTermBO> termBOMap = repayTermBOS.stream().collect(Collectors.toMap(RepayTermBO::getTermNo, Function.identity()));
        if (CollectionUtils.isEmpty(rechargeBOList)) {
            return new ArrayList<>();
        }
        return rechargeBOList.stream()
                .filter(rechargeBO -> termBOMap.get(rechargeBO.getTermNo()) == null)
                .map(it -> buildRepayTermBo(it.getTermNo(), termIdMap))
                .collect(Collectors.toList());
    }

    /**
     * buildRepayTermBo
     *
     * @param termNo    termNo
     * @param termIdMap termIdMap
     * @return RepayTermBO
     */
    public static RepayTermBO buildRepayTermBo(Integer termNo, Map<Integer, String> termIdMap) {
        RepayTermBO repayTermBO = new RepayTermBO();
        repayTermBO.setTermNo(termNo);
        repayTermBO.setTermId(termIdMap.get(termNo));
        return repayTermBO;
    }

    /**
     * buildRepayScene
     *
     * @param repayFileDO repayFileDO
     * @return RepaySceneEnum
     */
    private static RepaySceneEnum buildRepayScene(LoanRepayFileDO repayFileDO, RepayTermBO repayTermBO, Map<RepaySceneEnum, Set<Integer>> repaySceneMap) {
        if (StringUtils.isNotBlank(repayFileDO.getRepayScene())) {
            Optional<RepaySceneEnum> instance = RepaySceneEnum.instance(repayFileDO.getRepayScene());
            ExceptionUtils.checkArgument(instance.isPresent(), "还款模式不存在" + repayFileDO.getRepayScene());
            return instance.get();
        }
        Optional<RepaySceneEnum> first = repaySceneMap.keySet().stream().filter(repaySceneEnum -> repaySceneMap.get(repaySceneEnum).contains(repayTermBO.getTermNo())).findFirst();
        ExceptionUtils.checkArgument(first.isPresent(), "还款模式不存在" + repayTermBO.getTermId());
        return first.get();
    }


}
