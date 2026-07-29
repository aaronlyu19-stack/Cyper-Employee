package cn.caijiajia.user.service.dataMigration;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.constants.BindStatusEnum;
import cn.caijiajia.user.constants.ThirdPartyPlatformAppTypeEnum;
import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.mapper.ThirdPartyPlatformInfoMapper;
import cn.caijiajia.user.mapper.ThirdPartyPlatformUserMapper;
import cn.caijiajia.user.mapper.UserBindThirdPartyPlatformUserMapper;
import cn.caijiajia.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 小程序登录绑定数据迁移handler
 */
@Service
@Slf4j
public class MiniAppLoginBindDataMigrationHandler implements DataMigrationHandler {

	@Autowired
	private ThirdPartyPlatformUserMapper thirdPartyPlatformUserMapper;

	@Autowired
	private ThirdPartyPlatformInfoMapper thirdPartyPlatformInfoMapper;

	@Autowired
	private UserBindThirdPartyPlatformUserMapper userBindThirdPartyPlatformUserMapper;

	@Autowired
	private UserService userService;

	@Autowired
	private DistributedLock distributedLock;

	/**
	 * 小程序登录绑定数据迁移
	 *
	 * @param dto 数据id对象
	 */
	@Override
	public void handler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		ThirdPartyPlatformUser thirdPartyPlatformUser = thirdPartyPlatformUserMapper.selectByPrimaryKey(dto.getId());
		if (thirdPartyPlatformUser != null) {

			try {
				distributedLock.lock("MiniAppLoginBindDataMigrationHandler" + thirdPartyPlatformUser.getOpenId());
				// 根据openid，再取一次，有极少量的数据openid重复了。
				ThirdPartyPlatformUserExample thirdPartyPlatformUserExample = new ThirdPartyPlatformUserExample();
				thirdPartyPlatformUserExample.createCriteria().andOpenIdEqualTo(thirdPartyPlatformUser.getOpenId());
				List<ThirdPartyPlatformUser> thirdPartyPlatformUsers = thirdPartyPlatformUserMapper.selectByExample(thirdPartyPlatformUserExample);
				// 取创建时间最新的一条
				thirdPartyPlatformUsers.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));
				if (!thirdPartyPlatformUsers.isEmpty()) {
					ThirdPartyPlatformUser thirdPartyPlatformUser1 = thirdPartyPlatformUsers.get(0);


					// 迁移到新表ThirdPartyPlatformInfo
					ThirdPartyPlatformInfoExample thirdPartyPlatformInfoExample = new ThirdPartyPlatformInfoExample();
					thirdPartyPlatformInfoExample.createCriteria()
							.andThirdPartyPlatformEqualTo(thirdPartyPlatformUser1.getThirdPartyPlatform())
							.andAppTypeEqualTo(thirdPartyPlatformUser1.getAppType())
							.andOpenIdEqualTo(thirdPartyPlatformUser.getOpenId());

					List<ThirdPartyPlatformInfo> thirdPartyPlatformInfos = thirdPartyPlatformInfoMapper.selectByExample(thirdPartyPlatformInfoExample);
					if (thirdPartyPlatformInfos.isEmpty()) {
						ThirdPartyPlatformInfo thirdPartyPlatformInfo = new ThirdPartyPlatformInfo();
						BeanUtils.copyProperties(thirdPartyPlatformUser1, thirdPartyPlatformInfo);
						thirdPartyPlatformInfo.setId(null);
						thirdPartyPlatformInfoMapper.insertSelective(thirdPartyPlatformInfo);
					}else{
						ThirdPartyPlatformInfo thirdPartyPlatformInfo = thirdPartyPlatformInfos.get(0);
						Long id = thirdPartyPlatformInfo.getId();
						BeanUtils.copyProperties(thirdPartyPlatformUser1, thirdPartyPlatformInfo);
						thirdPartyPlatformInfo.setId(id);
						thirdPartyPlatformInfoMapper.updateByPrimaryKeySelective(thirdPartyPlatformInfo);
					}


					if(Objects.equals(thirdPartyPlatformUser1.getAppType(),ThirdPartyPlatformAppTypeEnum.MINI_APP.name())
							&& StringUtils.isNotBlank(thirdPartyPlatformUser1.getUid())){
						// 小程序、并且uid不为空，迁移到绑定表
						// 如果用户不可用，迁移成解绑状态
						// 如果用户可用，迁移成绑定状态
						UserVo userInfo = null;
						try {
							userInfo = userService.getUserInfo(thirdPartyPlatformUser1.getUid());
						} catch (Exception e) {
							log.info("MiniAppLoginBindDataMigrationHandler，uid对应的用户不存在：{}", thirdPartyPlatformUser1.getUid());
						}

						String bindStatus;
						if (userInfo == null || userInfo.getUserAvailable() == Boolean.FALSE) {
							// 解绑状态
							bindStatus = BindStatusEnum.UNBIND.name();
						} else {
							// 绑定状态
							bindStatus = BindStatusEnum.BIND.name();
						}


						UserBindThirdPartyPlatformUserExample userBindThirdPartyPlatformUserExample = new UserBindThirdPartyPlatformUserExample();
						userBindThirdPartyPlatformUserExample.createCriteria()
								.andAppTypeEqualTo(ThirdPartyPlatformAppTypeEnum.MINI_APP.name())
								.andOpenIdEqualTo(thirdPartyPlatformUser.getOpenId());

						List<UserBindThirdPartyPlatformUser> userBindThirdPartyPlatformUsers = userBindThirdPartyPlatformUserMapper.selectByExample(userBindThirdPartyPlatformUserExample);
						UserBindThirdPartyPlatformUser userBindThirdPartyPlatformUser = null;
						if (!userBindThirdPartyPlatformUsers.isEmpty()) {
							userBindThirdPartyPlatformUser = userBindThirdPartyPlatformUsers.get(0);
						}
						if (userBindThirdPartyPlatformUser == null) {
							// 绑定关系不存在，则插入。
							UserBindThirdPartyPlatformUser forUpdate = new UserBindThirdPartyPlatformUser();
							forUpdate.setThirdPartyPlatform(thirdPartyPlatformUser1.getThirdPartyPlatform());
							forUpdate.setAppType(thirdPartyPlatformUser1.getAppType());
							forUpdate.setUid(thirdPartyPlatformUser1.getUid());
							forUpdate.setOpenId(thirdPartyPlatformUser1.getOpenId());
							forUpdate.setBindStatus(bindStatus);
							forUpdate.setBindAt(thirdPartyPlatformUser1.getUpdatedAt());
							forUpdate.setCreatedAt(forUpdate.getCreatedAt());
							forUpdate.setUpdatedAt(forUpdate.getUpdatedAt());
							userBindThirdPartyPlatformUserMapper.insertSelective(forUpdate);
						} else {
							// 如果存在，理论上应该是一致的。
							if (!Objects.equals(thirdPartyPlatformUser1.getUid(), userBindThirdPartyPlatformUser.getUid())) {
								log.info("迁移过程中，发现uid不一致id1：{}，id2：{}", thirdPartyPlatformUser1.getId(), userBindThirdPartyPlatformUser.getId());
							}
						}
					}
				}
			} finally {
				distributedLock.unlock("MiniAppLoginBindDataMigrationHandler" + thirdPartyPlatformUser.getOpenId());
			}
		}
	}
}
