package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendConfirmInfo {

    private String bizSerial;   //包含loanLifeToken

    private String lendCardId;

    private String assetBank;

    private String assetProductId;

    private Integer lendAmount;

    private Integer stage;

    private String lendAccountType;

    private String repayCardId;

    private String couponId;

    private Boolean skipVcode;

    private String lendPurpose;

    private String bizTypeTag;

    private Map<String,Object> extField;  //"strategy":"ALL_FINISH_ANYONE_SUCCESS"    , "seqNo;":1 or 2

    private String uid;

    private String bizType;

    private String lendSource;

    private String orderType;

    private boolean isFocusFlow;

    private String merchantNo;

    /**
     * 是否新借款流程
     */
    private boolean newRouteFlag;

    /**
     * 适用apr息费调整的用户，传入product
     */
    private String product;

    private String productCd;

}
