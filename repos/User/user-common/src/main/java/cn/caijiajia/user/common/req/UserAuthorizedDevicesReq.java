package cn.caijiajia.user.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author j_gong
 * @date 2018/9/25 上午11:17
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAuthorizedDevicesReq {

    @NotBlank
    private String uid;

    private DeviceInfo deviceInfo;

}
