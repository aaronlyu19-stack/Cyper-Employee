package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 接口灰度场景
 *
 * @author liuchenglong
 * @date 2025-06-27 10:30
 */
@Getter
@AllArgsConstructor
public enum InterfaceMigrateScene {

    /**
     * 标识灰度
     */
    MARK,
    /**
     * 用户灰度
     */
    USER,
    /**
     * 新用户灰度
     */
    NEW_USER,
    /**
     * 随机数灰度
     */
    RANDOM,

}
