package cn.caijiajia.repayfront.audit.service.mgr.builder;

import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.definition.AuditPolicyDropDownEntryDefinition;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.definition.AuditPolicySectionDefinition;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionDefinitionConstants;
import cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public class AuditPolicyDefinitionBuilder {

    /**
     * 资方信息构建展示对象
     * key: assetId
     */
    public static final Function<FundsPartner, AuditPolicyDropDownEntryDefinition> BUILD_FOR_ASSET_ID_DROP_DOWN =
        item -> AuditPolicyDropDownEntryDefinition.builder()
            .caption(item.getAssetId() + " [" + item.getAssetName() + "]")
            .value(item.getAssetId())
            .build();

    private AuditPolicyDefinitionBuilder() {
    }

    public static List<AuditPolicySectionDefinition> buildForAuditPolicySection() {
        List<AuditPolicySectionDefinition> auditPolicyOptionList = Lists.newArrayList();
        for (AuditPolicySectionCode mainCode : AuditPolicySectionCode.values()) {
            AuditPolicySectionDefinition auditPolicySectionDefinition = new AuditPolicySectionDefinition();
            auditPolicyOptionList.add(auditPolicySectionDefinition);

            auditPolicySectionDefinition.setCode(mainCode.name());
            auditPolicySectionDefinition.setCaption(mainCode.getCaption());
            auditPolicySectionDefinition.setInputType(mainCode.getInputType());
            auditPolicySectionDefinition.setRemark(mainCode.getRemark());

            auditPolicySectionDefinition.setOptionDefinitionList(
                AuditPolicySectionDefinitionUtils.optionList(mainCode).stream().map(
                    subCode -> buildOptionDefinition(subCode.name(), subCode.getCaption(), subCode.getHint(), subCode.getInputType()))
                    .collect(Collectors.toList())
            );
        }
        return auditPolicyOptionList;
    }

    public static AuditPolicySectionDefinition buildForPolicyMatchActionSection() {
        AuditPolicySectionDefinition auditPolicySectionDefinition = new AuditPolicySectionDefinition();

        auditPolicySectionDefinition.setCode(AuditPolicySectionDefinitionConstants.POLICY_MATCH_ACTION_SECTION_CODE);
        auditPolicySectionDefinition.setCaption("满足以上条件的提前结清，分配为");
        auditPolicySectionDefinition.setInputType(InputType.RADIO);
        auditPolicySectionDefinition.setOptionDefinitionList(Lists.newArrayList());

        auditPolicySectionDefinition.getOptionDefinitionList()
            .add(buildOptionDefinition(PolicyMatchActionCode.AUTO_REJECTED.name(), "系统自动审核拒绝，等待指定时间通知审核结果「单位：分」", "", InputType.INPUT_NUM));
        auditPolicySectionDefinition.getOptionDefinitionList()
            .add(buildOptionDefinition(PolicyMatchActionCode.MANUAL_AUDIT.name(), "进入人工审核", "", InputType.NONE));
        return auditPolicySectionDefinition;
    }

    private static AuditPolicySectionDefinition.OptionDefinition buildOptionDefinition(String code, String caption, String desc, InputType inputType) {
        AuditPolicySectionDefinition.OptionDefinition optionDefinition = new AuditPolicySectionDefinition.OptionDefinition();
        optionDefinition.setCode(code);
        optionDefinition.setCaption(caption);
        optionDefinition.setDesc(desc);
        optionDefinition.setInputType(inputType);
        return optionDefinition;
    }
}
