package cn.caijiajia.lendengine.service.lendrecord;

import cn.caijiajia.lendengine.common.resp.LendRecordResp;
import cn.caijiajia.lendengine.common.resp.OrderInfoResp;
import cn.caijiajia.lendengine.domain.TLendRecord;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/5/31 13:57
 * @Description:
 */
public interface ILendRecordService {
    /**
     * 更新状态(非空),快照(可空)
     *
     * @param lendRecord
     */
    void update(LendRecord lendRecord);

    /**
     * 更新快照
     *
     * @param bizSerial     流水号
     * @param snapShot      快照 JSON 字符串
     */
    void updateSnapShot(String bizSerial, String snapShot);

    /**
     * 借款记录保存(不加锁)
     *
     * @param lendRecord    借款记录
     */
    void saveNoLock(LendRecord lendRecord);

    /**
     * 更新银行信息
     *
     * @param bizSerial     流水号
     * @param assetBank     银行
     * @param assetId       资产ID
     * @param fundTag       资金标签
     * @param lendSnapshot  快照
     */
    void updateBankV2(String bizSerial, String assetBank, String assetId, String fundTag, String lendSnapshot);

    /**
     * 根据流水号获取借款记录
     *
     * @param bizSerial     流水号
     * @param snapShot      是否获取快照信息
     * @return  借款记录信息
     */
    LendRecord getByBizSerial(String bizSerial, boolean snapShot);

    /**
     * 正序，最老的一条数据,明确知道只有一条数据可使用.避免使用 可优先使用{@link #getRecentlyByOrderNo(String)}
     *
     * @param orderNo       订单号
     * @return  借款记录
     */
    LendRecord getByOrderNo(String orderNo);

    /**
     * 最新一条数据
     *
     * @param orderNo       订单号
     * @return  借款记录
     */
    LendRecord getRecentlyByOrderNo(String orderNo);

    /**
     * applyStatus是终态场景时使用
     *
     * @param orderNo
     * @param applyStatus
     * @return
     */
    LendRecord getByOrderNo(String orderNo, String applyStatus);

    /**
     * 必须获取list时使用,其他场景避免调用
     *
     * @param fetchSnapShot 考虑快照过大 true/false 获取快照字段
     * @param stageOrderNo
     * @param fetchSnapShot
     * @return
     */
    List<LendRecord> getListByOrderNo(String stageOrderNo, boolean fetchSnapShot);

    /**
     * 避免使用，可优先使用{@link #getListByOrderNo(String, boolean)}
     *
     * @param orderNo
     * @return
     */
    @Deprecated
    List<TLendRecord> getRecords(String orderNo);

    List<TLendRecord> getRecordsForConfirmLimit(String begin, String end, String status);

    List<LendRecordResp> getListByOrderNoOrBizSerial(String orderNo);

    OrderInfoResp getOrderInfo(String orderNo);

}
