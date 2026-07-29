package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 客户信息解析类型枚举
 *
 * @author 黄士民
 * @date 2024/5/13 16:33
 */
@Getter
public enum CustomerParseAddressTypeEnum {

    /**
     * 身份证号码
     */
    ID_CARD_NO(1, "身份证号码", true),
    ID_CARD_ADDRESS(2, "身份证地址", true),
    LBS_ADDRESS(3, "LBS地址", true),
    MOBILE(4, "手机号", true),
    LOCATION_ADDRESS(5, "用户勾选地址、现居住/工作地址、资方所在地", true),
    IP_ADDRESS(6, "IP地址", true),
    NETWORK_PROXY_ADDRESS(7, "网络代理地址"),
    COMPANY_NAME(8, "按照公司名称解析地址", true);

    private static final Map<Integer, CustomerParseAddressTypeEnum> enumMap = new HashMap<>();

    static {
        Arrays.stream(CustomerParseAddressTypeEnum.values()).forEach(parseTypeEnum -> {
            enumMap.put(parseTypeEnum.getCode(), parseTypeEnum);
        });
    }

    /**
     * 代码
     */
    private Integer code;
    /**
     * 描述
     */
    private String desc;

    /**
     * 是否可以初始化
     */
    private boolean initEnabled;

    CustomerParseAddressTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    CustomerParseAddressTypeEnum(Integer code, String desc, boolean initEnabled) {
        this.code = code;
        this.desc = desc;
        this.initEnabled = initEnabled;
    }

    /**
     * 按代码获取
     *
     * @param parseType 解析类型
     * @return {@link CustomerParseAddressTypeEnum}
     */
    public static CustomerParseAddressTypeEnum getByCode(Integer parseType) {
        return enumMap.get(parseType);
    }
}
