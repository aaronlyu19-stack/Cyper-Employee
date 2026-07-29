package cn.caijiajia.lendengine.bo;

import lombok.*;

import java.util.List;

/**
 * 借款方案-还款方式
 *
 * @author gyk
 * @date 2022/11/28 5:17 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymethodBo {

    private Integer priority;

    private String productCd;

    private String repaymentMethodCode;

    private String repaymentMethodName;

    private String remark;

    private String cornerMark;

    private List<PeriodBo> optionalPeriodList;

    private List<PeriodBo> recommendedPeriodList;
}
