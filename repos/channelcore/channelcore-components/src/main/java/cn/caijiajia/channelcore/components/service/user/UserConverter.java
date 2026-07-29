package cn.caijiajia.channelcore.components.service.user;


import cn.caijiajia.channelcore.components.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.UserCloseBo;
import cn.caijiajia.channelcore.components.domain.credit.UserRegisterInfoBo;
import cn.caijiajia.channelcore.components.domain.user.UserApplyInfoBO;
import cn.caijiajia.channelcore.components.domain.user.UserBasicInfoBO;
import cn.caijiajia.channelcore.components.domain.user.UserFixInfoBO;
import cn.caijiajia.channelcore.enums.SupplementSceneEnum;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.req.UserChangeRegisterRequest;
import cn.caijiajia.channelcore.req.UserCloseRegisterRequest;
import cn.caijiajia.channelcore.req.UserRegisterRequest;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.caijiajia.channelcore.resp.UserCloseResponse;
import cn.caijiajia.channelcore.resp.UserRegisterResponse;
import cn.caijiajia.user.common.resp.UserVo;
import cn.hutool.core.lang.UUID;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author xiayu
 */
@Service
public class UserConverter {

    public UserInfo converterUser(String channel, String openId, UserVo userVo, String userName) {
        UserInfo user = new UserInfo();
        user.setCuid(openId);
        user.setUid(userVo.getUid());
        user.setChannel(channel);
        user.setName(userName);
        String mobile = userVo.getMobile();
        user.setMobile(mobile);
        return user;
    }

    public UserRegisterInfoBo convertReq(UserRegisterRequest request) {
        return UserRegisterMapper.INSTANCE.mapCreditApplyInfoInBo(request);
    }

    /**
     * 用户信息变更转换
     * @param request 请求对象
     * @return bo
     */
    public UserRegisterInfoBo convertReq(UserChangeRegisterRequest request) {
        UserRegisterInfoBo userRegisterInfoBo = new UserRegisterInfoBo();
        userRegisterInfoBo.setUid(request.getUid());
        userRegisterInfoBo.setMobile(request.getMobile());
        return userRegisterInfoBo;
    }

    /**
     * 用户信息变更转换
     * @param request 请求对象
     * @return bo
     */
    public UserRegisterInfoBo convertReq(UserCloseRegisterRequest request) {
        UserRegisterInfoBo userRegisterInfoBo = new UserRegisterInfoBo();
        userRegisterInfoBo.setUid(request.getUid());
        return userRegisterInfoBo;
    }

    /**
     * 转换用户注销业务对象
     *
     * @param request 请求对象
     * @return 用户注销业务对象
     */
    public UserCloseBo convertUserCloseBo(UserCloseRegisterRequest request) {
        UserCloseBo userCloseBo = new UserCloseBo();
        if (StringUtils.isBlank(request.getSerialNo())) {
            userCloseBo.setRequestSerial(UUID.randomUUID().toString());
        } else {
            userCloseBo.setRequestSerial(request.getSerialNo());
        }
        userCloseBo.setUid(request.getUid());
        return userCloseBo;
    }

    /**
     * 转换用户注册响应
     *
     * @param infoInBo 用户注册业务对象
     * @return 用户注册响应对象
     */
    public BaseResp convertRes(UserRegisterInfoBo infoInBo) {
        return new BaseResp();
    }

    /**
     * 转换用户注销响应
     *
     * @param infoInBo 用户注销业务对象
     * @return 用户注销响应对象
     */
    public UserCloseResponse convertRes(UserCloseBo infoInBo) {
        UserCloseResponse userCloseResponse = new UserCloseResponse();
        userCloseResponse.setStatus(infoInBo.getStatus());
        if (infoInBo.getErrorMessage() != null) {
            userCloseResponse.setMsg(infoInBo.getErrorMessage());
        }
        if (infoInBo.getErrorEnum() != null) {
            userCloseResponse.setCode(infoInBo.getErrorEnum().getCode());
        }
        return userCloseResponse;
    }

    /**
     * 注册返回转换
     * @param infoInBo infoInBo
     * @return 注册返回对象
     */
    public UserRegisterResponse convertUserRegisterRes(UserRegisterInfoBo infoInBo) {
        UserRegisterResponse userRegisterResponse = new UserRegisterResponse();
        userRegisterResponse.setUid(infoInBo.getUid());
        return userRegisterResponse;
    }
    /**
     * 用户信息转换
     * @param userFixInfoBO 用户对象
     * @return 用户
     */
    public UserInfo converterUser(UserFixInfoBO userFixInfoBO) {
        UserInfo userInfo = new UserInfo();
        userInfo.setCuid(userFixInfoBO.getOpenId());
        userInfo.setUid(userFixInfoBO.getUid());
        userInfo.setChannel(userFixInfoBO.getChannel());
        userInfo.setName(userFixInfoBO.getName());
        userInfo.setMobile(userFixInfoBO.getMobile());
        return userInfo;
    }

    /**
     * 补件转换
     * @param bizBo 业务对象
     * @return 补件对象
     */
    public CreditSupplementInfoBo convertSupplement(UserRegisterInfoBo bizBo) {
        UserBasicInfoBO userBasicInfoBO = new UserBasicInfoBO();
        userBasicInfoBO.setMobile(bizBo.getMobile());
        UserApplyInfoBO userApplyInfoBO = new UserApplyInfoBO();
        userApplyInfoBO.setUserBasicInfo(userBasicInfoBO);
        CreditSupplementInfoBo creditSupplementInfoBo = new CreditSupplementInfoBo();
        creditSupplementInfoBo.setChannel(bizBo.getChannel());
        creditSupplementInfoBo.setUid(bizBo.getUid());
        creditSupplementInfoBo.setSupplementInfo(userApplyInfoBO);
        creditSupplementInfoBo.setSupplementSceneEnum(SupplementSceneEnum.COMMON_SUPPLEMENT);
        creditSupplementInfoBo.setBizSerial(UUID.randomUUID().toString());
        return creditSupplementInfoBo;
    }
}
