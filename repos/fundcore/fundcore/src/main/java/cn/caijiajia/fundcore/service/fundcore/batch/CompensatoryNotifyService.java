package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.fundcore.job.offlineRepay.dto.CompensatoryNotifyDto;

import java.util.Date;

/**
 * 贷后数据通知接口
 * @author wwy
 * @since 2025/11/18
 */
public interface CompensatoryNotifyService {

    void execute(Date date);
}
