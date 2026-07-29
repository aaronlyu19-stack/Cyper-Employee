package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.processor.IBizContext;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * 借款提交上下文
 *
 * @author liuchenglong
 * @date 2025-02-17 14:23
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LendSubmitContext implements IBizContext {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 内部放款流水号
     */
    private String lendSerial;

    /**
     * 借款提交业务对象
     */
    @JSONField(serialize = false)
    private LendSubmitBO lendSubmitBO;

    /**
     * 渠道借款配置
     */
    @JSONField(serialize = false)
    private LendConfig lendConfig;
}
