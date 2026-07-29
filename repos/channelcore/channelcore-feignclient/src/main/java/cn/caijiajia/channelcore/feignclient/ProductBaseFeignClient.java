package cn.caijiajia.channelcore.feignclient;

import cn.caijiajia.productbase.common.req.user.ApiUserDetailReq;
import cn.caijiajia.productbase.common.resp.UserInfoResp;
import cn.caijiajia.productbase.common.resp.UserProductInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;


/**
 * 用户信息查询
 *
 * @author wangtaotao
 */
@FeignClient(name = "productbase", path = "/productbase")
public interface ProductBaseFeignClient {

    /**
     * getUserProductInfo
     *
     * @param uid uid
     * @return UserProductInfoResp
     */
    @RequestMapping(value = "/user/productInfo/{uid}", method = RequestMethod.GET)
    UserProductInfoResp getUserProductInfo(@PathVariable("uid") String uid);

    /**
     * getUserInfo
     *
     * @param uid uid
     * @return UserInfoResp
     */
    @RequestMapping(value = "/getUserInfo", method = RequestMethod.GET)
    UserInfoResp getUserInfo(@RequestParam("uid") String uid);

    /**
     * api用户信息查询
     *
     * @param apiUserDetailReq uid
     * @return apiUserDetail
     */
    @RequestMapping(value = "/api/user/detail", method = RequestMethod.POST)
    String apiUserDetail(@RequestBody ApiUserDetailReq apiUserDetailReq);

}
