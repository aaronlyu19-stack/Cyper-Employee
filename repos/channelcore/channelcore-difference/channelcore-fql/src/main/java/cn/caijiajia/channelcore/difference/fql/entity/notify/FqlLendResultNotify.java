package cn.caijiajia.channelcore.difference.fql.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 还款结果回调
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlLendResultNotify extends RestFulRequestBody {

    private static final long serialVersionUID = 4751001972922257857L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    private String openId;

    /**
     * 分期乐交易单号
     */
    private String fqlOrderId;

    /**
     * 合作方借钱订单号
     * 下单成功必填(DB长度限制: varchar(64) )
     */
    private String partnerOrderId;

    /**
     * 交易订单状态
     */
    private String orderState;

    /**
     * 变动说明
     */
    private String reason;

    /**
     * 放款时间
     * 放款成功-360必填
     * 格式：yyyy-mm-dd hh:mm:ss
     */
    private String paymentTime;

    /**
     * 资金提供方
     */
    private String fundProvider;

    /**
     * 助贷机构名称
     */
    private String loanPlatform;


}
