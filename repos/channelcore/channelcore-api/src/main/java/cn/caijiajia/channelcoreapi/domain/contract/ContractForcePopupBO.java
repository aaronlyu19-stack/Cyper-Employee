package cn.caijiajia.channelcoreapi.domain.contract;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 协议强弹映射
 *
 * @author 黄士民
 * @date 2025/2/28 10:15
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContractForcePopupBO {

    /**
     * 是否强弹
     */
    private Indicator forcePopup;

    /**
     * 强弹时间（单位：秒）
     */
    private Integer popupTime;
}
