package cn.caijiajia.fundcore.bo.obtaindata;

import lombok.*;

/**
 * Created by huangshimin on 2019-09-30.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ObtainTokenBo {

    private String bank;
    private String partnerId;
    private String partnerPass;
    private String bizKey;
    private Integer timeOut;

}
