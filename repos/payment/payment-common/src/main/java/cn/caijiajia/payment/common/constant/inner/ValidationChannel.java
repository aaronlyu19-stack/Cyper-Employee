/**
 *
 */
package cn.caijiajia.payment.common.constant.inner;

import com.google.common.collect.Sets;
import java.util.Set;

/**
 * @author gogogo
 */
public enum ValidationChannel {
    /**
     * validationChannel
     */
    CHINAPAY("chinaPayValidationService", 0, "银联支付"),
    BAOFOOPAY("baofooValidationService", 0, "宝付支付"),
    BAOFOOPAYZL("baofooZLContractPayImpl", 0, "宝付直联"),
    ALLINPAY("allinPayValidationService", 0, "通联支付"),
    FUIOUPAY("fuiouValidationService", 0, "富友支付"),
    KUAIQIANPAY("kuaiQianValidationService", 0, "快钱支付"),
    LIANLIANPAY("lianLianPayValidationService", 0, "连连支付"),
    CPCNPAY("cpcnPayValidationService", 0, "中金支付"),
    BAIDUFULLCARDPAY("baiduPayValidationServiceImpl", 0, "百度支付"),
    DXMPAY("dxmPayValidationServiceImpl", 0, "度小满支付"),
    XLPAY("xlPayValidationServiceImpl", 0, "信联支付"),
    FUYOUPAY("fuYouContractValidationServiceImpl", 0, "富友支付"),
    FUYOUPAYJL("fuYouJLContractValidationServiceImpl", 0, "富友间联"),
    YEEPAY("yeePayValidationServiceImpl", 0, "易宝支付"),
    SUNINGPAY("suningValidationService", 0, "苏宁支付"),
    SUNINGPAYZL("suningValidationService", 0, "苏宁直联"),

    BAOFOOCONTRACTPAY("baofooContractValidationService", 1, "宝付协议支付"),
    BAOFOOZLCONTRACTPAY("baofooZLContractValidationService", 1, "宝付直联协议支付"),
    ALLINCONTRACTPAY("allinContractValidationService", 1, "通联协议支付"),
    LIANLIANPAYCONTRACTPAY("lianLianPayContractValidationService", 1, "连连协议支付"),
    CPCNCONTRACTPAY("cpcnContractValidationService", 1, "中金协议支付"),
    BAIDUFULLCARDCONTRACTPAY("baiduPayContractValidationServiceImpl", 1, "度小满协议支付"),
    DXMCONTRACTPAY("dxmContractValidationServiceImpl", 1, "度小满协议支付"),
    XLCONTRACTPAY("xlContractValidationServiceImpl", 1, "信联协议支付"),
    FUYOUCONTRACTPAY("fuYouContractValidationServiceImpl", 1, "富友协议支付"),
    FUYOUJLCONTRACTPAY("fuYouJLContractValidationServiceImpl", 1, "富友间联协议支付"),
    JDCONTRACTPAY("jdContractValidationService", 1, "京东协议支付"),
    YEECONTRACTPAY("yeeContractValidationService", 1, "易宝协议支付"),
    SUNINGCONTRACTPAY("suNingContractValidationServiceImpl", 1, "苏宁协议支付"),
    SUNINGZLCONTRACTPAY("suNingZLContractValidationServiceImpl", 1, "苏宁直联协议支付"),

    JDPAY("jDPayValidationService", 0, "京东支付"),
    HFPAY("", 0, "恒丰支付-已废弃"),
    FUIOUCONTRACTPAY("fuiouContractValidationService", 1, "富友协议支付-已废弃"),
    ;

    private static final Set<ValidationChannel> DISABLED_CHANNEL_SET = Sets.newHashSet(FUIOUCONTRACTPAY, HFPAY);

    private String implName;

    private Integer flag;

    private String caption;


    ValidationChannel(String implName, Integer flag, String caption) {
        this.implName = implName;
        this.flag = flag;
        this.caption = caption;
    }

    public String getImplName() {
        return implName;
    }

    public Integer getFlag() {
        return flag;
    }

    public String getCaption() {
        return caption;
    }

    public boolean isSupportContract() {
        return flag == 1;
    }

    public boolean isEnabled() {
        return !DISABLED_CHANNEL_SET.contains(this);
    }
}
