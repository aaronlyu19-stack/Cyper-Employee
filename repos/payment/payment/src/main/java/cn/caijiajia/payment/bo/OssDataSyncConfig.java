package cn.caijiajia.payment.bo;

import cn.caijiajia.payment.common.enums.SyncDataProcessorEnum;
import lombok.Data;

import java.util.List;

/**
 * @Description:OssDataSyncJob 的配置信息
 *
 * @Author: caijiajia
 * @CreateTime: 2020-05-09
 */
@Data
public class OssDataSyncConfig {

    /**
     * 同步数据处理器
     */
    SyncDataProcessorEnum syncDataProcessorEnum;

    /**
     * key列表,用于手动补偿
     */
    List<String> keyList;

}
