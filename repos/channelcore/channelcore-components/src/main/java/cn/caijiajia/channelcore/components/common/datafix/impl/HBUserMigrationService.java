package cn.caijiajia.channelcore.components.common.datafix.impl;


import cn.caijiajia.channelcore.components.common.BaseTxService;
import cn.caijiajia.channelcore.components.common.datafix.IDataFixService;
import cn.caijiajia.channelcore.components.common.datamigrate.DataMigrateTaskService;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.DataMigrateDetailStatus;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.TaskType;
import cn.caijiajia.channelcore.components.domain.user.UserFixInfoBO;
import cn.caijiajia.channelcore.components.service.credit.CreditConverter;
import cn.caijiajia.channelcore.components.service.user.UserConverter;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.repository.entity.DataMigrateDetail;
import cn.caijiajia.channelcore.repository.entity.UserApply;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.settlerule.UserApplyRepo;
import cn.caijiajia.channelcore.repository.settlerule.UserRepo;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还享花存量开户删除
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Service
public class HBUserMigrationService implements IDataFixService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private CreditConverter creditConverter;

    @Autowired
    private UserConverter userConverter;

    @Autowired
    private UserApplyRepo userApplyRepo;

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                log.info("start process,detail:{}", detail);
                String dynamicFields = detail.getDynamicFields();
                UserFixInfoBO userFixInfoBO = getFrom(dynamicFields);
                // 订单uid修复数据
                this.process(userFixInfoBO);
                // 更新明细处理状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.updateSyncDataDetail(detail);
            } catch (Exception e) {
                log.warn("stmt setup delete error,uid：{}", detail.getUid(), e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.updateSyncDataDetail(detail);
            }
        });
    }

    @Override
    public TaskType getTaskType() {
        return TaskType.HB_DATA_MIGRATE;
    }

    /**
     * 解析数据
     *
     * @param dynamicFields json数据
     * @return info
     */
    public UserFixInfoBO getFrom(String dynamicFields) {
        String info = JSON.parseObject(dynamicFields).getString("dynamicFields");
        UserFixInfoBO userFixInfoBO = new UserFixInfoBO();
        String[] split = info.split("&");
        userFixInfoBO.setName(split[0]);
        userFixInfoBO.setMobile(split[1]);
        userFixInfoBO.setUid(split[2]);
        userFixInfoBO.setOpenId(split[3]);
        userFixInfoBO.setChannel(Constants.HB_ROUTENAME);
        return userFixInfoBO;
    }

    private void process(UserFixInfoBO userFixInfoBO) {
        // 插入user表
        UserInfo userInfo = userRepo.findOneByOpenIdChannel(Constants.HB_ROUTENAME, userFixInfoBO.getOpenId());
        if (null == userInfo) {
            userInfo = userConverter.converterUser(userFixInfoBO);
            userRepo.save(userInfo);
        }
        // 插入授信表
        // 2.检查记录是否存在
        UserApply userApplyExt = userApplyRepo.findByCuidAndChannel(userFixInfoBO.getChannel(), userFixInfoBO.getOpenId());
        if (userApplyExt == null) {
            UserApply userApply = creditConverter.convertUserApply(userFixInfoBO);
            userApplyRepo.save(userApply);
        }
    }

}
