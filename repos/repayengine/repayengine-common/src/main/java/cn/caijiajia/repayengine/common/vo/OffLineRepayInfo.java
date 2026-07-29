package cn.caijiajia.repayengine.common.vo;

import lombok.*;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 线下还款对象
 *
 * @author: wuqingwu
 * @create: 2025/02/27 11:51
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OffLineRepayInfo {

    @NotEmpty(message = "还款订单不能为空")
    private List<RepayOrderInfo> repayOrderInfoList;
    @NotEmpty(message = "扣款明细不能为空")
    private List<DeductDetailInfo> deductDetailInfoList;
}
