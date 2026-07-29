package cn.caijiajia.payment.service.paychannel.yqb.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqbSignUpReq {

    private String uid;
    /**
     * 绑定手机号
     */
    private String mobile;
    /**
     * 真实姓名
     */
    private String userName;
    /**
     * 身份证号码
     */
    private String idNo;
}
