package cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 58同城授信额度响应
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
public class TckjCreditLimitResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 19155731398462041L;
    /**
     * 单位分；审批最小金额，如无，则填0。
     */
    private Integer minAmount;
    /**
     * 1. 即审批本金，参与各种利息管理费手续费等各项费用计算的金额，而非用户拿到钱的金额；
     * 2. 单位分；
     * 3.当为固定金额时，max_amount=min_amoun
     */
    private Integer maxAmount;
    /**
     * 最小变更金额
     * 单位：分。用户最小变更金额，比如填100时，则可借金额增减只能是100的倍数
     */
    private Integer step = 100;
    /**
     * 额度有效期
     * 长期有效,默认2099
     * 单位：毫秒；长度：13。时间戳
     */
    private Long validTime;
    /**
     * 审批期限
     */
    private List<Integer> term;
    /**
     * 金额期限匹配
     */
    private List<AmountTerm> amountTerm;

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
