package cn.caijiajia.channelcoreapi.api.handler.bean.settlecert;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 结清证明查询响应
 *
 * @author liuchenglong
 * @date 2025-09-01 11:31
 */
@Getter
@Setter
@Accessors(chain = true)
public class SettleCertQueryResp extends BaseResp {
    private static final long serialVersionUID = -5593127998049874056L;

    /**
     * 结清证明状态（PENDING_ISSUE:待开具|ISSUED:已开具）
     */
    private SettleCertStatusEnum settleCertStatus;

    /**
     * 结清证明上传渠道路径
     */
    private String uploadChannelPath;
}
