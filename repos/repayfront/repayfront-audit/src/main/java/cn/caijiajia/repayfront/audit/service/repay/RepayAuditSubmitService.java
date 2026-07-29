package cn.caijiajia.repayfront.audit.service.repay;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.RuleCondition;
import cn.caijiajia.repayfront.audit.dto.repay.ArticleMatchInfo;
import cn.caijiajia.repayfront.audit.dto.repay.CommonRepayAuditConfig;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.audit.dto.repay.output.PreAuditResult;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayElementPreSubmitOutput;
import cn.caijiajia.repayfront.audit.constants.FeatureCalculationRule;
import cn.caijiajia.repayfront.audit.constants.FeatureSubjectDomain;
import cn.caijiajia.repayfront.audit.constants.PreAuditPolicyStatus;
import cn.caijiajia.repayfront.audit.constants.PreAuditPolicyType;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.bizflow.RepayBizFlowHelper;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.bpm.RepayAuditSubmitBpmDisplayHelper;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditRecordRepositoryProxy;
import cn.caijiajia.repayfront.audit.service.repay.process.dto.RepayAuditSubmitBpmContext;
import cn.caijiajia.repayfront.audit.service.repay.service.RepayAuditPolicyMatcher;
import cn.caijiajia.repayfront.audit.service.repay.service.StageOrderInfoCollector;
import cn.caijiajia.repayfront.client.FeatureHubClient;
import cn.caijiajia.repayfront.client.LoanSafetyRpc;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;
import cn.caijiajia.repayfront.mysql.domain.TPreAuditPolicy;
import cn.caijiajia.repayfront.mysql.mapper.TPreAuditPolicyMapper;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.repayfront.audit.constants.PreAuditRuleId.*;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Slf4j
@Service
public class RepayAuditSubmitService {

    @Autowired
    private StageOrderInfoCollector stageOrderInfoCollector;

    @Autowired
    private RepayAuditPolicyMatcher repayAuditPolicyMatcher;

    @Autowired
    private AuditRecordRepositoryProxy auditRecordRepositoryProxy;

    @Autowired
    private IFundConfigGather fundConfigGather;

    @Autowired
    private LoanSafetyRpc loanSafetyRpc;

    @Autowired
    private RepayBizFlowHelper repayBizFlowHelper;

    @Autowired
    private Configs configs;

    @Autowired
    private RepayPropertyValidator validator;

    @Autowired
    private TPreAuditPolicyMapper preAuditPolicyMapper;

    @Autowired
    private FeatureHubClient featureHubClient;

    public RepayElementPreSubmitOutput.PreSubmitStatus preSubmitStatusByPreSubmit(String uid, RepayAuditElementInfo info, CommonRepayAuditConfig config) {
        if (autoPassByCommonAuditConfig(uid, info, config)) {
            return RepayElementPreSubmitOutput.PreSubmitStatus.AUTO_PASS;
        }

        if (info.getRepayCategory() == RepayCategory.STAGE) {
            OrdersInfo ordersInfo = loanSafetyRpc.getOrderInfoWithoutPlan(uid, info.getRepayElementNo());
            if (autoPassByBusiness(uid, info, ordersInfo.getProduct(), ordersInfo.getBank(),ordersInfo.getBusinessType())) {
                return RepayElementPreSubmitOutput.PreSubmitStatus.AUTO_PASS;
            }
        }

        Optional<AuditRecordPo> optional = auditRecordRepositoryProxy.selectOneUpToDate(uid, info.getRepayElementNo());
        if (!optional.isPresent()) {
            return RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT;
        }
        AuditRecordPo po = optional.get();
        if (po.getAuditStatus() != AuditStatus.REJECTED) {
            return calcPreSubmitStatus(po.getAuditStatus());
        }

        LocalDate localDate = LocalDate.now();

        if (localDate.equals(LocalDate.from(LocalDateTime.ofInstant(po.getAuditSubmitTime().toInstant(), ZoneId.systemDefault())))) {
            List<AuditRecordPo> recordPoList = auditRecordRepositoryProxy.selectByRepayElementNoOneDay(uid, info.getRepayElementNo(), localDate);
            if (recordPoList.size() >= config.getPolicyMain().getAuditSubmitTimes()) {
                return RepayElementPreSubmitOutput.PreSubmitStatus.EXCEED_LIMIT;
            }
        }

        return RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT;
    }

