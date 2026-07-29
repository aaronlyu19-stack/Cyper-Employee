package cn.caijiajia.user.service;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.user.bo.UserCloseEventBo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.Session;
import cn.caijiajia.user.mapper.SessionMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 用户注销（关闭）事件
 * @author : zds
 * @date : 2024/6/13 19:49
 */
@Service
public class UserCloseEventService {
	@Autowired
	private EventProducer eventProducer;

	@Autowired
	private SessionMapper sessionMapper;

	@Autowired
	private Configs configs;

	/**
	 * 发出用户注销（关闭）事件通知网关
	 * @param uid 用户uid
	 */
	public void sendUserCloseEvent(String uid) {
		List<Session> sessionByUid = sessionMapper.findSessionByUid(uid);
		if (!sessionByUid.isEmpty()) {
			sessionByUid.forEach(session -> {
				eventProducer.send(StringUtils.defaultString(configs.getTokenEventMap().get("usr_close_suc"), "usr_close_suc"), System.currentTimeMillis(), uid,
						UserCloseEventBo.builder().uid(uid).closeAt(new Date()).build()
				);
			});
		}
	}


}
