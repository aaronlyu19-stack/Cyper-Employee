package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/8/2 15:12
 */
@Getter
@AllArgsConstructor
public enum DxmBankCode {
    DEFAULT("默认银行","4000"),
    BOS("上海银行","4043"),
    CITIC("中信银行","4014"),
    BOC("中国银行","4009"),
    BOCOM("交通银行","4013"),
    CEB("光大银行","4015"),
    CIB("兴业银行","4007"),
    ABC("农业银行","4001"),
    HXB("华夏银行","4016"),
    ICBC("工商银行","4002"),
    PAB("平安银行","4008"),
    PINGAN("平安银行","4008"),
    GDB("广发银行","4017"),
    CCB("建设银行","4003"),
    CMB("招商银行","4004"),
    CMBC("民生银行","4006"),
    BCCB("北京银行","4045"),
    SPDB("浦发银行","4018"),
    PSBC("邮储银行","4005"),
    BCOM("交通银行","4013"),

    ;
    private final String bankName;
    private final String code;

    public static String codeFromInnerCode(String bankCode){
        DxmBankCode dxmBankCode = Arrays.stream(DxmBankCode.values())
                .filter(e -> e.name().equals(bankCode) )
                .findFirst()
                .orElse(null);
        if(Objects.isNull(dxmBankCode)){
            return null;
        }
        return dxmBankCode.getCode();
    }
}
