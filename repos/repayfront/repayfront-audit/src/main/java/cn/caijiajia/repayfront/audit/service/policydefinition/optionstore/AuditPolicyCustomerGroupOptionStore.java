package cn.caijiajia.repayfront.audit.service.policydefinition.optionstore;

import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.BaseAuditPolicyOptionStore;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyCustomerGroupOption;
import cn.caijiajia.repayfront.audit.util.AuditPolicyDisplayUtils;
import cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditpolicy.po.FeatureLable;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
@Component
public class AuditPolicyCustomerGroupOptionStore extends BaseAuditPolicyOptionStore<AuditPolicyCustomerGroupOption> {

    private static final LinkedHashSet<AuditPolicyCustomerGroupOption> SET = Sets.newLinkedHashSet(Lists.newArrayList(
        AuditPolicyCustomerGroupOption.ALL,
//        AuditPolicyCustomerGroupOption.MAGIC,
        AuditPolicyCustomerGroupOption.UID_PREFIX,
        AuditPolicyCustomerGroupOption.UID,
        AuditPolicyCustomerGroupOption.FEATURE_LABLE
    ));

    @Override
    protected LinkedHashSet<AuditPolicyCustomerGroupOption> optionSet() {
        return SET;
    }

    @Override
    public void specialArrangeAndCheckOption(AuditPolicyForm.AuditPolicySection section) {
        filterSuccessForOptionExclusive(section, AuditPolicyCustomerGroupOption.ALL.name());
    }

    @Override
    public SectionMatchInfo userInfoMatch(List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo) {
        SectionMatchInfo section = new SectionMatchInfo();
        if (optionList.stream().anyMatch(option -> AuditPolicyCustomerGroupOption.ALL.name().equals(option.getCode()))) {
            section.setMatchedInfo("忽略该项");
            section.setMatched(true);
            return section;
        }
        for (AuditPolicyForm.AuditPolicySection.Option option : optionList) {
            if (AuditPolicyCustomerGroupOption.FEATURE_LABLE.name().equals(option.getCode())) {
                for (String value : option.getValueList()) {
                    FeatureLable featureLable = JSON.parseObject(value, FeatureLable.class);
                    boolean checkResult1 = false;//默认为false，只要任一匹配则为true
                    boolean checkResult2 = true;//默认为true，只要任一不匹配则为false
                    //规则校验
                    for (FeatureLable.FeatureData featureData : featureLable.getFeatureDataList()) {
                        if(checkFeatureLable(repayPolicyUserInfo.getFeatureValueByKeyMap().get(featureData.getFeatureKey()),featureData.getRelationType(),featureData.getFeatureValue())) {
                            checkResult1 = true;
                        } else{
                            checkResult2 = false;
                        }
                        //多条件时 or的关系，只要 有一个为true则为true
                        if(featureLable.getFlagIsAnd() != null && !featureLable.getFlagIsAnd() && checkResult1){
                            section.setMatchedInfo("特征平台:" + featureData.getFeatureKey());
                            section.setMatched(true);
                            return section;
                        }
                    }
                    //只有一个规则且匹配
                    if(featureLable.getFeatureDataList().size() == 1 && checkResult1){
                        section.setMatchedInfo("特征平台:" + featureLable.getFeatureDataList().get(0).getFeatureKey());
                        section.setMatched(true);
                        return section;
                    }
                    //多标签，关联关系为true，且标签规则都匹配
                    if(featureLable.getFlagIsAnd() != null && featureLable.getFlagIsAnd() && checkResult2){
                        section.setMatchedInfo("特征平台:" + featureLable.getFeatureDataList().get(0).getFeatureKey());
                        section.setMatched(true);
                        return section;
                    }
                }
            } else if (AuditPolicyCustomerGroupOption.MAGIC.name().equals(option.getCode())) {
                for (String value : option.getValueList()) {
                    Boolean contained = repayPolicyUserInfo.getMagicKeyByUid().get(value);
                    if (BooleanUtils.isTrue(contained)) {
                        section.setMatchedInfo("魔方标签:" + value);
                        section.setMatched(true);
                        return section;
                    }
                }

            } else if (AuditPolicyCustomerGroupOption.UID.name().equals(option.getCode())) {
                for (String value : option.getValueList()) {
                    if (StringUtils.equals(repayPolicyUserInfo.getUid(), value)) {
                        section.setMatchedInfo("uid:" + repayPolicyUserInfo.getUid());
                        section.setMatched(true);
                        return section;
                    }
                }

            } else if (AuditPolicyCustomerGroupOption.UID_PREFIX.name().equals(option.getCode())) {
                for (String value : option.getValueList()) {
                    if (StringUtils.startsWith(repayPolicyUserInfo.getUid(), value)) {
                        section.setMatchedInfo("uid:" + repayPolicyUserInfo.getUid() + ", 前缀:" + value);
                        section.setMatched(true);
                        return section;
                    }
                }
            } else {
                throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_SECTION_OPTION_NOT_FOUND, JSON.toJSONString(optionList));
            }
        }
        section.setMatchedInfo("未匹配");
        section.setMatched(false);
        return section;
    }

    private boolean checkFeatureLable(String featureLableValue, FeatureLable.RelationType relationType, Object featureValue) {
        if(StringUtils.isBlank(featureLableValue) || relationType == null || featureValue == null){
            return false;
        }
        if(featureValue instanceof String){
            switch (relationType) {
                case EQUAL:
                    return featureLableValue.equals(featureValue.toString());
                case NOT_EQUAL:
                    return !featureLableValue.equals(featureValue.toString());
                default: throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_SECTION_OPTION_NOT_FOUND, "relationType："+relationType.name()+",featureValue:"+featureValue.toString());
            }
        }
        if(featureValue instanceof Integer){
            int featureLableIntValue = Integer.parseInt(featureLableValue);
            int featureIntValue = (Integer) featureValue;
            switch (relationType) {
                case EQUAL:
                    return featureLableIntValue == featureIntValue;
                case NOT_EQUAL:
                    return featureLableIntValue != featureIntValue;
                case LESS_THAN:
                    return featureLableIntValue < featureIntValue;
                case GREATER_THAN:
                    return featureLableIntValue > featureIntValue;
                case LESS_THAN_OR_EQUAL:
                    return featureLableIntValue <= featureIntValue;
                case GREATER_THAN_OR_EQUAL:
                    return featureLableIntValue >= featureIntValue;
            }
        }
        throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_SECTION_OPTION_NOT_FOUND, "featureValue配置值错误");
    }

    @Override
    public String sectionDisplay(AuditPolicyForm.AuditPolicySection section) {
        List<String> optionDisplay = Lists.newArrayList();
        List<AuditPolicyForm.AuditPolicySection.Option> optionList = section.getOptionList();
        for (AuditPolicyForm.AuditPolicySection.Option option : optionList) {
            Pair<AuditPolicyCustomerGroupOption, AuditPolicyForm.AuditPolicySection.Option> optionPair = AuditPolicySectionDefinitionUtils.mapToOptionCodeOptionEntry(option, AuditPolicyCustomerGroupOption.class);
            if (optionPair.getLeft() == AuditPolicyCustomerGroupOption.ALL) {
                optionDisplay.add("全部用户");
            } else {
                optionDisplay.add(AuditPolicyDisplayUtils.optionDisplayWithValue(option, AuditPolicyCustomerGroupOption.class));
            }
        }
        return "客群：" + StringUtils.join(optionDisplay, "；");
    }

}
