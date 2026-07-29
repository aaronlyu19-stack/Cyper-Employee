/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * IP聚集查询响应结果
 *
 * @author wuyichao
 * @date 2026/02/03
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IpAggregationQueryResponse {

	/**
	 * IP地址
	 */
	private String ip;

	/**
	 * 不同用户数量（排除当前用户）
	 */
	private Integer distinctUserCount;

	/**
	 * 查询时间戳
	 */
	private Long queryTimestamp;

	/**
	 * 时间窗口描述
	 */
	private String timeWindow;
}
