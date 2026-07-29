package cn.caijiajia.lendengine.lendcommonservice.service.configcommon.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author handian
 * @Date 2022/8/22 10:06
 * @Description:
 */
@AllArgsConstructor
public enum HoldActionTypeEnum {

    HOLD("hold账"),
    POLLING("重建"),
    FUSE("熔断"),

    ;

    @Getter
    private String caption;

    public static boolean isThisEnum(String val) {
        return Objects.nonNull(Arrays.stream(HoldActionTypeEnum.values())
                .filter(holdActionTypeEnum -> holdActionTypeEnum.name().equals(val))
                .findAny()
                .orElse(null));
    }

}
