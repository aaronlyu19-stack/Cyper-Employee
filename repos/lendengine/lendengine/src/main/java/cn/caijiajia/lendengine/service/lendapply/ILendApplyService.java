package cn.caijiajia.lendengine.service.lendapply;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.domain.TLendApply;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 借款申请
 *
 * @Auther: houjun
 * @Date: 2018/5/17 10:36
 * @Description:
 */
public interface ILendApplyService {

    String TABLE_NAME = "lendApply";

    void saveNewV2(LendApply lendApply, String operator);

    /**
     * 更新状态，乐观锁更新，调用需注意场景
     * <p>状态变化需要记日志</p>
     *
     * @param orderNo
     * @param status
     * @param statusDesc
     * @param operator
     * @throws CjjServerException
     */
    void updateStatus(String orderNo, LendApplyStatus status, String statusDesc, String operator) throws CjjServerException;


    /**
     * 无乐观锁，直接更新，用户数据修复，其他场景勿用
     * 状态变化需要记日志
     *
     * @param applyStatus
     * @param desc
     * @param orderNo
     */
    void updateStatusNoLockByOrderNo(LendApplyStatus applyStatus, String desc, String orderNo);

    /**
     * 更新状态
     * <p>状态变化需要记日志</p>
     *
     * @param bizSerial
     * @param status
     * @param statusDesc
     * @param operator
     * @throws CjjServerException
     */
    void updateStatusBySerial(String bizSerial, LendApplyStatus status, String statusDesc, String operator) throws CjjServerException;

    /**
     * 根据订单号获取借款申请
     *
     * @param orderNo
     * @return
     */
    LendApply getByOrderNo(String orderNo, boolean fetchExtField);

    /**
     * 根据bizSerial查询借款申请
     *
     * @param bizSerial
     * @return
     */
    LendApply getByBizSerial(String bizSerial, boolean fetchExtField);

    /**
     * 根据parentBizSerial，获取最新一条数据
     *
     * @param bizSerial
     * @return
     */
    LendApply getByBizSerialCompatible(String bizSerial, boolean fetchExtField);

    /**
     * 兼容 orderNo
     *
     * @param orderNo
     * @return
     */
    LendApply getByOrderNoCompatible(String orderNo, boolean fetchExtField);

    /**
     * 切换放款方
     */
    void switchAssetV2(String bizSerial, String bank, String assetId, String operator);

    /**
     * 更新年化费率
     *
     * @param orderNo
     * @param lendFeeRate
     * @param customerIrr
     */
    void updateFeeRate(String orderNo, BigDecimal lendFeeRate, BigDecimal customerIrr, BigDecimal feeRate);

    /**
     * 更新借款金额
     *
     * @param orderNo
     * @param lendAmount
     */
    void updateLendAmount(String orderNo, Integer lendAmount);

    /**
     * 更新bizTypeTag
     *
     * @param orderNo
     * @param bizTypeTag
     */
    void updateBizTypeTag(String orderNo, String bizTypeTag);

    /**
     * applyNo根据更新订单号、状态
     */
    void updateApplyByApplyNo(String applyNo, LendApplyStatus status, String orderNo, String statusDesc);

    /**
     * 乐观锁更新状态,用于lendHold,pushHold 其他场景勿用，状态变化需记录日志
     *
     * @param bizSerial
     * @param targetStatus
     * @param sourceStatus
     * @param statusDesc
     * @param holdTime
     * @param applyNo
     * @param actBizSerial 不为空日志表落record维度，否则apply维度
     * @return
     */
    boolean safeUpdateApplyStatus(String bizSerial, LendApplyStatus targetStatus, LendApplyStatus sourceStatus, String statusDesc, Date holdTime, String applyNo, String actBizSerial);

    List<TLendApply> getLendApplies(String orderNo);

    List<TLendApply> queryLendApply(String uid, String applyStatus, String assetId, Date startTime, Date endTime);

    /**
     * 重建订单信息
     *
     * @param uid
     * @return
     */
    List<LendApply> queryRebuildOrdersByUid(String uid);

    /**
     * 轻资产预借款非终态个数 LIGHT_PRELOAN
     *
     * @param uid
     * @return
     */
    int countLightPreLoanNotTerminal(String uid);

    /**
     * 根据订单号修改断直连模式
     *
     * @param applyNo     申请编号
     * @param cutLineMode 断直连模式
     * @return
     */
    void updateCutLineMode(String applyNo, String cutLineMode);

    /**
     * 批量查询 根据parentBizSerial
     *
     * @param bizSerialList 借款流水集合
     * @return
     */
    List<LendApply> getByBizSerialList(List<String> bizSerialList);


    /**
     * 通过 lendApplyNo 更新借款申请数据
     *
     * @param lendApply 借款申请数据
     * @return 更新条数
     */
    int updateByApplyNo(LendApply lendApply);

}
