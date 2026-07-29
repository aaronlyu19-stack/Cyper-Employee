package cn.caijiajia.channelcore.difference.fql.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:12
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlCreditSignRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 4674707112363293809L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    @NotBlank(message = "用户ID必填")
    private String openId;


    /**
     * 合作方授信流水号
     * 授信接口返回的合作方授信流水号
     */
    private String creditFlowId;

}
