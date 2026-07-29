package cn.caijiajia.repayfront.audit.service.policydefinition.optionstore;

import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.BaseAuditPolicyOptionStore;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyOrderStageOption;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
@Component
public class AuditPolicyOrderStageOptionStore extends BaseAuditPolicyOptionStore<AuditPolicyOrderStageOption> {

    private static final LinkedHashSet<AuditPolicyOrderStageOption> SET = Sets.newLinkedHashSet(Lists.newArrayList(
        AuditPolicyOrderStageOption.STAGE_1,
        AuditPolicyOrderStageOption.STAGE_3,
        AuditPolicyOrderStageOption.STAGE_6,
        AuditPolicyOrderStageOption.STAGE_9,
        AuditPolicyOrderStageOption.STAGE_12,
        AuditPolicyOrderStageOption.STAGE_18,
        AuditPolicyOrderStageOption.STAGE_24
    ));

    @Override
    protected LinkedHashSet<AuditPolicyOrderStageOption> optionSet() {
        return SET;
    }

    @Override
    public void specialArrangeAndCheckOption(AuditPolicyForm.AuditPolicySection section) {
        // 无需处理
    }

    @Override
    public SectionMatchInfo userInfoMatch(List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo) {
        SectionMatchInfo section = new SectionMatchInfo();
        String userStage = repayPolicyUserInfo.getRepayElementInfo().getStageCount().toString();
        section.setMatched(false);
        section.setMatchedInfo(userStage);
        for (AuditPolicyForm.AuditPolicySection.Option option : optionList) {
            String optionStage = StringUtils.removeStart(option.getCode(), "STAGE_");
            if (StringUtils.equals(userStage, optionStage)) {
                section.setMatched(true);
                return section;
            }
        }
        return section;
    }

    @Override
    public String sectionDisplay(AuditPolicyForm.AuditPolicySection section) {
        return "期数：" + section.getOptionList().stream()
            .map(option -> StringUtils.removeStart(option.getCode(), "STAGE_"))
            .sorted(Comparator.comparingInt(Integer::parseInt))
            .collect(Collectors.joining(", "));
    }
}
