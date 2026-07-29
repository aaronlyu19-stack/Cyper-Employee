package cn.caijiajia.channelcoreapi.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * le 借款路由响应枚举
 *
 * @author liuchenglong
 * @date 2025-02-25 16:57
 */
@Getter
@AllArgsConstructor
public enum LeLendRouteResponseEnum {

    SUCCESS(200, "成功"),
    ADMISSION_RESULT_EMPTY(21000, "资方准入过滤结果为空"),
    NO_ROUTE_RESULT(22000, "准入有资方排序没路出资方"),
    ;
    private final int code;
    private final String message;
}
