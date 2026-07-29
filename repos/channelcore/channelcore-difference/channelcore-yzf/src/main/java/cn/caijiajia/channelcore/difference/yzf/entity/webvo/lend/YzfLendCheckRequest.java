package cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend;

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
public class YzfLendCheckRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 13579086420L;
    @NotBlank(message = "合作方用户ID必填")
    private String userId;
}
