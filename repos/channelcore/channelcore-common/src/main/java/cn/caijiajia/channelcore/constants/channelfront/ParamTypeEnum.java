package cn.caijiajia.channelcore.constants.channelfront;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/4/17 17:10
 */
@Getter
@AllArgsConstructor
public enum ParamTypeEnum {
    REQUEST("请求参数"),
    RESPONSE("响应参数"),
    FILE("文件");

    private final String desc;
}
