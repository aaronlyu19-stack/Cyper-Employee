/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author Elliott
 *
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WeixinUser {

	public static final String STATUS_FOLLOWING = "FOLLOWING";
	public static final String STATUS_UNFOLLOWED = "UNFOLLOWED";

	private Integer id;
	private String openId;
	private String unionId;
	private String bindFrom;
	private String uid;
	private String nickname;
	private String userInfo;
	private Date createdAt;
	private Date updatedAt;
	private String status;
	private Date firstFollowAt;
	private Date lastUnfollowAt;
	private Date bindAt;
	private Integer bindStatus;

}
