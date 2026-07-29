package cn.caijiajia.channelcore.feignclient.proxy;

import cn.caijiajia.channelcore.feignclient.ProductBaseFeignClient;
import cn.caijiajia.channelcore.feignclient.UserInfoFeignClient;
import cn.caijiajia.channelcore.feignclient.logmonitor.UserInfoLogMonitorKey;
import cn.caijiajia.productbase.common.req.user.ApiUserDetailReq;
import cn.caijiajia.productbase.common.resp.UserInfoResp;
import cn.caijiajia.productbase.common.resp.UserProductInfoResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用户信息查询
 *
 * @author wangtaotao
 */
@Component
public class UserInfoProxy {

    @Autowired
    private UserInfoFeignClient userInfoFeignClient;
    @Autowired
    private ProductBaseFeignClient productBaseFeignClient;
    @Autowired
    private ProductbaseProxyService productbaseProxyService;

    /**
     * 获取用户信息
     *
     * @param uid 用户id
     * @return 用户信息
     */
    public UserInfoResp getUserInfo(String uid) {
        return productbaseProxyService.execute(uid, uid, (e) -> productBaseFeignClient.getUserInfo(e), (t) -> userInfoFeignClient.getUserInfo(t), uid, UserInfoLogMonitorKey.get_user_info);
    }

    /**
     * 获取用户产品信息
     *
     * @param uid 用户id
     * @return 用户产品信息
     */
    public UserProductInfoResp getUserProductInfo(String uid) {
        return productbaseProxyService.execute(uid, uid, (e) -> productBaseFeignClient.getUserProductInfo(e), (t) -> userInfoFeignClient.getUserProductInfo(t), uid, UserInfoLogMonitorKey.user_product_info);
    }

    /**
     * 获取用户详情
     *
     * @param uid 用户id
     * @return 用户详情
     */
    public String apiUserDetail(String uid) {
        ApiUserDetailReq req = ApiUserDetailReq.builder().uid(uid).build();
        return productbaseProxyService.execute(req, uid, (e) -> productBaseFeignClient.apiUserDetail(e), (t) -> userInfoFeignClient.apiUserDetail(t), uid, UserInfoLogMonitorKey.api_user_detail);
    }
}
