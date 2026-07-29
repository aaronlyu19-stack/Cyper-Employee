package cn.caijiajia.channelcoreapi.domain.settlecert;

import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 结清证明申请结果对象
 *
 * @author liuchenglong
 * @date 2025-09-01 16:17
 */
@Getter
@Setter
@Accessors(chain = true)
public class SettleCertResultBO extends BaseBO {

    /**
     * 申请流水号
     */
    private String applySerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 结清证明状态（PENDING_ISSUE:待开具|ISSUED:已开具）
     */
    private SettleCertStatusEnum settleCertStatus;

    /**
     * 结清证明上传渠道路径
     */
    private String uploadChannelPath;


}
