package cn.caijiajia.payment.service.paychannel.yqb.bo.resp;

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
public class YqbSignUpResp {
    /**
     * 响应编码
     */
    private String respCode;
    /**
     * 响应描述
     */
    private String respMsg;
    /**
     * 平安付会员号
     */
    private String yqbCustomerId;
}
