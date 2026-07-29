package cn.caijiajia.repayfront.audit.service.policydefinition.optionstore;

import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.BaseAuditPolicyOptionStore;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyEarlySettleOption;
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

import java.util.LinkedHashSet;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
@Slf4j
@Component
public class AuditPolicyEarlySettleOptionStore extends BaseAuditPolicyOptionStore<AuditPolicyEarlySettleOption> {

    private static final Logger LOGGER = Logger.of(log);

    private static final LinkedHashSet<AuditPolicyEarlySettleOption> SET = Sets.newLinkedHashSet(Lists.newArrayList(
        AuditPolicyEarlySettleOption.DATE_INTERVAL
    ));

    @Override
    protected LinkedHashSet<AuditPolicyEarlySettleOption> optionSet() {
        return SET;
    }

    @Override
    public void specialArrangeAndCheckOption(AuditPolicyForm.AuditPolicySection section) {
        if (section.getOptionList().size() != 1 ||
            !AuditPolicyEarlySettleOption.DATE_INTERVAL.name().equals(section.getOptionList().get(0).getCode())) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
        }

        if (Integer.parseInt(section.getOptionList().get(0).getValueList().get(0)) < 0) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(section));
        }
    }

    @Override
    public SectionMatchInfo userInfoMatch(List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo) {
        SectionMatchInfo section = new SectionMatchInfo();
        if (optionList.size() != 1) {
            LOGGER.warn(null, LogPayLoad.of("审核规则「EarlySettle」含有的选项数量错误", optionList));
        }
        int earlySettleDay = Integer.parseInt(optionList.get(0).getValueList().get(0));
        section.setMatched(repayPolicyUserInfo.getRepayElementInfo().getEarlySettleDateInterval() >= earlySettleDay);
        section.setMatchedInfo(repayPolicyUserInfo.getRepayElementInfo().getEarlySettleDateInterval().toString());
        return section;
    }

    @Override
    public String sectionDisplay(AuditPolicyForm.AuditPolicySection section) {
        return "提前" + section.getOptionList().get(0).getValueList().get(0) + "天结清";
    }
}
