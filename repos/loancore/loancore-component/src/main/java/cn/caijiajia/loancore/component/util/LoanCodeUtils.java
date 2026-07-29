package cn.caijiajia.loancore.component.util;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.bo.tag.AssetTaggingBo;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.processor.tag.context.TagContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/12/13 10:26 AM
 */
public class LoanCodeUtils {

    /**
     * 生成【分期】维度账务码
     *
     * @param bizSerial        业务流水号
     * @param bizDate          交易日期
     * @param loanDO           借据数据
     * @param termDO           分期数据
     * @param amt              tc金额
     * @param loanCodeConfigDO tc配置
     * @param loanEventEnum    事件
     * @param type             成分
     * @return 【分期】维度账务码
     */
    public static LoanCodeDO buildBaseLoanCodeDOWithTerm(String bizSerial, LocalDate bizDate, LoanDO loanDO, TermDO termDO, Integer amt, LoanCodeConfigDO loanCodeConfigDO, LoanEventEnum loanEventEnum, TermComponentType type) {
        if (amt == null || amt == 0) {
            return null;
        }
        LoanCodeDO loanCodeDO = buildBaseLoanCodeDO(bizSerial, bizDate, loanDO, amt, loanCodeConfigDO, loanEventEnum, type);
        buildCodeWithTerm(loanCodeDO, termDO);
        return loanCodeDO;
    }

    /**
     * 生成【订单】维度账务码
     *
     * @param bizSerial        业务流水号
     * @param bizDate          交易日期
     * @param loanDO           借据数据
     * @param amt              tc金额
     * @param loanCodeConfigDO tc配置
     * @param loanEventEnum    事件
     * @param type             成分
     * @return 【订单】维度账务码
     */
    public static LoanCodeDO buildBaseLoanCodeDO(String bizSerial, LocalDate bizDate, LoanDO loanDO, Integer amt, LoanCodeConfigDO loanCodeConfigDO, LoanEventEnum loanEventEnum, TermComponentType type) {
        LocalDateTime tradeAt = LocalDateUtil.nowWithTargetDate(bizDate);
        LoanCodeDO loanCodeDO = new LoanCodeDO();
        loanCodeDO.setUid(loanDO.getUid());
        loanCodeDO.setLoanCodeConfigId(loanCodeConfigDO.getId());
        loanCodeDO.setLoanCodeId(SimpleUUIDUtils.generator());
        loanCodeDO.setEvent(loanEventEnum.name());
        loanCodeDO.setBizSerial(bizSerial);
        loanCodeDO.setTradeDate(tradeAt);
        loanCodeDO.setIncomeDate(tradeAt);
        loanCodeDO.setSendAccounting(Indicator.N);
        loanCodeDO.setAmount(amt);
        loanCodeDO.setLoanCode(loanCodeConfigDO.getLoanCode());
        loanCodeDO.setLoanCodeName(loanCodeConfigDO.getLoanCodeName());
        loanCodeDO.setBalanceComponent(type.getAlias());
        buildCodeWithLoan(loanCodeDO, loanDO);
        return loanCodeDO;
    }

//    /**
//     * 生成【交易】维度账务码
//     * @param bizSerial     业务流水号
//     * @param bizDate       交易日期
//     * @param uid           用户id
//     * @param amt           tc金额
//     * @param loanCodeConfigDO  tc配置
//     * @param loanEventEnum     事件
//     * @param type              成分
//     * @return
//     */
//    public static LoanCodeDO buildBaseLoanCodeWithoutLoan(String bizSerial, LocalDate bizDate, String uid, Integer amt,
//                                                          LoanCodeConfigDO loanCodeConfigDO, LoanEventEnum loanEventEnum, String termComponentType) {
//        LocalDateTime tradeAt = LocalDateUtil.nowWithTargetDate(bizDate);
//        LoanCodeDO loanCodeDO = new LoanCodeDO();
//        loanCodeDO.setUid(uid);
//        loanCodeDO.setLoanCodeId(SimpleUUIDUtils.generator());
//        loanCodeDO.setEvent(loanEventEnum.name());
//        loanCodeDO.setBizSerial(bizSerial);
//        loanCodeDO.setTradeDate(tradeAt);
//        loanCodeDO.setIncomeDate(tradeAt);
//        loanCodeDO.setSendAccounting(Indicator.N);
//        loanCodeDO.setAmount(amt);
//        loanCodeDO.setLoanCode(loanCodeConfigDO.getLoanCode());
//        loanCodeDO.setLoanCodeName(loanCodeConfigDO.getLoanCodeName());
//        loanCodeDO.setBalanceComponent(termComponentType);
//        loanCodeDO.setProductCd("");
//        return loanCodeDO;
//    }

