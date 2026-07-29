/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2018 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.consumer;

import cn.caijiajia.user.service.ThirdIdsRecordProxyService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 接收抖音私信消息
 */
@Component
@Slf4j
public class DouyinSiXinConsumer {
	@Autowired
	private ThirdIdsRecordProxyService thirdIdsRecordProxyService;

	public void receiveDouyinSiXinMsg(@Payload String message) {
		log.info("接收到receiveDouyinSiXinMsg消息：{}", message);
		if (StringUtils.isBlank(message)) {
			log.error("receiveDouyinSiXinMsg is null");
			return;
		}
		try {
			JSONObject jsonObject = JSONObject.parseObject(message);
			if(Objects.equals(jsonObject.getString("event"),"im_authorize")){
				thirdIdsRecordProxyService.saveOrUpdateDouyinSiXinBindStatus(JSONObject.parseObject(message));
			}
		} catch (Exception e) {
			log.error("receiveDouyinSiXinMsg error." + message, e);
		}
	}

}
