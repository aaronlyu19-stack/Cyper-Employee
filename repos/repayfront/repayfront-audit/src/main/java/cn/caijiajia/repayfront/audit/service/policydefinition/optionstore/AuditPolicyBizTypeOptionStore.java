package cn.caijiajia.repayfront.audit.service.policydefinition.optionstore;

import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.BaseAuditPolicyOptionStore;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyBizTypeOption;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.constants.UserAccType;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
@Component
public class AuditPolicyBizTypeOptionStore extends BaseAuditPolicyOptionStore<AuditPolicyBizTypeOption> {

    private static final LinkedHashSet<AuditPolicyBizTypeOption> SET = Sets.newLinkedHashSet(Lists.newArrayList(
        AuditPolicyBizTypeOption.BALANCE_TRANSFER,
        AuditPolicyBizTypeOption.CASH,
        AuditPolicyBizTypeOption.BUSINESS_LOAN,
        AuditPolicyBizTypeOption.CREDIT_TRANSACTION,
        AuditPolicyBizTypeOption.ENJOY_PAY,
        AuditPolicyBizTypeOption.HUGE_LOAN,
        AuditPolicyBizTypeOption.API_ASSET
    ));

    @Override
    protected LinkedHashSet<AuditPolicyBizTypeOption> optionSet() {
        return SET;
    }

    @Override
    public void specialArrangeAndCheckOption(AuditPolicyForm.AuditPolicySection section) {
        // 无需处理
    }

    @Override
    public SectionMatchInfo userInfoMatch(List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo) {
        SectionMatchInfo section = new SectionMatchInfo();
        if (repayPolicyUserInfo.getRepayElementInfo().getAccType() != UserAccType.HEAVY_ASSET) {
            section.setMatched(false);
            section.setMatchedInfo("轻资产不匹配");
            return section;
        }
        //非API_ASSET类型的，只要匹配即可
        if (optionList.stream().filter(item -> !AuditPolicyBizTypeOption.API_ASSET.name().equals(item.getCode()))
                .map(AuditPolicyForm.AuditPolicySection.Option::getCode).anyMatch(item -> StringUtils.equals(item, repayPolicyUserInfo.getRepayElementInfo().getBusinessType()))) {
            section.setMatched(true);
            section.setMatchedInfo(repayPolicyUserInfo.getRepayElementInfo().getBusinessType());
            return section;
        }
        //API_ASSET类型的，需要验证是否指定渠道
        List<AuditPolicyForm.AuditPolicySection.Option> apiAssetOption = optionList.stream().filter(item -> AuditPolicyBizTypeOption.API_ASSET.name().equals(item.getCode())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(apiAssetOption) && apiAssetOption.get(0).getCode().equals(repayPolicyUserInfo.getRepayElementInfo().getBusinessType())) {
            //获取指定渠道列表
            List<String> valueList = apiAssetOption.get(0).getValueList();
            //为空则说明是所有渠道
            if(CollectionUtils.isEmpty(valueList)){
                section.setMatched(true);
                section.setMatchedInfo(repayPolicyUserInfo.getRepayElementInfo().getBusinessType());
                return section;
            }
            //不为空，校验指定渠道
            if(valueList.contains(repayPolicyUserInfo.getRepayElementInfo().getChannel())){
                section.setMatched(true);
                section.setMatchedInfo(repayPolicyUserInfo.getRepayElementInfo().getBusinessType());
                return section;
            }
            section.setMatched(false);
            section.setMatchedInfo("无匹配的业务类型：" + repayPolicyUserInfo.getRepayElementInfo().getBusinessType() + '[' + repayPolicyUserInfo.getRepayElementInfo().getChannel() + ']');
            return section;

        }

        section.setMatched(false);
        section.setMatchedInfo("无匹配的业务类型：" + repayPolicyUserInfo.getRepayElementInfo().getBusinessType());
        return section;
    }

    @Override
    public String sectionDisplay(AuditPolicyForm.AuditPolicySection section) {
         String resStr = "业务类型：" + section.getOptionList().stream()
            .map(AuditPolicyForm.AuditPolicySection.Option::getCode)
            .map(code -> Enums.getIfPresent(AuditPolicyBizTypeOption.class, code)
                .toJavaUtil()
                .orElseThrow(() -> RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, code)))
            .map(AuditPolicyBizTypeOption::getCaption)
            .collect(Collectors.joining(", "));

        List<AuditPolicyForm.AuditPolicySection.Option> valueOptionList = section.getOptionList().stream()
                .filter(item -> AuditPolicyBizTypeOption.API_ASSET.name().equals(item.getCode()))
                .collect(Collectors.toList());

        if(CollectionUtils.isEmpty(valueOptionList)){
            return resStr;
        }

        AuditPolicyForm.AuditPolicySection.Option option = valueOptionList.get(0);
        if(CollectionUtils.isEmpty(option.getValueList())){
            resStr = resStr.replace(AuditPolicyBizTypeOption.valueOf(option.getCode()).getCaption(), AuditPolicyBizTypeOption.API_ASSET.getCaption() + "[全部]");
            return resStr;
        }
        Map<String, String> apiChannelNameMap = section.getApiChannelNameMap();
        if(MapUtils.isEmpty(apiChannelNameMap)){
            return resStr;
        }
        List<String> opStrList = Lists.newArrayList();
        for (String apiCode : option.getValueList()) {
            opStrList.add(apiChannelNameMap.get(apiCode) + "(" + apiCode + ")");
        }
        resStr = resStr.replace(AuditPolicyBizTypeOption.valueOf(option.getCode()).getCaption(), AuditPolicyBizTypeOption.API_ASSET.getCaption() + "[" + StringUtils.join(opStrList,",") + "]");
        return resStr;
    }
}
