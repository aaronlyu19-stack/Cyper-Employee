package cn.caijiajia.channelcore.difference.tckj.entity.webvo.access;

import cn.caijiajia.channelcore.difference.tckj.constants.access.AccessCreditStatus;
import cn.caijiajia.channelcore.difference.tckj.constants.access.AccessRejectReason;
import cn.caijiajia.channelcore.difference.tckj.constants.access.AccessStatus;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * <pre>
 * 58同城撞库响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TckjAccessResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -7636992133900225562L;
    /**
     * 状态
     *
     * @see AccessStatus
     */
    private Integer status;
    /**
     * isCredit
     * status=0时必传
     *
     * @see AccessCreditStatus
     */
    private Integer isCredit;
    /**
     * 用户现状
     * status=1时必传
     *
     * @see AccessRejectReason
     */
    private String reason;
    /**
     * 最小可用金额
     */
    private Integer minAmount;
    /**
     * 最大可用金额
     */
    private Integer maxAmount;
}
