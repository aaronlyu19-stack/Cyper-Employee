package cn.caijiajia.repayfront.audit.util;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
public class AuditPolicyDisplayUtils {

    private AuditPolicyDisplayUtils() {
    }

    public static String sectionDesc(AuditPolicyForm.AuditPolicySection section) {
        return AuditPolicySectionDefinitionUtils.sectionDisplay(section);
    }

    public static <T extends Enum<T>> String optionDisplayWithValue(AuditPolicyForm.AuditPolicySection.Option option, Class<T> clz) {
        Pair<T, AuditPolicyForm.AuditPolicySection.Option> optionPair = AuditPolicySectionDefinitionUtils.mapToOptionCodeOptionEntry(option, clz);
        if (!(optionPair.getLeft() instanceof IAuditPolicyOption)) {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR, JSON.toJSONString(option));
        }
        IAuditPolicyOption optionCode = (IAuditPolicyOption) optionPair.getLeft();
        List<String> optionDisplay = Lists.newArrayList();
        List<String> valueList = optionPair.getValue().getValueList();
        if (CollectionUtils.isEmpty(valueList)) {
            optionDisplay.add(optionCode.getCaption());
        } else {
            optionDisplay.add(optionCode.getCaption() + "[" + StringUtils.join(valueList, ", ") + "]");
        }
        return StringUtils.join(optionDisplay, "；");
    }
}
