package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 17:02
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlLendSubmitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2831655865462912102L;
    /**
     * 交易下单请求状态
     * 1-下单成功
     * 2-下单失败
     * 由于内部资金不足或者其他正常业务错误，设置为2，并填写具体的失败原因
     */
    private Integer createOrderState;

    /**
     * 失败原因
     * 下单失败必填，会把该字段展示给用户
     */
    private String failReason;

    /**
     * 合作方借钱订单号
     * 下单成功必填(DB长度限制: varchar(64) )
     */
    private String partnerOrderId;

}
