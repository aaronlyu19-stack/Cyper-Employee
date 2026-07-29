package cn.caijiajia.channelcore.components.common.datafix.impl;


import cn.caijiajia.channelcore.components.common.BaseTxService;
import cn.caijiajia.channelcore.components.common.datafix.IDataFixService;
import cn.caijiajia.channelcore.components.common.datamigrate.DataMigrateTaskService;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.DataMigrateDetailStatus;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.TaskType;
import cn.caijiajia.channelcore.components.domain.fix.SyncFocusLoanLendBO;
import cn.caijiajia.channelcore.repository.entity.DataMigrateDetail;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderExtRepo;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 同步还呗FocusLoan订单记录
 *
 * @author wangtaotao
 * @date in 2024/8/21 18:57
 */
@Service
public class SyncFocusLoanLendServiceImpl implements IDataFixService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @Autowired
    private LendOrderRepo lendOrderRepo;
    @Autowired
    private LendOrderExtRepo lendOrderExtRepo;

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                log.info("start SyncFocusLoanLend, detail:{}", detail);
                String dynamicFields = detail.getDynamicFields();
                SyncFocusLoanLendBO lendOrderNoFixBO = this.getFrom(dynamicFields);
                final LendOrder lendOrder = convertLendOrder(lendOrderNoFixBO);
                final LendOrderExt lendOrderExt = convertLendOrderExt(lendOrderNoFixBO);
                // 保存或更新订单数据
                LendOrder order = lendOrderRepo.findOneByChannelAndOrderNo(lendOrderNoFixBO.getChannel(), lendOrderNoFixBO.getOrderNo());
                if (order != null) {
                    lendOrder.setId(order.getId());
                    lendOrderRepo.updateByPrimaryKey(lendOrder);
                } else {
                    lendOrderRepo.save(lendOrder);
                }
                final LendOrderExt orderExt = lendOrderExtRepo.findOneByChannelAndOrderNo(lendOrderNoFixBO.getChannel(), lendOrderNoFixBO.getOrderNo());
                if (orderExt != null) {
                    lendOrderExt.setId(orderExt.getId());
                    lendOrderExtRepo.updateByPrimaryKey(lendOrderExt);
                } else {
                    lendOrderExtRepo.save(lendOrderExt);
                }
                // 更新明细处理状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.updateSyncDataDetail(detail);
            } catch (Exception e) {
                log.warn("SyncFocusLoanLend error,uid：{}", detail.getUid(), e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.updateSyncDataDetail(detail);
            }
        });
    }

    private LendOrderExt convertLendOrderExt(SyncFocusLoanLendBO lendOrderNoFixBO) {
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial(lendOrderNoFixBO.getSerial());
        lendOrderExt.setChannel(lendOrderNoFixBO.getChannel());
        lendOrderExt.setUid(lendOrderNoFixBO.getUid());
        lendOrderExt.setInnerSerial(lendOrderNoFixBO.getInnerSerial());
        lendOrderExt.setOrderNo(lendOrderNoFixBO.getOrderNo());
        lendOrderExt.setBusinessType(lendOrderNoFixBO.getBusinessType());
        lendOrderExt.setBank(lendOrderNoFixBO.getBank());
        lendOrderExt.setAssetId(lendOrderNoFixBO.getAssetId());
        lendOrderExt.setStatus(lendOrderNoFixBO.getStatus());
        lendOrderExt.setMessage(lendOrderNoFixBO.getMessage());
        lendOrderExt.setCreatedAt(convert2Date(lendOrderNoFixBO.getCreatedAt()));
        lendOrderExt.setUpdatedAt(convert2Date(lendOrderNoFixBO.getUpdatedAt()));
        lendOrderExt.setTradeModel(lendOrderNoFixBO.getTradeModel());
        return lendOrderExt;
    }

    private LendOrder convertLendOrder(SyncFocusLoanLendBO lendOrderNoFixBO) {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial(lendOrderNoFixBO.getSerial());
        lendOrder.setChannel(lendOrderNoFixBO.getChannel());
        lendOrder.setCuid(lendOrderNoFixBO.getCuid());
        lendOrder.setUid(lendOrderNoFixBO.getUid());
        lendOrder.setOrderNo(lendOrderNoFixBO.getOrderNo());
        lendOrder.setAmount(lendOrderNoFixBO.getAmount());
        lendOrder.setStage(lendOrderNoFixBO.getStage());
        lendOrder.setLoanStatus(lendOrderNoFixBO.getLoanStatus());
        lendOrder.setMessage(lendOrderNoFixBO.getMessage());
        lendOrder.setBankCardNo(lendOrderNoFixBO.getBankCardNo());
        lendOrder.setLendDate(convert2Date(lendOrderNoFixBO.getLendDate()));
        lendOrder.setCreatedAt(convert2Date(lendOrderNoFixBO.getCreatedAt()));
        lendOrder.setUpdatedAt(convert2Date(lendOrderNoFixBO.getUpdatedAt()));
        lendOrder.setLentTime(convert2Date(lendOrderNoFixBO.getLentTime()));
        lendOrder.setPayOffTime(convert2Date(lendOrderNoFixBO.getPayOffTime()));
        lendOrder.setChannelOrderNo(lendOrderNoFixBO.getChannelOrderNo());
        return lendOrder;
    }

    @Override
    public TaskType getTaskType() {
        return TaskType.SYNC_LEND_ORDER;
    }

    private Date convert2Date(String date) {
        if (StringUtils.isBlank(date)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DateUtil.STANDARD_DATE_TIME_FORMAT);
        try {
            return sdf.parse(date);
        } catch (ParseException e) {
            log.warn("SyncFocusLoanLend convert2Date error by {}", date);
            return null;
        }
    }

    /**
     * 解析数据
     *
     * @param dynamicFields json数据
     * @return SyncFocusLoanLendBO
     */
    private SyncFocusLoanLendBO getFrom(String dynamicFields) {
        SyncFocusLoanLendBO syncFocusLoanLendBO = new SyncFocusLoanLendBO();
        return JSON.parseObject(dynamicFields, SyncFocusLoanLendBO.class);
    }

}
