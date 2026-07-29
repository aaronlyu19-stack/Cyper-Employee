package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/6/13 16:55
 */
@Getter
@AllArgsConstructor
public enum DxmLendStatus {
    INIT(0,"未打款"),
    LENDING(1,"打款中"),
    SUCCESS(2,"打款成功"),
    FAIL(3,"打款失败"),
    CANCEL(4,"打款撤销"),
    ;

    private Integer code;
    private String msg;
}
