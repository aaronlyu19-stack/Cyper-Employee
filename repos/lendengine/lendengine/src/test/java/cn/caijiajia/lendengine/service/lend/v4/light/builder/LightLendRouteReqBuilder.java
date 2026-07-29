package cn.caijiajia.lendengine.service.lend.v4.light.builder;

import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.util.IDUtils;

/**
 * @Description TODO
 * @Author houjun
 * @Date 2022/4/10 14:00
 */
public class LightLendRouteReqBuilder {
    public final static String DEFAULT_UID = "408348e7-b5b1-479c-b7b5-bbaf5b847e6d";

    public static LightLendRouteReq defaultBuilder() {
        LightLendRouteReq req = new LightLendRouteReq();
        req.setBizSerial(IDUtils.genId());
        req.setAssetType(AssetTypeEnum.LIGHT.name());
//        req.setLendType(LendTypeCode.LOAN.name());
        req.setUid(DEFAULT_UID);
        req.setBizType(BizTypeCode.CASH.name());
        req.setLendSource(LendSourceCode.APP.name());
        req.setAllowPreLoan(1);

//       req.setAccountType(null);
//       req.setLendAmount(bo.getLendAmount());
//       req.setStage(bo.getStage());
//       req.setRepayType(bo.getRepayType());
//       req.setBank(bo.getBank());
//       req.setAssetId(bo.getAssetId());
//       req.setCouponId(bo.getCouponId());
//       req.setExcludeBanks(bo.getExcludeBanks());
//       req.setLendRouteWay(bo.getLendRouteWay());
//       req.setActualAnnualFeeRate(bo.getActualAnnualFeeRate());
//       req.setBizTypeTag(bo.getBizTypeTag());
//       req.setProductCd(bo.getProductCd());
        return req;
    }
}
