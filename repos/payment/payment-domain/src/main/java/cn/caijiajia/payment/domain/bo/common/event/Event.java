package cn.caijiajia.payment.domain.bo.common.event;

import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.time.DateUtils;

import java.util.Date;
import java.util.Map;

/**
 * @date 2021-09-15 17:20
 */
@Getter
@Setter
@SuperBuilder
public class Event {

    private static final String SYSTEM_NO = "payment";

    private Long id;
    /**
     * 事件编号
     */
    private String eventNo;
    /**
     * 业务序列号，业务唯一, 用于event防重
     */
    private String bizSerial;
    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 处理类型
     */
    private String handleType;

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
    private EventHandleStatusEnum eventHandleStatus;
    /**
     * 创建时间
     */
    private Date createAt;

    /**
     * 系统编号
     */
    private String systemNo;

    /**
     * 关联事件编号
     */
    private String relationEventNo;

    /**
     * 关联业务序号，用于关联业务，目前设为RepayApplyNo
     */
    private String relationBizNo;


    public Event(String eventType, Map<String, String> eventData, String bizSerial, String relationBizNo) {
        this();
        this.eventType = eventType;
        this.eventData = eventData;
        this.bizSerial = bizSerial;
        this.relationBizNo = relationBizNo;
    }


    public Event() {
        setNextHandleTime(DateUtils.addSeconds(new Date(), 60));
        setHandledTimes(0);
        setEventHandleStatus(EventHandleStatusEnum.INIT);
        setSystemNo(SYSTEM_NO);
    }
}