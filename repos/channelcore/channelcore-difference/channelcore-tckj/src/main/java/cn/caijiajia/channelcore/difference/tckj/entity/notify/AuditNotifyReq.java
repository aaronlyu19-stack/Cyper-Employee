package cn.caijiajia.channelcore.difference.tckj.entity.notify;

import cn.caijiajia.channelcore.difference.tckj.constants.credit.CreditAuditStatus;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 授信结果通知
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditNotifyReq extends RestFulRequestBody{

    private static final long serialVersionUID = 8366632046797694983L;
    /**
     * 订单编号
     */
    private Long orderId;
    /**
     * 审批结果
     * @see CreditAuditStatus
     */
    private Integer auditResult;
    /**
     * 审批时间
     * 单位：毫秒；长度：13。时间戳
     */
    private Long auditTime;
    /**
     * 最小金额
     * 审批最小金额，如无，则填0。
     */
    private Integer minAmount;
    /**
     * 最大金额
     * 1. 即审批本金，参与各种利息管理费手续费等各项费用计算的金额，而非用户拿到钱的金额； 2. 单位分；3.当为固定金额时，max_amount=min_amount
     */
    private Integer maxAmount;
    /**
     * 审批期限
     * [3,6,9]
     */
    private List<Integer> term;
    /**
     * 最小变更金额
     */
    private Integer step = 10000;
    /**
     * 金额期限匹配
     */
    private List<AmountTerm> amountTerm;
    /**
     * 额度有效期
     */
    private Long validTime;
    /**
     * 审批说明
     */
    private String remark;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AmountTerm {

        /**
         * 最小金额
         */
        private Integer min;
        /**
         * 最大金额
         */
        private Integer max;
        /**
         * 期限
         * [3,6,9]
         */
        private List<Integer> limit;
    }
}
