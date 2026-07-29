package cn.caijiajia.repayengine.service.test.mock.couponfront;

import cn.caijiajia.couponfront.common.constant.enums.CouponStatusEnum;
import cn.caijiajia.couponfront.common.req.CouponVerifyReq;
import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.repayengine.client.feign.CouponfrontClient;
import org.apache.commons.compress.utils.Lists;
import org.mockito.Mockito;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/23 14:13
 **/
public class CouponFrontMock {

    public static void stab(CouponfrontClient couponfrontClient) {
        Mockito.when(couponfrontClient.couponVerity(Mockito.any())).thenAnswer(mock -> {
            CouponVerifyReq couponVerifyReq = mock.getArgument(0);
            List<CouponVerifyResp.CouponVerify> couponVerifyList = Lists.newArrayList();
            couponVerifyReq.getCouponList().forEach(coupon -> {
                CouponVerifyResp.CouponVerify couponVerify = CouponVerifyResp.CouponVerify.builder().coupon(coupon).couponStatus(CouponStatusEnum.AVAILABLE).build();
                couponVerifyList.add(couponVerify);
            });
            return CouponVerifyResp.builder().couponVerifyList(couponVerifyList).build();
        });
    }
}
