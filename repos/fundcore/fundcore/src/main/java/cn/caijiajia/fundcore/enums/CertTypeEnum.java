package cn.caijiajia.fundcore.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 凭证类型
 *
 * @author huanghao
 */
public enum CertTypeEnum {
    COMPENSATION("代偿凭证"), LOAN("放款凭证"),SETTLE("结清凭证");

    String desc;

    CertTypeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public static Map<String, String> CertTypeEnumMap() {
        Map<String, String> certTypeEnumMap = new HashMap<>();
        for (CertTypeEnum certTypeEnum : values()) {
            certTypeEnumMap.put(certTypeEnum.name(), certTypeEnum.desc);
        }
        return certTypeEnumMap;
    }

    /**
     * 根据证书类型代码获取对应的枚举类型
     *
     * @param name 证书类型用于匹配枚举类型
     * @return 匹配的证书类型枚举对象，如果没有找到匹配的则返回null
     */
    public static CertTypeEnum getByName(String name) {
        // 遍历所有证书类型枚举值
        for (CertTypeEnum certTypeEnum : values()) {
            // 比较当前枚举值的名称与传入的代码是否匹配
            if (certTypeEnum.name().equals(name)) {
                // 如果匹配，则返回当前枚举对象
                return certTypeEnum;
            }
        }
        // 如果遍历完所有枚举值都没有匹配的，则返回null
        return null;
    }

}
