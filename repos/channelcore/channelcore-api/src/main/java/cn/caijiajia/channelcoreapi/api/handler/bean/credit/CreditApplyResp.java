package cn.caijiajia.channelcoreapi.api.handler.bean.credit;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 进件申请响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditApplyResp extends BaseResp {

    private static final long serialVersionUID = -8993807006492705063L;
    /**
     * 渠道授信流水号
     */
    private String applySerial;
    /**
     * 内部流水号
     */
    private String lawId;
    /**
     * 授信状态
     */
    private String creditStatus;

}
