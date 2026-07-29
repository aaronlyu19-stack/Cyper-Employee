package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 优惠券不支持配置
 *
 * @author 黄昊
 * @date 2024/6/18 3:36 PM
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CouponUnSupportConf {



    /**
     * 放款资方
     * */
    private List<String> unSupportBanks;

    /**
     * 提示信息
     * */
    private String message;

    private Map<String,List<String>> bankSupportCoupon;

    /**
     * 判断资方是否不支持优惠券
     * @param assetBank 资方
     * @return true: 资方不支持优惠券 | false: 资方支持优惠券
     * */
    public boolean isUnSupportCoupon(String assetBank){
        return unSupportBanks != null && unSupportBanks.contains(assetBank);
    }

    /**
     * 如果未配置资方，则该资方支持任意类型优惠券(方便灰度)
     * 如果配置资方的优惠券，则该资方只支持配置的优惠券
     * @param assetBank     资方
     * @param couponType    优惠券类型
     * @return  true: 资方支持该优惠券 | false: 资方不支持该优惠券
     */
    public Boolean supportCoupon(String assetBank, String couponType) {
        if (bankSupportCoupon == null || !bankSupportCoupon.containsKey(assetBank)) {
            return true;
        }

        return Optional.of(bankSupportCoupon).map(s -> s.get(assetBank))
                .map(s -> s.stream().anyMatch(l -> l.equals(couponType))).orElse(false);
    }


}
