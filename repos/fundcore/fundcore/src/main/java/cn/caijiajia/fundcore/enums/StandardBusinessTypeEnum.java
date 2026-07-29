package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created by huangshimin on 2024/2/29.
 */
@Getter
@AllArgsConstructor
public enum StandardBusinessTypeEnum {

    CREDIT_INFO("授信表灰度"),

    REPAY_CHECK("还款校验"),

    TRANS_FLOW_MONITOR("交易流程监控"),

    CONTRACT_MIGRATION("协议接口迁移V2"),


    REPAY_CHANNEL_STRATEGY("还款渠道策略"),

    PRE_REPAY("预还款校验是否跳过"),

    CONTRACT_TRANSIT("协议迁移灰度MQ"),

    CONTRACT_DRYRUN("协议接口V3空跑"),

    REPAY_FLOW("还款标准业务流"),

    INCOME_FLOW("入账标准业务流"),

    PUSH_REPAY_CHECK("推送入账检查"),

    STAND_REPAY_LOG("还款成功节点"),

    CONTRACT_EFFECTIVE_TIME_CHECK("协议有效期校验"),
    CONTRACT_PARAM("标准协议参数"),

    CUSTOMER_CENTER("新客户中心"),

    USER_INFO_FROM_CUSTOMER_CENTER("用户基础信息读取新客户中心"),

    SYNC_PLAN_2_FUND("同步还款计划"),

    SYNC_CONTRACT_NO_LIST("同步协议号列表"),

    SAVE_AMC_POINT("amc切割点保存灰度"),

    SEND_MESSAGE_GRAY("报文网关灰度"),

    FOCUS_LOAN_XD_DEDUCT("小贷切扣灰度"),
    ADJUST_LIMIT_GRAY("小贷调额灰度"),

    FUND_JOINT_LOAN("资方联合贷"),

    /**
     * API_REPLACE_FEATURE_GRAY_COMP API替换特征灰度key-阶段1-影子流量
     * API_REPLACE_FEATURE_GRAY_SWITCH API替换特征灰度key-阶段2-流量切换
     */
    API_REPLACE_FEATURE_GRAY_COMP("API替换特征灰度key-阶段1-影子流量"),
    API_REPLACE_FEATURE_GRAY_SWITCH("API替换特征灰度key-阶段2-流量切换"),

    STANDARD_OBTAIN_DATA_GRAY("标准取数输出标准key"),

    ADJUST_WHILE_LEND_GRAY("借款前发起提额灰度"),

    VCODE_POSTPOSITION_ASSET("动码验证后置灰度"),

    PUSH_INCOME_FUND("提前回购推送入账"),
    XD_LEND_BALANCE_CHECK("小贷在贷余额超限校验"),

    CUSTOMER_RATE_CAP_LIMIT("无担保对客利率上限限定"),
    ;

    private String desc;
}
