package cn.caijiajia.channelcore.difference.fql.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 调额调价通知
 * </pre>
 *
 * @author admin
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlQuotaChangeNotifyReq extends RestFulRequestBody {

    private static final long serialVersionUID = 2801604777798316680L;
    /**
     * 用户ID
     */
    private String openId;

    /**
     * 授信总额度
     */
    private String creditQuota;

    /**
     * 当前可用额度
     */
    private String availCreditQuota;

    /**
     * 额度变化时间
     */
    private String quotaChangeTime;

    /**
     * 调整原因
     */
    private String reason;

    /**
     * 额度是否暂停使用
     * 0-正常
     * 1-暂不可用
     */
    private Integer creditQuotaState;

}
