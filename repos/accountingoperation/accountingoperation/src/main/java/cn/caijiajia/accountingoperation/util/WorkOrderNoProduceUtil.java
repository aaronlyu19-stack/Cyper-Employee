package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.sequence.client.SequenceClient;
import cn.sunline.common.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

/**
 * date 2019/7/11
 * time 下午4:23
 *
 * @author lilongsheng
 */
@Slf4j
@Component
public class WorkOrderNoProduceUtil {
    @Autowired
    private SequenceClient sequenceClient;

    /**
     * 预约号前缀
     */
    private static String RESERVE_NO_PREFIX = "HKYY";
    /**
     * 序列号名称
     */
    private static String RESERVE_NO_SEQ_NAME = "OFFLINE_RESERVE_NO";
    /**
     * 序列号值
     */
    private static String RESERVE_NO_SEQ_VALUE = "value";

    /**
     * 生成工单号
     */
    public String getWorkOrderNo(WorkOrderTypeEnum orderTypeEnum) {
        JSONObject jsonObject = new JSONObject(sequenceClient.getBatchSeqNum(AccountingoperationConstants.WORK_ORDER_SEQ_KEY));
        String date = jsonObject.getString("date");
        date = StringUtils.remove(date, "-");
        Integer value = jsonObject.getInteger("value");

        return orderTypeEnum + "_" +
                date + "_" + String.format("%04d", value);
    }

    /**
     * 构建预约号
     *
     * @return
     */
    public String geneReserveNo() {
        String date = DateUtils.format(new Date(), DateUtils.YYYYMMDD);
        String sequenceNo = getSequenceNo();
        if (StringUtils.isBlank(sequenceNo)) {
            sequenceNo = String.valueOf((int) ((Math.random() * 9 + 1) * 10000));
        }
        return RESERVE_NO_PREFIX + date + sequenceNo;
    }

    /**
     * 从序列号服务获取序列号,并补齐到五位数字
     *
     * @return
     */
    private String getSequenceNo() {
        try {
            Map<String, Object> batchSeqNumMap = sequenceClient.getBatchSeqNum(RESERVE_NO_SEQ_NAME);
            if (batchSeqNumMap != null && batchSeqNumMap.containsKey(RESERVE_NO_SEQ_VALUE)) {
                long value = (long) batchSeqNumMap.get(RESERVE_NO_SEQ_VALUE);
                return String.format("%05d", value);
            }
        } catch (Exception e) {
            log.warn("getSequenceNo error by seqName {}", RESERVE_NO_SEQ_NAME);
        }
        return null;
    }

}
