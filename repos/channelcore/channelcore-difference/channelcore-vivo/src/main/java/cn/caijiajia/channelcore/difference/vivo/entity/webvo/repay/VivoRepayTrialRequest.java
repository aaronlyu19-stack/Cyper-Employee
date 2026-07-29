package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class VivoRepayTrialRequest {
    private static final long serialVersionUID = 2512562098536794721L;

    @NotNull(message = "借据号不能为空")
    private List<String> transRefNoList;

    @NotBlank(message = "还款场景不能为空")
    private String repayScene;

}
