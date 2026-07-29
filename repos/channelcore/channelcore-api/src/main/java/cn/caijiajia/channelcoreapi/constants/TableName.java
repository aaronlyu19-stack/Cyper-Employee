package cn.caijiajia.channelcoreapi.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 表名
 *
 * @author wangtaotao
 * @date 2025/2/13 10:11
 */
@Getter
@AllArgsConstructor
public enum TableName {

    /**
     * 撞库记录
     */
    ACCESS_RECORD("access_record"),
    /**
     * 绑卡记录
     */
    BIND_CARD_RECORD("bind_card_record"),
    /**
     * 授信进件记录
     */
    CREDIT_APPLY_RECORD("credit_apply_record"),
    /**
     * 借款记录
     */
    LEND_RECORD("lend_record"),
    /**
     * 借款试算记录
     */
    LEND_TRIAL_RECORD("lend_trial_record"),
    /**
     * 还款记录
     */
    REPAY_RECORD("repay_record"),
    /**
     * 还款试算记录
     */
    REPAY_TRIAL_RECORD("repay_trial_record"),
    /**
     * 用户映射
     */
    USER_MAPPING("user_mapping"),
    ;

    private final String tableName;
}
