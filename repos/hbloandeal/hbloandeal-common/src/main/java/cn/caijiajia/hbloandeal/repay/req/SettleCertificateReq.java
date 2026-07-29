package cn.caijiajia.hbloandeal.repay.req;

import lombok.*;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.req
 * @date:2020/11/30
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SettleCertificateReq {

    private String orderNo;

    private String email;
}
