package cn.caijiajia.hbloandeal.bo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayQrCodePwdConfig {

    /** redis里交易密码通知失效时间 */
    private Integer qrCodePwdInvalidTime;

   //交易密码框的展示 需不需要服务端控制

}

