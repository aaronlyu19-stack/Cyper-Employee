package cn.caijiajia.channelcore.difference.aqy.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.math.BigDecimal;

/**
 * <pre>
 * 借款结果通知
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
public class AqyLendResultNotify extends RestFulRequestBody {

    private static final long serialVersionUID = -4935113162850160524L;

    /**
     * 合作方用户ID
     */
    private String userId;
    /**
     * 第三方订单号
     */
    private String thirdOrderNo;
    /**
     * 借款结果
     */
    private String result;
    /**
     * 资金方名称
     */
    private String assetBank;
    /**
     * 年化利率
     */
    private BigDecimal annulFeeRate;
    /**
     * 结果说明
     */
    private String reasonMsg;
    /**
     * 订单变更时间
     */
    private Long resultTime;


}
