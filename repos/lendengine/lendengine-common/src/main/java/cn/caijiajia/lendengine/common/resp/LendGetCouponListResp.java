package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.CouponBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2018/8/12
 * @description
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendGetCouponListResp extends LendengineBaseResp {
    List<CouponBo> couponBoList;
}
