package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeCardReq extends LendBaseReq{

    private String lendCardId;  //借款卡id

    private String repayCardId;     //还款卡id

    private String token;

    private Integer lendAmount;     //借款金额

    private Integer stage;      //分期

    private String couponId;       //优惠券id

}
