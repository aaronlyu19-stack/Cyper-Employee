package cn.caijiajia.channelcore.entity.webvo.defaults.settlecert;

import cn.caijiajia.channelcore.constants.enums.SettleCertStatusEnum;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author liuchenglong
 * @date 2025-09-03 11:19
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class SettleCertQueryResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 3223164880861428536L;

    /**
     * 结清证明状态（PENDING_ISSUE:待开具|ISSUED:已开具）
     */
    private SettleCertStatusEnum settleCertStatus;

    /**
     * 结清证明上传渠道路径
     */
    private String uploadChannelPath;
}
