package cn.caijiajia.repayfront.audit.util;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.BaseAuditPolicyOptionStore;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyAssetBankOption;
import cn.caijiajia.repayfront.audit.service.policydefinition.optionstore.*;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
public class AuditPolicySectionDefinitionUtils {

    private static final LinkedHashMap<AuditPolicySectionCode, BaseAuditPolicyOptionStore<?>> MAP = Maps.newLinkedHashMap();

    static {
        MAP.put(AuditPolicySectionCode.BIZ_TYPE, new AuditPolicyBizTypeOptionStore());
        MAP.put(AuditPolicySectionCode.CUSTOMER_GROUP, new AuditPolicyCustomerGroupOptionStore());
        MAP.put(AuditPolicySectionCode.ORDER_STAGE, new AuditPolicyOrderStageOptionStore());
        MAP.put(AuditPolicySectionCode.LEND_COUPON, new AuditPolicyCouponOptionStore());
        MAP.put(AuditPolicySectionCode.ASSET_BANK, new AuditPolicyAssetBankOptionStore());
        MAP.put(AuditPolicySectionCode.EARLY_SETTLE_DATE, new AuditPolicyEarlySettleOptionStore());
        MAP.put(AuditPolicySectionCode.LEND_DATE, new AuditPolicyLendDateOptionStore());
        MAP.put(AuditPolicySectionCode.LEFT_PRINCIPAL, new AuditPolicyLeftPrincipalOptionStore());
        MAP.put(AuditPolicySectionCode.LEFT_FEE, new AuditPolicyLeftFeeOptionStore());
    }

    private AuditPolicySectionDefinitionUtils() {
    }

    /**
     * 根据 section 获取 option 列表
     */
    public static List<? extends IAuditPolicyOption> optionList(AuditPolicySectionCode sectionCode) {
        BaseAuditPolicyOptionStore<? extends IAuditPolicyOption> optionStore = MAP.get(sectionCode);
        return optionStore.enabledOptionList();
    }

    /**
     * 指定 section 是否包含指定 option
     */
    public static boolean isContained(AuditPolicySectionCode sectionCode, String optionCode) {
        BaseAuditPolicyOptionStore<? extends IAuditPolicyOption> optionStore = MAP.get(sectionCode);
        return optionStore.isContained(optionCode);
    }

    /**
     * option 是否必须包含选项值
     */
    public static boolean optionValueSetup(AuditPolicySectionCode sectionCode, String optionCode) {
        BaseAuditPolicyOptionStore<? extends IAuditPolicyOption> optionStore = MAP.get(sectionCode);
        return optionStore.getInputType(optionCode) != InputType.NONE;
    }

    /**
     * 整理指定 section 的 option，使之符合 section 的要求，整理点：
     * <p>
     * 1. 检查 option 不可重复，不可为空
     * 2. 检查 option 的必填 value，以及 value 的格式
     */
    public static void arrangeAndCheckOptionForSection(AuditPolicySectionCode sectionCode, AuditPolicyForm.AuditPolicySection section) {
        BaseAuditPolicyOptionStore<? extends IAuditPolicyOption> optionStore = MAP.get(sectionCode);
        optionStore.arrangeAndCheckOption(section);
    }

    /**
     * option 是否必须包含选项值
     */
    public static String sectionDisplay(AuditPolicyForm.AuditPolicySection section) {
        Pair<AuditPolicySectionCode, AuditPolicyForm.AuditPolicySection> sectionPair = AuditPolicySectionDefinitionUtils.mapToSectionCodeSectionEntry(section);
        BaseAuditPolicyOptionStore<? extends IAuditPolicyOption> optionStore = MAP.get(sectionPair.getLeft());
        return optionStore.sectionDisplay(section);
    }

    /**
     * 用户信息 section 匹配
     *
     * @param sectionCode         section 编码
     * @param optionList          section.option 选项列表
     * @param repayPolicyUserInfo 用户个人信息
     * @return 是否匹配；已匹配的用户信息语义化描述
     */
    public static SectionMatchInfo userInfoMatchSection(AuditPolicySectionCode sectionCode, List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo) {
        BaseAuditPolicyOptionStore<? extends IAuditPolicyOption> optionStore = MAP.get(sectionCode);
        SectionMatchInfo sectionMatchedInfo = optionStore.userInfoMatch(optionList, repayPolicyUserInfo);
        if (StringUtils.isBlank(sectionMatchedInfo.getMatchedInfo())) {
            if (sectionMatchedInfo.isMatched()) {
                throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_POLICY_MATCH_RESULT_ERROR, JSON.toJSONString(sectionMatchedInfo));
            } else {
                sectionMatchedInfo.setMatchedInfo("未能匹配");
            }
        }
        return sectionMatchedInfo;
    }

    public static String calcSectionOptionMgrKey(AuditPolicySectionCode section, IAuditPolicyOption option) {
        return section.name() + "-" + option.name();
    }

    /**
     * section -> Entry [sectionCode, section]
     */
    public static Pair<AuditPolicySectionCode, AuditPolicyForm.AuditPolicySection> mapToSectionCodeSectionEntry(AuditPolicyForm.AuditPolicySection section) {
        AuditPolicySectionCode sectionCode = Enums.getIfPresent(AuditPolicySectionCode.class, section.getCode())
            .toJavaUtil()
            .orElseThrow(() -> RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_SECTION_ERROR, JSON.toJSONString(section)));

        return Pair.of(sectionCode, section);
    }

    /**
     * option -> Entry [optionCode, section]
     */
    public static <T extends Enum<T>> Pair<T, AuditPolicyForm.AuditPolicySection.Option> mapToOptionCodeOptionEntry(AuditPolicyForm.AuditPolicySection.Option option, Class<T> clz) {
        T optionCode = Enums.getIfPresent(clz, option.getCode())
            .toJavaUtil()
            .orElseThrow(() -> RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,
                "enumClass:" + AuditPolicyAssetBankOption.class.getName() + ", option:" + JSON.toJSONString(option)));
        return Pair.of(optionCode, option);
    }

    /**
     * section -> PolicyMatchActionCode
     */
    public static PolicyMatchActionCode mapToPolicyMatchActionCode(AuditPolicyForm.AuditPolicySection policyMatchActionSection) {
        return Enums.getIfPresent(PolicyMatchActionCode.class, policyMatchActionSection.getOptionList().get(0).getCode()).toJavaUtil().orElseThrow(
            () -> RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED, JSON.toJSONString(policyMatchActionSection))
        );
    }
}
