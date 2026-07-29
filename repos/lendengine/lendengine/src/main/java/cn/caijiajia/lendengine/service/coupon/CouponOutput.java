package cn.caijiajia.lendengine.service.coupon;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class CouponOutput {

    List<CouponDom> couponDoms;

}
