package cn.caijiajia.channelcoreapi.processor.credit;

import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.processor.IBizContext;
import cn.caijiajia.channelcoreapi.processor.access.AccessContext;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * 进件业务流上下文对象
 *
 * @author wangtaotao
 * @date 2024/12/25 10:13
 */
@Getter
@Setter
@ToString
public class CreditApplyContext extends AccessContext implements IBizContext {

    /**
     * 渠道授信流水号
     */
    @NotBlank(message = "渠道授信流水号不能为空")
    private String applySerial;
    /**
     * 进件业务对象
     */
    @Valid
    @NotNull(message = "进件业务对象不能为空")
    @JSONField(serialize = false)
    private CreditApplyBO creditApplyBO;
    /**
     * 撞库资产配置
     */
    @JSONField(serialize = false)
    private CreditConfig creditConfig;
    /**
     * 进件提交信息
     */
    @JSONField(serialize = false)
    private CreditApplySubmitBO creditApplySubmitBO;
}
