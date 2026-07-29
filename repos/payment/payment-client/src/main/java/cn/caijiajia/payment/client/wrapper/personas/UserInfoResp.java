package cn.caijiajia.payment.client.wrapper.personas;

import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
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
public class UserInfoResp {

    private String uid;

    /**
     * 身份证号
     */
    private String identificationNo;

    /**
     * 用户姓名
     */
    private String name;

    public static UserInfoResp convertUserApplyInfoResp2This(UserApplyInfoResp userApplyInfoResp) {
        return UserInfoResp.builder()
                .uid(userApplyInfoResp.getUid())
                .identificationNo(userApplyInfoResp.getIdentificationNo())
                .name(userApplyInfoResp.getName())
                .build();
    }

}
