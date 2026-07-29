package cn.caijiajia.repayfront.audit.service.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.repayfront.audit.constants.FeatureCalculationRule;
import cn.caijiajia.repayfront.audit.constants.FeatureSubjectDomain;
import cn.caijiajia.repayfront.audit.constants.PreAuditPolicyType;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyBatchUpdateDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyQueryDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.RuleCondition;
import cn.caijiajia.repayfront.audit.service.IPreAuditPolicyService;
import cn.caijiajia.repayfront.mysql.domain.TPreAuditPolicy;
import cn.caijiajia.repayfront.mysql.mapper.TPreAuditPolicyMapper;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 预审规则服务实现类
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Slf4j
@Service
public class PreAuditPolicyServiceImpl implements IPreAuditPolicyService {

    @Autowired
    private TPreAuditPolicyMapper preAuditPolicyMapper;

    @Override
    public List<PreAuditPolicyDTO> getPolicyList(PreAuditPolicyQueryDTO request) {
        log.info("查询预审规则列表，请求参数：{}", request.toString());

        // 查询所有规则
        List<TPreAuditPolicy> policies = preAuditPolicyMapper.findAll();

        // 过滤和转换
        List<PreAuditPolicyDTO> policyInfoList = policies.stream()
            .filter(policy -> {
                // 按 status 过滤
                if (StringUtils.isNotBlank(request.getStatus())
                    && !request.getStatus().equals(policy.getStatus())) {
                    return false;
                }
                // 按 ruleType 过滤
                if (StringUtils.isNotBlank(request.getRuleType())
                    && !request.getRuleType().equals(policy.getRuleType())) {
                    return false;
                }
                return true;
            })
            .map(this::convertToPreAuditPolicyDTO)
            .sorted(Comparator.comparing(PreAuditPolicyDTO::getPriority))
            .collect(Collectors.toList());

        log.info("查询预审规则列表完成，共{}条记录", policyInfoList.size());

        return policyInfoList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public boolean batchUpdatePolicy(PreAuditPolicyBatchUpdateDTO request) {
        log.info("批量更新预审规则，请求参数：{}", request.toString());

        // 校验所有规则的有效性
        validateRules(request.getRules());

        // 【性能优化】一次性查询所有规则，避免在循环中重复查询（原代码是 O(N^2) 复杂度）
        List<TPreAuditPolicy> allPolicies = preAuditPolicyMapper.findAll();
        Map<String, TPreAuditPolicy> policyMap = allPolicies.stream()
            .collect(Collectors.toMap(TPreAuditPolicy::getRuleId, p -> p));

        // 对传入的规则列表进行排序处理
        sortRulesByPriority(request.getRules(), allPolicies);

        int successCount = 0;

        for (PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo ruleInfo : request.getRules()) {
            // O(1) 时间复杂度查找，而不是每次循环都全表扫描
            TPreAuditPolicy existingPolicy = policyMap.get(ruleInfo.getRuleId());

            if (existingPolicy == null) {
                // 新增规则
                insertPolicy(ruleInfo, request.getOperator());
            } else {
                // 更新规则
                updatePolicy(ruleInfo, existingPolicy, request.getOperator());
            }
            successCount++;
        }

        log.info("批量更新预审规则完成：成功{}条，总{}条", successCount, request.getRules().size());

        // 如果处理数量与期望不符，抛出异常触发事务回滚
        if (successCount != request.getRules().size()) {
            throw new RuntimeException("批量更新失败：期望" + request.getRules().size() + "条，实际成功" + successCount + "条");
        }

        return true;
    }

    /**
     * 对规则列表进行排序处理
     * 排序规则：
     * 1. 先过滤 status == ONLINE 的规则，只排序 ONLINE 规则
     * 2. 查询 ONLINE 固定规则的 max(priority) + 1，作为可配置规则排序的开始
     * 3. 直接按传入的列表遍历自增，不改变原列表的相对顺序
     *
     * @param rules 待排序的规则列表
     * @param allPolicies 所有已存在的规则
     */
    private void sortRulesByPriority(List<PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo> rules,
                                      List<TPreAuditPolicy> allPolicies) {
        // 1. 过滤出 ONLINE 的规则
        List<PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo> onlineRules = rules.stream()
            .filter(rule -> AuditPolicyStatusCode.ONLINE.name().equals(rule.getStatus()))
            .collect(Collectors.toList());

        if (onlineRules.isEmpty()) {
            log.info("没有 ONLINE 状态的规则需要排序");
            return;
        }

        // 2. 查询 ONLINE 固定规则的最大优先级
        Integer maxFixedPriority = allPolicies.stream()
            .filter(policy -> PreAuditPolicyType.FIXED.getCode().equals(policy.getRuleType()) && AuditPolicyStatusCode.ONLINE.name().equals(policy.getStatus()))
            .map(TPreAuditPolicy::getPriority)
            .max(Integer::compareTo)
            .orElse(0);

        // 3. 可配置规则排序的起始值 = max(固定规则优先级) + 1
        int startPriority = maxFixedPriority + 1;

        log.info("开始对 ONLINE 规则进行排序，固定规则最大优先级：{}，可配置规则起始优先级：{}",
            maxFixedPriority, startPriority);

        // 4. 按传入列表的顺序自增分配 priority
        int currentPriority = startPriority;
        for (PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo rule : onlineRules) {
            rule.setPriority(currentPriority);
            log.debug("规则 {} 分配优先级：{}", rule.getRuleId(), currentPriority);
            currentPriority++;
        }

        log.info("ONLINE 规则排序完成，共处理 {} 条规则", onlineRules.size());
    }

    /**
     * 转换为 PreAuditPolicyDTO
     */
    private PreAuditPolicyDTO convertToPreAuditPolicyDTO(TPreAuditPolicy policy) {
        PreAuditPolicyDTO.PreAuditPolicyDTOBuilder builder = PreAuditPolicyDTO.builder()
            .ruleId(policy.getRuleId())
            .ruleName(policy.getRuleName())
            .ruleType(policy.getRuleType())
            .priority(policy.getPriority())
            .ruleCondition(policy.getRuleCondition())
            .status(policy.getStatus())
            .description(policy.getDescription())
            .createdAt(policy.getCreatedAt())
            .updatedAt(policy.getUpdatedAt());

        // 可配置规则解析 featureName、featureCalculationRule、featureThreshold
        if ("CUSTOM".equals(policy.getRuleType())) {
            parseRuleCondition(policy, builder);
        }

        return builder.build();
    }

    /**
     * 解析规则条件 JSON
     */
    private void parseRuleCondition(TPreAuditPolicy policy, PreAuditPolicyDTO.PreAuditPolicyDTOBuilder builder) {
        try {
            String ruleCondition = policy.getRuleCondition();
            if (StringUtils.isNotBlank(ruleCondition)) {
                RuleCondition condition = RuleCondition.parse(ruleCondition);
                if (condition != null) {
                    builder.featureSubjectDomain(condition.getFeatureSubjectDomain());
                    builder.featureName(condition.getFeatureName());
                    builder.featureKey(condition.getFeatureKey());
                    builder.featureCalculationRule(condition.getFeatureCalculationRule());
                    Object value = condition.getFeatureThreshold();
                    builder.featureThreshold(value != null ? value.toString() : null);
                }
            }
        } catch (Exception e) {
            log.warn("解析规则条件失败：ruleId={}, ruleCondition={}, error={}",
                policy.getRuleId(), policy.getRuleCondition(), e.getMessage());
        }
    }

    /**
     * 新增规则
     */
    private void insertPolicy(PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo ruleInfo, String operator) {
        // 生成 ruleId：如果未传则自动生成（格式：featureName_时间戳毫秒）
        String ruleId = ruleInfo.getRuleId();
        if (StringUtils.isBlank(ruleId)) {
            String timestamp = String.valueOf(System.currentTimeMillis());
            String featureName = ruleInfo.getFeatureName();
            // 长度截取：ruleId 最大长度 100，预留 14 位给时间戳，featureName 最多 86 位
            int maxFeatureNameLength = 100 - timestamp.length() - 1; // 减 1 是为了下划线
            if (featureName.length() > maxFeatureNameLength) {
                featureName = featureName.substring(0, maxFeatureNameLength);
            }
            ruleId = featureName + "_" + timestamp;
        }

        // 生成 ruleName：如果未传则使用 featureName，长度限制 100
        String ruleName = ruleInfo.getRuleName();
        if (StringUtils.isBlank(ruleName)) {
            ruleName = ruleInfo.getFeatureName();
        }
        // ruleName 长度截取：最大 100 字符
        if (ruleName.length() > 100) {
            ruleName = ruleName.substring(0, 100);
        }

        TPreAuditPolicy policy = TPreAuditPolicy.builder()
            .ruleId(ruleId)
            .ruleName(ruleName)
            .ruleType("CUSTOM")
            .priority(ruleInfo.getPriority())
            .ruleCondition(buildRuleCondition(ruleInfo))
            .status(ruleInfo.getStatus())
            .description(ruleInfo.getDescription())
            .createdBy(operator)
            .updatedBy(operator)
            .build();

        preAuditPolicyMapper.save(policy);
        log.info("新增预审规则成功：ruleId={}", ruleId);
    }

    /**
     * 更新规则
     */
    private void updatePolicy(PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo ruleInfo,
                               TPreAuditPolicy existingPolicy, String operator) {
        existingPolicy.setRuleName(ruleInfo.getRuleName());
        existingPolicy.setPriority(ruleInfo.getPriority());
        existingPolicy.setRuleCondition(buildRuleCondition(ruleInfo));
        existingPolicy.setStatus(ruleInfo.getStatus());
        existingPolicy.setDescription(ruleInfo.getDescription());
        existingPolicy.setUpdatedBy(operator);
        existingPolicy.setUpdatedAt(new Date());

        preAuditPolicyMapper.updateByPrimaryKey(existingPolicy);
        log.info("更新预审规则成功：ruleId={}", ruleInfo.getRuleId());
    }

    /**
     * 构建规则条件 JSON
     */
    private String buildRuleCondition(PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo ruleInfo) {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(ruleInfo.getFeatureSubjectDomain())
            .featureName(ruleInfo.getFeatureName())
            .featureKey(ruleInfo.getFeatureKey())
            .featureCalculationRule(ruleInfo.getFeatureCalculationRule())
            .featureThreshold(ruleInfo.getFeatureThreshold())
            .build();

        return condition.toJson();
    }

    /**
     * 校验规则列表
     */
    private void validateRules(List<PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo> rules) {
        if (rules == null || rules.isEmpty()) {
            throw new IllegalArgumentException("规则列表不能为空");
        }

        for (PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo ruleInfo : rules) {
            // 校验 featureSubjectDomain
            if (StringUtils.isNotBlank(ruleInfo.getFeatureSubjectDomain())) {
                if (!FeatureSubjectDomain.isValid(ruleInfo.getFeatureSubjectDomain())) {
                    throw new IllegalArgumentException(
                        String.format("无效的 featureSubjectDomain：%s，只支持：%s、%s",
                            ruleInfo.getFeatureSubjectDomain(),
                            FeatureSubjectDomain.UID.getCode(),
                            FeatureSubjectDomain.STG_ORD_NO.getCode())
                    );
                }
            }

            // 校验 featureCalculationRule
            if (StringUtils.isNotBlank(ruleInfo.getFeatureCalculationRule())) {
                if (!FeatureCalculationRule.isValid(ruleInfo.getFeatureCalculationRule())) {
                    throw new IllegalArgumentException(
                        String.format("无效的 featureCalculationRule：%s，只支持：%s、%s、%s、%s、%s、%s",
                            ruleInfo.getFeatureCalculationRule(),
                            FeatureCalculationRule.GREATER_THAN.getCode(),
                            FeatureCalculationRule.GREATER_THAN_OR_EQUAL.getCode(),
                            FeatureCalculationRule.EQUAL.getCode(),
                            FeatureCalculationRule.LESS_THAN.getCode(),
                            FeatureCalculationRule.LESS_THAN_OR_EQUAL.getCode(),
                            FeatureCalculationRule.NOT_EQUAL.getCode())
                    );
                }
            }
        }

        log.info("规则校验通过：共{}条规则", rules.size());
    }
}
