package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.loan;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 订单状态查询请求参数对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqLoanQueryRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1802581049929344039L;

    /**
     * 合作方用户ID
     */
//    @NotBlank(message = "合作方用户ID不能为空")
//    private String userId;

    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    @NotBlank(message = "合作方订单号不能为空")
    private String thirdOrderNo;

}
