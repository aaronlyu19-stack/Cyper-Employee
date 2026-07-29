package cn.caijiajia.payment.domain.dto.manage;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayChannelInfo {

    private Long id;
    /**
     * 支付渠道
     */
    @NotNull(message = "payChannel 不能为空")
    private PayChannelEnum payChannel;
    /**
     * 支付渠道名称
     */
    @NotBlank(message = "payChannelName 不能为空")
    private String payChannelName;
    /**
     * 支付渠道公共参数
     */
    @Valid
    @NotNull(message = "commonArgs 不能为空")
    private Map<String, PayChannelField> commonArgs;
    /**
     * 支付渠道定制化参数，一般由商户号关联配置提供
     */
    @Valid
    @NotNull(message = "customizedArgs 不能为空")
    private Map<String, PayChannelField> customizedArgs;
    /**
     * 创建者
     */
    @NotBlank(message = "createdBy 不能为空")
    private String createdBy;
    /**
     * 更新者
     */
    @NotBlank(message = "updatedBy 不能为空")
    private String updatedBy;

    private String customizedArgument;

    private Boolean enabled;

    private String commonArgument;
    private String extend;
    private Integer edition;
    private String channelBizType;

    private Date createdAt;

    private Date updatedAt;
}
