package cn.caijiajia.channelcoreapi.domain.tracking;

import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingBizCode;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * <pre>
 * 埋点对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/24
 */
@Getter
@Setter
@ToString
public class TrackingBO extends BaseBO {

    /**
     * 渠道，必填
     */
    @NotBlank(message = "channel is required")
    private String channel;
    /**
     * 业务流水
     */
    private String bizSerial;
    /**
     * 业务编码，必填
     */
    @NotNull(message = "bizCode is required")
    private TrackingBizCode bizCode;
    /**
     * 埋点节点，必填
     */
    @NotNull(message = "trackingNode is required")
    private TrackingNode trackingNode;
    /**
     * 事件上报开始时间
     */
    private LocalDateTime eventStartTime;
    /**
     * 事件上报结束时间
     */
    private LocalDateTime eventEndTime;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 身份证md5
     */
    private String idNoMd5;
    /**
     * 手机号md5
     */
    private String mobileMd5;
    /**
     * 撞库\进件\借款\还款状态
     */
    private String status;
    /**
     * 类型
     */
    private String type;
}
