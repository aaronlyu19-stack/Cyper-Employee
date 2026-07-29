package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 授信申请审核结果回调通知
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmAvailableQuotaChangeNotify implements Serializable {

    private static final long serialVersionUID = 3981508822576361525L;

    /**
     * 授信申请单号
     */
    private String transactionId;
    /**
     * 客户 ID
     */
    private Long customerId;
    /**
     * 身份证号
     */
    private String prcid;
    /**
     * 操作类型
     * 1 额度或价格变更
     * 2 额度失效
     */
    private String scenarioTypeOrg;
    /**
     * 操作原因
     */
    private String reasonOrg;
    /**
     * 操作时间 yyyy-MM-dd
     * HH:mm:ss
     */
    private String occurTimeOrg;


}
