package cn.caijiajia.user.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.constant.ErrorMsgs;
import cn.caijiajia.user.common.req.DeviceInfo;
import cn.caijiajia.user.common.req.TraceBo;
import cn.caijiajia.user.common.req.WeixinRegisterReq;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.common.resp.WeixinUserInfoResp;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserWeixinInfo;
import cn.caijiajia.user.domain.UserWeixinInfoExample;
import cn.caijiajia.user.mapper.UserWeixinInfoMapper;
import cn.caijiajia.user.utils.doubleWriter.CheckUtils;
import cn.caijiajia.user.utils.doubleWriter.DoubleWriterUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author luzhenyu
 * @date 2020/02/11
 */
@Slf4j
@Service
public class WeixinUserLoginService {

    @Resource
    private UserWeixinInfoMapper userWeixinInfoMapper;

    @Resource
    private UserService userService;

    @Autowired
    private UserDao userDao;

    @Autowired
    private SwitchConfig switchConfig;

    @Autowired
    private WeixinUserLoginThirdPartyService weixinUserLoginThirdPartyService;


    /**
     * getWeixinUserInfoProxy
     * @param unionId unionId
     * @param uid uid
     * @return WeixinUserInfoResp
     */
    public WeixinUserInfoResp getWeixinUserInfoProxy(String unionId, String uid) {
        if (Objects.equals(switchConfig.getUserThirdUserAppBindLoginCheck(), 0)) {
            log.info("[空跑控制]WeixinUserLoginService.getWeixinUserInfoProxy:走老逻辑");
            return getWeixinUserInfo(unionId, uid);
        }else if(Objects.equals(switchConfig.getUserThirdUserAppBindLoginCheck(), 2)){
            log.info("[空跑控制]WeixinUserLoginService.getWeixinUserInfoProxy:走空跑逻辑");
            WeixinUserInfoResp oldResult = getWeixinUserInfo(unionId, uid);
            WeixinUserInfoResp newResult;
            try {
                newResult = weixinUserLoginThirdPartyService.getWeixinUserInfo(unionId, uid);

                if ((oldResult != null && oldResult.getBindStatus() == Boolean.TRUE)
                        || (newResult != null && newResult.getBindStatus() == Boolean.TRUE)) {
                    // 由于上游只使用到了状态为true的数据，所以仅仅对状态为true进行空跑比对。
                    if (StringUtils.isNotBlank(unionId)) {
                        // 根据unionid查，比对uid和状态
                        CheckUtils.objectFieldCheck("WeixinUserLoginService.getWeixinUserInfoProxy", oldResult, newResult, Arrays.asList("uid", "bindStatus"));
                    }else{
                        // 根据uid，只检查状态
                        CheckUtils.objectFieldCheck("WeixinUserLoginService.getWeixinUserInfoProxy", oldResult, newResult,Arrays.asList("bindStatus"));
                    }
                }
            }catch (Exception e){
                log.info("[空跑控制]WeixinUserLoginService.getWeixinUserInfoProxy:新逻辑执行失败", e);
            }

            return oldResult;
        }else{
            log.info("[空跑控制]WeixinUserLoginService.getWeixinUserInfoProxy:走新逻辑");
            return weixinUserLoginThirdPartyService.getWeixinUserInfo(unionId, uid);
        }
    }
    
    
    /**
     * 根据unionId查询绑定信息
     */
    public WeixinUserInfoResp getWeixinUserInfo(String unionId, String uid) {
        if (StringUtils.isBlank(uid) && StringUtils.isBlank(unionId)) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS);
        }
        UserWeixinInfoExample userWeixinInfoExample = new UserWeixinInfoExample();
        UserWeixinInfoExample.Criteria criteria = userWeixinInfoExample.createCriteria();
        userWeixinInfoExample.setOrderByClause("id desc");
        if (StringUtils.isNotBlank(uid)) {
            criteria.andUidEqualTo(uid);
        }

        if (StringUtils.isNotBlank(unionId)) {
            criteria.andUnionIdEqualTo(unionId);
        }

        List<UserWeixinInfo> userWeixinInfos = userWeixinInfoMapper.selectByExample(userWeixinInfoExample);
        if (CollectionUtils.isEmpty(userWeixinInfos)) {
            return null;
        }

        // 优先返回有效的微信绑定信息
        UserWeixinInfo effectiveWeixinInfo = userWeixinInfos.stream().filter(userWeixinInfo -> BooleanUtils.isTrue(userWeixinInfo.getBindStatus())).findFirst().orElse(null);
        UserWeixinInfo userWeixinInfo = effectiveWeixinInfo == null ? userWeixinInfos.get(0) : effectiveWeixinInfo;

        return WeixinUserInfoResp.builder()
                .id(userWeixinInfo.getId())
                .openId(userWeixinInfo.getOpenId())
                .unionId(userWeixinInfo.getUnionId())
                .uid(userWeixinInfo.getUid())
                .userInfo(userWeixinInfo.getUserInfo())
                .createdAt(userWeixinInfo.getCreatedAt())
                .updatedAt(userWeixinInfo.getUpdatedAt())
                .bindAt(userWeixinInfo.getBindAt())
                .bindStatus(userWeixinInfo.getBindStatus())
                .build();
    }

    /**
     * 根据unionId查询绑定信息
     */
    public List<WeixinUserInfoResp> getWeixinUserInfos(String uid) {
        UserWeixinInfoExample example = new UserWeixinInfoExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andBindStatusEqualTo(true);
        example.setOrderByClause("id desc");

        List<UserWeixinInfo> userWeixinInfos = userWeixinInfoMapper.selectByExample(example);

        return Optional.ofNullable(userWeixinInfos).orElseGet(Lists::newArrayList).stream().map(userWeixinInfo -> {
            WeixinUserInfoResp resp = new WeixinUserInfoResp();
            BeanUtils.copyProperties(userWeixinInfo, resp);
            return resp;
        }).collect(Collectors.toList());
    }

    public UserVo getHbUserInfo(String unionId) {
        WeixinUserInfoResp weixinUserInfo = getWeixinUserInfoProxy(unionId, null);
        if (weixinUserInfo == null) {
            return null;
        }

        if (weixinUserInfo.getBindStatus().equals(false)) {
            return null;
        }

        String uid = weixinUserInfo.getUid();
        return userService.getUserInfo(uid);
    }

    public UserVo registerWeixinUser(WeixinRegisterReq weixinRegisterReq) throws GeneralSecurityException {
        // 如果手机号未注册，就去注册用户
        UserVo userVo = null;
        try {
            userVo = userService.getUserInfoByMobile(weixinRegisterReq.getMobile());
        } catch (CjjClientException e) {
            if (e.getCode() != ErrorCodes.ERR_USER_NOT_EXISTS) {
                throw e;
            }
        }
        if (userVo == null) {
            userVo = userService.registerWithLock(weixinRegisterReq.getMobile(), weixinRegisterReq.getDeviceInfo(), weixinRegisterReq.getTraceBo());
            // 更新头像和昵称
            userService.updateUserProfileNoToken(userVo.getUid(), weixinRegisterReq.getNickname(), "", weixinRegisterReq.getAvatar());
            userVo.setAvatar(weixinRegisterReq.getAvatar());
            userVo.setNickname(weixinRegisterReq.getNickname());
        }

        UserVo finalUserVo = userVo;
        DoubleWriterUtils.doubleWriterNoReturn(
                "WeixinUserLoginService.registerWeixinUser"
                , switchConfig.getUserThirdUserAppBindLoginDoubleWriter()
                , ()-> bindInRegister(weixinRegisterReq, finalUserVo)
                , ()-> weixinUserLoginThirdPartyService.bindInRegister(weixinRegisterReq, finalUserVo));

        return userVo;
    }

    private void bindInRegister(WeixinRegisterReq weixinRegisterReq, UserVo userVo) {
        UserWeixinInfoExample userWeixinInfoExample = new UserWeixinInfoExample();
        userWeixinInfoExample.createCriteria()
                .andUidEqualTo(userVo.getUid())
                .andUnionIdEqualTo(weixinRegisterReq.getUnionId());
        List<UserWeixinInfo> userWeixinInfo = userWeixinInfoMapper.selectByExample(userWeixinInfoExample);
        if (CollectionUtils.isEmpty(userWeixinInfo)) {
            // 绑定关系
            UserWeixinInfo insert = new UserWeixinInfo();
            insert.setUid(userVo.getUid());
            insert.setOpenId(weixinRegisterReq.getOpenId());
            insert.setUnionId(weixinRegisterReq.getUnionId());
            insert.setUserInfo(JSON.toJSONString(weixinRegisterReq));
            insert.setBindStatus(true);
            insert.setBindAt(new Date());
            insert.setCreatedAt(new Date());
            insert.setUpdatedAt(new Date());
            userWeixinInfoMapper.insertSelective(insert);
        } else {
            UserWeixinInfo userWeixin = userWeixinInfo.get(0);
            if (userWeixin.getBindStatus()) {
                log.warn("用户已注册微信账户：{},{}",JSON.toJSONString(weixinRegisterReq), ParameterThreadLocal.getRequestId());
                throw new CjjClientException(ErrorCodes.ERR_WEIXIN_REGISTER, ErrorMsgs.ERR_WEIXIN_REGISTER);
            } else {
                UserWeixinInfo update = new UserWeixinInfo();
                update.setId(userWeixin.getId());
                update.setBindStatus(true);
                update.setOpenId(weixinRegisterReq.getOpenId());
                update.setUnionId(weixinRegisterReq.getUnionId());
                update.setUserInfo(JSON.toJSONString(weixinRegisterReq));
                update.setBindAt(new Date());
                update.setUpdatedAt(new Date());
                userWeixinInfoMapper.updateByPrimaryKeySelective(update);

                if (!Objects.equals(userWeixin.getOpenId(), weixinRegisterReq.getOpenId())) {
                    log.info("user_weixin_info更新了openid：{}", userWeixin.getId());
                }
            }
        }
    }

    /**
     * 根据手机号查询微信绑定信息
     * @param mobile
     * @return
     */
    public WeixinUserInfoResp getWeixinUserInfoByMobile(String mobile) {
        String uid = userService.queryUidByMobile(mobile);
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS);
        }

        return getWeixinUserInfoProxy(null, uid); //无调用

    }

    /**
     * 微信解绑
     */
    public void unbind(String uid) {
        UserWeixinInfoExample userWeixinInfoExample = new UserWeixinInfoExample();
        userWeixinInfoExample.createCriteria()
                .andUidEqualTo(uid);
        UserWeixinInfo update = new UserWeixinInfo();
        update.setBindStatus(false);
        userWeixinInfoMapper.updateByExampleSelective(update, userWeixinInfoExample);
    }

    public UserVo weixinLogin(String unionId, DeviceInfo deviceInfo, TraceBo traceBo) throws GeneralSecurityException {
        WeixinUserInfoResp weixinUserInfo = getWeixinUserInfoProxy(unionId, null);  // 无调用量

        if (weixinUserInfo == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_BIND, ErrorMsgs.ERR_USER_NOT_BIND);
        }

        String uid = weixinUserInfo.getUid();
        User user = userDao.findOneByUid(uid);
        return userService.processLogin(user, deviceInfo, false,traceBo);
    }

    public List<UserWeixinInfo> getUserWeixinInfosByUnionIds(List<String> unionIds){
        UserWeixinInfoExample userWeixinInfoExample = new UserWeixinInfoExample();
        userWeixinInfoExample.createCriteria().andUnionIdIn(unionIds);
        return userWeixinInfoMapper.selectByExample(userWeixinInfoExample);
    }

    public List<UserWeixinInfo> getUserWeixinInfosByUid(String uid) {
        UserWeixinInfoExample userWeixinInfoExample = new UserWeixinInfoExample();
        userWeixinInfoExample.createCriteria().andUidEqualTo(uid);
        return userWeixinInfoMapper.selectByExample(userWeixinInfoExample);
    }

}
