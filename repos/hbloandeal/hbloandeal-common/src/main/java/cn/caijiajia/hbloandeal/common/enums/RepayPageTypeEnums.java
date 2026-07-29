package cn.caijiajia.hbloandeal.common.enums;

/**
 * 还款相关页面类型枚举及处理类
 */
public enum RepayPageTypeEnums {

    MY_BILL("我的账单页", "myBillPendingRepayBuildServiceImpl"),

    MONTH_BILL("x月账单页", "monthBillBuildServiceImpl"),

    LEND_LOG_DETAILS("借还记录-借款记录", "lendLogDetailsBuildServiceImpl"),

    REPAY_LOG_DETAILS("借还记录-还款记录", "repayLogDetailsBuildServiceImpl"),
    LEND_DETAILS("借款详情页", "lendDetailsBuildServiceImpl"),

    LEND_DETAILS_REPAY_LOG_WITH_PAGING("借款详情页", "lendDetailsRepayLogBuildServiceImpl"),

    REPAY_DETAILS("还款详情页", "repayDetailsBuildServiceImpl"),

    LEND_ORDER_DETAILS("借款订单明细页", "lendOrderDetailsBuildServiceImpl"),

    TOTAL_BILL("全部账单页", "totalBillBuildServiceImpl");

    private String desc;

    private String pageBuildBeanName;

    RepayPageTypeEnums(String desc, String pageBuildBeanName) {
        this.desc = desc;
        this.pageBuildBeanName = pageBuildBeanName;
    }

    public String getDesc() {
        return desc;
    }

    public String getPageBuildBeanName() {
        return pageBuildBeanName;
    }}
