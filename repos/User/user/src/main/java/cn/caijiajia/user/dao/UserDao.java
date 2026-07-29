package cn.caijiajia.user.dao;

import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.service.UserStatusSwitchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 将用户状态为API_REPLACE转换成CHANGE_MOBILE
 * @author : zds
 * @date : 2025/3/20 21:30
 */
@Service
public class UserDao {

	@Autowired
	private Configs configs;

	@Autowired
	private UserDaoMobileProxy userDaoMobileProxy;

	@Autowired
	private UserStatusSwitchService userStatusSwitchService;


	/**
	 * 根据手机号查询用户
	 * @param mobile mobile
	 * @return User
	 */
	public User findOneByMobile(String mobile) {
		User oneByMobile = userDaoMobileProxy.findOneByMobile(mobile);
		userStatusConvert(oneByMobile);
		return oneByMobile;
	}

	/**
	 * 根据手机号查询用户
	 * @param mobile mobile
	 * @return User
	 */
	public User findOneByMobileWithAllStatus(String mobile) {
		User oneByMobileWithAllStatus = userDaoMobileProxy.findOneByMobileWithAllStatus(mobile);
		userStatusConvert(oneByMobileWithAllStatus);
		return oneByMobileWithAllStatus;
	}

	/**
	 * 根据uid查询用户
	 * @param uid uid
	 * @return User
	 */
	public User findOneByUid(String uid) {
		User oneByUid = userDaoMobileProxy.findOneByUid(uid);
		userStatusConvert(oneByUid);
		return oneByUid;
	}

	/**
	 * 根据手机号查询用户
	 * @param mobile mobile
	 * @return User
	 */
	public User findOne(String mobile) {
		User one = userDaoMobileProxy.findOne(mobile);
		userStatusConvert(one);
		return one;
	}

	/**
	 * 根据手机号模糊查询用户
	 * @param likeMobile likeMobile
	 * @return List<User>
	 */
	public List<User> findByMobileLike(String likeMobile) {
		List<User> byMobileLike = userDaoMobileProxy.findByMobileLike(likeMobile);
		userStatusConvert(byMobileLike);
		return byMobileLike;
	}

	public List<String> findUidsByMobiles(List<String> mobiles) {
		return userDaoMobileProxy.findUidsByMobiles(mobiles);
	}

	/**
	 * 更新注销用户手机号
	 *
	 * @param mobile    mobile
	 * @param newMobile newMobile
	 * @return return
	 */
	public int updateClosedUserMobile(String mobile, String newMobile) {
		return userDaoMobileProxy.updateClosedUserMobile(mobile, newMobile);
	}

	/**
	 * closeAccountByMobileBatch
	 * @param mobiles mobiles
	 * @return int
	 */
	public int closeAccountByMobileBatch(List<String> mobiles) {
		return userDaoMobileProxy.closeAccountByMobileBatch(mobiles);
	}

	/**
	 * findClosedUserByMobile
	 * @param mobile mobile
	 * @return List<User>
	 */
	public List<User> findClosedUserByMobile(String mobile) {
		List<User> closedUserByMobile = userDaoMobileProxy.findClosedUserByMobile(mobile);
		userStatusConvert(closedUserByMobile);
		return closedUserByMobile;
	}

	/**
	 * 修改手机更新已注册用户的手机号和状态
	 *
	 * @param fromMobile fromMobile
	 * @param toMobile toMobile
	 * @return int
	 */
	public int updateRegistedUserChangeMobile(String fromMobile, String toMobile) {
		return userDaoMobileProxy.updateRegistedUserChangeMobile(fromMobile, toMobile);
	}


	/**
	 * 修改手机更新已注册用户的手机号和状态
	 *
	 * @param fromMobile fromMobile
	 * @param toMobile   toMobile
	 * @return return
	 */
	public int updateRegistedUserApiReplace(String fromMobile, String toMobile) {
		return userDaoMobileProxy.updateRegistedUserApiReplace(fromMobile, toMobile);
	}

