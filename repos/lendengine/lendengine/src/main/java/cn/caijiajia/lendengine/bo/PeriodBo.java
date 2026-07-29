package cn.caijiajia.lendengine.bo;

import lombok.*;

/**
 * 借款方案-分期
 *
 * @author gyk
 * @date 2022/11/28 5:23 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PeriodBo {

    private Integer loanAmountLimitMax;

    private Integer loanAmountLimitMin;

    private Integer pattern;

    private Integer periodCode;

    private Integer priority;

    private String periodName;

    private String preferredMethod;

    private String recommendRemark;

    private String cornerMark;
}
