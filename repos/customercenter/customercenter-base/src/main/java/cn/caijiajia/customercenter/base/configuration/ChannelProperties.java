package cn.caijiajia.customercenter.base.configuration;

import lombok.Getter;
import lombok.Setter;

/**
 * 渠道属性
 *
 * @author 付晓飞
 * @date 2024/7/1 下午2:04
 */
@Getter
@Setter
public class ChannelProperties {

    /**
     * 是否是主营渠道
     */
    private boolean isSelf = true;

    /**
     * 是否需要数据隔离
     */
    private boolean needIsolation = false;

    /**
     * 映射渠道
     */
    private String targetChannel;
}
