package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.Indicator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * @author xun.wang
 * @description BindCardRequest
 * @date 2020/7/17 11:26 上午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
public class DxmChangeHotBankCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -2797986049599560469L;
    @NotBlank(message = "用户id不能为空")
    private String userId;//	合作方用户ID	String	Y

    @NotBlank(message = "卡号不能为空")
    private String bankCard;//卡号-卡号（完整卡号）
   
    @NotBlank(message = "身份证号不能为空")
    private String idNumber;//身份证号

    /**
     * 预借款无uid更换卡
     */
    private Indicator changeHotCardWithoutUid;
}
