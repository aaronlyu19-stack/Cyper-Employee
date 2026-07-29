package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
public class VivoRepayTrialValidateRequest {
    private static final long serialVersionUID = 2512562098536794721L;

    @NotBlank(message = "用户ID必填")
    private String openId;
    @NotNull(message = "借据信息不能为空")
    private Map<String, Integer> transInfo;
    @NotBlank(message = "还款试算场景不能为空")
    private String repayScene;

}
