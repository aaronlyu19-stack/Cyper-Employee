package cn.caijiajia.channelcore.service.userinfo;

import cn.caijiajia.channelcore.integration.http.feign.customercenter.CustomerCenterDelegator;
import cn.caijiajia.channelcore.integration.http.feign.user.UserDelegator;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.productbase.common.resp.UserInfoResp;
import cn.caijiajia.productbase.common.resp.UserProductInfoResp;
import cn.caijiajia.productbase.common.resp.user.ApiUserDetailResp;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * API用户信息查询
 *
 * @author wangtaotao
 */
@Slf4j
@Service
public class UserInfoServiceImpl implements UserInfoService {

    @Autowired
    private IUserService userService;
    @Autowired
    private UserDelegator userDelegator;
    @Resource
    private CustomerCenterDelegator customerCenterDelegator;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public UserProductInfoResp getUserProductInfo(String uid) {
        cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp userProductInfo = userService.getUserProductInfo(uid);
        if (Objects.nonNull(userProductInfo)) {
            return UserProductInfoMapper.INSTANCE.mapUserProductInfoResp(userProductInfo);
        }
        return null;
    }

    @Override
    public UserInfoResp getUserInfo(String uid) {
        UserVo userInfo = userDelegator.getUserInfo(uid);
        UserInfoResp userInfoResp = UserInfoMapper.INSTANCE.mapUserInfoResp(userInfo);
        userInfoResp.setIsApi(configsUtil.checkIsApi(userInfo.getFromAppName()));
        return userInfoResp;
    }

    @Override
    public String apiUserDetail(String uid) {
        UserProductInfoResp userProductInfo = getUserProductInfo(uid);
        if (Objects.isNull(userProductInfo)) {
            log.info("未查询到用户信息uid:{}..", uid);
            return null;
        }
        List<UserApplyInfoResp> userApplyInfoRespList = customerCenterDelegator.getUserApplyInfo(uid);
        if (CollectionUtils.isEmpty(userApplyInfoRespList)) {
            log.info("personas未查询到用户信息uid:{}..", uid);
            ApiUserDetailResp apiUserDetailResp = ApiUserDetailResp.builder().uid(uid).channel(userProductInfo.getChannel()).build();
            return JSONObject.toJSONString(apiUserDetailResp);
        }
        ApiUserDetailResp apiUserDetailResp = ApiUserDetailMapper.INSTANCE.mapApiUserDetail(userApplyInfoRespList.get(0));
        apiUserDetailResp.setChannel(userProductInfo.getChannel());
        return JSONObject.toJSONString(apiUserDetailResp);
    }
}
