package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/11/10 1:44 PM
 * @description: 其他服务费展示信息详情
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OtherFeeDetailsBo {

    /**
     * 其他服务费优惠描述 优惠节省¥%s
     */
    private String otherFeeDiscountDetails = "优惠节省¥%s";

    /**
     * 服务费总计
     */
    private String otherFeeTotal = "服务费用总计 %s元";

    /**
     * 服务费首期
     */
    private String firstExtraFeeAmount = "服务费首期¥%s";

    /**
     * 服务费全部减免
     */
    private String fullDiscountCount = "服务费全部减免";

    /**
     * 存在N期优惠
     */
    private String existDiscount = "服务费首期¥%s，已优惠%d期数";

    /**
     * 其他服务费详情
     */
    private String otherFeeDetails;

    /**
     * 其他服务费提示
     */
    private String otherFeeTips ;

    /**
     * 主tab提示
     */
    private String mainTips;

    /**
     * 其他费用tab名称
     */
    private String otherFeeTabName = "其他服务费";

    /**
     * 主tab名称
     */
    private String mainTabName = "还款计划";


    /**
     * 其他服务费说明
     */
    private RepayDetailBo.ExplainTip otherRepayInfoExplain;

}
