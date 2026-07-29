package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.lend.v2.common.CouponDto;
import cn.caijiajia.lendengine.common.resp.LendGetCouponListResp;
import lombok.*;

import java.util.List;

/**
 * @author 郭永康
 * @date 2021-06-21
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponBuildInfo {

    private CouponDto couponDto;

    private List<CouponInfoVo> couponInfoVos;

    private LendGetCouponListResp resp;

}
