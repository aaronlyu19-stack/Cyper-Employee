package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 费用详情展示
 *
 * @author 陈敬轩
 * @date 2025/3/13 3:33 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeeDetailDescription {

    /**
     * 费项名称
     */
    private String feeDescription;

    /**
     * 费项金额
     */
    private String feeAmountDisplay;

    /**
     * 是否折叠费项,true折叠, false展开
     */
    private Boolean feeFold;

}
