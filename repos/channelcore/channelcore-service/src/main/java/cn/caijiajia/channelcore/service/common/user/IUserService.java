package cn.caijiajia.channelcore.service.common.user;

import java.util.List;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp;
import cn.caijiajia.channelcore.service.User;
import cn.caijiajia.channelcore.service.bo.user.UserBO;

public interface IUserService extends User {

    UserInfo queryByCuid(String cuid);

    UserInfo queryByCuidAndChannel(String cuid, String channel);

    /**
     * 根据用户ID（cuid）和渠道（channel）查询正常或注销状态的用户信息
     * 该方法首先尝试查询正常状态的用户信息，如果未找到，则尝试查询关闭状态的用户信息
     * 如果找到了关闭状态的用户信息，则将其转换为UserInfo对象并返回
     *
     * @param cuid 用户ID，用于查询用户信息
     * @param channel 渠道，用于查询用户信息
     * @return UserInfo对象，包含查询到的用户信息，如果没有找到则返回null
     */
    UserInfo queryNormalAndColseByCuidAndChannel(String cuid, String channel);

    UserInfo queryByUidAndChannel(String uid, String channel);

    /**
     * 注册用户
     * @param cuid
     * @param mobile
     * @return
     */
    UserInfo registerUser(String channel,String cuid, String mobile,String md5);
    
    /**
     * <strong>新用户注册</strong>
     * 方法描述：根据实名信息校验，满足新用户逻辑才会去注册，否则返回已实名关联的UID
     * ① 新用户: 1、进件手机号新户、进件身份证号新户
     *   2、进件手机号新户、进件身份证号已实名但是实名关联的UID已注销
     *   3、进件手机号新户、进件身份证号已实名但是实名关联的UID是JXD
     *   4、进件手机号老户、进件身份证号已实名但是实名关联的UID等于进件手机号UID
     * ② 老用户: 1、进件身份证号已实名，进件手机号不等于已实名的进件身份证号
     * @param channel 渠道
     * @param cuid  渠道用户ID
     * @param idNumber 进件身份证号
     * @param mobile  进件手机号
     * @param md5 进件手机号MD5
     * @return 
     */
    UserBO newUserRegiByRealNameCheck(String channel,String cuid, String idNumber , String mobile,String md5);

    UserInfo queryByUid(String uid);

    void updateDefaultCard(String cuid, String channel, BindCard bindCard,String bank, String assetId);

    UserProductInfoResp getUserProductInfo(String uid);

    void repayUpdateDefaultCard(LendOrder lendOrder, BindCard bindCard);

    List<UserInfo> queryListByUid(String uid);

    /**
     * 更新 用户姓名
     * @param id 主键id
     * @param name 姓名
     */
    void upateNameById(Long id, String name);

    /**
     * 判断用户是否被注销
     *
     * @param uid 用户id
     * @return 是否被注销
     */
    boolean isClosed(String uid);

    /**
     * 判断渠道用户状态是否正常
     *
     * @param cuid 渠道用户id
     * @return 是否正常
     */
//    boolean isUserNormal(String cuid);
}
