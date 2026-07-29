package cn.caijiajia.channelcore.difference.fql.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 手机类型
 * @author: xiajiyun
 * @createDate: 2023-03-29 3:24 下午
 */
@Getter
@AllArgsConstructor
public enum FqlEquipmentTypeEnum {

    IOS("1", "iOS"),
    ANDROID("2", "android"),
    H5("3", "H5"),
    ;

    private String value;
    private String desc;


    private static Map<String, FqlEquipmentTypeEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(FqlEquipmentTypeEnum.values())
                .forEach(anEnum -> mappings.put(anEnum.getValue(), anEnum));

    }

    public static FqlEquipmentTypeEnum resolve(String businessCode) {
        return mappings.get(businessCode);
    }

}
