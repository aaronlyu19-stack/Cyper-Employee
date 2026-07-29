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
public class ContractMergeBO {

    /**
     * 合并后协议模版code
     */
    private String templateCode;

    /**
     * 合并后协议模版名称
     */
    private String title;

}
