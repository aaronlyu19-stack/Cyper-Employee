package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 授信结果查询请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqQueryCreditRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 7678066512276425688L;
    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;
    /**
     * 申请请求流水号
     */
    @NotBlank(message = "申请请求流水号不能为空")
    private String applyNo;
}
