package cn.caijiajia.payment.common.feignclient.constants;

/**
 * @author limingliang
 */
public class PaymentServiceConstant {

    public static final String SERVICE_NAME = "payment";
    public static final String URL_ROOT = "/" + SERVICE_NAME;

    public static final String URL_CORPORATE_MERCH_PAY = URL_ROOT + "/corporate_merch_pay";
    public static final String URL_PAYMENTMGR = URL_ROOT + "/paymentMgr";
    public static final String URL_FETCH_DATA = URL_ROOT + "/fetchData";
    public static final String URL_FETCH_CONFIG = URL_ROOT + "/fetchConfig";
    public static final String URL_CARD_BIN = URL_ROOT + "/cardBin";

    private PaymentServiceConstant() {
    }
}

