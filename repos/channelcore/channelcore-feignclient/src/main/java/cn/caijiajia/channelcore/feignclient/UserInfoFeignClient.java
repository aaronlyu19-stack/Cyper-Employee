package cn.caijiajia.channelcore.feignclient;

import cn.caijiajia.productbase.common.resp.UserInfoResp;
import cn.caijiajia.productbase.common.resp.UserProductInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 用户信息查询
 *
 * @author wangtaotao
 */
@FeignClient(name = "channelcore", path = "/channelcore")
public interface UserInfoFeignClient {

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
     * @param uid uid
     * @return 用户信息
     */
    @RequestMapping(value = "/api/user/detail", method = RequestMethod.GET)
    String apiUserDetail(@RequestParam("uid") String uid);


}
