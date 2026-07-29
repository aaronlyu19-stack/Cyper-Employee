package cn.caijiajia.repayfront.audit.service.policydefinition.optionstore;

import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.BaseAuditPolicyOptionStore;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyLeftPrincipalOption;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.MoneyUtils;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/4/23
 */
@Slf4j
@Component
public class AuditPolicyLeftPrincipalOptionStore extends BaseAuditPolicyOptionStore<AuditPolicyLeftPrincipalOption> {

    private static final Logger LOGGER = Logger.of(log);

    private static final LinkedHashSet<AuditPolicyLeftPrincipalOption> SET = Sets.newLinkedHashSet(Lists.newArrayList(
            AuditPolicyLeftPrincipalOption.MIN,
            AuditPolicyLeftPrincipalOption.MAX
    ));

    @Override
    protected LinkedHashSet<AuditPolicyLeftPrincipalOption> optionSet() {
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

        if (AuditPolicyLeftPrincipalOption.MAX.name().equals(section.getOptionList().get(0).getCode())) {
            List<AuditPolicyForm.AuditPolicySection.Option> optionList = Lists.newArrayList();
            optionList.add(section.getOptionList().get(1));
            optionList.add(section.getOptionList().get(0));
            section.setOptionList(optionList);
        }

        int min = Integer.parseInt(section.getOptionList().get(0).getValueList().get(0));
        int max = Integer.parseInt(section.getOptionList().get(1).getValueList().get(0));
        if (min > max) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
        }
    }

    @Override
    public SectionMatchInfo userInfoMatch(List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo) {
        SectionMatchInfo section = new SectionMatchInfo();
        if (optionList.size() != 2) {
            LOGGER.warn(null, LogPayLoad.of("审核规则「LeftPrincipal」含有的选项数量错误", optionList));
        }
        int leftPrincipal = repayPolicyUserInfo.getRepayElementInfo().getLeftPrincipal();
        section.setMatchedInfo(leftPrincipal + "");
        boolean matched;
        for (AuditPolicyForm.AuditPolicySection.Option option : optionList) {
            int value = Integer.parseInt(option.getValueList().get(0));
            if (AuditPolicyLeftPrincipalOption.MIN.name().equals(option.getCode())) {
                matched = value <= leftPrincipal;
            } else if (AuditPolicyLeftPrincipalOption.MAX.name().equals(option.getCode())) {
                matched = value >= leftPrincipal;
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

    @Override
    public String sectionDisplay(AuditPolicyForm.AuditPolicySection section) {
        return String.format("订单在贷本金金额范围：%s元 - %s元",
                MoneyUtils.fen2YuanBigDecimal(Integer.parseInt(section.getOptionList().get(0).getValueList().get(0)))
                , MoneyUtils.fen2YuanBigDecimal(Integer.parseInt(section.getOptionList().get(1).getValueList().get(0)))
        );
    }
}
