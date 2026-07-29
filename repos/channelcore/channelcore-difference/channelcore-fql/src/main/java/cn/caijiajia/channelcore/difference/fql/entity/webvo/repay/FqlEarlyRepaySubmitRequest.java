package cn.caijiajia.channelcore.difference.fql.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/3/29 18:01
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlEarlyRepaySubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -5464337660966376927L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    @NotBlank(message = "用户ID必填")
    private String openId;

    /**
     * 分期乐还款单号
     */
    @NotBlank(message = "分期乐还款单号必填")
    private String fqlTransId;

    /**
     * 账单id列表
     */
    @NotEmpty(message = "账单id列表必填")
    private String repayList;

    /**
     * 用户绑定银行卡编号
     */
    @NotBlank(message = "用户绑定银行卡编号必填")
    private String cardIndex;

    /**
     * 优惠券id
     */
    private String discountId;

    /**
     * 还款金额
     */
    private String repayAmount;

}
