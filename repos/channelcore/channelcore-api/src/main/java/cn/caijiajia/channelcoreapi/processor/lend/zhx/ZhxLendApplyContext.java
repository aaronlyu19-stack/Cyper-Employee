package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.processor.IBizContext;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 担保业务流上下文对象
 *
 * @author wangtaotao
 * @date 2024/12/25 10:13
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ZhxLendApplyContext implements IBizContext {
    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道授信流水号
     */
    private String applySerial;

    /**
     * 内部流水号
     */
    private String innerSerial;


    /**
     * 渠道用户id
     */
    @NotBlank(message = "渠道用户id不能为空")
    private String cuid;


    /**
     * 进件业务对象
     */
    @JSONField(serialize = false)
    private CreditApplyBO creditApplyBO;

    /**
     * 借款提交业务对象
     */
    @JSONField(serialize = false)
    private LendSubmitBO lendSubmitBO;
}
