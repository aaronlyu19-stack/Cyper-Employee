package cn.caijiajia.channelcore.difference.aqy.entity.webvo.loan;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 订单状态查询请求参数对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyLoanQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 2880610338221007895L;

    /**
     * 合作方用户ID
     */
    @NotBlank(message = "合作方用户ID不能为空")
    private String userId;

    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    @NotBlank(message = "合作方订单号不能为空")
    private String thirdOrderNo;

}
