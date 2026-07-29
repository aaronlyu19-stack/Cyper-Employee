package cn.caijiajia.lendengine.service.sequence;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.SequenceTypeEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.http.util.Asserts;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

@Service
@Slf4j
public class LeSequenceService {

    @Autowired
    private SequenceClient sequenceClient;
    @Autowired
    private Configs configs;

    /**
     * 基本方法 不要与日期混合单存取序列号
     * 根据配置类型返回序列号
     *
     * @param sequenceEnum 参数类型
     * @return
     */
    public Map<String, Object> generateBatchSequenceNo(SequenceTypeEnum sequenceEnum) {
        Asserts.notNull(sequenceEnum, "SequenceEnum is can not be null");
        Map<String, Object> batchSeqNumMap;
        try {
            batchSeqNumMap = sequenceClient.getBatchSeqNum(sequenceEnum.getSeqNoKey());
            if (MapUtils.isEmpty(batchSeqNumMap) || !batchSeqNumMap.containsKey("value") || !batchSeqNumMap.containsKey("date")) {
                log.error("序列号服务返回数据缺失:{}", JSON.toJSONString(batchSeqNumMap));
                throw new CjjServerException(ErrorRspCode.SEQUENCE_ERROR.getCode(), "序列号服务返回异常!");
            }


        } catch (Exception e) {
            //序列号服务不可用 整个系统不可用 直接error异常
            log.warn("序列号服务异常,无法获取序列号!", e);
            throw new CjjServerException(ErrorRspCode.SEQUENCE_ERROR.getCode(), "序列号服务异常,无法获取序列号!");
        }
        return batchSeqNumMap;
    }


    /**
     * 默认创建orderNo
     * 格式  orderNoPrefix + yyyyMMdd '1' String.format("%06d", value)
     *
     * @param payBusinessType 业务类型
     * @return
     */
    public String generateOrderNo(String payBusinessType) {
        Asserts.notNull(payBusinessType, "payBusinessType is can not be null");

        PayBusinessTypeEnum payBusinessTypeEnum;
        try {
            payBusinessTypeEnum = configs.getApiBtList().contains(payBusinessType) ? PayBusinessTypeEnum.BALANCE_TRANSFER : PayBusinessTypeEnum.valueOf(payBusinessType);
        } catch (Exception e) {
            log.warn("传入业务类型{}不支持！", payBusinessType, e);
            //异常待考虑
            throw new CjjClientException(ErrorRspCode.INNER_ERROR.getCode(), "传入业务类型不支持，参考 cn.caijiajia.loanutil.enums.PayBusinessTypeEnum!");
        }
        //todo 暂时吃掉异常 稳定之后要去掉这里的try catch
        try {
            StringBuilder sb = new StringBuilder();
            JSONObject jsonObject = new JSONObject(generateBatchSequenceNo(SequenceTypeEnum.ORDER_NO));
            String yyyMMdd = LocalDate.fromDateFields(jsonObject.getDate("date")).toString("yyyyMMdd");

            return sb.append(payBusinessTypeEnum.getPrefix())
                    .append(yyyMMdd)
                    .append(1)
                    .append(Strings.padStart(String.valueOf(jsonObject.get("value")), 6, '0'))
                    .toString();
        } catch (Exception e) {
            log.error("生成序列号服务异常！", e);
            return null;
        }
    }


}
