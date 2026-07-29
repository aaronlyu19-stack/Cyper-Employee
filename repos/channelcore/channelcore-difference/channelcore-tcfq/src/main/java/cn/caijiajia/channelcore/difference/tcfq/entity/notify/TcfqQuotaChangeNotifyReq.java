package cn.caijiajia.channelcore.difference.tcfq.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.math.BigDecimal;

/**
 * <pre>
 * 调额调价通知
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/10
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqQuotaChangeNotifyReq extends RestFulRequestBody {
    private static final long serialVersionUID = -652186050894055155L;

    /**
     * 机构ID
     */
    private String orgId;
    /**
     * 合作方用户ID
     */
    private String userId;
    /**
     * 额度变更类型
     * 0.无变化
     * 1.提额
     * 2.降额
     */
    private Integer quotaChangeType;
    /**
     * 利率变更类型
     * 0.无变化
     * 1.提高利率
     * 2.降低利率
     */
    private Integer rateChangeType;
    /**
     * 原额度
     */
    private Long oldQuota;
    /**
     * 新额度
     */
    private Long newQuota;
    /**
     * 原利率
     */
    private BigDecimal oldRate;
    /**
     * 新利率
     */
    private BigDecimal newRate;
}
