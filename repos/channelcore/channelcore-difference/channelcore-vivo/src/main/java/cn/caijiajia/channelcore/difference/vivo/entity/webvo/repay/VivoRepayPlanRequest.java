package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class VivoRepayPlanRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 36525254549886356L;

    @NotBlank(message = "vivo用户id不能为空")
    private String openId;

    @NotBlank(message = "用户授信申请案件编号不能为空")
    private String creditRefNo;

    @NotNull(message = "借据号不能为空")
    private List<String> transRefNoList;

}
