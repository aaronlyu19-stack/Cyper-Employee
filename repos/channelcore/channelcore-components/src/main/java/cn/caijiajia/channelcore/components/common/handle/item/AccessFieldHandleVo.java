package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

/**
 * 撞库字段处理VO
 *
 * @author wuxiaoxing
 * @date 2023/5/4 17:08
 */
@Getter
@Setter
public class AccessFieldHandleVo {
    private String result;
    private String reasonCode;
    private String reasonMsg;
    private String splitString;
    private int splitIndex;
}
