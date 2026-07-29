package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author wuxiaoxing
 * @date 2023/8/2 16:59
 */
@Getter
@AllArgsConstructor
public enum DxmSmsType {
    BIND_CARD(1,"绑卡"),
    LEND(2,"用信"),
    REPAY(3,"还款"),
    ;

    private Integer code;
    private String desc;

    public static DxmSmsType valueFrom(Integer code) {
        return Arrays.stream(DxmSmsType.values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

}
