/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.WeixinUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author Elliott
 *
 */
public interface ThirdPartyWxFollowAndBindMapper {

	String getUidByUnionId(@Param("unionId") String unionId, @Param("bindStatus") Integer bindStatus);

	String getOpenIdByUidAndBindFrom(@Param("uid") String uid, @Param("bindFrom") String bindFrom);

	String getOpenIdByUnionIdAndBindFrom(@Param("unionId") String unionId, @Param("bindFrom") String bindFrom);

	WeixinUser getByOpenId(String openId);

	WeixinUser getWinxinUserByOpenId(String openId);

	List<String> getBindFromByUid(@Param("uid") String uid, @Param("bindStatus") Integer bindStatus);

	List<Map<String, String>> getBindFollowFromByUid(@Param("uid") String uid);

	int countBindByUidAndBindFrom(@Param("uid") String uid, @Param("bindFrom") String bindFrom, @Param("bindStatus") Integer bindStatus);

	int countHbBindByUidAndBindFrom(@Param("uid") String uid, @Param("bindFroms") List<String> bindFroms, @Param("bindStatus") Integer bindStatus);

	int countFollowedHbWeixin(@Param("uid") String uid, @Param("bindFrom") String bindFrom);

	int countWxBindStatus(@Param("uid") String uid, @Param("bindStatus") Integer bindStatus);

	List<String> getOpenidByUid(@Param("uid") String uid);

	List<WeixinUser> selectByUnionIds(@Param("unionIds") List<String> unionIds);

	List<WeixinUser> selectByUid(@Param("uid") String uid);

	String getFollowInfoByOpenidAndAppId(@Param("openId") String openId, @Param("appId") String appId);

}
