package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepayPlanRequest extends JingdongRequestBody {
    private static final long serialVersionUID = 66525254549886356L;

    /**用户 ID */
    private String userId;

    /**申请单号 */
    @NotBlank(message = "申请单号不能为空")
    private String applyNo;

    /**提现单号 */
    @NotBlank(message = "提现单号不能为空")
    private String paymentNo;

    /**产品 ID */
    private String productId;

    /**提现金额 */
    @NotNull(message = "提现金额不能为空")
    private Integer paymentAmount;

    /**贷款期数 */
    @NotBlank(message = "贷款期数不能为空")
    private String loanPeriod;

    /**还款方式
     * EQUAL_PRINCIPAL 等额本金
     * EQUAL_PRINCIPAL_INTEREST  等额本息
     * PRINCIPAL_INTEREST   等本等息
     *  ANY_TIME_REPAYMENT   随借随还
     * */
    @NotBlank(message = "还款方式不能为空")
    private String repaymentMethod;


}
