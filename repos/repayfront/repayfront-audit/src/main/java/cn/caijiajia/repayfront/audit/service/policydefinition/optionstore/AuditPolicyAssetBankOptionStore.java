package cn.caijiajia.repayfront.audit.service.policydefinition.optionstore;

import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.BaseAuditPolicyOptionStore;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyAssetBankOption;
import cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
@Slf4j
@Component
public class AuditPolicyAssetBankOptionStore extends BaseAuditPolicyOptionStore<AuditPolicyAssetBankOption> {

    private static final Logger LOGGER = Logger.of(log);

    private static final LinkedHashSet<AuditPolicyAssetBankOption> SET = Sets.newLinkedHashSet(Lists.newArrayList(
        AuditPolicyAssetBankOption.ALL,
        AuditPolicyAssetBankOption.ASSET_ID
    ));

    @Override
    protected LinkedHashSet<AuditPolicyAssetBankOption> optionSet() {
        return SET;
    }

    @Override
    public void specialArrangeAndCheckOption(AuditPolicyForm.AuditPolicySection section) {
        filterSuccessForOptionExclusive(section, AuditPolicyAssetBankOption.ALL.name());
    }

    @Override
    public SectionMatchInfo userInfoMatch(List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo) {
        SectionMatchInfo section = new SectionMatchInfo();
        section.setMatchedInfo(repayPolicyUserInfo.getRepayElementInfo().getAssetId());
        if (optionList.size() != 1) {
            LOGGER.warn(null, LogPayLoad.of("审核规则「AssetId」含有的选项数量错误", optionList));
        }
        if (optionList.stream().anyMatch(option -> AuditPolicyAssetBankOption.ALL.name().equals(option.getCode()))) {
            section.setMatched(true);
        } else if (optionList.stream().anyMatch(option -> AuditPolicyAssetBankOption.ASSET_ID.name().equals(option.getCode()))) {
            section.setMatched(optionList.get(0).getValueList().contains(repayPolicyUserInfo.getRepayElementInfo().getAssetId()));
        } else {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_SECTION_OPTION_NOT_FOUND, JSON.toJSONString(optionList));
        }
        return section;
    }

    @Override
    public String sectionDisplay(AuditPolicyForm.AuditPolicySection section) {
        StringBuilder builder = new StringBuilder();
        builder.append("放款资方(assetid)：");
        List<AuditPolicyForm.AuditPolicySection.Option> optionList = section.getOptionList();
        for (AuditPolicyForm.AuditPolicySection.Option option : optionList) {
            Pair<AuditPolicyAssetBankOption, AuditPolicyForm.AuditPolicySection.Option> optionPair = AuditPolicySectionDefinitionUtils.mapToOptionCodeOptionEntry(option, AuditPolicyAssetBankOption.class);
            if (optionPair.getLeft() == AuditPolicyAssetBankOption.ALL) {
                builder.append("全部");
            } else {
                builder.append(StringUtils.join(optionPair.getValue().getValueList(), ", "));
            }
        }
        return builder.toString();
    }

}
