package cn.caijiajia.channelcore.components.domain.lend;


import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 业务流上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@Setter
@NoArgsConstructor
public class LendContext {

    @ApiModelProperty("外部用户id")
    @NotBlank(message = "外部用户id不能为空")
    private String openId;

    private String uid;

    @NotBlank(message = "渠道不能为空")
    private String channel;

    @ApiModelProperty("授信申请号")
    private String applyNo;

    private LendApplyInfoBo lendApplyInfoBo;

    private ChannelConfigBo configBo;

    private boolean syncCardInfo = false;

    private boolean syncRate = false;
}
