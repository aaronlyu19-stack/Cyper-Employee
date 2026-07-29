package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;

import java.io.Serializable;

/**
 * 你我贷调额通知回调对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NwdAvailableQuotaChangeNotify implements Serializable {

    private static final long serialVersionUID = 4166747924053040173L;

    /**
     * 进件申请号
     */
    private String applyNo;
    /**
     * 额度状态
     */
    private String quotaStatus;
    /**
     * 授信总额度
     */
    private Integer creditAmount;
    /**
     * 剩余可用额度
     */
    private Integer remainAmount;
}
