package cn.caijiajia.accountingoperation.common.constants;

/**
 * @author LiLinZhi
 * @date 2018-05-08 下午4:27
 */
public enum WorkOrderTypeEnum {
    OFFLINE_REPAY_RESERVE("预约线下还款工单"),
    OFFLINE_REPAY("线下还款工单"),
    BASE_TRADE("基本交易工单"),
    SUB_TRADE("套交易工单"),
    SYSTEM("系统发单"),
    REFUND("退款发单"),
    ACCOUNT_ADJUST("调账工单"),
    CUSTOMER_ACCOUNT_ADJUST("客户维度调账工单"),
    ACCOUNT_ADJUST_CONFIG("调账配置工单"),
    REMITTANCE("放款冲销工单"),
    ORDER_TAG("资产标签工单"),
    ORDER_TAG_NEW("资产标签工单-O系统"),
    REPAY_REVERSE("还款冲销"),
    RECREATE_ORDER("重建订单"),
    CHARGE_OFF("销账工单"),
    CHARGE_UP("挂帐工单"),
    POINT_ADJUST("积分调整工单"),
    CHARGE_UP_INFO_UPDATE("挂帐信息修改工单"),
    ACCOUNT_ADJUST_EXTEND("协商还款工单");

    ;
    private String tradeName;

    WorkOrderTypeEnum(String tradeName) {
        this.tradeName = tradeName;
    }

    public String getTradeName() {
        return tradeName;
    }
}
