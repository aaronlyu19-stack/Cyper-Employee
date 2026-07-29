package cn.caijiajia.channelcore.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 新的响应结果
 * <p>
 *    注意：code 按 ResponseEnum定义
 * </p>
 * @author shaowei.duan
 * @date 2025/7/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BaseChannelcoreapiResp {

    /**
     * 异常码
     */
    private int code;

    /**
     * 异常信息
     */
    private String msg;
}
