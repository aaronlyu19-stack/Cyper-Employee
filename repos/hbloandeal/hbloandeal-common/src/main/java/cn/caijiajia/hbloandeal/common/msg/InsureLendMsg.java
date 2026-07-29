package cn.caijiajia.hbloandeal.common.msg;

import cn.caijiajia.hbloandeal.common.bo.UserInfo;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsureLendMsg {

    private String assetBank;

    private InsureLendReq insureLendReq;

    private UserInfo userInfo;

    private Integer lendAmount; //借款金额

    private Integer stage;  //借款期数

    private String orderNo;

}
