package cn.caijiajia.lendengine.common.preloan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingLendRequestBo {

    private Integer id;


    private String lendToken;


    private String uid;


    private Integer requestedPrincipal;


    private Integer actualPrincipal;


    private String principalDescription;


    private String principalStrategy;


    private Integer stage;


    private String lendCardId;


    private String repayCardId;


    private String businessType;


    private String couponId;


    private String lendType;


    private String assetBank;


    private String assetId;


    private String orderNo;


    private String userStatus;


    private String status;


    private String failReason;


    private Date createdAt;


    private Date updatedAt;


    private String lendCardNo;


    private String repayCardNo;
}