	/**
	 * 修改用户的状态
	 *
	 * @param uid    uid
	 * @param status status
	 * @return 数量
	 */
	public int updateStatusByUid(String uid, String status) {
		return userDaoMobileProxy.updateStatusByUid(uid, status);
	}

	/**
	 * 最后一次更改的手机号
	 *
	 * @param mobile mobile
	 * @return String
	 */
	public String findLastChangeMobile(String mobile) {
		return userDaoMobileProxy.findLastChangeMobile(mobile);
	}

	/**
	 * save
	 * @param user user
	 * @return int
	 */
	public int save(User user) {
		return userDaoMobileProxy.save(user);
	}

	/**
	 * saveUserExtendInfo
	 * @param user user
	 * @return int
	 */
	public int saveUserExtendInfo(User user) {
		return userDaoMobileProxy.saveUserExtendInfo(user);
	}

	/**
	 * updateUserExtendInfo
	 * @param user user
	 * @return int
	 */
	public int updateUserExtendInfo(User user) {
		return userDaoMobileProxy.updateUserExtendInfo(user);
	}

	/**
	 * countUserExtendInfo
	 * @param uid uid
	 * @return int
	 */
	public int countUserExtendInfo(String uid) {
		return userDaoMobileProxy.countUserExtendInfo(uid);
	}

	/**
	 * updateMobile
	 * @param uid uid
	 * @param mobile mobile
	 * @return int
	 */
	public int updateMobile(String uid, String mobile) {
		return userDaoMobileProxy.updateMobile(uid, mobile);
	}

	/**
	 * saveFirstCjjIdIfNotYet
	 * @param uid uid
	 * @param firstCjjId firstCjjId
	 * @return int
	 */
	public int saveFirstCjjIdIfNotYet(String uid, String firstCjjId) {
		return userDaoMobileProxy.saveFirstCjjIdIfNotYet(uid, firstCjjId);
	}

	/**
	 * 暂时限制只支持更新头像链接，昵称和签名。其他非空字段会被过滤
	 *
	 * @param user user
	 * @return int
	 */
	public int updateUserProfile(User user) {
		return userDaoMobileProxy.updateUserProfile(user);
	}

	/**
	 * 只获取基本的用户信息，目前包括昵称和头像
	 *
	 * @param uid uid
	 * @return User
	 */
	public User getUserBasic(String uid) {
		User userBasic = userDaoMobileProxy.getUserBasic(uid);
		userStatusConvert(userBasic);
		return userBasic;
	}

	/**
	 * updateUserStatusNull
	 * @param uid uid
	 */
	public void updateUserStatusNull(String uid) {
		userDaoMobileProxy.updateUserStatusNull(uid);
	}

	/**
	 * updateUserStatusClosedByUidBatch
	 * @param uids uids
	 * @return int
	 */
	public int updateUserStatusClosedByUidBatch(List<String> uids) {
		return userDaoMobileProxy.updateUserStatusClosedByUidBatch(uids);
	}

	/**
	 * updateUserStatusClosedByMobileBatch
	 * @param mobiles mobiles
	 * @return int
	 */
	public int updateUserStatusClosedByMobileBatch(List<String> mobiles) {
		return userDaoMobileProxy.updateUserStatusClosedByMobileBatch(mobiles);
	}

	/**
	 * closeAccountByUidsBatch
	 * @param uids uids
	 * @return int
	 */
	public int closeAccountByUidsBatch(Collection<String> uids) {
		return userDaoMobileProxy.closeAccountByUidsBatch(uids);
	}

	/**
	 * selectUidsByPage
	 * @param date date
	 * @param start start
	 * @param limitSize limitSize
	 * @return List<String>
	 */
	public List<String> selectUidsByPage(Date date, Integer start, Integer limitSize) {
		return userDaoMobileProxy.selectUidsByPage(date, start, limitSize);
	}

	/**
	 * selectUserByBatch
	 * @param uid uid
	 * @param limitSize limitSize
	 * @return List<User>
	 */
	public List<User> selectUserByBatch(String uid, Integer limitSize) {
		List<User> users = userDaoMobileProxy.selectUserByBatch(uid, limitSize);
		userStatusConvert(users);
		return users;
	}

