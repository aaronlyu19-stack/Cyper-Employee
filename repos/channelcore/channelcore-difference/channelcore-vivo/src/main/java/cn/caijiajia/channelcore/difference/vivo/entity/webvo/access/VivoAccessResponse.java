package cn.caijiajia.channelcore.difference.vivo.entity.webvo.access;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VivoAccessResponse {
    private Integer isAllowed;
    private String reason;
    //是否偏好用户
    private String isPreferredUser;
}
