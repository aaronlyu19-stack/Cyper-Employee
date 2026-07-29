package cn.caijiajia.channelcoreapi.api.handler.bean.settlecert;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 结清证明申请响应
 *
 * @author liuchenglong
 * @date 2025-09-01 11:29
 */
@Getter
@Setter
@Accessors(chain = true)
public class SettleCertApplyResp extends BaseResp {
    private static final long serialVersionUID = -4883764757681557794L;

    /**
     * 结清证明状态（ISSUING:开具中|ISSUED:已开具）
     */
    private SettleCertStatusEnum settleCertStatus;

}
