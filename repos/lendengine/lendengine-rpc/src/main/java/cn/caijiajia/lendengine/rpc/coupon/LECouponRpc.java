package cn.caijiajia.lendengine.rpc.coupon;

import cn.caijiajia.framework.rpc.BaseRpc;
import cn.caijiajia.lendengine.common.req.LendGetCouponListReq;
import cn.caijiajia.lendengine.common.resp.LendGetCouponListResp;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.validation.Valid;

/**
 * @author liMingLiang
 * @date 2018/8/13
 * @description
 */
@Service
public class LECouponRpc extends BaseRpc {

    @Value("${url.lendengine}")
    private String lendengineUrl;

    private static final String URL_COUPON_LIST = "/coupon/coupon_list";

    /**
     * 获取已整理的优惠券列表
     *
     * @param req
     * @return
     */
    public LendGetCouponListResp getCouponList(@Valid LendGetCouponListReq req) {
        String rtnMsg = this.getHttpClient().doGet(lendengineUrl + URL_COUPON_LIST,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, LendGetCouponListResp.class);
    }
}
