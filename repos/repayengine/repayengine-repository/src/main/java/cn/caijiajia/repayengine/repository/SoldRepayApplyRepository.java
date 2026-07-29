package cn.caijiajia.repayengine.repository;

import cn.caijiajia.repayengine.repository.dto.SoldRepaySuccessStatistics;
import cn.caijiajia.repayengine.repository.dto.TSoldRepayApply;

import java.util.List;

/**
 * 出让订单还款记录 Repository
 * 封装数据访问逻辑
 *
 * @author Claude Code
 * @date 2026-03-13
 */
public interface SoldRepayApplyRepository {

    /**
     * 保存还款记录
     * @param record 还款记录
     * @return 保存后的记录
     */
    TSoldRepayApply save(TSoldRepayApply record);

    /**
     * 根据主键更新记录
     * @param record 还款记录
     * @return 更新行数
     */
    int updateByPrimaryKey(TSoldRepayApply record);

    /**
     * 根据 uid 和 bizSerial 查询记录列表
     * @param uid 用户ID
     * @param bizSerial 业务流水号
     * @return 记录列表
     */
    List<TSoldRepayApply> findByUidAndBizSerial(String uid, String bizSerial);

    /**
     * 根据 bizSerial 查询记录列表
     * @param bizSerial 业务流水号
     * @return 记录列表
     */
    List<TSoldRepayApply> findByBizSerial(String bizSerial);

    /**
     * 根据 uid 和 repayApplyNo 查询单条记录
     * @param uid 用户ID
     * @param repayApplyNo 还款申请编号
     * @return 记录对象
     */
    TSoldRepayApply findByUidAndRepayApplyNo(String uid, String repayApplyNo);

    /**
     * 根据 uid 和订单号列表查询记录
     * @param uid 用户ID
     * @param orderNoList 订单号列表
     * @return 记录列表
     */
    List<TSoldRepayApply> findByUidAndOrderNoList(String uid, List<String> orderNoList);

    /**
     * 根据条件统计记录数
     * @param uid 用户ID
     * @param bizSerial 业务流水号(可选)
     * @param orderNoList 订单号列表(可选)
     * @return 总记录数
     */
    long countByCondition(String uid, String bizSerial, List<String> orderNoList);

    /**
     * 根据条件分页查询记录列表
     * @param uid 用户ID
     * @param bizSerial 业务流水号(���选)
     * @param orderNoList 订单号列表(可选)
     * @param offset 偏移量
     * @param limit 查询数量
     * @return 记录列表
     */
    List<TSoldRepayApply> findPageByCondition(String uid, String bizSerial, List<String> orderNoList,
                                               int offset, int limit);

    /**
     * 查询并更新记录：先根据 uid 和 bizSerial 查询最新记录，然后应用更新函数
     * @param uid 用户ID
     * @param bizSerial 业务流水号
     * @param updateFunction 更新函数，接收查询到的记录并修改其字段
     * @return 是否更新成功
     */
    boolean queryAndUpdate(String uid, String bizSerial,
                          java.util.function.Consumer<TSoldRepayApply> updateFunction);

    /**
     * 更新记录状态：根据 uid 和 bizSerial 查询最新记录并更新状态
     * @param uid 用户ID
     * @param bizSerial 业务流水号
     * @param status 还款状态
     * @param statusDesc 状态描述
     * @return 是否更新成功
     */
    boolean updateRecordStatus(String uid, String bizSerial, String status, String statusDesc);

    /**
     * 更新 Payment 流水号：根据 uid 和 bizSerial 查询最新记录并更新 Payment 流水号
     * @param uid 用户ID
     * @param bizSerial 业务流水号
     * @param paymentSerial Payment 流水号
     * @return 是否更新成功
     */
    boolean updatePaymentSerial(String uid, String bizSerial, String paymentSerial);

    /**
     * 根据 uid 和 orderNo 查询还款成功统计(总金额+总条数)
     * @param uid 用户ID
     * @param orderNo 订单号
     * @return 还款成功统计结果
     */
    SoldRepaySuccessStatistics sumSuccessAmountByUidAndOrderNo(String uid, String orderNo);
}