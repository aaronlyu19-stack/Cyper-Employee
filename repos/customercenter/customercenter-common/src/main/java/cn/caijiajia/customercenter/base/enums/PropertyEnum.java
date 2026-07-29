package cn.caijiajia.customercenter.base.enums;

import cn.caijiajia.customercenter.base.resp.customer.property.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户资产枚举类
 *
 * @author 黄士民
 * @date 2024/5/21 16:10
 */
@Getter
@AllArgsConstructor
public enum PropertyEnum {

    /**
     * 名下公司
     */
    COMPANY(1, "名下公司", CustomerCompanyDto.class),
    HOUSE(2,"名下房产", CustomerHouseDto.class),
    HOUSING_FUND(3,"公积金", CustomerHousingFoundDto.class),
    INSURANCE(4,"保险", CustomerInsuranceDto.class),
    VEHICLE(5,"车辆", CustomerVehicleDto.class),

    ;

    private int sort;

    private String desc;



    private Class clazz;

    /**
     * 资产类型枚举
     */
    private static final Map<String, PropertyEnum> PROPERTY_TYPE_MAP = new HashMap<>();

    static {
        for (PropertyEnum type : PropertyEnum.values()) {
            PROPERTY_TYPE_MAP.put(type.name(), type);
        }
    }

    /**
     * 转换资产类型
     *
     * @param property
     * @return
     */
    public static PropertyEnum covertPropertyType(String property) {
        return PROPERTY_TYPE_MAP.get(property);
    }

    /**
     * 校验资产类型是否存在
     *
     * @param property
     * @return
     */
    public static boolean checkIsExist(String property) {
        return StringUtils.isNotBlank(property) && PROPERTY_TYPE_MAP.containsKey(property);
    }
}
