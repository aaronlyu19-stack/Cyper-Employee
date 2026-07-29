package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * 还款结果查询请求
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrRepayQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -385797074576238899L;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * OPPO平台还款交易流水号
     */
    private String transNo;
    /**
     * 还款外部单号
     */
    private String outBizNo;

}
