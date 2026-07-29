package cn.caijiajia.payment.common.enums;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

/**
 * 同步数据处理器枚举
 *
 * @author caijiajia
 * @date 2020/05/07
 */
@Getter
@AllArgsConstructor
public enum SyncDataProcessorEnum {

    CONTRACT_INFO("协议信息同步");

    /**
     * 描述
     */
    private final String desc;

}
