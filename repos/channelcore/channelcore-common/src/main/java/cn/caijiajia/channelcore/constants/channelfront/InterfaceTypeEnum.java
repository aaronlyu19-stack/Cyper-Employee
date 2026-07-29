package cn.caijiajia.channelcore.constants.channelfront;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/4/17 18:05
 */
@Getter
@AllArgsConstructor
public enum InterfaceTypeEnum {
    HTTP_IN("请求"),
    HTTP_OUT("回调");

    private final String desc;
}
