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

import cn.caijiajia.user.domain.AppAction;
import org.apache.ibatis.annotations.Param;

/**
 * @author Elliott
 *
 */
public interface AppActionMapper {

	AppAction select(@Param("cjjId") String cjjId, @Param("action") String action);
	
	int saveOrUpdate(@Param("cjjId") String cjjId, @Param("action") String action, @Param("data") String data, @Param("retriesToday") int retriesToday);
}
