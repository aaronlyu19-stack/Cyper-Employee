package cn.caijiajia.user.service;

import cn.caijiajia.user.common.resp.UserDelRsp;
import cn.caijiajia.user.domain.UserDeletedBackup;
import cn.caijiajia.user.feignDelegate.PersonasFeignDelegator;
import cn.caijiajia.user.mapper.UserDeletedBackupMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户删除备份表
 * @author : zds
 * @date : 2024/6/22 15:42
 */
@Service
public class UserDeletedBackupService {

	@Autowired
	private UserDeletedBackupMapper userDeletedBackupMapper;

	@Autowired
	private PersonasFeignDelegator personasFeignDelegator;

	/**
	 * 将personas中备份的删除的用户，迁移到user系统中。
	 */
	@Transactional(rollbackFor = Exception.class)
	public void userDelTransferToUserDeletedBackup() {
		List<UserDelRsp> allUserDel = personasFeignDelegator.getALLUserDel();

		for (UserDelRsp userDelRsp : allUserDel) {
			UserDeletedBackup userDeletedBackup = new UserDeletedBackup();
			userDeletedBackup.setUid(userDelRsp.getUid());
			// 老表为空
			userDeletedBackup.setMobile("");
			// 老表可能为空
			userDeletedBackup.setOperatorUid(userDelRsp.getOperatorUid() == null ? "" : userDelRsp.getOperatorUid());
			// 老表可能为空
			userDeletedBackup.setRegisterAt(userDelRsp.getRegisterAt() == null ? userDelRsp.getCreatedAt() : userDelRsp.getRegisterAt());
			userDeletedBackup.setCreatedAt(userDelRsp.getCreatedAt());
			userDeletedBackup.setUpdatedAt(userDelRsp.getUpdatedAt());
			userDeletedBackupMapper.insertSelective(userDeletedBackup);
		}

	}
}
