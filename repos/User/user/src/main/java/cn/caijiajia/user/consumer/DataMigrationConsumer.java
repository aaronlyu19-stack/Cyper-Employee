package cn.caijiajia.user.consumer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.dao.DataMigrationFailRecordDao;
import cn.caijiajia.user.domain.DataMigrationFailRecord;
import cn.caijiajia.user.job.DataMigrationIdProductionJob;
import cn.caijiajia.user.service.dataMigration.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * 数据迁移消费者
 */
@Component
@Slf4j
public class DataMigrationConsumer {
	@Autowired
	private MiniAppLoginBindDataMigrationHandler miniAppLoginBindDataMigrationHandler;
	@Autowired
	private AppWxLoginBindDataMigrationHandler appWxLoginBindDataMigrationHandler;
	@Autowired
	private WxFollowBindDataMigrationHandler wxFollowBindDataMigrationHandler;
	@Autowired
	private ThirdPartyPlatformInfoDeleteHandler thirdPartyPlatformInfoDeleteHandler;
	@Autowired
	private UserBindThirdPartyPlatformUserDeleteHandler userBindThirdPartyPlatformUserDeleteHandler;
	@Autowired
	private ThirdPartyPlatformUserFollowDeleteHandler thirdPartyPlatformUserFollowDeleteHandler;
	@Autowired
	private UserBindThirdPartyPlatformUserSetAppTypeHandler userBindThirdPartyPlatformUserSetAppTypeHandler;
	@Autowired
	private ThirdPartyPlatformInfoDeleteGzhHandler thirdPartyPlatformInfoDeleteGzhHandler;
	@Autowired
	private UserBindThirdPartyPlatformUserDeleteGzhHandler userBindThirdPartyPlatformUserDeleteGzhHandler;
	@Autowired
	private Configs configs;
	@Resource(name = "asyncRabbitTemplate")
	private CjjRabbitTemplate rabbitTemplate;

	@Autowired
	private DataMigrationFailRecordDao dataMigrationFailRecordDao;

	/**
	 * 接受数据迁移的id消息
	 *
	 * @param message message
	 */
	public void receiveDataMigrationMsg(@Payload String message) {
		DataMigrationIdProductionJob.DataMigrationIdDto dto = JSONObject.parseObject(message, DataMigrationIdProductionJob.DataMigrationIdDto.class);
		DataMigrationHandler dataMigrationHandler = selectDataMigrationHandler(dto);
		if (dataMigrationHandler != null) {
			try {
				// 处理速率调整。
				Map<String, Integer> dataMigrationRateMap = configs.getDataMigrationRateMap();
				// 获取处理速率
				Integer rate = dataMigrationRateMap.get(dto.getJobName() + ":" + dto.getTableName());
				if (rate == null) {
					// 未配置
					dataMigrationHandler.handler(dto);
				}else{
					// 计算概率
					int i = new Random().nextInt(100);
					if (i < rate) {
						// 正常处理
						dataMigrationHandler.handler(dto);
					}else{
						// 将数据重新发回mq
						rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_USER_DATA_MIGRATION_ID, null, dto);
					}
				}
			} catch (Exception e) {
				// 处理失败时，要存起来。
				log.info("receiveDataMigrationMsg处理失败", e);
				DataMigrationFailRecord dataMigrationFailRecord = new DataMigrationFailRecord();
				dataMigrationFailRecord.setDataId(dto.getId() + "");
				dataMigrationFailRecord.setJobNameAndTableName(dto.getJobName() + ":" + dto.getTableName());
				dataMigrationFailRecordDao.save(dataMigrationFailRecord);
			}
		} else {
			log.debug("receiveDataMigrationMsg，未获取到实现类");
		}
	}

	private DataMigrationHandler selectDataMigrationHandler(DataMigrationIdProductionJob.DataMigrationIdDto dto) {
		if (Objects.equals(dto.getJobName(), "miniAppLoginBindDataMigration") && Objects.equals(dto.getTableName(), "third_party_platform_user")) {
			return miniAppLoginBindDataMigrationHandler;
		} else if (Objects.equals(dto.getJobName(), "appLoginBindDataMigration") && Objects.equals(dto.getTableName(), "user_weixin_info")) {
			return appWxLoginBindDataMigrationHandler;
		} else if (Objects.equals(dto.getJobName(), "wxFollowAndBindDataMigration") && Objects.equals(dto.getTableName(), "user_weixin_new")) {
			return wxFollowBindDataMigrationHandler;
		}else if(Objects.equals(dto.getJobName(), "clearData") && Objects.equals(dto.getTableName(), "third_party_platform_info")){
			return thirdPartyPlatformInfoDeleteHandler;
		}else if(Objects.equals(dto.getJobName(), "clearData") && Objects.equals(dto.getTableName(), "user_bind_third_party_platform_user")){
		    return userBindThirdPartyPlatformUserDeleteHandler;
		}else if(Objects.equals(dto.getJobName(), "clearData") && Objects.equals(dto.getTableName(), "third_party_platform_user_follow")){
			return thirdPartyPlatformUserFollowDeleteHandler;
		}else if(Objects.equals(dto.getJobName(), "setDefaultValue") && Objects.equals(dto.getTableName(), "user_bind_third_party_platform_user")){
			return userBindThirdPartyPlatformUserSetAppTypeHandler;
		}else if(Objects.equals(dto.getJobName(), "clearGzhData") && Objects.equals(dto.getTableName(), "third_party_platform_info")){
			return thirdPartyPlatformInfoDeleteGzhHandler;
		}else if(Objects.equals(dto.getJobName(), "clearGzhData") && Objects.equals(dto.getTableName(), "user_bind_third_party_platform_user")){
			return userBindThirdPartyPlatformUserDeleteGzhHandler;
		}
		return null;
	}


}
