package cn.caijiajia.channelcore.difference.fql.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:12
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlMonthRepaySubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -4536733895582139508L;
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
     * 年
     */
    @NotNull(message = "年必填")
    private Integer year;

    /**
     * 月
     */
    @NotNull(message = "月必填")
    private Integer month;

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
     * 特殊合作方需要，请联系分期乐产品
     */
    private Double repayAmount;
}
