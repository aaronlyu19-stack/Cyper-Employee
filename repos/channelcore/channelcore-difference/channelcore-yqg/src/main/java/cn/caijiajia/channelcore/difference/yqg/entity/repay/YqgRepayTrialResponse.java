package cn.caijiajia.channelcore.difference.yqg.entity.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/5/25 14:32
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqgRepayTrialResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 4648399786770054398L;
    /**
     * 待还金额
     */
    @JSONField(name = "amount",serializeUsing = MoneyParser.class)
    private Integer amount;

    /**
     * 待还本金
     */
    @JSONField(name = "principal",serializeUsing = MoneyParser.class)
    private Integer principal;

    /**
     * 待还利息
     */
    @JSONField(name = "interest",serializeUsing = MoneyParser.class)
    private Integer interest;

    /**
     * 待还服务费
     */
    @JSONField(name = "service_fee",serializeUsing = MoneyParser.class)
    private Integer serviceFee;

    /**
     * 待还罚息
     */
    @JSONField(name = "overdue_interest",serializeUsing = MoneyParser.class)
    private Integer overdueInterest;

    /**
     * 待还其他费用
     */
    @JSONField(name = "other_fee",serializeUsing = MoneyParser.class)
    private Integer otherFee;

    /**
     * 费用明细
     */
    @JSONField(name = "remark")
    private String remark;

    /**
     * 银行名称
     */
    @JSONField(name = "bank_name")
    private String bankName;

    /**
     * 还款卡号
     */
    @JSONField(name = "bank_card")
    private String bankCard;

    /**
     * 是否支持更换还款卡
     */
    @JSONField(name = "can_change_card")
    @Builder.Default
    private Integer canChangeCard = 1;

    /**
     * 是否需要合并还款
     * 1-需要
     * 2-不需要
     * 如返回1，对客提示待还的借据总额与额外三方服务费，用户主动还款 将入参借据待还+额外三方服务费；如返回2，则仅展示借据待还金额
     */
    @JSONField(name = "combine_repayment")
    @Builder.Default
    private Integer combineRepayment = 2;

}
