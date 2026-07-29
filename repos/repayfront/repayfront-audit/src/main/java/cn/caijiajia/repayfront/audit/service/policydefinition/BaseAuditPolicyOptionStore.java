package cn.caijiajia.repayfront.audit.service.policydefinition;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
public abstract class BaseAuditPolicyOptionStore<T extends IAuditPolicyOption> {

    private final List<T> optionList = new ArrayList<>(optionSet());

    private final LinkedHashMap<String, T> optionSetStr = toMap(optionSet());

    protected abstract LinkedHashSet<T> optionSet();

    /**
     * 整理指定 section 的 option，使之符合 section 的要求
     */
    protected abstract void specialArrangeAndCheckOption(AuditPolicyForm.AuditPolicySection section);

    public abstract SectionMatchInfo userInfoMatch(List<AuditPolicyForm.AuditPolicySection.Option> optionList, RepayPolicyUserInfo repayPolicyUserInfo);

    public void arrangeAndCheckOption(AuditPolicyForm.AuditPolicySection section) {
        specialArrangeAndCheckOption(section);
    }

    public List<T> enabledOptionList() {
        return optionList;
    }

    public boolean isContained(String code) {
        return optionSetStr.containsKey(code);
    }

    /**
     * 选项描述
     */
    public String getCaption(String code) {
        return optionSetStr.get(code).getCaption();
    }

    /**
     * 选项输入类型
     */
    public InputType getInputType(String code) {
        return optionSetStr.get(code).getInputType();
    }

    /**
     * 有独占的 option，且过滤并整理成功
     */
    protected boolean filterSuccessForOptionExclusive(AuditPolicyForm.AuditPolicySection section, String optionCode) {
        List<AuditPolicyForm.AuditPolicySection.Option> currentOptionList = section.getOptionList().stream()
            .filter(option -> optionCode.equals(option.getCode()))
            .collect(Collectors.toList());
        if (currentOptionList.size() == 1) {
            section.setOptionList(currentOptionList);
            return true;
        } else if (currentOptionList.isEmpty()) {
            return false;
        } else {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPTION_ERROR,
                "optionExclusive:" + optionCode + ", section:" + JSON.toJSONString(section));
        }
    }

    private LinkedHashMap<String, T> toMap(LinkedHashSet<T> set) {
        LinkedHashMap<String, T> map = Maps.newLinkedHashMap();
        for (T t : set) {
            map.put(t.name(), t);
        }
        return map;
    }

    public abstract String sectionDisplay(AuditPolicyForm.AuditPolicySection section);
}
