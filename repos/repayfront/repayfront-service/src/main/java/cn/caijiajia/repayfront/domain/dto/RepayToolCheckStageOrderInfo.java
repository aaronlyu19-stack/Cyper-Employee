package cn.caijiajia.repayfront.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/25
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayToolCheckStageOrderInfo {

    /**
     * 借款订单号
     */
    @NotBlank(message = "orderNo 不能为空")
    private String orderNo;

    /**
     * 本次还款分期号列表
     */
    private List<String> stagePlanNo;

    /**
     * 资方
     */
    @NotBlank(message = "assetBank 不能为空")
    private String assetBank;

    /**
     * 资金包
     */
    @NotBlank(message = "assetId 不能为空")
    private String assetId;
}
