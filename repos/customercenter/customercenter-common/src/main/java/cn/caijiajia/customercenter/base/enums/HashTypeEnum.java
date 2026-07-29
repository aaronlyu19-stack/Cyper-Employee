package cn.caijiajia.customercenter.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * API撞库类型枚举
 *
 * @author 林选伟
 * @date 2024/4/23 16:53
 */
@AllArgsConstructor
@Getter
public enum HashTypeEnum {
    MOBILE_MD5("mobile", "手机号"),
    CERTIFICATE_NO_MD5("certificateNo", "身份证"),
    MOBILE_CERTIFICATE_NO_MD5("mobile_certificateNo", "手机号+身份证"),
    CERTIFICATE_NO_MOBILE_MD5("certificateNo_mobile", "身份证+手机号"),
    NAME_MOBILE_MD5("name_mobile", "姓名+手机号"),
    NAME_CERTIFICATE_NO_MD5("name_certificateNo", "姓名+身份证"),
    MOBILE_CERTIFICATE_NO_NAME_MD5("mobile_certificateNo_name", "手机号+身份证+姓名"),
    CERTIFICATE_NO_SHA256("certificateNo_sha256", "身份证Sha256"),
    MOBILE_SHA256("mobile_sha256", "手机号Sha256"),
    ;

    private static final Map<String, HashTypeEnum> enumMap = new HashMap<>();

    static {
        Arrays.stream(HashTypeEnum.values()).forEach(e -> {
            enumMap.put(e.getType(), e);
        });
    }

    // 撞库方式
    private final String type;

    // 撞库方式描述
    private final String desc;

    /**
     * 通过code查找
     *
     * @param type 主要用来处理string类型的请求参数，转换为标准枚举
     * @return 撞库枚举
     */
    public static HashTypeEnum valueOfByType(String type) {
        return enumMap.get(type);
    }
}