    /**
     * 批量预审校验（优化版本）
     * 按规则类型分组处理，减少重复的数据库和 RPC 调用
     *
     * @param uid 用户 ID
     * @param repayAuditElementInfoList 还款审核要素信息列表
     * @param config 通用审核配置
     * @return 预审结果 Map，key 为 repayElementNo，value 为预审结果（包含状态和规则 ID）
     */
    public Map<String, PreAuditResult> batchPreSubmitStatusByPreSubmit(
            String uid, List<RepayAuditElementInfo> repayAuditElementInfoList, CommonRepayAuditConfig config) {

        // 初始化：所有记录默认为需要人工审核
        Map<String, PreAuditResult> resultMap = new HashMap<>();
        for (RepayAuditElementInfo info : repayAuditElementInfoList) {
            resultMap.put(info.getRepayElementNo(), PreAuditResult.manualAudit());
        }

        // 第一阶段：白名单检查（检查白名单、审核开关）
        checkWhitelistRules(uid, repayAuditElementInfoList, config, resultMap);

        // 第二阶段：订单类型检查（轻资产、随借随还、指定订单类型）
        checkOrderTypeRules(uid, repayAuditElementInfoList, config, resultMap);

        // 第三阶段：审核记录检查（审核中、审核通过）
        checkAuditRecordRules(uid, repayAuditElementInfoList, config, resultMap);

        // 第四阶段：审核次数检查
        checkAuditTimesRules(uid, repayAuditElementInfoList, config, resultMap);

        // 第五阶段：自定义特征检查（本次需求新增）
        checkCustomFeatureRules(uid, repayAuditElementInfoList, config, resultMap);

        return resultMap;
    }

    /**
     * 第一阶段：白名单检查
     * 检查白名单、审核开关，白名单内或未配开关返回自动通过
     */
    private void checkWhitelistRules(String uid, List<RepayAuditElementInfo> repayAuditElementInfoList,
                                      CommonRepayAuditConfig config, Map<String, PreAuditResult> resultMap) {
        for (RepayAuditElementInfo info : repayAuditElementInfoList) {
            String elementNo = info.getRepayElementNo();
            PreAuditResult currentResult = resultMap.get(elementNo);

            // 如果已经不是 MANUAL_AUDIT，说明已经被前置规则匹配，跳过
            if (currentResult.getStatus() != RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT) {
                continue;
            }

            if (autoPassByCommonAuditConfig(uid, info, config)) {
                resultMap.put(elementNo,
                    PreAuditResult.autoPass(WHITELIST.getCode(), WHITELIST.getDescription()));
            }
        }
    }

    /**
     * 第二阶段：订单类型检查
     * 检查：轻资产、随借随还、指定订单类型，返回自动通过
     */
    private void checkOrderTypeRules(String uid, List<RepayAuditElementInfo> repayAuditElementInfoList,
                                      CommonRepayAuditConfig config, Map<String, PreAuditResult> resultMap) {
        // 筛选出需要处理的分期订单
        List<RepayAuditElementInfo> stageList = repayAuditElementInfoList.stream()
            .filter(info -> {
                PreAuditResult result = resultMap.get(info.getRepayElementNo());
                return result.getStatus() == RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT &&
                    info.getRepayCategory() == RepayCategory.STAGE;
            })
            .collect(Collectors.toList());

        if (stageList.isEmpty()) {
            return;
        }

        // 批量查询订单信息
        Map<String, OrdersInfo> ordersInfoMap = batchGetOrdersInfo(uid, stageList);

        for (RepayAuditElementInfo info : stageList) {
            String elementNo = info.getRepayElementNo();
            OrdersInfo ordersInfo = ordersInfoMap.get(elementNo);

            if (ordersInfo != null) {
                // 检查轻资产订单
                if (fundConfigGather.isSeamlessV2(ordersInfo.getBank())) {
                    log.info("轻资产订单自动通过，elementNo={}, uid={}", elementNo, uid);
                    resultMap.put(elementNo,
                        PreAuditResult.autoPass(SEAMLESS_V2.getCode(), SEAMLESS_V2.getDescription()));
                    continue;
                }

                // 检查随借随还订单
                if (ProductEnum.ANY_REPAY.name().equals(ordersInfo.getProduct())) {
                    log.info("随借随还订单自动通过，elementNo={}, uid={}", elementNo, uid);
                    resultMap.put(elementNo,
                        PreAuditResult.autoPass(ANY_REPAY.getCode(), ANY_REPAY.getDescription()));
                    continue;
                }

                // 检查指定订单类型
                if (StringUtils.isNotBlank(ordersInfo.getBusinessType()) &&
                    configs.getAuditAutoPassBusinessType().contains(ordersInfo.getBusinessType())) {
                    log.info("指定订单类型自动通过，businessType={}, elementNo={}, uid={}",
                        ordersInfo.getBusinessType(), elementNo, uid);
                    resultMap.put(elementNo,
                        PreAuditResult.autoPass(BUSINESS_TYPE.getCode(),
                            BUSINESS_TYPE.getDescription() + "：" + ordersInfo.getBusinessType()));
                }
            }
        }
    }

