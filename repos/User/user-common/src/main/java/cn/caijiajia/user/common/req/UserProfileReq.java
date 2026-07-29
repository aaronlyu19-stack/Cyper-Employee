package cn.caijiajia.user.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author luzhenyu
 * @date 2020/02/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileReq {
    private String nickname;
    private String signature;
    private String avatar;
    private String uid;
}
