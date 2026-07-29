/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.common.resp;

import cn.caijiajia.user.common.constant.Meta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Elliott
 *
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MobileNextResp {
	
	private Meta.MobileNext next;
	/**
	 * 实名名字，next 为 ID_VERIFY 时返回, 脱敏
	 */
	private String realName;
	/**
	 * next 为 REGISTER,RESET_PWD 下返回，动码序列号
	 */
	private String seqNo;
	/**
	 * next 为 REGISTER,RESET_PWD下返回，动码长度
	 */
	private Integer vcodeLen;
	/**
	 * tip
	 */
	private String tip;

}
