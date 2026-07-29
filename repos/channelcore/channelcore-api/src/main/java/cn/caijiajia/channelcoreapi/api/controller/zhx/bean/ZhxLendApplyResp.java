package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 担保提审请求参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:34
 */
@Getter
@Setter
@Accessors(chain = true)
public class ZhxLendApplyResp extends BaseResp {

    private static final long serialVersionUID = -3335141465732190705L;


    /**
     * 提审流水号
     */
    private String applySerial;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 授信状态
     */
    private ZhxCreditStatus creditStatus;

    /**
     * 放款状态
     */
    private ZhxLendStatus lendStatus;

    /**
     * 中禾信uid
     */
    private String uid;
}
