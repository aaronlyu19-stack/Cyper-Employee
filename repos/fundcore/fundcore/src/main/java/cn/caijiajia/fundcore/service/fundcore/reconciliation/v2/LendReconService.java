package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.domain.ReconciliationDifLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 放款对账
 *
 * @Author wangjingyuan
 * @Date 2019-06-23 16:01
 * @Version 1.0
 **/
@Slf4j
@Service
@Primary
public class LendReconService extends CommonReconService {

    @Autowired
    protected StageOrderMapper stageOrderMapper;
    @Autowired
    protected CreditLimitService creditLimitService;

    protected static final List<String> SUCCESS_STATUS_LIST = Lists.newArrayList(StageOrderStatus.LENDING.toString(),
            StageOrderStatus.PAY_OFF.toString());

    /**
     * 是否还呗掉单
     *
     * @param map
     * @param reconCounts
     * @return
     */
    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        // 查询订单信息
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StageOrderExample example = getStageOrderExample(object);
        List<StageOrder> stageOrderList = stageOrderMapper.selectByExampleWithBLOBs(example);

        if (CollectionUtils.isEmpty(stageOrderList)) {
            // 如果订单不存在存但对账文件成功则记录还呗掉单
            if (TransResultStatus.SUCCESS.toString().equals(object.get(ReconConstants.TRANS_STATUS).toString())) {
                map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT);
                reconCounts.getBankLoanCount().getAndIncrement();
                reconCounts.getBankLoanAmt().getAndAdd(object.getInteger(ReconConstants.TRANS_AMT));
                reconCounts.getHbLoanSingleOutCount().getAndIncrement();
            }
            return true;
        } else {
            // 订单存在
            StageOrder order = stageOrderList.get(0);
            map.put(ReconConstants.STAGE_ORDER, order);
            // 如果订单成功则记录还呗对账数据
            if (TransResultStatus.SUCCESS.equals(convertLoanHbStatus(order))) {
                reconCounts.getHbLoanCount().getAndIncrement();
                reconCounts.getHbLoanAmt().getAndAdd(stageOrderList.get(0).getAmount());
            }
            // 如果对账文件为成功则记录资方对账数据
            if (TransResultStatus.SUCCESS.name().equals(object.get(ReconConstants.TRANS_STATUS))) {
                reconCounts.getBankLoanCount().getAndIncrement();
                reconCounts.getBankLoanAmt().getAndAdd(object.getInteger(ReconConstants.TRANS_AMT));
            }
            return false;
        }
    }

    /**
     * 根据loanReceiptNo（资金方借据号）来匹配，如果匹配方式不同，请覆盖实现
     *
     * @param object
     * @return
     */
    protected StageOrderExample getStageOrderExample(JSONObject object) {
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andLoanReceiptNoEqualTo(object.getString(ReconConstants.TRANS_ID))
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return example;
    }

    /**
     * 转换订单的对账状态
     *
     * @param stageOrder
     * @return
     */
    protected TransResultStatus convertLoanHbStatus(StageOrder stageOrder) {
        String hbStatus = stageOrder.getHbStatus();
        if (StringUtils.isEmpty(hbStatus)
                || StageOrderStatus.CREATED.toString().equals(hbStatus)
                || StageOrderStatus.UNKNOWN.toString().equals(hbStatus)) {
            return TransResultStatus.UNKNOWN;
        }
        return StageOrderStatus.FAILED.toString().equals(hbStatus)
                ? TransResultStatus.FAILED
                : TransResultStatus.SUCCESS;
    }

    /**
     * 添加diff元素
     *
     * @param map
     */
    @Override
    protected void encapsulateDiffRecord(Map<String, Object> map, ReconciliationDifLog record) {
        // 记录对账文件信息
        if (map.get(ReconConstants.BANK_DATA) != null) {
            JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
            record.setInboundId(object.getString(ReconConstants.TRANS_ID));
            record.setBankOriginalData(JSONObject.toJSONString(object));
        }

        // 记录订单信息
        if (map.get(ReconConstants.STAGE_ORDER) != null) {
            StageOrder stageOrder = (StageOrder) map.get(ReconConstants.STAGE_ORDER);
            record.setHbOriginalData(JSONObject.toJSONString(stageOrder));
            record.setHbStageOrderNo(stageOrder.getStageOrderNo());
        }

        // 记录差异数据
        if (map.get(ReconConstants.DIF_DATA) != null) {
            record.setDifferentData(map.get(ReconConstants.DIF_DATA).toString());
        }
    }

    /**
     * 比较订单与对账文件内容
     *
     * @param map
     * @param reconCounts
     * @return
     */
    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StageOrder stageOrder = (StageOrder) map.get(ReconConstants.STAGE_ORDER);

        TransResultStatus transResultStatus = convertLoanHbStatus(stageOrder);
        boolean reconResult = object.get(ReconConstants.TRANS_STATUS).equals(transResultStatus.name())
                || (TransResultStatus.UNKNOWN.equals(transResultStatus));

        // 如果对账状态不一致，记录状态差异
        if (!reconResult) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.STATUS_DIF);
            JSONObject json = new JSONObject();
            json.put("hbStatus", stageOrder.getHbStatus());
            json.put("bankStatus", object.get(ReconConstants.TRANS_STATUS).toString());
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getLoanDifCount().getAndIncrement();
            return false;
        }

        reconResult = stageOrder.getAmount().equals(object.getInteger(ReconConstants.TRANS_AMT));

        // 如果对账金额不一致，记录金额差异
        if (!reconResult) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
            JSONObject json = new JSONObject();
            json.put("hbAmount", stageOrder.getAmount());
            json.put("bankAmount", object.getInteger(ReconConstants.TRANS_AMT).toString());
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getLoanDifCount().getAndIncrement();
            return false;
        }

        // 对账状态及金额一致则成功
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        reconCounts.getLoanSuccessCount().getAndIncrement();
        return true;
    }

    /**
     * 更新订单的对账状态
     *
     * @param map
     */
    @Override
    public void updateReconStatus(Map<String, Object> map) {
        // 如果订单不存在则不更新
        if (map.get(ReconConstants.STAGE_ORDER) == null) {
            return;
        }
        // 更新对账状态
        JSONObject bankData = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StageOrder stageOrder = (StageOrder) map.get(ReconConstants.STAGE_ORDER);
        StageOrder newStageOrder = new StageOrder();
        newStageOrder.setId(stageOrder.getId());
        newStageOrder.setReconState(map.get(ReconConstants.RECON_STATUS).toString());

        // 如果订单的支付状态为未知
        if (isStageOrderStatusUnknown(stageOrder, bankData)) {
            // 如果对账文件的状态为成功，则更新状态支付状态为成功
            if (TransResultStatus.SUCCESS.name().equals(bankData.get(ReconConstants.TRANS_STATUS))) {
                newStageOrder.setHbStatus(StageOrderStatus.LENDING.toString());
                newStageOrder.setFundStatus(StageOrderStatus.LENDING.toString());
            }

            // 如果对账文件的状态为失败，则更新支付状态为失败
            if (TransResultStatus.FAILED.name().equals(bankData.get(ReconConstants.TRANS_STATUS))) {
                newStageOrder.setHbStatus(StageOrderStatus.FAILED.toString());
                newStageOrder.setFundStatus(StageOrderStatus.FAILED.toString());
            }
        }

        // 更新订单的对账状态
        stageOrderMapper.updateByPrimaryKeySelective(newStageOrder);
    }

    protected boolean isStageOrderStatusUnknown(StageOrder stageOrder, JSONObject bankData) {
        return StageOrderStatus.UNKNOWN.toString().equals(stageOrder.getHbStatus()) && bankData != null;
    }

    /**
     * 记录资方掉单
     *
     * @param reconCounts
     * @param orderDate
     */
    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        StageOrderExample stageOrderExample = getBankDroppedStageOrderExample(orderDate);

        List<StageOrder> stageOrderList = stageOrderMapper.selectByExampleWithBLOBs(stageOrderExample);
        for (StageOrder stageOrder : stageOrderList) {
            reconCounts.getHbLoanCount().getAndIncrement();
            reconCounts.getHbLoanAmt().getAndAdd(stageOrder.getAmount());
            reconCounts.getBankLoanSingleOutCount().getAndIncrement();
            Map<String, Object> map = Maps.newHashMap();
            map.put(ReconConstants.STAGE_ORDER, stageOrder);
            map.put(ReconConstants.RECON_TYPE, getReconType().toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL);
            saveDif2DB(map, orderDate);
        }
    }

    protected StageOrderExample getBankDroppedStageOrderExample(Date orderDate) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andBizDateEqualTo(new DateTime(orderDate).withTimeAtStartOfDay().toDate())
                .andReconStateEqualTo(ReconResultStatus.UNRECON.toString()).andHbStatusIn(SUCCESS_STATUS_LIST)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stageOrderExample;
    }

    /**
     * 对账类型
     *
     * @return
     */
    @Override
    protected ReconType getReconType() {
        return ReconType.LOAN;
    }
}
