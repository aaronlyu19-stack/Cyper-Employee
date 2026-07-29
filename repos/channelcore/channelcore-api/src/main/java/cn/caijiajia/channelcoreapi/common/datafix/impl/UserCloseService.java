package cn.caijiajia.channelcoreapi.common.datafix.impl;

import cn.caijiajia.channelcoreapi.constants.datafix.DealStatus;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseBo;
import cn.caijiajia.channelcoreapi.repository.po.DataRepairRecord;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * <p>
 * Copyright (C) 2025/11/14 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/11/14 9:45
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 数禾用户注销服务实现
 * @datetime 2025/11/14 9:45
 **/
@Slf4j
@Service
public class UserCloseService extends AbstractUserCloseService {

    private static final String FILE_NAME = "ads_app_recon.db/ads_app_recon_zhx_user_close_oss";

    private static final List<String> FIELD_FORMAT_SAMPLE_LIST = Arrays.asList(
            "uid",
            "channel",
            "cuid"
    );

    @Autowired
    private UserService userService;

    @Override
    public String getBizKey() {
        return "SHHB_USER_CLOSE";
    }

    @Override
    protected String getDefaultFileName() {
        return FILE_NAME;
    }

    @Override
    protected List<String> getFieldFormatList() {
        return FIELD_FORMAT_SAMPLE_LIST;
    }

    @Override
    protected void closeUser(String uid, String channel, DataRepairRecord dataRepairRecord, long recordNumber) {
        try {
            log.info("数禾用户注销开始，uid:{}, channel:{}, recordNumber:{}", uid, channel, recordNumber);
            UserCloseBo userCloseBo = new UserCloseBo();
            userCloseBo.setChannel(channel);
            userCloseBo.setUid(uid);
            userCloseBo.setRequestSerial(UUID.randomUUID().toString());
            userService.checkAndCloseUser(userCloseBo);
            dataRepairRecordRepository.update(dataRepairRecord, DealStatus.SUCCESS, null);
            log.info("数禾用户注销完成，uid:{}, channel:{}, recordNumber:{}",
                    uid, channel, recordNumber);
        } catch (Exception e) {
            dataRepairRecordRepository.update(dataRepairRecord, DealStatus.FAILED, e.getMessage());
            log.error("数禾用户注销异常，uid:{}, channel:{}, recordNumber:{}",
                    uid, channel, recordNumber, e);
        }

    }
}
