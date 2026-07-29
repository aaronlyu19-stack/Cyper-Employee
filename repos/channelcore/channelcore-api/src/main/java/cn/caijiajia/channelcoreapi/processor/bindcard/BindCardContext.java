package cn.caijiajia.channelcoreapi.processor.bindcard;

import cn.caijiajia.channelcoreapi.config.BindCardConfig;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.BindCardConfirmBO;
import cn.caijiajia.channelcoreapi.processor.IBizContext;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 绑卡上下文
 *
 * @author 黄士民
 * @date 2025/1/18 15:25
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BindCardContext implements IBizContext {

    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String channelBindCardSerial;

    /**
     * 绑卡业务对象
     */
    @Valid
    private BindCardBO bindCardBO;

    /**
     * 绑卡资产中心配置
     */
    @JSONField(serialize = false)
    private BindCardConfig bindCardConfig;

    /**
     * 绑卡确认业务对象
     */
    private BindCardConfirmBO bindCardConfirmBO;

}
