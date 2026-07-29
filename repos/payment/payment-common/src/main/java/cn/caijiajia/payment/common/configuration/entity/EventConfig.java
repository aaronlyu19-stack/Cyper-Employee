package cn.caijiajia.payment.common.configuration.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * event相关配置
 *
 * @date 2021-09-16 18:12
 */
@Setter
@Getter
public class EventConfig {

    /**
     * event 下次执行时间间隔，单位：秒
     */
    private Integer nextEventHandleTimeInterval;

}
