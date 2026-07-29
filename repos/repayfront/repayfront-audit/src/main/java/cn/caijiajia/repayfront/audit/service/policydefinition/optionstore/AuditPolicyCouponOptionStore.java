package cn.caijiajia.repayfront.audit.service.policydefinition.optionstore;

import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.BaseAuditPolicyOptionStore;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyCouponOption;
import cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
@Component
public class AuditPolicyCouponOptionStore extends BaseAuditPolicyOptionStore<AuditPolicyCouponOption> {

    private static final LinkedHashSet<AuditPolicyCouponOption> SET = Sets.newLinkedHashSet(Lists.newArrayList(
        AuditPolicyCouponOption.INTEREST_DISCOUNT_COUPON,
        AuditPolicyCouponOption.INTEREST_FREE_NEW,
        AuditPolicyCouponOption.INTEREST_DISCOUNT,
        AuditPolicyCouponOption.INTEREST_RATE_DISCOUNT,
        AuditPolicyCouponOption.FIXED_RATE_COUPON,
        AuditPolicyCouponOption.INTEREST,
        AuditPolicyCouponOption.YHQ_INTEREST,
        AuditPolicyCouponOption.YHQ_FEERATE,
        AuditPolicyCouponOption.NONE
    ));

    @Override
    protected LinkedHashSet<AuditPolicyCouponOption> optionSet() {
        return SET;
    }

    @Override
    public void specialArrangeAndCheckOption(AuditPolicyForm.AuditPolicySection section) {
        filterSuccessForOptionExclusive(section, AuditPolicyCouponOption.NONE.name());
    }

    @Override
    public SectionMatchInfo userInfoMatch(List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo) {
        String couponStr = repayPolicyUserInfo.getRepayElementInfo().getCoupon();
        SectionMatchInfo section = new SectionMatchInfo();
        section.setMatchedInfo(StringUtils.isBlank(couponStr) ? "未使用优惠券" : couponStr);

        if (optionList.stream().anyMatch(option -> AuditPolicyCouponOption.NONE.name().equals(option.getCode()))) {
            section.setMatched(true);
            return section;
        }

        Optional<AuditPolicyCouponOption> optionOptional = filterMatchOption(optionList, couponStr);
        if (optionOptional.isPresent()) {
            section.setMatched(true);
            section.setMatchedInfo(optionOptional.get().getCaption());
            return section;
        }

        section.setMatched(false);
        return section;
    }

    private Optional<AuditPolicyCouponOption> filterMatchOption(List<AuditPolicyForm.AuditPolicySection.Option> optionList, String coupon) {
        return optionList.stream()
            .map(option -> AuditPolicySectionDefinitionUtils.mapToOptionCodeOptionEntry(option, AuditPolicyCouponOption.class))
            .map(Pair::getLeft)
            .filter(code -> code.name().equals(coupon))
            .findAny();
    }

    @Override
    public String sectionDisplay(AuditPolicyForm.AuditPolicySection section) {
        StringBuilder builder = new StringBuilder();
        builder.append("优惠券使用情况：");
        List<String> couponCaptionList = section.getOptionList().stream()
            .map(option -> AuditPolicySectionDefinitionUtils.mapToOptionCodeOptionEntry(option, AuditPolicyCouponOption.class))
            .map(pair -> pair.getLeft().getCaption())
            .collect(Collectors.toList());
        builder.append(StringUtils.join(couponCaptionList, ", "));
        return builder.toString();
    }
}
