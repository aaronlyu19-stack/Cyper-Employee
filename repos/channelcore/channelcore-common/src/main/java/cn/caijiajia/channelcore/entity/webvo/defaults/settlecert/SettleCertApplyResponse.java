package cn.caijiajia.channelcore.entity.webvo.defaults.settlecert;

import cn.caijiajia.channelcore.constants.enums.SettleCertStatusEnum;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 结清证明申请响应对象
 *
 * @author liuchenglong
 * @date 2025-09-02 17:05
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SettleCertApplyResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -4251405222865442575L;
    /**
     * 结清证明状态（ISSUING:开具中|ISSUED:已开具）
     */
    private SettleCertStatusEnum settleCertStatus;
}
