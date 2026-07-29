/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.common.req;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * IP聚集查询请求参数
 *
 * @author wuyichao
 * @date 2026/02/03
 */
@Data
public class IpAggregationQueryRequest {

	/**
	 * IP地址
	 */
	@NotBlank(message = "IP地址不能为空")
	private String ip;

	/**
	 * 用户UID
	 */
	@NotBlank(message = "用户UID不能为空")
	private String uid;
}
