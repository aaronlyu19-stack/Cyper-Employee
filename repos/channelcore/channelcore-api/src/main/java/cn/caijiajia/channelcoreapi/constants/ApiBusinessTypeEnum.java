package cn.caijiajia.channelcoreapi.constants;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资产渠道业务类型
 *
 * @author wangtaotao
 * @date 2025/1/16
 */
public enum ApiBusinessTypeEnum {

    /**
     * 资产对接-重
     */
    API_ASSET,
    /**
     * 资产对接-轻
     */
    API_LIGHT,
    ;

    /**
     * 所有API业务类型
     *
     * @return List<String>
     */
    public static List<String> allApiBusinessType() {
        return Arrays.stream(ApiBusinessTypeEnum.values()).map(ApiBusinessTypeEnum::name).collect(Collectors.toList());
    }

    /**
     * 根据名称获取API业务类型
     *
     * @param apiBusinessType 业务类型名称
     * @return API业务类型
     */
    public static ApiBusinessTypeEnum getByName(String apiBusinessType) {
        return Arrays.stream(ApiBusinessTypeEnum.values())
                .filter(apiBusinessTypeEnum -> apiBusinessTypeEnum.name().equals(apiBusinessType))
                .findFirst()
                .orElse(null);
    }

    /**
     * 是否是资产对接业务类型
     *
     * @param apiBusinessType 业务类型名称
     * @return boolean
     */
    public static boolean isApiAsset(String apiBusinessType) {
        return StringUtils.isNotBlank(apiBusinessType)
                && (apiBusinessType.startsWith(API_ASSET.name()) || apiBusinessType.startsWith(API_LIGHT.name()));
    }

}
