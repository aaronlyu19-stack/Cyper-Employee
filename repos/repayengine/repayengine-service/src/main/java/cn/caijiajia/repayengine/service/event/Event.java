package cn.caijiajia.repayengine.service.event;

import cn.caijiajia.repayengine.common.enums.HandleStatus;
import cn.caijiajia.repayengine.util.DateUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

/**
 * @author houjun
 * @date 2018/6/5 10:06
 */
@Getter
@Setter
@SuperBuilder
public class Event {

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
    private HandleStatus handleStatus;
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
        setNextHandleTime(DateUtil.toDate(LocalDateTime.now().plusSeconds(60)));
        setHandledTimes(0);
        setHandleStatus(HandleStatus.INIT);
        setSystemNo("repayengine");
    }
}