    /**
     * 第三阶段：审核记录检查
     * 存在审核中或审核通过的记录，审核通过返回自动通过，审核中返回审核中
     */
    private void checkAuditRecordRules(String uid, List<RepayAuditElementInfo> repayAuditElementInfoList,
                                       CommonRepayAuditConfig config, Map<String, PreAuditResult> resultMap) {
        // 筛选出需要处理的记录
        List<String> needCheckElementNos = repayAuditElementInfoList.stream()
            .filter(info -> resultMap.get(info.getRepayElementNo()).getStatus() ==
                RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT)
            .map(RepayAuditElementInfo::getRepayElementNo)
            .collect(Collectors.toList());

        if (needCheckElementNos.isEmpty()) {
            return;
        }

        // 批量查询审核记录
        Map<String, AuditRecordPo> auditRecordMap = batchGetAuditRecords(uid, needCheckElementNos);

        for (String elementNo : needCheckElementNos) {
            AuditRecordPo po = auditRecordMap.get(elementNo);

            if (po == null) {
                // 无审核记录，保持 MANUAL_AUDIT 状态
                continue;
            }

            if (po.getAuditStatus() != AuditStatus.REJECTED) {
                // 有审核记录且不是拒绝状态
                RepayElementPreSubmitOutput.PreSubmitStatus status = calcPreSubmitStatus(po.getAuditStatus());
                if (status == RepayElementPreSubmitOutput.PreSubmitStatus.AUTO_PASS) {
                    // 审核通过
                    resultMap.put(elementNo,
                        PreAuditResult.autoPass(SAME_DAY_APPROVED.getCode(), SAME_DAY_APPROVED.getDescription()));
                } else {
                    // 审核中
                    resultMap.put(elementNo, PreAuditResult.builder()
                        .status(status)
                        .ruleId(null)
                        .ruleDescription("根据审核记录状态：" + status.name())
                        .build());
                }
            }
            // 如果是 REJECTED 状态，保持 MANUAL_AUDIT，进入下一阶段
        }
    }

    /**
     * 第四阶段：审核次数检查
     * 超过次数返回超出申请次数限制
     */
    private void checkAuditTimesRules(String uid, List<RepayAuditElementInfo> repayAuditElementInfoList,
                                      CommonRepayAuditConfig config, Map<String, PreAuditResult> resultMap) {
        LocalDate localDate = LocalDate.now();

        // 筛选出需要处理的记录
        List<String> needCheckElementNos = repayAuditElementInfoList.stream()
            .filter(info -> {
                PreAuditResult result = resultMap.get(info.getRepayElementNo());
                return result.getStatus() == RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT;
            })
            .map(RepayAuditElementInfo::getRepayElementNo)
            .collect(Collectors.toList());

        if (needCheckElementNos.isEmpty()) {
            return;
        }

        // 批量查询审核记录（已在前序阶段查询，可以复用）
        Map<String, AuditRecordPo> auditRecordMap = batchGetAuditRecords(uid, needCheckElementNos);

        for (String elementNo : needCheckElementNos) {
            AuditRecordPo po = auditRecordMap.get(elementNo);

            // 只有当天被拒绝的订单才需要检查次数
            if (po != null && localDate.equals(LocalDate.from(LocalDateTime.ofInstant(
                po.getAuditSubmitTime().toInstant(), ZoneId.systemDefault())))) {
                List<AuditRecordPo> recordPoList = auditRecordRepositoryProxy.selectByRepayElementNoOneDay(
                    uid, elementNo, localDate);
                if (recordPoList.size() >= config.getPolicyMain().getAuditSubmitTimes()) {
                    resultMap.put(elementNo, PreAuditResult.exceedLimit());
                }
            }
        }
    }

