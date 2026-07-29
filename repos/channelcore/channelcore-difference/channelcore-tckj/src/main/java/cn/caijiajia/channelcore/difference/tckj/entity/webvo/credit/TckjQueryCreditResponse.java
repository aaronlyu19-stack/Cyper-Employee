package cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.tckj.constants.credit.CreditAuditStatus;
import cn.caijiajia.channelcore.difference.tckj.entity.notify.AuditNotifyReq;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 58同城授信结果响应
 *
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
public class TckjQueryCreditResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 6296023789141716486L;
    /**
     * 审批结果
     *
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
     */
    private Integer minAmount;
    /**
     * 最大金额
     */
    private Integer maxAmount;
    /**
     * 最小变更金额
     * 单位：分。用户最小变更金额，比如填100时，则可借金额增减只能是100的倍数
     */
    private Integer step = 100;
    /**
     * 审批期限
     */
    private List<Integer> term;
    /**
     * 金额期限匹配
     */
    private List<AmountTerm> amountTerm;
    /**
     * 额度有效期
     * 长期有效,默认2099
     * 单位：毫秒；长度：13。时间戳
     */
    private Long validTime;
    /**
     * 审批通过；信用低等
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
