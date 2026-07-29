package cn.caijiajia.channelcore.entity.webvo;

import cn.caijiajia.channelcore.enums.Indicator;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * <pre>
 * 通用扩展参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/5/27
 */
@Getter
@Setter
public class CommonExtendInfo implements Serializable {

    private static final long serialVersionUID = -5458170809309657672L;

    /**
     * 快手用户标识
     */
    private String ksZkUserLevel;
    /**
     * 是否支持简易实名（二要素授信）
     */
    private Boolean ksZkSupportSimpleIdentity;

    /**
     * 业务流返回空
     */
    private Indicator bizFlowReturnNull;
}
