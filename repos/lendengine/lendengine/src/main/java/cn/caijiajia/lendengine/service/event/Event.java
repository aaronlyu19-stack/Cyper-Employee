package cn.caijiajia.lendengine.service.event;

import cn.caijiajia.lendengine.constant.HandleStatus;
import lombok.Data;

import java.util.Date;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/6/5 10:06
 * @Description:
 */
@Data
public class Event {

    private Long id;
    /**
     * 事件编号
     */
    private String eventNo;
    /**
     * 业务序列号，业务唯一
     */
    private String bizSerial;
    /**
     * 事件类型
     */
    private String eventType;
    /**
     * 事件处理数据
     */
    private Map<String, String> eventData;
    /**
     * 下次处理时间
     */
    private Date nextHandleTime;
    /**
     * 处理次数
     */
    private int handledTimes;
    /**
     * 处理完成时间
     */
    private Date finishTime;
    /**
     * 上次处理时间
     */
    private Date lastHandleTime;
    /**
     * 上次处理消息
     */
    private String lastHandleMsg;
    /**
     * 是否处理完成
     */
    private HandleStatus handled;
    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 系统编号
     */
    private String systemNo;

    /**
     * 关联事件编号
     */
    private String relationEventNo;


    public Event(String eventType, Map<String, String> eventData, String bizSerial) {
        this();
        this.bizSerial = bizSerial;
        this.eventData = eventData;
        this.eventType = eventType;
    }


    public Event() {
        setNextHandleTime(new Date());
        setHandledTimes(0);
        setHandled(HandleStatus.INIT);
        setSystemNo("lendengine");
    }
}
