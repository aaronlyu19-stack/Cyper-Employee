package cn.caijiajia.payment.client.wrapper.personas;

import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoReq {

    private String uid;

    public static UserApplyInfoReq convert2UserApplyInfoReq(UserInfoReq userInfoReq) {
        return UserApplyInfoReq.builder()
                .uid(userInfoReq.getUid())
                .build();
    }

}
