package cn.caijiajia.hbloandeal.bo.preloan;

/**
 * 预款页面组件枚举
 *
 * @author 郭永康
 * @date 2022/08/25 下午2:22
 */
public enum LendPlanComponentEnum {
    //-------借款页-------
    BIZ_PRE_LEND_TITLE("预借款页头部栏位"),
    BIZ_PRE_LEND_NOTICE("预借款页头部公告栏"),
    BIZ_PRE_LEND_AMOUNT("预借款页金额栏位"),
    BIZ_PRE_LEND_STAGE("预借款分期栏位"),
    BIZ_PRE_LEND_REPAY("预借款还款方式"),
    BIZ_PRE_LEND_CARD("预借款页卡信息"),
    BIZ_PRE_LEND_COUPON("预借款页优惠券"),
    BIZ_PRE_LEND_PERSONAL("预借款页个人信息"),
    BIZ_PRE_LEND_OCCUPATION("预借款页职业信息"),
    BIZ_PRE_LEND_AGREEMENT("预借款协议"),
    BIZ_PRE_LEND_LOCATION("预借款居住地"),
    BIZ_PRE_LEND_PURPOSE("预借款用途"),
    BIZ_PRE_LEND_RATE("预借款利率"),
    BIZ_PRE_LEND_VIP("预借款会员保险"),
    BIZ_PRE_LEND_SUBMIT_BUTTON("预借款提交按钮"),
    //-------借款结果页-------
    BIZ_PRE_LEND_RESULT_TITLE("预借款结果页标题"),
    BIZ_PRE_LEND_RESULT_DESCRIBE("预借款结果页描述"),
    BIZ_PRE_LEND_RESULT_AMOUNT("预借款结果页金额"),
    BIZ_PRE_LEND_RESULT_STAGE("预借款结果页分期"),
    BIZ_PRE_LEND_RESULT_CARD("预借款结果页卡信息"),
    BIZ_PRE_LEND_RESULT_BANK("预借款结果页卡放款机构"),
    BIZ_PRE_LEND_RESULT_RE_SIGN("预借款结果页重新协议签约"),
    BIZ_PRE_LEND_RESULT_BOTTOM_DESCRIBE("预借款结果页底部描述"),
    //-------通用------------
    BIZ_SPLIT_LINE("分割线");

    String describe;

    LendPlanComponentEnum(String describe) {
        this.describe = describe;
    }

    public static String queryDescribe(LendPlanComponentEnum lendPlanComponentEnum){
        return lendPlanComponentEnum.describe;
    }
}
