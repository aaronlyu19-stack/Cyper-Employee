package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * LE服务端埋点行为码
 *
 * @author gyk
 * @date 2024/10/18 3:52 PM
 */
@Getter
public enum LeBizActionCode {


    TRADE_LEND_TRAIL_BANK_FILTER("trade_lend_trail_bankFilter", "借款试算过滤资金包", "", ""),
    TRADE_LEND_TRAIL_WHITELIST("trade_lend_trial_whitelist", "执行白名单策略", "", ""),
    TRADE_LEND_TRAIL_FUND_POSITION("trade_lend_trial_fundPosition", "获取资金头寸", "", ""),
    TRADE_LEND_TRAIL_PERMISSION("trade_lend_trial_permission", "执行准入策略", "", ""),
    TRADE_LEND_TRAIL_FUND_SIGN("trade_lend_trial_fundSign", "执行打标策略", "", ""),
    TRADE_LEND_TRAIL_FUND_RANK("trade_lend_trial_fundRank", "执行排序策略", "", ""),
    TRADE_LEND_TRAIL_CUSTOMER_STRATEGY("trade_lend_trial_customerStrategy", "执行产品方案", "lendMatchv2", ""),
    TRADE_LEND_FIRST_ACCOUNT("trade_lend_first_account", "lendMatchv2账户校验", "lendMatchv2", "trade_server_accountCheck"),
    TRADE_LEND_FIRST_LIMIT("trade_lend_first_limit", "lendMatchv2额度小于500", "lendMatchv2", "trade_server_firstLimit"),
    TRADE_LEND_FIRST_STAGE_FILTER_DOWN("trade_lend_first_stage_filter", "分期下限校验", "lendMatchv2", "trade_server_firstStageFilterDown"),
    TRADE_LEND_FIRST_STAGE_FILTER_UP("trade_lend_first_stage_filter", "分期上限校验", "lendMatchv2", "trade_server_firstStageFilterUp");

    /**
     * 编码
     */
    private String bizActionCode;
    /**
     * 名称
     */
    private String bizActionName;
    /**
     * 借款步骤
     */
    private String lendStep;
    /**
     * 事件code
     */
    private String eventCode;

    LeBizActionCode(String bizActionCode, String bizActionName, String lendStep, String eventCode) {
        this.bizActionCode = bizActionCode;
        this.bizActionName = bizActionName;
        this.lendStep = lendStep;
        this.eventCode = eventCode;

    }

}
