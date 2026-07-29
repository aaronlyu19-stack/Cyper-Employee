package cn.caijiajia.user.consumer;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.domain.UserChannel;
import cn.caijiajia.user.event.RegisterEvent;
import cn.caijiajia.user.mapper.UserChannelMapper;
import cn.caijiajia.user.service.UserChangeLogService;
import cn.caijiajia.user.service.UserRegistryService;
import cn.caijiajia.user.service.UserService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 注册事件监听
 * @author yude
 */
@Slf4j
@Component
public class RegisterEventListener {
	@Autowired
	private UserChangeLogService userChangeLogService;

	@Autowired
	private UserChannelMapper userChannelMapper;

	@EventListener
	public void userChangeLog(RegisterEvent event) {
		userChangeLogService.registerChangeLog(event);
	}

	/**
	 * 记录用户注册事件
	 * @param event 注册事件
	 */
	@EventListener
	public void recordUserRegister(RegisterEvent event) {
		recordClaudeRegister(event);
	}

	/**
	 * 记录特定渠道来源的注册数据
	 *
	 * @param event event
	 */
	public void recordClaudeRegister(RegisterEvent event) {
		try {
			log.info("记录特定渠道来源的注册数据,{}",JSON.toJSONString(event));
			// 如果是特定来源的数据，需要保存进数据库
			if (org.apache.commons.lang3.StringUtils.isNotEmpty(event.getChannel())) {
				UserChannel userChannel = new UserChannel();
				userChannel.setUid(event.getUid());
				userChannel.setChannel(event.getChannel());
				userChannel.setMobile(event.getMobile());
				userChannel.setFromAppName(ParameterThreadLocal.getRequestChannel());
				String channelDb = userChannelMapper.getUserChannel(event.getUid());
				if (StringUtils.isNotEmpty(channelDb)) {
					userChannelMapper.updateByUid(userChannel);
				} else {
					userChannelMapper.save(userChannel);
				}
			}
		} catch (Exception e) {
			log.warn("记录特定渠道来源的注册数据异常，参数为:{}", JSON.toJSONString(event), e);
		}
	}


}
