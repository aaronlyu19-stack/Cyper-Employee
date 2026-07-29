package cn.caijiajia.repayfront.audit.service.mgr.check;

import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionDefinitionConstants;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyBizTypeOption;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyCustomerGroupOption;
import cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditpolicy.po.FeatureLable;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public class AuditPolicySectionOptionChecker {

    private AuditPolicySectionOptionChecker() {
    }

    /**
     * 1. 根据每个 section 独立的规则，对 option 进行校验 并对 option 进行整理 <br />
     * 2. 根据通用规则，对 section 中的 option 进行校验，关注 section 与 option 的关系 <br />
     * 3. 根据规则对 option 进行校验「检查section 与 option 是否匹配，检查 option 的 value 格式是否正确」 <br />
     */
    public static void checkForPostAuditPolicy(List<AuditPolicyForm> policyFormList) {
        // section, option 校验
        policyFormList.stream()
            .filter(Objects::nonNull)
            .map(AuditPolicyForm::getAuditPolicySectionList)
            .flatMap(Collection::stream)
            .map(AuditPolicySectionDefinitionUtils::mapToSectionCodeSectionEntry)
            .peek(AuditPolicySectionOptionChecker::checkAndArrangeOptionSpecial)
            .peek(AuditPolicySectionOptionChecker::checkSectionOptionCommon)
            .map(AuditPolicySectionOptionChecker::flatMapToSectionOptionEntryList)
            .flatMap(Collection::stream)
            .forEach(pair -> checkForOption(pair.getLeft(), pair.getRight()));

        // matchActionSection 校验
        policyFormList.stream()
            .filter(Objects::nonNull)
            .map(AuditPolicyForm::getPolicyMatchActionSection)
            .forEach(AuditPolicySectionOptionChecker::checkForPolicyMatchAction);
    }

    /**
     * 根据每个 section 独立的规则，对 option 进行校验，以及对 option 进行整理
     */
    private static void checkAndArrangeOptionSpecial(Pair<AuditPolicySectionCode, AuditPolicyForm.AuditPolicySection> sectionPair) {
        AuditPolicySectionCode sectionCode = sectionPair.getLeft();
        AuditPolicyForm.AuditPolicySection section = sectionPair.getRight();
        AuditPolicySectionDefinitionUtils.arrangeAndCheckOptionForSection(sectionCode, section);
    }

    private static List<Pair<AuditPolicySectionCode, AuditPolicyForm.AuditPolicySection.Option>> flatMapToSectionOptionEntryList(Pair<AuditPolicySectionCode, AuditPolicyForm.AuditPolicySection> sectionPair) {
        return sectionPair.getRight().getOptionList().stream()
            .map(s -> Pair.of(sectionPair.getLeft(), s))
            .collect(Collectors.toList());
    }

    /**
     * 根据通用规则，对 section 中的 option 进行校验
     * 检查 option 不可重复，不可为空
     */
    private static void checkSectionOptionCommon(Pair<AuditPolicySectionCode, AuditPolicyForm.AuditPolicySection> sectionPair) {
        AuditPolicyForm.AuditPolicySection section = sectionPair.getRight();
        List<AuditPolicyForm.AuditPolicySection.Option> optionList = section.getOptionList();

        // 每个 section 中的 option 不可重复
        Set<String> optionCodeSet = optionList.stream().map(AuditPolicyForm.AuditPolicySection.Option::getCode).collect(Collectors.toSet());
        if (optionCodeSet.size() != optionList.size()) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,
                "optionSet.size():" + optionCodeSet.size() + ", optionList().size():" + optionList.size() + ", section:" + JSON.toJSONString(section));
        }

        // 每个 section 中必须有 option
        if (optionCodeSet.isEmpty()) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,
                "optionSet.isEmpty(), section:" + JSON.toJSONString(section));
        }
    }

    /**
     * 根据 option 规则进行校验「检查section 与 option 是否匹配，检查 option 的 value 格式是否正确」
     */
    private static void checkForOption(AuditPolicySectionCode sectionCode, AuditPolicyForm.AuditPolicySection.Option option) {

        // 检查 option 是否匹配 section
        if (!AuditPolicySectionDefinitionUtils.isContained(sectionCode, option.getCode())) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, sectionCode + ":" + JSON.toJSONString(option));
        }

        // 检查需要传值的 option 是否正确传值
        boolean valueSetup = AuditPolicySectionDefinitionUtils.optionValueSetup(sectionCode, option.getCode());
        boolean valueListNotEmpty = CollectionUtils.isNotEmpty(option.getValueList());
        //订单业务类型为为API_ASSET场景时存在可有可无值的场景，不校验
        if(!AuditPolicyBizTypeOption.API_ASSET.name().equals(option.getCode())){
            if (valueSetup ^ valueListNotEmpty) {
                throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,
                        "valueSetup:" + valueSetup + ", valueListNotEmpty:" + valueListNotEmpty + ", sectionCode:" + sectionCode + ":" + JSON.toJSONString(option));
            }
        }
        //如果是客群下特征平台标签，特殊校验。
        if (valueSetup && AuditPolicySectionCode.CUSTOMER_GROUP == sectionCode
                && AuditPolicyCustomerGroupOption.FEATURE_LABLE.name().equals(option.getCode())) {
            String featureStr = option.getValueList().get(0);//if (valueSetup ^ valueListNotEmpty)处判断已确认list不为空。
            FeatureLable featureLable = JSON.parseObject(featureStr, FeatureLable.class);
            if(featureLable == null || CollectionUtils.isEmpty(featureLable.getFeatureDataList())){
                throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,"客群-特征平台配置不能为空");
            }
            if(featureLable.getFeatureDataList().size() > 1 && featureLable.getFlagIsAnd() == null){
                throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,"客群-特征平台配置多标签时关联关系不能为空");
            }
            featureLable.getFeatureDataList().forEach(item -> {
                if(item == null || StringUtils.isBlank(item.getFeatureKey()) || item.getFeatureValue() == null || item.getRelationType() == null){
                    throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,"客群-特征平台标签配置不能为空");
                }
                if((item.getFeatureValue() instanceof String) && !FeatureLable.RelationType.isStringRelationType(item.getRelationType())){
                    throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,"客群-特征平台配置标签关系错误");
                }
                if(!(item.getFeatureValue() instanceof String) && !(item.getFeatureValue() instanceof Integer)){
                    throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,"客群-特征平台配置标签值类型错误");
                }

            });

        }
    }

    private static void checkForPolicyMatchAction(AuditPolicyForm.AuditPolicySection section) {
        if (!AuditPolicySectionDefinitionConstants.POLICY_MATCH_ACTION_SECTION_CODE.equals(section.getCode())) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_SECTION_ERROR, JSON.toJSONString(section));
        }
        if (CollectionUtils.size(section.getOptionList()) != 1) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
        }
        AuditPolicyForm.AuditPolicySection.Option option = section.getOptionList().get(0);
        if (PolicyMatchActionCode.AUTO_REJECTED.name().equals(option.getCode())) {
            if (CollectionUtils.size(option.getValueList()) != 2 ||
                Integer.parseInt(option.getValueList().get(0)) < 0) {
                throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
            }
        } else if (PolicyMatchActionCode.MANUAL_AUDIT.name().equals(option.getCode())) {
            if (CollectionUtils.size(option.getValueList()) != 0) {
                throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
            }
        } else {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
        }
    }
}
