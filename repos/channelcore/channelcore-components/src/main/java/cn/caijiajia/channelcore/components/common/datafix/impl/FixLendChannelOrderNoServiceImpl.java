package cn.caijiajia.channelcore.components.common.datafix.impl;


import cn.caijiajia.channelcore.components.common.BaseTxService;
import cn.caijiajia.channelcore.components.common.datafix.IDataFixService;
import cn.caijiajia.channelcore.components.common.datamigrate.DataMigrateTaskService;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.DataMigrateDetailStatus;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.TaskType;
import cn.caijiajia.channelcore.components.domain.fix.LendOrderNoFixBO;
import cn.caijiajia.channelcore.repository.entity.DataMigrateDetail;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 修复订单记录渠道订单号
 *
 * @author wangtaotao
 * @date in 2024/8/21 18:57
 */
@Service
public class FixLendChannelOrderNoServiceImpl implements IDataFixService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @Autowired
    private LendOrderRepo lendOrderRepo;

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                log.info("start FixLendChannelOrderNo, detail:{}", detail);
                String dynamicFields = detail.getDynamicFields();
                LendOrderNoFixBO lendOrderNoFixBO = this.getFrom(dynamicFields);
                // 更新渠道订单号
                LendOrder lendOrder = lendOrderRepo.findOneByChannelAndOrderNo(lendOrderNoFixBO.getChannel(), lendOrderNoFixBO.getOrderNo());
                if (lendOrder == null) {
                    String message = String.format("FixLendChannelOrderNo ignore by lendOrderList empty %s,%s", lendOrderNoFixBO.getChannel(), lendOrderNoFixBO.getOrderNo());
                    detail.setComment(StringUtils.substring(message, 0, 500));
                    detail.setHandleStatus(DataMigrateDetailStatus.IGNORE.name());
                    dataMigrateTaskService.updateSyncDataDetail(detail);
                    return;
                }
                lendOrder.setChannelOrderNo(lendOrderNoFixBO.getChannelOrderNo());
                lendOrderRepo.updateByPrimaryKey(lendOrder);
                // 更新明细处理状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.updateSyncDataDetail(detail);
            } catch (Exception e) {
                log.warn("FixLendChannelOrderNo error,uid：{}", detail.getUid(), e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.updateSyncDataDetail(detail);
            }
        });
    }

    @Override
    public TaskType getTaskType() {
        return TaskType.FIX_LEND_CHANNEL_ORDER_NO;
    }

    /**
     * 解析数据
     *
     * @param dynamicFields json数据
     * @return LendOrderNoFixBO
     */
    public LendOrderNoFixBO getFrom(String dynamicFields) {
        return JSON.parseObject(dynamicFields, LendOrderNoFixBO.class);
    }

}
