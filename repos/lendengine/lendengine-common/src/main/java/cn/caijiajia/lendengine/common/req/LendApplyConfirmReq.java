package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.bo.Account;
import cn.caijiajia.lendengine.common.bo.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 接口已删除
 *
 * @deprecated 接口已删除
 */
@Deprecated
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendApplyConfirmReq {

    private String uid;
    private Account account;
    private UserInfo user;
    private String bizSerial;
    private Integer lendAmount;
    private String businessType;
    private String couponId;
    private String lendCardId;
    private String repayCardId;
    private String cjjId;
    private String assetBank;
    private String assetProductId;
    private String lendSource;
    private Integer stage;
    private Integer productId;
    private Integer groupId;
    private String lendPurpose;
    private String lendType;
    private Map<String,Object> extField;
    private String accountType;
    private Integer availableLimit;
    private Boolean firstLend;

}
