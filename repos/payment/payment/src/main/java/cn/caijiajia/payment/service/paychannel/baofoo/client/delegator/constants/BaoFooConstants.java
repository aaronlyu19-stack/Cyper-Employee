package cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.constants;

/**
 * @author limingliang
 */
public class BaoFooConstants {

    public static final int ABOFOO_VALIDATE_PARAM_ERROR = 1000;

    public static final String ABOFOO_VALIDATE_PARAM_ERROR_MGS_TXN_TYPE = "宝付交易子类不能为空";
    public static final int ABOFOO_BASE64ENCODE_ENCRYPTION_ERROR = 1001;

    public static final String ABOFOO_BASE64ENCODE_ENCRYPTION_ERROR_MGS = "宝付交易参数base64加密异常";
    public static final int ABOFOO_PRIVATE_KEY_ENCRYPTION_ERROR = 1002;

    public static final String ABOFOO_PRIVATE_KEY_ENCRYPTION_ERROR_MGS = "宝付交易参数私钥加密异常";
    public static final int ABOFOO_PUBLIC_KEY_ENCRYPTION_ERROR = 1003;

    public static final String ABOFOO_PUBLIC_KEY_ENCRYPTION_ERROR_MGS = "宝付交易参数公钥解密异常";
    public static final int ABOFOO_BASE64ENCODE_DECRYPTION_ERROR = 1004;

    public static final String ABOFOO_BASE64ENCODE_DECRYPTION_ERROR_MGS = "宝付交易参数base64解密异常";

    public static final String BAOFOO_FILE_FOLDER_NAME = "baofoo/";

    private BaoFooConstants() {
    }

}
