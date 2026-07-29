package cn.caijiajia.channelcoreapi.common.datafix.impl;

import cn.caijiajia.channelcoreapi.constants.datafix.DealStatus;
import cn.caijiajia.channelcoreapi.repository.po.DataRepairRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * <p>
 * Copyright (C) 2025/11/14 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/11/14 9:45
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 数禾用户映射关系注销服务实现
 * @datetime 2025/11/14 9:45
 **/
@Service
@Slf4j
public class UserMappingCloseService extends AbstractUserCloseService {

    private static final String FILE_NAME = "ads_app_recon.db/ads_app_recon_zhx_usermapping_close_oss";

    private static final List<String> FIELD_FORMAT_SAMPLE_LIST = Arrays.asList(
            "uid",
            "channel"
    );

    @Override
    public String getBizKey() {
        return "SHHB_USERMAPPING_CLOSE";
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
            userRepository.closed(channel, uid);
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
