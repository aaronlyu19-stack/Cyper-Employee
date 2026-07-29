package cn.caijiajia.accountingoperation.common.bo.repayreserve;

import cn.caijiajia.accountingoperation.common.bo.DepartmentBo;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections.CollectionUtils;

import java.util.Date;
import java.util.List;

@Setter
@Getter
public class RepayReverseAdjustRuleBo {
    //更新的场景使用
    private String ruleNo;
    /**
     * 调账组
     */
    private String adjustReasonGroup;
    /**
     * 逾期最小天数
     */
    private int overdueBeginDay;
    /**
     * 逾期最大天数
     */
    private int overdueEndDay;
    /**
     * 部门code
     */
    private String departmentCode;
    /**
     * 部门名称
     */
    private String departmentName;
    /**
     * 状态
     */
    private String status;
    /**
     * 修改人
     */
    private String updatedBy;
    /**
     * 修改时间
     */
    private Date updateAt;
    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * M0规则-未逾期
     */
    private List<RepayReverseAdjustComponentRuleBo> m0Rules;

    /**
     * 逾期规则
     */
    private List<RepayReverseAdjustComponentRuleBo> otherRules;

    /**
     * 部门
     */
    private List<DepartmentBo> departmentList;

    public List<RepayReverseAdjustComponentRuleBo> findAdjustRule(String exceedStatus) {
        List<RepayReverseAdjustComponentRuleBo> ruleBos;
        if (ExceedStatus.M0.name().equals(exceedStatus)) {
            ruleBos = m0Rules;
        } else {
            ruleBos = otherRules;
        }
        if (CollectionUtils.isEmpty(ruleBos)) {
            throw new CjjClientException(12001, "调账规则减免配置为空");
        }
        return ruleBos;
    }
}
