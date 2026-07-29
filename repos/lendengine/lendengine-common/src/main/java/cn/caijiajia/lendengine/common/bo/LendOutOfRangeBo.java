package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author limingliang
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LendOutOfRangeBo {


    /**
     * 借款金额不在范围内
     */
    private Boolean outOfRangeAmountFlag;

    /**
     * 最大可借金额
     */
    private Integer maxAvailableAmount;
}
