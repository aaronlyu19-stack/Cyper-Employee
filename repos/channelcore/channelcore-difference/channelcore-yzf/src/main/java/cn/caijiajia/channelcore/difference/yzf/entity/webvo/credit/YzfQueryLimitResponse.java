package cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 用户额度查询响应
 * </pre>
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class YzfQueryLimitResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -5129774312422737341L;
    /**
     * 合作方用户ID
     */
    private String userId;
    /**
     * 授信额度
     */
    private Integer creditAmount;
    /**
     * 可用额度
     */
    private Integer availableAmount;
    /**
     * 起借金额
     */
    private Integer startLoanAmount;
    /**
     * 账户状态
     * -ACTIVE:有效 INACTIVE:无效  FROZEN:冻结
     */
    private String accountStatus;
    /**
     * 借款可选期限
     */
    private List<Integer> supportPeriods;
}
