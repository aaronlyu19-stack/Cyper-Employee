package cn.caijiajia.hbloandeal.bo.layout;

/**
 * 主营借款页面组件枚举
 *
 * @author 郭永康
 * @date 2022/04/11 下午2:22
 */
public enum LendComponentEnum {
    //-------借款试算页-------
    LEND_AMOUNT("借款金额"),
    LEND_COUPON_MARKET("营销优惠券"),
    LEND_STAGE("借多久"),
    LEND_REPAY_METHOD("怎么还"),
    LEND_REPAY_PLAN("还款计划"),
    LEND_CARD("卡相关"),
    LEND_CARD_NEW("卡相关-借款5.0"),
    LEND_COUPON("优惠券"),
    LEND_DISCOUNT("优惠总计"),
    LEND_OCCUPATION("职业类型"),
    LEND_LOCATION("所在地"),
    LEND_AGREEMENT("借款协议"),
    LEND_PURPOSE("借款用途"),
    LEND_RATE("借款利率"),
    LEND_BANK_RATE("借款银行利率"),
    LEND_BANK("借款放款机构"),
    LEND_LIGHT_BANK("轻资产借款放款机构"),
    LEND_UNION("联合贷-排队借款"),
    LEND_OPEN_ACCOUNT("大地保险介绍"),
    LEND_PERSONAL("个人信息精简"),
    LEND_SUBMIT_BUTTON("底部提交按钮"),
    LEND_INSURE("保险搭售"),
    LEND_TITLE("标题以及客服信息"),
    LEND_VIP("借款会员"),
    LEND_DESC_AREA("重资产描述区"),//如果区域内未配置子组件，则会循环构建该组件
    LEND_SUBMIT_AREA("重资产提交区"),//如果区域内未配置子组件，则会循环构建该组件
    LEND_TEXT("借款通用富文本"),
    LEND_OTHER_AREA("重资产整合区"),//如果区域内未配置子组件，则会循环构建该组件
    //-------借款结果页-------
    LEND_RESULT_TITLE("结果页标题"),
    LEND_RESULT_DESCRIBE("结果页描述"),
    LEND_RESULT_AMOUNT("结果页金额"),
    LEND_RESULT_STAGE("结果页分期"),
    LEND_RESULT_INSURE("结果页保险"),
    LEND_RESULT_CARD("结果页卡信息"),
    LEND_RESULT_BANK("结果页卡放款机构"),
    LEND_RESULT_RE_SIGN("结果页重新协议签约"),
    LEND_RESULT_BUTTON("结果页底部按钮"),
    //--------轻资产试算页----------
    LEND_LIGHT_DISCOUNT("轻资产提额降息"),
    LEND_LIGHT_COUPON_MARKET("轻资产营销优惠券"),
    LEND_LIGHT_STAGE("轻资产借多久"),
    LEND_LIGHT_REPAY_METHOD("轻资产还款方式"),
    LEND_LIGHT_REPAY_PLAN("轻资产还款计划"),
    LEND_LIGHT_PERSONAL("轻资产个人信息"),
    LEND_LIGHT_LOCATION("轻资产借款居住地"),
    LEND_LIGHT_RATE("轻资产借款利率"),
    LEND_LIGHT_TITLE("轻资产标题以及客服信息"),
    LEND_LIGHT_DESC_AREA("轻资产描述区"),//如果区域内未配置子组件，则会循环构建该组件
    LEND_LIGHT_SUBMIT_AREA("轻资产提交区"),//如果区域内未配置子组件，则会循环构建该组件
    LIGHT_LEND_OTHER_AREA("轻资产整合区");//如果区域内未配置子组件，则会循环构建该组件

    String describe;

    LendComponentEnum(String describe) {
        this.describe = describe;
    }

    public static String queryDescribe(LendComponentEnum lendComponentEnum){
        return lendComponentEnum.describe;
    }
}
