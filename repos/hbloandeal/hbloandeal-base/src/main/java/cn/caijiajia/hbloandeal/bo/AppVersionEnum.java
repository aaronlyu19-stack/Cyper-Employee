package cn.caijiajia.hbloandeal.bo;

public enum AppVersionEnum {

    /**
     * 借款试算页面支持富文本
     */
    RICH_TEXT("richText", 1030409, 97),

    /**
     * 重资产大额贷
     */
    HUGE_LOAN("hugeLoan", 1040003, 100),

    /**
     * 线下大额贷
     */
    HUGE_LOAN_OFFLINE("hugeLoanOffline", 1040003, 100),

    /**
     * 还享花
     */
    ENJOY_PAY("enjoyPay", 1040003, 100),

    /**
     * 还享花改版&对接百信银行
     */
    ENJOY_PAY_NEW("enjoyPayNew", 1040003, 100),


    /**
     * 新版协议支付
     */
    SIGN_CARD("signCard", 1040006, 103),

    /**
     * 30日待还/总代还 docking降级
     */
    DOCKING_DOWNGRADING("dockingDowngrading",1040006, 105),

    /**
     * 小微贷
     */
    BUSINESS_LOAN("businessLoan", 1040003, 100),

    /**
     * 随借随还版本控制
     */
    REPAY_ANY("repayAny",1040006, 105),

    /**
     * 马甲包优惠券显示版本
     */
    LEND_SCHEME("lendScheme",10324, 98),

    /**
     * 组合订单
     */
    COMBINE_ORDER("combineOrder",1040107, 113),

    /**
     * 百信开户弹窗
     */
    BXBANK_POPDIALOG("bxBankPopDialog",1040208,1040205),

    /**
     * 优惠券展示新老结果版本控制
     */
    COUPONS_SHOW_LIST("couponShowList",1040215,1040207),

    /**
     * 提前结清合规改造
     */
    EARLY_SETTLE_DEDUCT("earlySettleDeduct",1040300,1040300),

    /**
     * 还享花还款提前结清合规改造
     */
    ENJOY_PAY_EARLY_SETTLE("enjoyPayEarlySettle",1040304,1040304),


    /**
     * 提前结清客服审核
     */
    EARLY_SETTLE_CUSTOMER_AUDIT("earlySettleCustomerAudit",1050100,1050100),

    /**
     * 支持排队借款（联合放款）
     */
    UNION_LOAN("unionLoan",1050001,1050001),


    /**
     * 还享花还款检查-账期列表版本控制
     */
    ENJOY_PAY_BILL_CYCLE_CHECK("enjoyPayBillCycleCheck",1040303,1040303),

    /**
     * 备用金
     */
    HB_IMPREST("impRest", 1040303,1040303),

    /**
     * 借款优化
     */
    LEND_OPTIMIZE("lendOptimize",1040303,1040303),

    /**
     * 360人脸
     */
    QHJT_FACE_DEDUCT("qhjtFaceDeduct", 1040303,1040303),

    /**
     * 优化补通讯录
     */
    CONTACT_SUPPLEMENT("contactSupplement",1050918,1050918);


    String key;

    Integer iosVersion;
    Integer androidVersion;

    /**
     * 功能支持的App版本
     *
     * @param key            功能
     * @param iosVersion     默认iOS版本
     * @param androidVersion 默认Android版本
     */
    AppVersionEnum(String key, int iosVersion, int androidVersion) {
        this.key = key;
        this.iosVersion = iosVersion;
        this.androidVersion = androidVersion;
    }

    /**
     * 获取功能支持的默认 Android 版本号，可为 null
     *
     * @return
     */
    public Integer getAndroidVersion() {
        return androidVersion;
    }

    /**
     * 获取功能指定的 key
     *
     * @return
     */
    public String getKey() {
        return key;
    }

    /**
     * 获取功能支持的默认 iOS 版本号，可为 null
     *
     * @return
     */
    public Integer getIosVersion() {
        return iosVersion;
    }
}
