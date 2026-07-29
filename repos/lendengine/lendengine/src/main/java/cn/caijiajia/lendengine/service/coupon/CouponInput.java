package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.lendengine.bo.StagePlanDom;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import lombok.Data;

import java.util.List;

@Data
public class CouponInput {

    private BizTypeCode bizType;
    private String uid;
    private Integer lendAmount;
    private Integer stage;
    private String assetBank;
    private String assetProductId;
    private List<StagePlanDom> stagePlans;
}
