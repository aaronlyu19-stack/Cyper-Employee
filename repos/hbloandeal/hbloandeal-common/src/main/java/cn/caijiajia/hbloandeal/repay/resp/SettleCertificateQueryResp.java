package cn.caijiajia.hbloandeal.repay.resp;

import lombok.*;

import java.util.List;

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
public class SettleCertificateQueryResp {
    private List<String> settleReason;
    private String email;
}
