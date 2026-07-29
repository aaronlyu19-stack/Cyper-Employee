package cn.caijiajia.channelcore.components.domain.credit;


import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditContext {

    @ApiModelProperty("外部用户id")
    @NotBlank(message = "外部用户id不能为空")
    private String openId;

    private String uid;

    @NotBlank(message = "渠道不能为空")
    private String channel;

    @ApiModelProperty("授信申请号")
    private String applyNo;

    private CreditApplyInfoBo creditApplyInfoBo;

    private ChannelConfigBo configBo;
}
