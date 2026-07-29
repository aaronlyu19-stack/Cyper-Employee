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

import cn.caijiajia.user.domain.App;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Martin
 *
 */
public interface AppMapper {

	List<App> getAppsByCjjId(@Param("cjjId") String cjjId);

	App getLastAppByCjjId(@Param("cjjId") String cjjId);

	App getAppByCjjId(@Param("cjjId") String cjjId, @Param("appName") String appName);

	App getAppByCjjIdAndAppName(@Param("cjjId") String cjjId, @Param("appName") String appName);

	void addApp(App app);
 
	void updateApp(App app);
	
	int countApp(@Param("idfa") String idfa, @Param("appName") String appName);

	int countAppLimit2(@Param("idfa") String idfa, @Param("appName") String appName);
}
