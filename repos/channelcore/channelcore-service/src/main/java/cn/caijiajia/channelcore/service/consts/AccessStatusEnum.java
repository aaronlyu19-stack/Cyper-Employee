package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author xun.wang
 * @description AccessTypeEnum
 * @date 2020/7/15 11:45 上午
 */
@Getter
@AllArgsConstructor
public enum AccessStatusEnum {
    ACCEPTED    ("通过"),
    REJECT      ("拒绝");

    private final String desc;
}
