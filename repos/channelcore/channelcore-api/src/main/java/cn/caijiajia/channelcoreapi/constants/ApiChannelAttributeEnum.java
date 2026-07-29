package cn.caijiajia.channelcoreapi.constants;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资产渠道资产属性
 *
 * @author lianting
 * @date 2025/6/13
 */
public enum ApiChannelAttributeEnum {

    /**
     * 资产对接-重
     */
    API,
    /**
     *
     */
    API_HALF,
    /**
     *
     */
    H5,
    ;

    /**
     * 所有API业务类型
     *
     * @return List<String>
     */
    public static List<String> allApiBusinessType() {
        return Arrays.stream(ApiChannelAttributeEnum.values()).map(ApiChannelAttributeEnum::name).collect(Collectors.toList());
    }

    /**
     * 根据名称获取API业务类型
     *
     * @param apiBusinessType 业务类型名称
     * @return API业务类型
     */
    public static ApiChannelAttributeEnum getByName(String apiBusinessType) {
        return Arrays.stream(ApiChannelAttributeEnum.values())
                .filter(apiBusinessTypeEnum -> apiBusinessTypeEnum.name().equals(apiBusinessType))
                .findFirst()
                .orElse(null);
    }



}