    /**
     * 第五阶段：自定义特征检查（本次需求新增）
     * 查询 pre_audit_policy 中有效的可配置规则，按优先级依次检查是否满足特征
     * 满足就返回自动通过
     */
    private void checkCustomFeatureRules(String uid, List<RepayAuditElementInfo> repayAuditElementInfoList,
                                         CommonRepayAuditConfig config, Map<String, PreAuditResult> resultMap) {
        // 筛选出需要处理的记录（状态为 MANUAL_AUDIT）
        List<RepayAuditElementInfo> needCheckList = repayAuditElementInfoList.stream()
            .filter(info -> resultMap.get(info.getRepayElementNo()).getStatus() ==
                RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT)
            .collect(Collectors.toList());

        if (needCheckList.isEmpty()) {
            return;
        }

        try {
            // 从 pre_audit_policy 表查询有效的可配置规则（已按 priority 排序）
            List<TPreAuditPolicy> customRules = getCustomRules();

            if (customRules == null || customRules.isEmpty()) {
                return;
            }

            // 对每条记录按优先级检查规则
            for (RepayAuditElementInfo info : needCheckList) {
                String elementNo = info.getRepayElementNo();
                PreAuditResult currentResult = resultMap.get(elementNo);

                // 如果已经不是 MANUAL_AUDIT，说明已被其他规则匹配，跳过
                if (currentResult.getStatus() != RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT) {
                    continue;
                }

                // 依次检查每条规则
                for (TPreAuditPolicy rule : customRules) {
                    // 解析规则条件
                    String ruleConditionJson = rule.getRuleCondition();
                    if (StringUtils.isBlank(ruleConditionJson)) {
                        continue;
                    }

                    RuleCondition ruleCondition = RuleCondition.parse(ruleConditionJson);

                    if (ruleCondition == null || !ruleCondition.isValid()) {
                        continue;
                    }

                    // 检查主题域是否匹配
                    FeatureSubjectDomain subjectDomain = ruleCondition.getSubjectDomainEnum();
                    if (subjectDomain == null) {
                        log.warn("无效的特征主题域：ruleId={}, featureSubjectDomain={}",
                            rule.getRuleId(), ruleCondition.getFeatureSubjectDomain());
                        continue;
                    }

                    if (subjectDomain == FeatureSubjectDomain.STG_ORD_NO) {
                        // 订单主题域：只有 repayCategory 是 STAGE 时才执行
                        if (info.getRepayCategory() != RepayCategory.STAGE) {
                            continue;
                        }
                    }
                    // UID 主题域：全部执行，无需额外检查

                    // 确定标识符
                    String identifier = (subjectDomain == FeatureSubjectDomain.UID) ? uid : info.getRepayElementNo();

                    // 查询特征值：使用featureKey查询
                    String featureValue = queryFeatureValue(subjectDomain.getCode(), identifier, ruleCondition.getFeatureKey());

                    // 判断是否满足规则条件
                    if (checkFeatureCondition(featureValue, ruleCondition)) {
                        // 满足条件，更新为 AUTO_PASS
                        log.info("自定义特征规则命中：ruleId={}, ruleName={}, elementNo={}, featureValue={}",
                            rule.getRuleId(), rule.getRuleName(), elementNo, featureValue);
                        resultMap.put(elementNo,
                            PreAuditResult.autoPass(rule.getRuleId(), rule.getRuleName()));
                        break; // 命中规则后，不再检查后续规则
                    }
                }
            }
        } catch (Exception e) {
            log.error("自定义特征检查失败：uid={}, error={}", uid, e.getMessage(), e);
        }
    }

