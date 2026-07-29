package cn.caijiajia.hbloandeal.repay.resp;

import lombok.*;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.resp
 * @date:2020/11/30
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SettleCertificateResp {

    private String status;

    private String message;
}
