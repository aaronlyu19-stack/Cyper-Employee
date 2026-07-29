package cn.caijiajia.channelcoreapi.processor.account;

import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.processor.IBizContext;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 账户调整业务流上下文对象
 *
 * @author wangtaotao
 * @date 2024/12/25 10:13
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AccountAdjustContext implements IBizContext {
    /**
     * 渠道
     */
    @NotBlank(message = "channel不能为空")
    private String channel;
    /**
     * 账户调整流水号
     */
    @NotBlank(message = "账户调整流水号不能为空")
    private String accountAdjustSerial;
    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String uid;
    /**
     * 账户调整类型
     */
    @NotBlank(message = "账户调整类型不能为空")
    private RiskAccountOperationEnum operation;
    /**
     * 账户调整业务对象
     */
    @Valid
    @JSONField(serialize = false)
    private AccountAdjustBO accountAdjustBO;

}
