package cn.caijiajia.channelcore.entity.webvo.defaults;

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
public class SignCodeRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 11212123334222200L;

//    @NotBlank(message = "协议类型不能为空")
    private String protocolType;

}
