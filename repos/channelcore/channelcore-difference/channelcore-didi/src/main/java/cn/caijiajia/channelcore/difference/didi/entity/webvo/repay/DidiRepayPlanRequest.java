package cn.caijiajia.channelcore.difference.didi.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiRepayPlanRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 36525254549886356L;

    @NotBlank(message = "滴滴授信ID不能为空")
    private String applicationId;

}
