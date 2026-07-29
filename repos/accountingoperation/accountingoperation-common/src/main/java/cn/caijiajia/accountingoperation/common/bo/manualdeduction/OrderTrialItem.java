package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/7 16:18
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderTrialItem {
    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 最终扣款金额
     */
    private Integer deductAmount;

    /**
     * 订单分期信息
     */
    private List<TrailOrderInfo> trailOrderInfoList;
}
