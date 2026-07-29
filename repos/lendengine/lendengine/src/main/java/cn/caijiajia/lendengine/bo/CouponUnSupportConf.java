package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 不支持优惠券配置
 *
 * @author wangtingting
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CouponUnSupportConf {

    /**
     * 放款资方
     */
    private List<String> unSupportBanks;

    /**
     * 提示信息
     */
    private String message;

    private Map<String, List<String>> bankSupportCoupon;

    /**
     * 判断资方是否不支持优惠券
     */
    public boolean isUnSupportCoupon(String assetBank) {
        return unSupportBanks != null && unSupportBanks.contains(assetBank);
    }

    /**
     * 如果未配置资方，则该资方支持任意类型优惠券(方便灰度)
     * 如果配置资方的优惠券，则该资方只支持配置的优惠券
     *
     * @param assetBank
     * @param couponType
     * @return
     */
    public boolean supportCoupon(String assetBank, String couponType) {
        if (bankSupportCoupon == null || !bankSupportCoupon.containsKey(assetBank)) {
            return true;
        }

        Boolean support = Optional.ofNullable(bankSupportCoupon).map(s -> s.get(assetBank))
                .map(s -> s.stream().anyMatch(l -> l.equals(couponType))).orElse(false);
        return support;
    }

}
