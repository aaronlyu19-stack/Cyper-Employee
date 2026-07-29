package cn.caijiajia.fundcore.enums;

/**
 * Created by zhanghao on 2019/6/13.
 */
public enum RepayCheckEnum {

    /**
     * 禁止超过宽限期的分期与未超过的一起还，配置了会校验，不配置会跳过
     */
    NOT_PERIOD_MIX,

    /**
     * 禁止提前还多期逾期，配置了会校验，不配置会跳过
     */
    NOT_MULTI_OVERDUE,

    /**
     * 提前多期还款，默认不支持，支持的需要加配置
     */
    MULTI_STAGE,

    /**
     * 逾期和非逾期一起还，配置时会校验，如果没有配置，则在逾期和非逾期一起还款时，抛出异常
     * 发生在宽限期内代偿和逾期的一起还，当两者的还款渠道不一致时，需要抛出异常，如果还款渠道一致，则在配置中加入OVERDUE_MARGINED_MIX
     *
     */
    OVERDUE_MIX,

    /**
     * 逾期和代偿一起还，同上
     */
    OVERDUE_MARGINED_MIX,

    /**
     * 提前结清，配置了会校验，没有配置会在提前结清的时候抛异常
     */
    SETTLE_ADVANCE,

    /**
     * 提前还款，默认不支持提前还当期，需要支持的配置
     */
    REPAY_ADVANCE,

    /**
     * 逾期还款，检查是否逾期还款，是的话会将枚举保存在上下文中
     */
    OVERDUE,

    /**
     * 是否已经代偿，检查是否已经代偿，是的话会将枚举保存在上下文中
     */
    IS_MARGINED,

    /**
     * 是否支持还款日做结清，默认支持，不支持的需要做配置
     */
    DUE_SETTLE,

    /**
     * 当天多期还款
     */
    PART_STAGE,

    /**
     * 放款日还款，默认不支持，需要支持放款日还款的需要配置
     */
    REPAY_ON_LOAN_DATE,

    /**
     * 未结清全部逾期分期，检查是否支持逾期多期时，还款单期的场景, 默认支持，配置后不支持
     */
    SETTLE_ALL_OVERDUE_STAGE,

    /**
     * 逾期结清
     */
    OVER_DUE_SETTLE,

    /**
     * 结清包含逾期
     */
    SETTLE_MIX_OVER_DUE,

    /**
     * 最后一期提前还款当做结清，配置了在最后一期提前还款是当作结清处理，否则认为正常还款
     */
    LAST_STAGE_REPAY_ADVANCE,
    /**
     * 禁止跳期还款，默认支持，不支持需要加配置
     */
    NO_SKIP_PLAN,

    /**
     * 提前结清禁止跳期还款，默认支持，不支持需要加配置
     */
    NO_SKIP_PLAN_WHEN_ADVANCE,

    /**
     * 回购
     */
    BUY_BACK,

    /**
     * 提前回购
     */
    BUY_BACK_EARLIER,

    /**
     * 三方分账
     */
    SPLIT_ACCOUNT,

    /**
     * 当天多次还款(包含一期及结清)，默认支持当天多次还款，如果配置了会校验，抛出异常
     */
    PART_STAGE_BY_DAY,

    /**
     * 提前还款hold账
     */
    REPAY_ADVANCE_HOLD,
    /**
     * 提前还款合并推送，和REPAY_ADVANCE_HOLD互斥
     */
    REPAY_ADVANCE_MERGE,

    /**
     * 债转后还需通知资方
     */
    DEBT_REPAY,

    /**
     * 债转后通知资方，是否合并一起推送
     */
    DEBT_REPAY_MERGE_REPAY,

    /**
     * 还款日结清后，推送资方入账分一笔还是两笔
     */
    DUE_SETTLE_SPLIT_REPAY,

    /**
     * 还款日结清后，分两笔推的场景下，是当日推送还是隔日推送
     */
    DUE_SETTLE_PUSH_NEXT_DAY,

    /**
     * 提前还当期后，又提前结清，是否需要合并推送
     */
    REPAY_ADVANCE_SETTLE_ADVANCE_MERGE_REPAY,

    /**
     * 逾期后债转前多期还款推送方式,合并推送,默认单期推送
     */
    BEFORE_DEBT_MULTI_OVERDUE_MERGE_REPAY,

    /**
     * 宽限期内还款是否需要掉试算
     */
    IN_GRACE_NEED_REPAY_TRIAL,

    /**
     * 回购天数内是否需要掉试算
     */
    IN_CLAIM_NEED_REPAY_TRIAL,

    /**
     * 还款日当天是否需要调用试算
     */
    ON_REPAY_DATE_NEED_REPAY_TRIAL,

    /**
     * 逾期前部分还款 = 提前部分还款
     */
    EARLY_PART_REPAY,

    /**
     * 逾期后代偿前部分还款
     */
    AFTER_OVER_DUE_BEFORE_MARGIN_PART_REPAY,

    /**
     * 部分还款结清后，是否合并前几次的还款成分
     */
    PART_REPAY_MERGE_REPAY_NOTIFY,

    /**
     * 到期日部分还款
     */
    DUE_PART_REPAY,

    /**
     * 是否绑定的还款卡
     */
    IS_BIND_REPAY_CARD,

    /**
     * 本息结清，就推送资方
     */
    PRINCIPAL_INTEREST_PAY_OFF_PUSH_FUND,

    /**
     * 提前结清不需要试算
     */
    SETTLE_ADVANCE_NOT_NEED_TRIAL,

    /**
     * 提前本息结清hold账标
     */
    PRINCIPAL_INTEREST_ADVANCE,

    /**
     * 检验还款卡是否做过协议支付
     */
    CHECK_REPAY_CARD_NO,

    /**
     * 检验还款卡是否为默认还款卡
     */
    CHECK_DEFAULT_REPAY_CARD_NO,

    /**
     * 检验还款卡是否为放款卡
     */
    CHECK_REPAY_CARD_IS_LEND_CARD,

    /**
     * 代偿或回购后，允许推送信息流
     */
    PUSH_INCOME_AFTER_MARGIN,

    /**
     * 所有场景都试算
     */
    ALL_SCENES_NEED_REPAY_TRIAL,

    /**
     * 本息罚结清推送资方
     */
    PRINCIPAL_INTEREST_DAMAGE_FEE_PAY_OFF_PUSH_FUND,

    /**
     * 本息保费1结清推送资方
     */
    PRINCIPAL_INTEREST_WARRANTY_FEE_1_PAY_OFF_PUSH_FUND,

}