    public static void buildCodeWithTerm(LoanCodeDO loanCodeDO, TermDO termDO) {
        loanCodeDO.setTermId(termDO.getTermId());
        loanCodeDO.setTermNo(termDO.getTermNo());
        loanCodeDO.setOutAccountStatus(termDO.getOutAccount());
        loanCodeDO.setCompensatedStatus(termDO.getCompensated());
        loanCodeDO.setBuyback(termDO.getBuyback());
    }

    public static void buildCodeWithLoan(LoanCodeDO loanCodeDO, LoanDO loanDO) {
        loanCodeDO.setAssetId(loanDO.getAssetId());
        loanCodeDO.setBillNo(loanDO.getBillNo());
        loanCodeDO.setChannel(loanDO.getChannel());
        loanCodeDO.setProductCd(loanDO.getProductCd());
        loanCodeDO.setBillCutDayExceedStatus(loanDO.getCutOverDueStage().name());
        loanCodeDO.setLoanType(loanDO.getIsJointLoan() == null || Indicator.N == loanDO.getIsJointLoan() ? LoanTypeEnum.NORMAL.name() : LoanTypeEnum.JOINT_LOAN_MAIN.name());
    }

    /**
     * 合并账务码
     * @param repayAdjustLoanCodes 账务码
     * @param repayLoanCodeByDeduct 账务码
     * @return 合并后的账务码
     */
    public static List<LoanCodeDO> mergeCode(List<LoanCodeDO> repayAdjustLoanCodes,
                                             Map<String, List<LoanCodeDO>> repayLoanCodeByDeduct) {
        List<LoanCodeDO> loanCodeDOS = Lists.newArrayList();
        List<LoanCodeDO> repayIncomeCodeDOS = repayLoanCodeByDeduct.values().stream()
                .flatMap(Collection::stream).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(repayAdjustLoanCodes)) {
            loanCodeDOS.addAll(repayAdjustLoanCodes);
        }
        if (CollectionUtils.isNotEmpty(repayIncomeCodeDOS)) {
            loanCodeDOS.addAll(repayIncomeCodeDOS);
        }
        return loanCodeDOS;
    }

    /**
     * 还款入账账务码生成
     * @param context           还款上下文
     * @param loanChangeBOs     变更明细
     * @param loanCodeConfigMap 账务码配置
     * @return 账务码
     */
    public static Map<String, List<LoanCodeDO>> buildRepayLoanCode(RepayIncomeContext context,
                                                                   Map<String, List<LoanChangeBO>> loanChangeBOs,
                                                                   Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                                                   LoanEventMappingConfig mappingConfig) {
        Map<String, RepayDeductBO> repayDeductBOMap = context.getRepayBO().getRepayDeductList().stream()
                .collect(Collectors.toMap(RepayDeductBO::getDeductBizSerialNo, Function.identity()));
        return loanChangeBOs.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entryResult -> {
            RepayDeductBO repayDeductBO = repayDeductBOMap.get(entryResult.getKey());
            LoanCodeExtraInfoBO extraInfoBO = LoanCodeUtils.buildCodeExtraInfo(context.getRepayBO().getRepaySerialNo(), repayDeductBO);
            return entryResult.getValue().stream().map(loanChangeBO ->
                    RepayUtilService.generateRepayLoanCodes(loanChangeBO, context, loanCodeConfigMap, mappingConfig, extraInfoBO)
            ).flatMap(List::stream).collect(Collectors.toList());
        }));
    }

    /**
     * 标记账务码生成
     * @param loanChangeBO 借据还款结果
     * @param context 上下文
     * @param loanCodeConfigMap 配置
     * @param mappingConfig 映射配置
     * @return 账务码
     */         
    public static List<LoanCodeDO> generateTagLoanCodes(LoanChangeBO loanChangeBO, TagContext context,
                                                        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                                        LoanEventMappingConfig mappingConfig) {
        LoanCodeInputBO inputBO = buildLoanCodeInputBO(loanChangeBO, context, loanCodeConfigMap,
                mappingConfig);
        return new LoanCodeGenerateService().loanCode(inputBO);

    }

    /**
     * 构建入参
     * @param loanChangeBO 借据还款结果
     * @param extraInfoBO 额外信息
     * @param context 上下文
     * @param loanCodeConfigMap 代码配置
     * @param mappingConfig 映射配置
     * @return 入参
     */
    private static LoanCodeInputBO buildLoanCodeInputBO(LoanChangeBO loanChangeBO,
                                                        TagContext context,
                                                        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                                        LoanEventMappingConfig mappingConfig) {
        AssetTaggingBo assetTaggingBo = context.getAssetTaggingBo();
        return LoanCodeInputBO.builder()
                .loanChangeBO(loanChangeBO)
                // 入账流水号 or 扣款流水号
                .bizSerial(context.getBizSerial())
                .loanEventEnum(mappingConfig.getLoanEventEnum())
                .incomeDate(LocalDateTime.now())
                .transDate(context.getTagTime())
                .uid(assetTaggingBo.getUid())
                .loanCodeConfigMap(loanCodeConfigMap)
                .loanEventMappingConfig(mappingConfig)
                .build();
    }


    /**
     * 根据子借据tc合并出主借据的tc
     *
     * @param subLoanCodes 子借据的tc
     * @param termDoMap    主分期对象
     * @param loanDO       主借据对象
     * @return 主借据tc
     */
    public static List<LoanCodeDO> generateMainLoanCodeBySubLoanCodes(List<LoanCodeDO> subLoanCodes, Map<Integer, TermDO> termDoMap, LoanDO loanDO) {
        Map<String, List<LoanCodeDO>> subLoanCOdeMap = subLoanCodes.stream()
                .collect(Collectors.groupingBy(LoanCodeUtils::loanCodeKey));
        return subLoanCOdeMap.values().stream()
                .map(loanCodeDOS -> {
                    LoanCodeDO subLoancodeDo = loanCodeDOS.get(0);
                    TermDO mianTermDo = termDoMap.get(subLoancodeDo.getTermNo());
                    LoanCodeDO mainLoanCode = new LoanCodeDO();
                    mainLoanCode.setLoanCodeId(SimpleUUIDUtils.generator());
                    mainLoanCode.setBizSerial(subLoancodeDo.getBizSerial());
                    mainLoanCode.setUid(subLoancodeDo.getUid());
                    mainLoanCode.setEvent(subLoancodeDo.getEvent());
                    mainLoanCode.setSendAccounting(Indicator.N);
                    mainLoanCode.setBillNo(mianTermDo.getBillNo());
                    mainLoanCode.setTermId(mianTermDo.getTermId());
                    mainLoanCode.setTermNo(mianTermDo.getTermNo());
                    mainLoanCode.setLoanCode(subLoancodeDo.getLoanCode());
                    mainLoanCode.setLoanCodeName(subLoancodeDo.getLoanCodeName());
                    mainLoanCode.setBalanceComponent(subLoancodeDo.getBalanceComponent());
                    mainLoanCode.setAmount(loanCodeDOS.stream().mapToInt(LoanCodeDO::getAmount).sum());
                    mainLoanCode.setProductCd(loanDO.getProductCd());
                    mainLoanCode.setAssetId(loanDO.getAssetId());
                    mainLoanCode.setChannel(loanDO.getChannel());
                    mainLoanCode.setTradeDate(subLoancodeDo.getTradeDate());
                    mainLoanCode.setIncomeDate(subLoancodeDo.getIncomeDate());
                    mainLoanCode.setBillCutDayExceedStatus(subLoancodeDo.getBillCutDayExceedStatus());
                    mainLoanCode.setOutAccountStatus(subLoancodeDo.getOutAccountStatus());
                    mainLoanCode.setCompensatedStatus(subLoancodeDo.getCompensatedStatus());
                    mainLoanCode.setBuyback(subLoancodeDo.getBuyback());
                    mainLoanCode.setSummary(subLoancodeDo.getSummary());
                    mainLoanCode.setRemark(subLoancodeDo.getRemark());
                    mainLoanCode.setLabelProcess(subLoancodeDo.getLabelProcess());
                    mainLoanCode.setLabelObtained(subLoancodeDo.getLabelObtained());
                    mainLoanCode.setLabelWriteOff(subLoancodeDo.getLabelWriteOff());
                    mainLoanCode.setLabelOwned(subLoancodeDo.getLabelOwned());
                    mainLoanCode.setLabelHandled(subLoancodeDo.getLabelHandled());
                    mainLoanCode.setExtraInfo(subLoancodeDo.getExtraInfo());
                    mainLoanCode.setLoanType(LoanTypeEnum.JOINT_LOAN_MAIN.name());
                    return mainLoanCode;
                })
                .collect(Collectors.toList());
    }

    /**
     * 生成主tc 合并key
     *
     * @param subLoanDo 子tc
     * @return 主tc 合并key
     */
    private static String loanCodeKey(LoanCodeDO subLoanDo) {
        return subLoanDo.getTermNo() + subLoanDo.getLoanCode() + subLoanDo.getBalanceComponent();
    }


    private static LoanCodeExtraInfoBO buildCodeExtraInfo(String repaySerialNo, RepayDeductBO repayDeductBO) {
        return LoanCodeExtraInfoBO.builder()
                .deductChannel(repayDeductBO.getDeductChannel())
                .deductBizSerialNo(repayDeductBO.getDeductBizSerialNo())
                .deductWayEnum(repayDeductBO.getDeductWayEnum() != null ? repayDeductBO.getDeductWayEnum().name() : null)
                .deductMerchantNo(repayDeductBO.getDeductMerchantNo())
                .deductShareSubject(repayDeductBO.getDeductShareSubject())
                .repayApplySerial(repaySerialNo)
                .build();
    }

    /**
     * 还款行为账务码生成
     * @param context 上下文
     * @param loanChangeBOS 账务码
     * @param loanCodeConfigMap 账务码配置
     * @return 账务码
     */
    public static List<LoanCodeDO> buildRepayAdjustLoanCode(RepayIncomeContext context, List<LoanChangeBO> loanChangeBOS,
                                                            Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                                            LoanEventMappingConfig mappingConfig) {
        LoanCodeExtraInfoBO extraInfoBO = buildCodeExtraInfo((context.getRepayBO().getRepaySerialNo()), context.getRepayBO().getRepayDeductList().get(0));
        return loanChangeBOS.stream()
                .map(loanChangeBO -> RepayUtilService.generateRepayLoanCodes(loanChangeBO, context, loanCodeConfigMap, mappingConfig, extraInfoBO))
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    /**
     * 调整账务码生成
     *
     * @param syncTermBO 同步账务码参数
     * @param loanChangeBOS 账务码生成参数
     * @param loanCodeConfigMap 账务码配置
     * @param mappingConfig 账务码映射
     * @return 生成的账务码
     */
    public static List<LoanCodeDO> buildAdjustLoanCode(SyncTermBO syncTermBO,
                                                       List<LoanChangeBO> loanChangeBOS,
                                                       Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                                       LoanEventMappingConfig mappingConfig) {

        LoanCodeExtraInfoBO extraInfoBO = buildAdjustCodeExtraInfo(syncTermBO);
        return loanChangeBOS.stream()
                .map(loanChangeBO -> generateAdjustLoanCodes(loanChangeBO, syncTermBO,
                        loanCodeConfigMap, mappingConfig, extraInfoBO))
                .flatMap(List::stream).collect(Collectors.toList());
    }

    private static LoanCodeExtraInfoBO buildAdjustCodeExtraInfo(SyncTermBO syncTermBO) {
        return LoanCodeExtraInfoBO.builder()
                .deductChannel(null)
                .deductBizSerialNo(syncTermBO.getAdjustSerialNo())
                .deductWayEnum(null)
                .deductMerchantNo(null)
                .deductShareSubject(null)
                .repayApplySerial(syncTermBO.getAdjustSerialNo())
                .build();
    }

    private static List<LoanCodeDO> generateAdjustLoanCodes(LoanChangeBO loanChangeBO,
                                                            SyncTermBO syncTermBO,
                                                            Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                                            LoanEventMappingConfig mappingConfig,
                                                            LoanCodeExtraInfoBO extraInfoBO) {
        LoanCodeInputBO inputBO = buildLoanCodeInputBO(loanChangeBO, extraInfoBO, syncTermBO, loanCodeConfigMap,
                mappingConfig);
        return new LoanCodeGenerateService().loanCode(inputBO);
    }

    private static LoanCodeInputBO buildLoanCodeInputBO(LoanChangeBO loanChangeBO,
                                                        LoanCodeExtraInfoBO extraInfoBO,
                                                        SyncTermBO syncTermBO,
                                                        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                                        LoanEventMappingConfig mappingConfig) {
        return LoanCodeInputBO.builder()
                .loanChangeBO(loanChangeBO)
                // 入账流水号 or 扣款流水号
                .bizSerial(extraInfoBO.getDeductBizSerialNo())
                .loanEventEnum(mappingConfig.getLoanEventEnum())
                .incomeDate(LocalDateTime.now())
                .transDate(LocalDateUtil.nowWithTargetDate(syncTermBO.getBusinessDate()))
                .uid(syncTermBO.getUid())
                .loanCodeConfigMap(loanCodeConfigMap)
                .loanEventMappingConfig(mappingConfig)
                .extraInfoBO(extraInfoBO)
                .build();
    }

    /**
     * 获取账务码变更的期数
     *
     * @param loanCodeDOS 账务码
     * @return 账务码变更的期数
     */
    public static Map<String, List<Integer>> getChangeTermNos(List<LoanCodeDO> loanCodeDOS) {
        return loanCodeDOS.stream().collect(Collectors.groupingBy(LoanCodeDO::getBillNo))
                .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> entry.getValue().stream().map(LoanCodeDO::getTermNo).distinct()
                                .collect(Collectors.toList())));
    }

    /**
     * 过滤账务码变更的期数
     *
     * @param loanCodeDOS 账务码
     * @param termDOMap 期数
     * @return 账务码变更的期数
     */
    public static List<TermDO> filterChangeTermList(List<LoanCodeDO> loanCodeDOS,
                                                    Map<String, List<TermDO>> termDOMap) {
        List<String> changedTermIds = loanCodeDOS.stream().map(LoanCodeDO::getTermId)
                .distinct().collect(Collectors.toList());
        return termDOMap.values().stream().flatMap(List::stream).filter(e -> changedTermIds.contains(e.getTermId()))
                .collect(Collectors.toList());
    }

    /**
     * filterChangeLoanList
     *
     * @param loanCodeDOS loanCodeDOS
     * @param loanDOMap loanDOMap
     * @return List<LoanDO>
     */
    public static List<LoanDO> filterChangeLoanList(List<LoanCodeDO> loanCodeDOS,
                                                    Map<String, LoanDO> loanDOMap) {
        Set<String> billNos = loanCodeDOS.stream().map(LoanCodeDO::getBillNo).collect(Collectors.toSet());
        return loanDOMap.values().stream().filter(e -> billNos.contains(e.getBillNo()))
                .collect(Collectors.toList());
    }

    /**
     * filterChangeSeqList
     *
     * @param loanCodeDOS loanCodeDOS
     * @param seqDOMap seqDOMap
     * @return List<LedgerSeqDO>
     */
    public static List<LedgerSeqDO> filterChangeSeqList(List<LoanCodeDO> loanCodeDOS,
                                                        Map<String, LedgerSeqDO> seqDOMap) {
        Set<String> billNos = loanCodeDOS.stream().map(LoanCodeDO::getBillNo).collect(Collectors.toSet());
        return seqDOMap.values().stream().filter(e -> billNos.contains(e.getBillNo()))
                .collect(Collectors.toList());
    }

    /**
     * filterFundChangeTermList
     *
     * @param loanCodeDOS loanCodeDOS
     * @param termDOMap termDOMap
     * @return List<TermFundDO>
     */
    public static List<TermFundDO> filterFundChangeTermList(List<LoanCodeDO> loanCodeDOS,
                                                            Map<String, List<TermFundDO>> termDOMap) {
        List<String> changedTermIds = loanCodeDOS.stream().map(LoanCodeDO::getTermId)
                .distinct().collect(Collectors.toList());
        return termDOMap.values().stream().flatMap(List::stream).filter(e -> changedTermIds.contains(e.getTermId()))
                .collect(Collectors.toList());
    }

    /**
     * filterFundChangeLoanList
     *
     * @param loanCodeDOS loanCodeDOS
     * @param loanDOMap loanDOMap
     * @return List<LoanFundDO>
     */
    public static List<LoanFundDO> filterFundChangeLoanList(List<LoanCodeDO> loanCodeDOS,
                                                            Map<String, LoanFundDO> loanDOMap) {
        Set<String> billNos = loanCodeDOS.stream().map(LoanCodeDO::getBillNo).collect(Collectors.toSet());
        return loanDOMap.values().stream().filter(e -> billNos.contains(e.getBillNo()))
                .collect(Collectors.toList());
    }

    /**
     * filterFundChangeSeqList
     *
     * @param loanCodeDOS loanCodeDOS
     * @param seqDOMap seqDOMap
     * @return List<LedgerSeqFundDO>
     */
    public static List<LedgerSeqFundDO> filterFundChangeSeqList(List<LoanCodeDO> loanCodeDOS,
                                                                Map<String, LedgerSeqFundDO> seqDOMap) {
        Set<String> billNos = loanCodeDOS.stream().map(LoanCodeDO::getBillNo).collect(Collectors.toSet());
        return seqDOMap.values().stream().filter(e -> billNos.contains(e.getBillNo()))
                .collect(Collectors.toList());
    }
}
