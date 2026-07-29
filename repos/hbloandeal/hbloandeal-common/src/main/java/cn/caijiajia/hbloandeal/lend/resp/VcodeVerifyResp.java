package cn.caijiajia.hbloandeal.lend.resp;

import lombok.*;

/**
 * 动码验证
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VcodeVerifyResp {

    /**
     * 是否需要验证动码
     */
    private Boolean needVerifyCode;
}