    /**
     * 获取有效的可配置规则
     * 查询条件：status='ONLINE' AND ruleType='CUSTOM'
     * 返回结果按 priority 升序排序
     */
    private List<TPreAuditPolicy> getCustomRules() {
        try {
            // 查询所有规则
            List<TPreAuditPolicy> allPolicies = preAuditPolicyMapper.findAll();

            // 过滤并排序
            return allPolicies.stream()
                .filter(policy -> PreAuditPolicyStatus.ONLINE.getCode().equals(policy.getStatus()))
                .filter(policy -> PreAuditPolicyType.CUSTOM.getCode().equals(policy.getRuleType()))
                .sorted((p1, p2) -> {
                    if (p1.getPriority() == null) return 1;
                    if (p2.getPriority() == null) return -1;
                    return p1.getPriority().compareTo(p2.getPriority());
                })
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("查询自定义规则失败：error={}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    /**
     * 查询特征值
     *
     * @param idType 主题域（UID 或 STG_ORD_NO）
     * @param identifier 标识符（uid 主题域是 uid，订单主题域是 repayElementNo）
     * @param featureField 特征字段
     * @return 特征值
     */
    private String queryFeatureValue(String idType, String identifier, String featureField) {
        try {
            // 检查 FeatureHubClient 是否可用
            if (featureHubClient == null) {
                log.warn("FeatureHubClient 未注入，无法查询特征值：idType={}, identifier={}, featureField={}",
                    idType, identifier, featureField);
                return null;
            }

            // 调用 FeatureHubClient 查询特征值
            // 参数顺序：identifier, idType, featureKeyList
            Map<String, String> featureValueMap = featureHubClient.getFeatureValue(
                identifier, idType, Lists.newArrayList(featureField));

            if (featureValueMap == null || featureValueMap.isEmpty()) {
                log.debug("查询特征值为空：idType={}, identifier={}, featureField={}",
                    idType, identifier, featureField);
                return null;
            }

            String featureValue = featureValueMap.get(featureField);

            log.debug("查询特征值：idType={}, identifier={}, featureField={}, featureValue={}",
                idType, identifier, featureField, featureValue);

            return featureValue;
        } catch (Exception e) {
            log.warn("查询特征值失败：idType={}, identifier={}, featureField={}, error={}",
                idType, identifier, featureField, e.getMessage());
            return null;
        }
    }

    /**
     * 检查特征值是否满足规则条件
     */
    private boolean checkFeatureCondition(String featureValue,
                                          cn.caijiajia.repayfront.audit.dto.preauditpolicy.RuleCondition ruleCondition) {
        if (featureValue == null) {
            return false;
        }

        FeatureCalculationRule operatorEnum = ruleCondition.getCalculationRuleEnum();
        if (operatorEnum == null) {
            log.warn("无效的操作符：operator={}", ruleCondition.getFeatureCalculationRule());
            return false;
        }

        Object threshold = ruleCondition.getFeatureThreshold();
        String operator = operatorEnum.getCode();

        try {
            switch (operatorEnum) {
                case EQUAL:
                    return featureValue.equals(String.valueOf(threshold));

                case NOT_EQUAL:
                    return !featureValue.equals(String.valueOf(threshold));

                case GREATER_THAN:
                    return compareNumeric(featureValue, threshold) > 0;

                case GREATER_THAN_OR_EQUAL:
                    return compareNumeric(featureValue, threshold) >= 0;

                case LESS_THAN:
                    return compareNumeric(featureValue, threshold) < 0;

                case LESS_THAN_OR_EQUAL:
                    return compareNumeric(featureValue, threshold) <= 0;

                default:
                    log.warn("不支持的操作符：operator={}", operator);
                    return false;
            }
        } catch (NumberFormatException e) {
            log.warn("特征值比较失败：featureValue={}, operator={}, threshold={}, error={}",
                featureValue, operator, threshold, e.getMessage());
            return false;
        }
    }

    /**
     * 数值比较（使用 BigDecimal 避免浮点数精度问题）
     *
     * @param value1 数值 1
     * @param value2 数值 2
     * @return 比较结果：>0 表示 value1 > value2，=0 表示相等，<0 表示 value1 < value2
     */
    private int compareNumeric(Object value1, Object value2) {
        BigDecimal bd1 = new BigDecimal(String.valueOf(value1));
        BigDecimal bd2 = new BigDecimal(String.valueOf(value2));
        return bd1.compareTo(bd2);
    }

    /**
     * 批量获取订单信息
     */
    private Map<String, OrdersInfo> batchGetOrdersInfo(String uid, List<RepayAuditElementInfo> stageList) {
        Map<String, OrdersInfo> resultMap = new HashMap<>();
        for (RepayAuditElementInfo info : stageList) {
            try {
                OrdersInfo ordersInfo = loanSafetyRpc.getOrderInfoWithoutPlan(uid, info.getRepayElementNo());
                resultMap.put(info.getRepayElementNo(), ordersInfo);
            } catch (Exception e) {
                log.warn("查询订单信息失败：uid={}, elementNo={}, error={}", uid, info.getRepayElementNo(), e.getMessage());
            }
        }
        return resultMap;
    }

    /**
     * 批量获取审核记录
     */
    private Map<String, AuditRecordPo> batchGetAuditRecords(String uid, List<String> elementNos) {
        Map<String, AuditRecordPo> resultMap = new HashMap<>();
        for (String elementNo : elementNos) {
            Optional<AuditRecordPo> optional = auditRecordRepositoryProxy.selectOneUpToDate(uid, elementNo);
            optional.ifPresent(po -> resultMap.put(elementNo, po));
        }
        return resultMap;
    }

    public AuditStatus repayAuditSubmit(CommonRepayAuditConfig config, List<AuditPolicyArticlePo> policyArticlePoList,
                                        RepayAuditElementInfo repayAuditElementInfo, RepayPolicyUserInfo repayPolicyUserInfo) {
        RepayPolicyUserInfo.RepayElementInfo repayElementInfo = stageOrderInfoCollector.safetyQueryAndBuildUserInfoForRepayElementInfo(repayPolicyUserInfo.getUid(), repayAuditElementInfo);
        repayPolicyUserInfo.setRepayElementInfo(repayElementInfo);
        validator.validate(repayPolicyUserInfo);

        ArticleMatchInfo articleMatchInfo = repayAuditPolicyMatcher.match(repayPolicyUserInfo, policyArticlePoList).orElse(buildForAutoPass(config));
        BpmSimpleForm bpmSimpleForm = null;
        if (articleMatchInfo.getPolicyMatchAction() == PolicyMatchActionCode.MANUAL_AUDIT) {
            bpmSimpleForm = RepayAuditSubmitBpmDisplayHelper.create(policyArticlePoList, repayPolicyUserInfo, articleMatchInfo);
        }
        BizflowResp<RepayAuditSubmitBpmContext> bizFlowResp = repayBizFlowHelper.runRepayAuditSubmit(bpmSimpleForm, articleMatchInfo, repayPolicyUserInfo);
        return bizFlowResp.getRequestParam().getAuditStatus();
    }

    private boolean autoPassByBusiness(String uid, RepayAuditElementInfo info, String product, String assetBank, String businessType) {
        if (fundConfigGather.isSeamlessV2(assetBank)) {
            log.info("轻资产订单，审核自动通过，uid={}", uid);
            return true;
        }
        if (ProductEnum.ANY_REPAY.name().equals(product)) {
            log.info("随借随还订单订单，审核自动通过，uid={}", uid);
            return true;
        }
        if (StringUtils.isNotBlank(businessType) && configs.getAuditAutoPassBusinessType().contains(businessType)) {
            log.info("指定订单类型，审核自动通过，businessType={}, uid={}", businessType, uid);
            return true;
        }
        return false;
    }

    private ArticleMatchInfo buildForAutoPass(CommonRepayAuditConfig config) {
        int autoPassWaitInterval = config.getPolicyMain().getAutoPassWaitInterval();
        return ArticleMatchInfo.create(PolicyMatchActionCode.AUTO_PASS, "", autoPassWaitInterval, "");
    }

    private boolean autoPassByCommonAuditConfig(String uid, RepayAuditElementInfo repayAuditElementInfo, CommonRepayAuditConfig config) {
        if (!config.getPolicyMain().getEnabled()) {
            log.info("还款审核开关未开启，所以审核自动通过，uid={}", uid);
            return true;
        }
        if (config.isUidWhiteListContained()) {
            log.info("用户在 uid 白名单内，所以审核自动通过，uid={}", uid);
            return true;
        }
        return false;
    }

    private RepayElementPreSubmitOutput.PreSubmitStatus calcPreSubmitStatus(AuditStatus auditStatus) {
        switch (auditStatus) {
            case REJECTED:
                return RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT;
            case ACCEPTED:
                return RepayElementPreSubmitOutput.PreSubmitStatus.AUTO_PASS;
            case AUDITING:
                return RepayElementPreSubmitOutput.PreSubmitStatus.AUDITING;
            default:
                throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, auditStatus.name());
        }
    }
}
