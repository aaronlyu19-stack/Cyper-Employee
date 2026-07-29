/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserLoginRecord;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Created by Harry on 2017/6/19.
 */
public interface UserLoginRecordMapper {

    void saveLoginRecord(UserLoginRecord userLoginRecord);

    UserLoginRecord getLatestByUidAndAppName(@Param("uid") String uid, @Param("appName") String appName);

    UserLoginRecord getFirstLoginRecord(@Param("uid") String uid, @Param("appName") String appName);

    UserLoginRecord getExactFirstLoginRecord(@Param("uid") String uid, @Param("appNameList") List<String> appNameList);

    UserLoginRecord getFuzzyFirstLoginRecord(@Param("uid") String uid, @Param("appName") String appName);

    int cleanUserLoginRecord(@Param("uid") String uid, @Param("appName") String appName, @Param("minId") long minId
            , @Param("minTime") Date minTime, @Param("deleteNum") int deleteNum);

    List<Map<String, Object>> countByUidAndAppNameAndDate(@Param("uid") String uid, @Param("minTime") Date minTime);

    Map<String, Long> selectMinAndMaxId(@Param("uid") String uid, @Param("appName") String appName);

    int deleteUserLoginRecord(@Param("uid") String uid, @Param("appName") String appName, @Param("minId") long minId, @Param("maxId") long maxId, @Param("minTime") Date minTime, @Param("deleteNum") int deleteNum);

    Integer checkFirstAppLoginRecord(@Param("uid") String uid, @Param("appName") String appName, @Param("fuzzyAppName") String fuzzyAppName);

    int deleteByUid(@Param("uid") String uid);

    UserLoginRecord getFirstLoginByUid(@Param("uid") String uid);

    List<UserLoginRecord> selectByUid(@Param("uid") String uid);

    List<UserLoginRecord> selectHbByUid(@Param("uid") String uid);

    UserLoginRecord selectLastNoHbByUid(@Param("uid") String uid);

    UserLoginRecord selectOneByUidAndWeappAndLast3(@Param("uid") String uid);

    List<UserLoginRecord> firstLoginByChannel(@Param("uid") String uid);

    UserLoginRecord lastLoginRecord(@Param("uid") String uid);
}