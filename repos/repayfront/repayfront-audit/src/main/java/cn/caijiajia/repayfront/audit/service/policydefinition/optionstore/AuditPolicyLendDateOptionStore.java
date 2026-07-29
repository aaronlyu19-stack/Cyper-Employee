package cn.caijiajia.repayfront.audit.service.policydefinition.optionstore;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.BaseAuditPolicyOptionStore;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyLendDateOption;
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
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
@Slf4j
@Component
public class AuditPolicyLendDateOptionStore extends BaseAuditPolicyOptionStore<AuditPolicyLendDateOption> {

    private static final Logger LOGGER = Logger.of(log);

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final LinkedHashSet<AuditPolicyLendDateOption> SET = Sets.newLinkedHashSet(Lists.newArrayList(
        AuditPolicyLendDateOption.START,
        AuditPolicyLendDateOption.END
    ));

    @Override
    protected LinkedHashSet<AuditPolicyLendDateOption> optionSet() {
        return SET;
    }

    @Override
    public void specialArrangeAndCheckOption(AuditPolicyForm.AuditPolicySection section) {
        Set<String> optionCodeMap = section.getOptionList().stream()
            .map(AuditPolicyForm.AuditPolicySection.Option::getCode)
            .collect(Collectors.toSet());

        if (optionCodeMap.size() != 2) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
        }

        if (AuditPolicyLendDateOption.END.name().equals(section.getOptionList().get(0).getCode())) {
            List<AuditPolicyForm.AuditPolicySection.Option> optionList = Lists.newArrayList();
            optionList.add(section.getOptionList().get(1));
            optionList.add(section.getOptionList().get(0));
            section.setOptionList(optionList);
        }

        LocalDate startDate = LocalDate.parse(section.getOptionList().get(0).getValueList().get(0), DATE_TIME_FORMATTER);
        LocalDate endDate = LocalDate.parse(section.getOptionList().get(1).getValueList().get(0), DATE_TIME_FORMATTER);
        if (startDate.isAfter(endDate)) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
        }
    }

    @Override
    public SectionMatchInfo userInfoMatch(List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo) {
        SectionMatchInfo section = new SectionMatchInfo();
        if (optionList.size() != 2) {
            LOGGER.warn(null, LogPayLoad.of("审核规则「LendDate」含有的选项数量错误", optionList));
        }
        if (repayPolicyUserInfo.getRepayElementInfo().getRepayAuditElementInfo().getRepayCategory() == RepayCategory.BILL) {
            section.setMatched(true);
            section.setMatchedInfo("还享花无需匹配");
            return section;

        } else if (repayPolicyUserInfo.getRepayElementInfo().getRepayAuditElementInfo().getRepayCategory() == RepayCategory.STAGE) {
            LocalDate lendDate = repayPolicyUserInfo.getRepayElementInfo().getLendDate();
            section.setMatchedInfo(DATE_TIME_FORMATTER.format(lendDate));
            boolean matched;
            for (AuditPolicyForm.AuditPolicySection.Option option : optionList) {
                LocalDate compareDate = LocalDate.parse(option.getValueList().get(0), DATE_TIME_FORMATTER);
                if (AuditPolicyLendDateOption.START.name().equals(option.getCode())) {
                    matched = compareDate.isBefore(lendDate) || compareDate.isEqual(lendDate);
                } else if (AuditPolicyLendDateOption.END.name().equals(option.getCode())) {
                    matched = compareDate.isAfter(lendDate) || compareDate.isEqual(lendDate);
                } else {
                    throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_SECTION_OPTION_NOT_FOUND, JSON.toJSONString(section));
                }

                if (!matched) {
                    section.setMatched(false);
                    return section;
                }
            }
            section.setMatched(true);
            return section;
        }

        throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
    }

    @Override
    public String sectionDisplay(AuditPolicyForm.AuditPolicySection section) {
        return "借款日期(起息日)范围：" + section.getOptionList().get(0).getValueList().get(0) + " - " + section.getOptionList().get(1).getValueList().get(0);
    }
}
