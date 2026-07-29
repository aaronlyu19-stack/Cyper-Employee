package cn.caijiajia.channelcoreapi.processor.access;

import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.AccessStrategyOutBO;
import cn.caijiajia.channelcoreapi.processor.IBizContext;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 撞库业务流上下文对象
 *
 * @author 黄士民
 * @date 2024/12/25 10:13
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AccessContext implements IBizContext {
    /**
     * 渠道
     */
    @NotBlank(message = "channel不能为空")
    private String channel;
    /**
     * 撞库流水号
     */
    @NotBlank(message = "撞库流水号不能为空")
    private String channelAccessSerial;
    /**
     * 撞库业务对象
     */
    @Valid
    @JSONField(serialize = false)
    private AccessBO accessBO;

    /**
     * 撞库资产配置
     */
    @JSONField(serialize = false)
    private AccessConfig accessConfig;

    /**
     * 撞库策略
     */
    @JSONField(serialize = false)
    private AccessStrategyOutBO accessStrategyOutBo;
}
