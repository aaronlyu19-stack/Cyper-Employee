package cn.caijiajia.repayengine.common.msg;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 神策消息
 * @author zhangxin
 * @date 2019-04-02 16:43
 */
@Data
@AllArgsConstructor
public class MonitorMsg {

    /**
     * 消息类型
     */
    private String msgType;

    /**
     * 消息内容
     */
    private Object msgContent;

}
