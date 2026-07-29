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

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Mybatis mapper for user_mobile_hash table.
 *
 * @author Elliott
 *
 */
public interface UserMobileHashMapper {

	List<String> getExistActivatedMobiles(@Param("mobiles") List<String> mobiles);

	List<String> getExistMobileHashes(@Param("mobileHashes") List<String> mobileHashes);

	String getUidByMobileHash(@Param("mobileHash") String mobileHash);

	int save(@Param("mobileHash") String mobileHash, @Param("uid") String uid, @Param("mobile") String mobile);

	int saveOrUpdate(@Param("mobile") String mobile, @Param("uid") String uid);

	int deleteByUid(@Param("uid") String uid);
}
