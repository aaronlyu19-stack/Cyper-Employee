package cn.caijiajia.channelcore.openapi.entity.xykd;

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
public class QueryCreditNotify implements Serializable {

    private static final long serialVersionUID = -7805656194718999660L;
    /**
     * 授信订单号
     */
    private String applyNo;
    /**
     * 小赢用户标识
     */
    private String xyUserId;
    /**
     * 审核状态
     */
    private String status;
    /**
     * 拒绝原因
     */
    private String refuseReason;
}
