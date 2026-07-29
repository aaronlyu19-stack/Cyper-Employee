package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Data;

/**
 * 授信字段处理
 *
 * @author wuxiaoxing
 * @date 2023/5/29 14:08
 */
@Data
public class CreditFieldHandleVo {
    private String channel;
    private String serial;
    private String outerApplyNo;
    private String innerApplyNo;
}
