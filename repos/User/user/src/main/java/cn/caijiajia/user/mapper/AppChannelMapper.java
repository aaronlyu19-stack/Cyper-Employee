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

import cn.caijiajia.user.domain.AppChannel;
import org.apache.ibatis.annotations.Param;

/**
 * @author Elliott
 *
 */
public interface AppChannelMapper {
	
	int save(AppChannel appChannel);
	
	AppChannel getAppChannelByCjjIdAndAppName(@Param("cjjId") String cjjId, @Param("appName") String appName);

	AppChannel getAppChannelByTdIdAndAppName(@Param("tdid") String cjjId, @Param("appName") String appName);
}
