/**
 * Caijiajia confidential
 *
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 *
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.User;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * Mybatis mapper for user table.
 *
 * @author Elliott
 *
 */
public interface UserMapper {

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobile mobile
	 * @return User
	 */
	User findOneByMobile(@Param("mobile") String mobile);
	List<User> findOneByMobileNewLogic(@Param("mobile") String mobile);


	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobile mobile
	 * @return User
	 */
	User findOne(@Param("mobile") String mobile);
	List<User> findOneNewLogic(@Param("mobile") String mobile);


	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobiles mobiles
	 * @return List<String>
	 */
	List<String> findUidsByMobiles(@Param("mobiles") List<String> mobiles);
	List<User> findByMobilesNewLogic(@Param("mobiles") List<String> mobiles);


	/**
	 * 更新注销用户手机号
	 * 
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobile mobile
	 * @param newMobile newMobile
	 * @return return
	 */
	int updateClosedUserMobile(@Param("mobile") String mobile, @Param("newMobile") String newMobile);
	int updateClosedUserMobileNewLogic(@Param("uid") String uid, @Param("newMobile") String newMobile);


	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobile mobile
	 * @return User
	 */
	User findOneByMobileWithAllStatus(@Param("mobile") String mobile);
	List<User> findOneByMobileWithAllStatusNewLogic(@Param("mobile") String mobile);


	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobiles mobiles
	 * @return int
	 */
	int closeAccountByMobileBatch(@Param("mobiles") List<String> mobiles);


	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobile mobile
	 * @return List<User>
	 */
	List<User> findClosedUserByMobile(@Param("mobile") String mobile);
	List<User> findClosedUserByMobileNewLogic(@Param("mobile") String mobile);


	/**
	 * 修改手机更新已注册用户的手机号和状态
	 *
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param fromMobile fromMobile
	 * @param toMobile toMobile
	 * @return int
	 */
	int updateRegistedUserChangeMobile(@Param("fromMobile") String fromMobile, @Param("toMobile") String toMobile);
	/**
	 * 修改手机更新已注册用户的手机号和状态
	 *
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @param toMobile toMobile
	 * @return return
	 */
	int updateRegistedUserChangeMobileNewLogic(@Param("uid") String uid, @Param("toMobile") String toMobile);


	/**
	 * 修改手机更新已注册用户的手机号和状态
	 *
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param fromMobile fromMobile
	 * @param toMobile toMobile
	 * @return return
	 */
	int updateRegistedUserApiReplace(@Param("fromMobile") String fromMobile, @Param("toMobile") String toMobile);
	/**
	 * 修改手机更新已注册用户的手机号和状态
	 *
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @param toMobile toMobile
	 * @return return
	 */
	int updateRegistedUserApiReplaceNewLogic(@Param("uid") String uid, @Param("toMobile") String toMobile);

	/**
	 * 修改用户的状态
	 *
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @param status status
	 * @return 数量
	 */
	int updateStatusByUid(@Param("uid") String uid, @Param("status") String status);

	/**
	 * 最后一次更改的手机号
	 *
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobile mobile
	 * @return String
	 */
	String findLastChangeMobile(@Param("mobile") String mobile);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param likeMobile likeMobile
	 * @return List<User>
	 */
	List<User> findByMobileLike(@Param("likeMobile")String likeMobile);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @return User
	 */
	User findOneByUid(@Param("uid") String uid);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param user user
	 * @return int
	 */
	int save(User user);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param user user
	 * @return int
	 */
	int saveUserExtendInfo(User user);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param user user
	 * @return int
	 */
	int updateUserExtendInfo(User user);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @return int
	 */
	int countUserExtendInfo(@Param("uid") String uid);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @param mobile mobile
	 * @return int
	 */
	int updateMobile(@Param("uid") String uid, @Param("mobile") String mobile);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @param firstCjjId firstCjjId
	 * @return int
	 */
	int saveFirstCjjIdIfNotYet(@Param("uid") String uid, @Param("firstCjjId") String firstCjjId);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @param firstLoginAt firstLoginAt
	 * @return int
	 */
	int saveFirstLoginAtIfNotYet(@Param("uid") String uid, @Param("firstLoginAt") Date firstLoginAt);

	/**
	 * 暂时限制只支持更新头像链接，昵称和签名。其他非空字段会被过滤
	 *
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param user user
	 * @return int
	 */
	int updateUserProfile(User user);

	/**
	 * 只获取基本的用户信息，目前包括昵称和头像
	 *
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @return User
	 */
	User getUserBasic(@Param("uid") String uid);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 */
	void updateUserStatusNull(@Param("uid") String uid);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uids uids
	 * @return int
	 */
	int updateUserStatusClosedByUidBatch(@Param("uids") List<String> uids);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobiles mobiles
	 * @return int
	 */
	int updateUserStatusClosedByMobileBatch(@Param("mobiles") List<String> mobiles);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uids uids
	 * @return int
	 */
	int closeAccountByUidsBatch(@Param("uids") Collection<String> uids);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param date date
	 * @param start start
	 * @param limitSize limitSize
	 * @return List<String>
	 */
	List<String> selectUidsByPage(@Param("date") Date date, @Param("start") Integer start, @Param("limitSize") Integer limitSize);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @param limitSize limitSize
	 * @return List<User>
	 */
	List<User> selectUserByBatch(@Param("uid") String uid, @Param("limitSize") Integer limitSize);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param uid uid
	 * @return int
	 */
	int deleteByUid(@Param("uid") String uid);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param status status
	 * @param likeMobile likeMobile
	 * @return List<User>
	 */
	List<User> findByStatusAndMobileLike(@Param("status") String status, @Param("likeMobile") String likeMobile);

	/**
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
	 * @param mobile mobile
	 * @return List<User>
	 */
    List<User> findALLByMobileLike(@Param("mobile") String mobile);
	/**
     * 查询首登时间为空的用户
     *
	 * service不要直接调用mapper，
	 * 要经过 UserDao->UserDaoMobileProxy 两层
     * @param limitCount 查询数量
     * @param startDate  创建时间起始时间
     * @param endDate    创建时间结束时间
     * @return List<User>
     */
    List<User> findAllNonFirstLoginAtBeforeAt(@Param("limitCount") int limitCount, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

	/**
	 * 根据uid列表查询用户信息
	 * @param uids uids列表
	 * @return List<User>
	 */
	List<User> findListByUids(@Param("uids") Collection<String> uids);


	/**
	 * 通过uid更新手机号、状态
	 * @param uid uid
	 * @param mobile mobile
	 * @param status status
	 */
	 Integer updateUserMobileAndStatusByUid(@Param("uid")String uid, @Param("mobile")String mobile, @Param("status")String status);

}
