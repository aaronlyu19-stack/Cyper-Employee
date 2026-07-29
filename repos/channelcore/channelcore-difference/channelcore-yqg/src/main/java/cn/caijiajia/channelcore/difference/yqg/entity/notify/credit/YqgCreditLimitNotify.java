package cn.caijiajia.channelcore.difference.yqg.entity.notify.credit;

import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgQueryLimitResponse;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 额度变更反馈
 *
 * @author wuxiaoxing
 * @date 2024/8/5 14:24
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YqgCreditLimitNotify extends RestFulResponseBody {

    private static final long serialVersionUID = -5802007855378435828L;
    /**
     * 授信编号
     */
    @JSONField(name = "credit_no")
    private String creditNo;
    /**
     * 额度变更类型
     * 1:临时提额 100：其他
     */
    @JSONField(name = "change_type")
    private Integer changeType;
    /**
     * 额度调整时间
     * 时间戳
     */
    @JSONField(name = "change_time")
    private Long changeTime;
    /**
     * 现在授信总额度
     */
    @JSONField(name = "credit_limit_now", serializeUsing = MoneyParser.class)
    private Integer creditLimitNow;
    /**
     * 之前授信总额度
     */
    @JSONField(name = "credit_limit_before", serializeUsing = MoneyParser.class)
    private Integer creditLimitBefore;
    /**
     * 现在剩余可用额度
     */
    @JSONField(name = "available_credit_limit_now", serializeUsing = MoneyParser.class)
    private Integer availableCreditLimitNow;
    /**
     * 之前剩余可用额度
     */
    @JSONField(name = "available_credit_limit_before", serializeUsing = MoneyParser.class)
    private Integer availableCreditLimitBefore;
    /**
     * 现在年利率
     */
    @JSONField(name = "rate_per_year_now")
    private Double ratePerYearNow;
    /**
     * 之前年利率
     */
    @JSONField(name = "rate_per_year_before")
    private Double ratePerYearBefore;
    /**
     * 现在授信结果失效时间
     * 时间戳
     */
    @JSONField(name = "expire_time_now")
    private Long expireTimeNow;
    /**
     * 之前授信结果失效时间
     * 时间戳
     */
    @JSONField(name = "expire_time_before")
    private Long expireTimeBefore;
    /**
     * 现在额度冻结截止时间
     * 时间戳。额度在这个截止时间之前都不可借。此字段不为空，表示现在额度不可借
     */
    @JSONField(name = "amount_freeze_deadline_now")
    private Long amountFreezeDeadlineNow;
    /**
     * 之前额度冻结截止时间
     * 时间戳。如果之前额度不可借，需要返回此字段
     */
    @JSONField(name = "amount_freeze_deadline_before")
    private Long amountFreezeDeadlineBefore;
    /**
     * 临时提额信息
     * change_type为1时，该字段不为空
     */
    @JSONField(name = "raise_amount_temporary")
    private RaiseAmountTemporary raiseAmountTemporary;
    /**
     * 额度范围和期限信息
     * 金额范围不允许出现交集
     */
    @JSONField(name = "terms")
    private List<YqgQueryLimitResponse.Term> terms;
    /**
     * 额度调整原因
     * 1:综合信用评分提升
     * 2:用信表现良好
     * 3:增信
     * 4:综合信用评分降低
     * 5:当前(内部)逾期
     * 6:多头风险高
     * 7:征信当前逾期/历史不良
     * 8:互金当前逾期/历史不良
     * 100:其他
     */
    @JSONField(name = "reason")
    private Integer reason;

    /**
     * 临时提额信息
     */
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RaiseAmountTemporary implements Serializable {

        private static final long serialVersionUID = -4567887202726053608L;
        /**
         * 临时提额额度
         */
        @JSONField(name = "amount")
        private Double amount;

        /**
         * 临时提额开始时间
         */
        @JSONField(name = "begin_time")
        private Long beginTime;

        /**
         * 临时提额结束时间
         */
        @JSONField(name = "end_time")
        private Long endTime;

    }

}
