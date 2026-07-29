package cn.caijiajia.hbloandeal.service.lend.trialscheme;

import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.Coupon;
import cn.caijiajia.hbloandeal.bo.SpreadsheetResultBo;
import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.common.enums.CouponTypeEnum;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LendSence;
import cn.caijiajia.hbloandeal.delegator.CouponFeignClient;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.req.TrialSchemeReq;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.util.LendEngineUtils;
import cn.caijiajia.hbloandeal.util.LendTypeUtil;
import cn.caijiajia.lendengine.common.req.GetLendResultReq;
import cn.caijiajia.lendengine.common.req.LendGetCouponListReq;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.lendengine.common.resp.LendGetCouponListResp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.FluentIterable;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName TrialCouponService
 * @Description 优惠券
 * @Author wangzhenbin
 * @Date 2019/3/19 3:57 PM
 * @Version 1.0
 **/
@Service
public class CouponService {

    @Autowired
    private LendEngineUtils lendEngineUtils;

    @Autowired
    private Configs configs;

    @Autowired
    private CouponFeignClient couponFeignClient;

    @Autowired
    private CommonService commonService;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;


    /**
     * 构建借款试算resp：优惠券列表
     *
     * @return
     */
    public List<CouponBo> getCouponList(TrialSchemeReq.TrialInfoBo trialReq) {
        LendGetCouponListReq req = new LendGetCouponListReq();

        req.setBizType(trialReq.getBusinessType());
        req.setUid(trialReq.getUid());
        req.setLendSource(LendSence.APP.name());
        req.setAssetBank(trialReq.getBanks());
        req.setAssetProductId(trialReq.getAssetIds());
        req.setStage(trialReq.getStage());
        req.setLendAmount(trialReq.getLendAmount());

//        LendGetCouponListResp resp = leCouponRpc.getCouponList(req);
        LendGetCouponListResp resp = lendEngineFeignClient.getCouponList(req);
        List<SpreadsheetResultBo.CouponInfo> couponInfoList = lendEngineUtils.buildCouponBo(resp.getCouponBoList());

        if( ! AppVersionConfig.supported(AppVersionEnum.COUPONS_SHOW_LIST, configs)){
            return couponInfoList.stream().map(input -> CouponBo.builder()
                    .effectiveTimeslot(input.getEffectiveTimeslot())
                    .couponId(input.getCouponId())
                    .type(input.getType())
                    .desp(input.getDesp())
                    .effective(input.isEffective())
                    .name(input.getName())
                    .valueStr(input.getValueStr())
                    .status(input.getStatus())
                    .selected(false)
                    .build()).collect(Collectors.toList());
        }

        List<CouponBo> listCouponBo = new ArrayList<CouponBo>();
        for (SpreadsheetResultBo.CouponInfo couponInfo: couponInfoList){
            CouponBo build = CouponBo.builder()
                    .effectiveTimeslot(couponInfo.getEffectiveTimeslot())
                    .couponId(couponInfo.getCouponId())
                    .subTitle(couponInfo.getSubTitle())
                    .type(couponInfo.getType())
                    .desp(couponInfo.getDesp())
                    .effective(couponInfo.isEffective())
                    .name(couponInfo.getName())
                    .valueStr(JSON.parseObject(couponInfo.getMainTitle()).getString("content"))
                    .status(couponInfo.getStatus())
                    .selected(false)
                    .build();
            listCouponBo.add(build);
        }
        return listCouponBo;

    }

    /**
     * 取有效的优惠券Id
     * 并设置选中优惠券
     *
     * @param trialReq
     * @param couponBoList
     * @return
     */
    public String getCouponId(TrialSchemeReq.TrialInfoBo trialReq, List<CouponBo> couponBoList) {
        if (trialReq.hasCouponId()) {
            boolean couponIsEffective = FluentIterable.from(couponBoList)
                    .firstMatch(input -> {
                        boolean findEffectiveCouponByCouponId = trialReq.getCouponId().equals(input.getCouponId()) && input.isEffective();
                        if (findEffectiveCouponByCouponId) {
                            input.setSelected(true);
                        }
                        return findEffectiveCouponByCouponId;
                    }).isPresent();
            if (couponIsEffective) {
                return trialReq.getCouponId();
            }
        }
        if (CollectionUtils.isNotEmpty(couponBoList.stream().filter(CouponBo::isEffective).collect(Collectors.toList()))) {
            return couponBoList.stream().filter(CouponBo::isEffective).collect(Collectors.toList()).get(0).getCouponId();
        }
        return null;
    }

    /**
     * 展示优惠信息
     *
     * @param couponType
     * @param totalPreferential
     * @return
     */
    public boolean showSaleInfo(String couponType, Integer totalPreferential) {
        return !CouponTypeEnum.LEND_CASH_REWARD.name().equals(couponType) && totalPreferential > 0 && AppVersionConfig.supported(AppVersionEnum.RICH_TEXT, configs);
    }


    /**
     * 根据couponId取优惠券
     *
     * @param couponId
     * @return
     */
    public Coupon getCouponByCouponId(String couponId) {
        Coupon coupon = new Coupon();
        coupon.setCouponTypeEnum(CouponTypeEnum.NONE);
        coupon.setCouponId(couponId);
        if (StringUtils.isNotEmpty(couponId) && !"0".equals(couponId)) {
            JSONObject jsonObj = couponFeignClient.getCoupon(couponId);
            if (jsonObj != null) {
                coupon.setUseConditions(jsonObj.getString("useConditions"));
                if (jsonObj.containsKey("type") && StringUtils.isNotBlank(jsonObj.getString("type"))) {
                    coupon.setCouponTypeEnum(CouponTypeEnum.valueOf(jsonObj.getString("type")));
                }
                coupon.setValue(jsonObj.getIntValue("value"));
            }
        }
        return coupon;
    }


    public Map<String, Object> getCouponInfoByOrderNo(String orderNo) {
        if (StringUtils.isEmpty(orderNo)) {
            return null;
        }
        GetLendResultResp lendResult = lendEngineFeignClient.getLendResult(GetLendResultReq.builder().orderNo(orderNo).build());
        Map<String, Object> couponMap = null;
        if (null != lendResult && StringUtils.isNotBlank(lendResult.getCouponId())) {
            couponMap = couponFeignClient.getCoupon(lendResult.getCouponId());
        }
        return couponMap;
    }
}
