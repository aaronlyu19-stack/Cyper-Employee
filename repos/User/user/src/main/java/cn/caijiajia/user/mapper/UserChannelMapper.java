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

import cn.caijiajia.user.domain.UserChannel;
import org.apache.ibatis.annotations.Select;

/**
 * @author Elliott
 *
 */
public interface UserChannelMapper {
	
	int save(UserChannel userChannel);

	String getUserChannel(String uid);

	UserChannel getUserChannelByUid(String uid);

	int updateByUid(UserChannel userChannel);

	@Select("select count(1) from user_channel where uid = #{0}")
	Integer countUser(String uid);

}
