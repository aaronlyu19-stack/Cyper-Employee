package cn.caijiajia.payment.common.constant.inner;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by heshuyuan on 16/1/14.
 */
public class PaymentConstants {

    public static final String SERVICE_NAME = "PAYMENT";

    public static final String SECRET_KEY = "paymentSecret";
    public static final String MERCH_LIMIT_AMOUNT_PER_TITILE = "【紧急警告】payment触发支付单人单日限额";
    public static final String MERCH_LIMIT_COUNT_PER_TITILE = "【紧急警告】payment触发支付单人单日限次";
    public static final String MERCH_LIMIT_AMOUNT_TITILE = "【紧急警告】payment触发支付单日总量限额";

    public static final String USERPAY = "userpay";
    public static final String VALIDATION = "validation";

    public static final String NOW_PAY_ORDER_TYPE = "01";
    public static final String NOW_PAY_RMB_CODE = "156";
    public static final String NOW_PAY_SIGN_TYPE = "MD5";
    public static final String NOW_PAY_SYNC_SUCCESS = "A001";
    public static final String NOW_PAY_SYNC_FAILED = "A002";
    public static final String NOW_PAY_REFUND_BIZ_CODE = "REFUND";
    public static final String REFUND_BIZ_CODE = "REFUND";
    public static final String NOW_PAY_FUN_CODE = "WP001";
    public static final String NOW_PAY_VERSION = "1.0.0";
    public static final String NOW_PAY_DEVICE_TYPE = "01";

    public static final String NOW_PAY_V3_VERSION = "1.0.3";
    public static final String NOW_PAY_V3_ORDER_TYPE = "05";

    //repayengine代扣成功返回的hbCode
    public static final int USER_PAY_SUCCESS_HB_CODE = 2000000;
    //repayengine代扣过程中返回的hbCode
    public static final int USER_PAY_UNKNOWN_HB_CODE = 2999998;
    //repayengine代扣兜底返回的hbCode
    public static final int USER_PAY_DEF_HB_CODE = 2999999;

    public static Map<String, String> channls() {
        Map<String, String> map = new HashMap<>();
        map.put("CHINAPAY", "银联");
        map.put("HFPAY", "恒丰");
        map.put("BAOFOOPAY", "宝付");
        map.put("YEEPAY", "易宝");
        map.put("JDPAY", "京东");
        return map;
    }

    public static final String BAOFOO_MERCH_SERIAL_SEQ_KEY = "baofooMerchSerial";
    public static final String JDPAY_MERCH_SERIAL_SEQ_KEY = "jdpayMerchSerial";
    public static final String CMBCPAY_MERCH_SERIAL_SEQ_KEY = "cmbcpayMerchSerial";
    public static final String BAIDU_MERCH_SERIAL_SEQ_KEY = "baidupayMerchSerial";
    public static final String VALIDATION_TRANS_SERIAL_SEQ_KEY = "validationTransSerial";

    public static final String ALLINPAY_MERCH_SERIAL_SEQ_KEY = "allinpayMerchSerial";
    public static final String FUIOUPAY_MERCH_SERIAL_SEQ_KEY = "fuioupayMerchSerial";
    public static final String KUAIQIANPAY_MERCH_SERIAL_SEQ_KEY = "kuaiqianpayMerchSerial";
    public static final String LIANLIANPAY_MERCH_SERIAL_SEQ_KEY = "lianlianpayMerchSerial";
    public static final String CPCNPAY_MERCH_SERIAL_SEQ_KEY = "cpcnpayMerchSerial";
    public static final String NOWPAY_MERCH_SERIAL_SEQ_KEY = "nowpayMerchSerial";
    public static final String WECHAT_MERCH_SERIAL_SEQ_KEY = "wechatMerchSerial";
    public static final String YEEPAY_MERCH_SERIAL_SEQ_KEY = "yeepayMerchSerial";
    public static final String BESTPAY_MERCH_SERIAL_SEQ_KEY = "bestpayMerchSerial";
    public static final String ALIPAY_MERCH_SERIAL_SEQ_KEY = "alipayMerchSerial";
    public static final String CHINAPAY_MERCH_SERIAL_SEQ_KEY = "chinaPayMerchSerial";
    public static final String BATCH_SILENT_FILE_NO_SEQ_KEY = "batchSilentFileNo";

    /**
     * 代收 流水号 生成规则
     */
    public static final String MERCH_SERIAL_SEQ_KEY = "merchSerial";

    /**
     * 代付 流水号 生成规则
     */
    public static final String MERCHPAY_MERCH_SERIAL_SEQ_KEY = "merchPayMerchSerial";

    public static final String WITHDRAW_MERCH_SERIAL_SEQ_KEY = "withdrawMerchSerial";

    /**
     * payment订单表交易流水号生成 sequence key
     */
    public static final String PAYMENT_TRANS_TRANS_SERIAL_SEQ_KEY = "paymentTrans";

    /**
     * account_info 对应 accountId 生成规则
     */
    public static final String ACCOUNT_INFO_ACCOUNT_ID_SERIAL_SEQ_KEY = "accountId";

    /**
     * payment bizflow中bizSerial流水号生成 sequence key
     */
    public static final String BIZFLOW_BIZSERIAL_SEQ_KEY = "bizFlowBizSerial";

    /**通联***/
    public static final String ALLIN_FILE_FOLDER_NAME = "allin/";
    public static final String WECHAT_REFUND_LIMIT_TITLE = "【警告】微信退款笔数过多";

    public static final String DO_CONTRACT_SIGN_FAILED = "验卡失败,请稍后重试";

    /**
     * kms加密文件名称前缀
     */
    public static final String KMS_ENCRYPT_FILE_NAME_PREFIX = "encrypt_";

    /**
     * kms加密编码
     */
    public static final String KMS_ENCRYPT_CODE = "payment_db_secret";

    /**
     * 异名结算使用的 bizCode 和策略输出的 paySource
     */
    public static final String YMJS_BIZ_CODE = "YMJS";
    public static final String YMJS_PAY_SOURCE_UPSTREAM_DEF = "UPSTREAM_DEF";

    public static final String SHKJ = "SHKJ";


    /**
     * payment 数据库事务管理器
     */
    public static final String TRANSACTION_MANAGER_PAYMENT = "transactionManager";

    /**
     * 单据编号正则
     */
    public static final String ITEM_PAY_NO_PATTERN = "FKB\\d+";

}
