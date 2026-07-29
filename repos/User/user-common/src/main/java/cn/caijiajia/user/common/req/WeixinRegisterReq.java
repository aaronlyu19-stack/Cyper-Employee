package cn.caijiajia.user.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author luzhenyu
 * @date 2020/02/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeixinRegisterReq {
    @NotBlank
    private String mobile;
    @NotBlank
    private String openId;
    @NotBlank
    private String unionId;
    private String nickname;
    private String avatar;

    private DeviceInfo deviceInfo;

    private TraceBo traceBo;
}
