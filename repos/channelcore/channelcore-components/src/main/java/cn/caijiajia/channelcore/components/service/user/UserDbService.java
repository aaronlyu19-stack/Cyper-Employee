package cn.caijiajia.channelcore.components.service.user;


import cn.caijiajia.channelcore.components.domain.credit.UserCloseBo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.UserCloseRecord;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.settlerule.UserCloseRepo;
import cn.caijiajia.channelcore.repository.settlerule.UserRepo;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 用户数据库服务
 *
 * @author xiayu
 */
@Service
@Slf4j
public class UserDbService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserConverter userConverter;

    @Autowired
    private UserCloseRepo userCloseRepo;

    /**
     * 插入用户信息
     *
     * @param channel  渠道
     * @param openId   渠道用户id
     * @param userVo   用户信息
     * @param userName 用户名
     * @return UserInfo
     */
    public UserInfo insertUserInfo(String channel, String openId, UserVo userVo, String userName) {
        try {
            UserInfo userInfo = userConverter.converterUser(channel, openId, userVo, userName);
            userRepo.save(userInfo);
            return userInfo;
        } catch (Exception e) {
            log.error("insertUserInfo error:{}", JSON.toJSONString(userVo), e);
            throw Checker.newSeverException(ChannelBusinessErrorEnum.USER_REGISTER_ERROR, e);
        }
    }

    /**
     * 更改手机号
     *
     * @param userInfo userInfo
     * @param mobile   mobile
     */
    public void changeMobile(UserInfo userInfo, String mobile) {
        userInfo.setMobile(mobile);
        userRepo.updateByPrimaryKey(userInfo);
    }

    /**
     * 查询用户信息
     *
     * @param channel 渠道
     * @param openId  openId
     * @param uid     uid
     * @return UserInfo
     */
    public UserInfo queryUserInfo(String channel, String openId, String uid) {
        if (StringUtils.isNotBlank(openId)) {
            return userRepo.findOneByOpenIdChannel(channel, openId);
        }
        if (StringUtils.isNotBlank(uid)) {
            return userRepo.findOneByUid(channel, uid);
        }
        return null;
    }

    /**
     * 查询用户注销信息
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @return 用户注销记录
     */
    public UserCloseRecord findOneBySerialAndChannel(String channel, String requestSerial) {
        return userCloseRepo.findOneBySerialAndChannel(channel, requestSerial);
    }

    /**
     * 更新用户注销状态
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param sourceStatus  源状态
     * @param status        状态
     * @param code          错误码
     * @param errorMessage  错误信息
     */
    public void updateUserCloseStatus(String channel, String requestSerial, String sourceStatus, String status, String code, String errorMessage) {
        userCloseRepo.updateUserCloseStatus(channel, requestSerial, sourceStatus, status, code, errorMessage);
    }

    /**
     * 插入用户注销记录
     *
     * @param bizBo 用户注销业务对象
     */
    public void insertUserCloseRecord(UserCloseBo bizBo) {
        userCloseRepo.insertUserCloseRecord(bizBo.getChannel(), bizBo.getRequestSerial(), bizBo.getUid(), bizBo.getOpenId(), bizBo.getStatus().name());
    }
}
