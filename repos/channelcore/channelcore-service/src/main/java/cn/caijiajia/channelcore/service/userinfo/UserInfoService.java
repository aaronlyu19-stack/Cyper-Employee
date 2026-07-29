package cn.caijiajia.channelcore.service.userinfo;

import cn.caijiajia.productbase.common.resp.UserInfoResp;
import cn.caijiajia.productbase.common.resp.UserProductInfoResp;

/**
 * 用户信息查询
 *
 * @author wangtaotao
 */
public interface UserInfoService {
    /**
     * getUserProductInfo
     *
     * @param uid uid
     * @return UserProductInfoResp
     */
    UserProductInfoResp getUserProductInfo(String uid);

    /**
     * 查询用户信息,渠道+是否api用户
     *
     * @param uid uid
     * @return UserInfoResp
     */
    UserInfoResp getUserInfo(String uid);

    /**
     * api用户信息查询
     *
     * @param uid uid
     * @return 用户信息
     */
    String apiUserDetail(String uid);
}
