package cn.caijiajia.lendengine.common.req;

import lombok.*;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreLendConfirmReq extends LendBaseReq {

    private String token;

    private String bizSerial;

    private String assetBank;

    private String assetProductId;

    private String lendCardId;

    private Integer lendAmount;

    private Integer stage;

    private Map<String,String> lendPurpose;

    private String repayCardId;

    private String bizTypeTag;

    private String lendAccountType;

    private Map<String,Object> extField;

    /**
     * 是否新借款流程
     */
    private boolean newRouteFlag;

    /**
     * 商户号
     */
    private String merchantNo;

    /**
     * 优惠券
     */
    private String couponId;

    /**
     * 适用apr息费调整的用户，传入product
     */
    private String product;

    private String productCd;
}