	/**
	 * deleteByUid
	 * @param uid uid
	 * @return int
	 */
	public int deleteByUid(String uid) {
		return userDaoMobileProxy.deleteByUid(uid);
	}

	/**
	 * findByStatusAndMobileLike
	 * @param status status
	 * @param likeMobile likeMobile
	 * @return List<User>
	 */
	public List<User> findByStatusAndMobileLike(String status, String likeMobile) {
		List<User> users = userDaoMobileProxy.findByStatusAndMobileLike(status, likeMobile);
		userStatusConvert(users);
		return users;
	}

	/**
	 * findALLByMobileLike
	 * @param mobile mobile
	 * @return  List<User>
	 */
	public List<User> findALLByMobileLike(String mobile) {
		List<User> users = userDaoMobileProxy.findALLByMobileLike(mobile);
		userStatusConvert(users);
		return users;
	}

	/**
	 * saveFirstLoginAtIfNotYet
	 * @param uid uid
	 * @param firstLoginAt firstLoginAt
	 * @return int
	 */
	public int saveFirstLoginAtIfNotYet(String uid, Date firstLoginAt){
		return userDaoMobileProxy.saveFirstLoginAtIfNotYet(uid, firstLoginAt);
	}

	/**
	 * 查询首登时间为空的用户
	 *
	 * @param limitCount 查询数量
	 * @param startDate  创建时间起始时间
	 * @param endDate    创建时间结束时间
	 * @return List<User>
	 */
	public List<User> findAllNonFirstLoginAtBeforeAt(int limitCount, Date startDate, Date endDate){
		List<User> users = userDaoMobileProxy.findAllNonFirstLoginAtBeforeAt(limitCount, startDate, endDate);
		userStatusConvert(users);
		return users;
	}

	/**
	 * 根据uid列表查询用户信息
	 * @param uids uids列表
	 * @return List<User>
	 */
	public List<User> findListByUids(Collection<String> uids){
		List<User> users = userDaoMobileProxy.findListByUids(uids);
		userStatusConvert(users);
		return users;
	}

	/**
	 * 根据uid列表查询用户信息V2
	 * @param uids uids列表
	 * @return List<User>
	 */
	public List<User> findListByUidsV2(Collection<String> uids){
		List<User> users = userDaoMobileProxy.findListByUids(uids);
		if(users != null && !users.isEmpty()){
			for (User user : users) {
				if (user != null && (user.getStatus() == null || Objects.equals(user.getStatus(), Meta.Status.NO_PASSWORD))) {
					user.setStatus(Meta.Status.NORMAL);
				}
			}
		}
		return users;
	}



	/**
	 * 通过uid更新手机号、状态
	 * @param uid uid
	 * @param mobile mobile
	 * @param status status
	 * @return Integer Integer
	 */
	public Integer updateUserMobileAndStatusByUid(String uid, String mobile, String status) {
		return userDaoMobileProxy.updateUserMobileAndStatusByUid(uid, mobile, status);
	}


	private void userStatusConvert(User user) {
		if (Objects.equals(configs.getUserStatusConvert(), 1)) {
			if (user != null && Objects.equals(user.getStatus(), Meta.Status.API_REPLACE)) {
				user.setStatus(Meta.Status.CHANGE_MOBILE);
			}
		}
		// 正常状态转换
		if (userStatusSwitchService.nullNoPasswordToNormalSwitch(user)) {
			if (user != null && (user.getStatus() == null || Objects.equals(user.getStatus(), Meta.Status.NO_PASSWORD))) {
				user.setStatus(Meta.Status.NORMAL);
			}
		} else {
			// 回滚状态为normal的数据。
			if (user != null && Objects.equals(user.getStatus(), Meta.Status.NORMAL)) {
				user.setStatus(null);
			}
//			if (user != null && Objects.equals(user.getStatus(), Meta.Status.MOBILE_INVALID)) {
//				user.setStatus(Meta.Status.CHANGE_MOBILE);
//			}
		}
	}

	private void userStatusConvert(List<User> users){
		if(users != null && !users.isEmpty()){
			for (User user : users) {
				userStatusConvert(user);
			}
		}
	}
}
