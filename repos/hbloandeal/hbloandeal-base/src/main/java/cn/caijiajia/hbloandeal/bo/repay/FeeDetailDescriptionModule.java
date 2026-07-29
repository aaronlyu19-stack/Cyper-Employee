package cn.caijiajia.hbloandeal.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 费用详情展示样式模块
 *
 * @author 陈敬轩
 * @date 2025/3/13 3:33 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeeDetailDescriptionModule {

    /**
     * 费项名称
     */
    private String feeDescription;

    /**
     * 费项列表
     */
    private List<String> feeList;

    /**
     * 是否折叠
     */
    private Boolean feeFold = true;

    /**
     * 是否展示费项说明icon
     */
    private Boolean showIcon = false;

}
