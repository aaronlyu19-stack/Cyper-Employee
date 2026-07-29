package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.repository.dto.TransShareLog;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/10/14
 */
public interface ITransShareLogRepository {

    /**
     * 查询 trans_log 关联的分账记录
     *
     * @param transSerial
     * @return
     */
    List<TransShareLog> listByTransLogTransSerial(String transSerial);

    /**
     * 查询 trans_log 关联的分账记录
     *
     * @param transSerial
     * @return
     */
    List<TransShareLog> listTransSerial(String transSerial, String merchSerial, TransResultStatus transResultStatus);

    void updateShareLogFailed(String transSerial);

    void updateShareLogStatusByTransSerial(TransResultStatus transResultStatus, String transSerial);

    /**
     * 更新分账状态
     *
     * @param transShareLogInfo
     * @param transSerial
     * @param merchSerial
     * @return
     */
    int updateTransSerialMerchSerial(TransShareLogInfo transShareLogInfo, String transSerial, String merchSerial);

    void batchCreatedTransShareLog(TransShareLog transShareLog, Map<String, Integer> memberIdAmount, PayChannelEnum payChannel, ThirdPartyChannel realChannel);

    /**
     * 批量 insert trans share log
     * @param transShareLogList
     */
    int batchInsert(List<TransShareLog> transShareLogList);

}
