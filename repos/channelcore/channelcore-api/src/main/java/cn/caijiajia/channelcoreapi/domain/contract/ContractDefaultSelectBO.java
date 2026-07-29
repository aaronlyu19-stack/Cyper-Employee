package cn.caijiajia.channelcoreapi.domain.contract;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 协议默认勾选映射
 *
 * @author 黄士民
 * @date 2025/2/28 10:10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContractDefaultSelectBO {

    /**
     * 是否默认勾选
     */
    private Indicator defaultSelect;

    /**
     * 是否显示勾选框
     */
    private Indicator showSelect;

}
