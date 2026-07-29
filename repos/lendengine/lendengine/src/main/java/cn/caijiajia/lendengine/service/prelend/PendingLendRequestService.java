package cn.caijiajia.lendengine.service.prelend;

import cn.caijiajia.lendengine.common.preloan.PendingLendRequestBo;
import cn.caijiajia.lendengine.common.preloan.PreLoanFailReason;
import cn.caijiajia.lendengine.common.preloan.PreLoanStatus;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.domain.PendingLendRequestExample;
import cn.caijiajia.lendengine.ldmapper.PendingLendRequestMapper;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskbizcore.common.constant.AuditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 预借款流程表服务
 *
 * @author: 郭永康
 * @date 2024-04-15 15:48
 **/
@Slf4j
@Service
public class PendingLendRequestService {

    @Autowired
    private DistributedLock distributedLock;

    @Resource
    private PendingLendRequestMapper pendingLendRequestMapper;

    /**
     * 根据用户ID获取预借款请求列表。
     *
     * @param uid 用户的唯一标识符。
     * @return 如果用户ID为空返回null，否则返回符合条件的预借款请求列表。列表中的请求按创建时间升序排序。
     */
    public List<PendingLendRequest> getPreLoanRequestListByUid(String uid) {
        // 检查用户ID是否为空
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        // 构建查询条件
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria().andUidEqualTo(uid).andLendTypeEqualTo(LendTypeCode.PRELOAN.name());
        // 设置排序条件为创建时间升序
        example.setOrderByClause("created_at asc");
        // 根据查询条件查询并返回预借款请求列表
        return pendingLendRequestMapper.selectByExample(example);
    }

    /**
     * 保存待处理的请求。
     *
     * @param pendingLendRequest 待保存的借书请求对象。如果此对象为null，则不进行任何操作。
     *                           <p>
     *                           此方法通过调用pendingLendRequestMapper的insertSelective方法，将待处理的借书请求插入到数据库中。
     *                           如果传入的待处理借书请求对象为null，方法会直接返回，不执行插入操作。
     */
    public void savePendingLendRequest(PendingLendRequest pendingLendRequest) {
        if (pendingLendRequest == null) {
            return;
        }
        pendingLendRequestMapper.insertSelective(pendingLendRequest);
    }

    /**
     * 查询用户初始化阶段的预借款信息
     *
     * @param uid      用户唯一标识
     * @param lendType 借款类型
     * @return 如果找到符合条件的预借款信息则返回第一个匹配项，否则返回null
     */
    public PendingLendRequest queryInitPreLoanInfo(String uid, String lendType) {
        // 构建查询条件
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andStatusEqualTo(PreLoanStatus.INIT.name())
                .andLendTypeEqualTo(lendType);

        // 根据查询条件查询预借款信息列表
        List<PendingLendRequest> preLoanInfoList = pendingLendRequestMapper.selectByExample(example);

        // 判断列表是否为空，不为空则返回第一个元素，否则返回null
        if (!CollectionUtils.isEmpty(preLoanInfoList)) {
            return preLoanInfoList.get(0);
        }
        return null;
    }


    /**
     * 通过主键选择性地更新待借请求信息。
     *
     * @param update 待更新的待借请求对象，其中包含了要更新的字段信息。
     *               该对象通过主键来确定要更新的具体记录。
     */
    public void updateByPrimaryKeySelective(PendingLendRequest update) {
        // 调用mapper层，通过主键和传入的对象中包含的非空字段，选择性地更新数据库中的对应记录
        pendingLendRequestMapper.updateByPrimaryKeySelective(update);
    }

    /**
     * 结束预借状态和用户状态
     * 该方法用于更新指定借款请求的预借状态、用户状态以及失败原因。
     *
     * @param id         借款请求的唯一标识符。
     * @param status     更新后的预借状态。
     * @param userStatus 更新后的用户状态。
     * @param failReason 失败的原因，如果状态更新成功则此参数可能为空。
     */
    public void finishPreLoanStatusAndUserStatus(Integer id, String status, String userStatus, String failReason) {
        PendingLendRequest updateRecord = new PendingLendRequest();
        updateRecord.setId(id);
        updateRecord.setStatus(status);
        if (StringUtils.isNotEmpty(userStatus)) {
            updateRecord.setUserStatus(userStatus);
        }
        updateRecord.setFailReason(failReason);
        updateByPrimaryKeySelective(updateRecord);
    }

    /**
     * 更新状态和放款资金方
     *
     * @param id      借款请求的唯一标识符。
     * @param bank    资方bank
     * @param assetId 资产id
     */
    public void updatePreLoanProcessingAndAsset(Integer id, String bank, String assetId) {
        PendingLendRequest update = new PendingLendRequest();
        update.setId(id);
        update.setStatus(PreLoanStatus.PROCESSING.name());
        update.setAssetBank(bank);
        update.setAssetId(assetId);
        updateByPrimaryKeySelective(update);
    }

    /**
     * 检查指定用户和借款类型是否有未初始化的预借款请求
     *
     * @param uid      用户唯一标识
     * @param lendType 借款类型
     * @return 如果不存在未初始化的预借款请求返回true，否则返回false
     */
    public boolean preLoanIsNotInit(String uid, String lendType) {
        // 创建查询条件，指定用户ID、借款类型和状态为初始化
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andLendTypeEqualTo(lendType)
                .andStatusEqualTo(PreLoanStatus.INIT.name());

        // 根据查询条件统计符合条件的预借款请求数量
        long count = pendingLendRequestMapper.countByExample(example);

        // 如果符合条件的请求数量为0或更少，表示没有未初始化的请求，返回true
        return count <= 0;
    }


    /**
     * 更新待处理的借款请求状态并确认
     *
     * @param pendingLendRequest 待处理的借款请求对象，包含请求的详细信息
     * @param lendConfirmResp    借款确认响应对象，包含订单号和资产信息
     *                           方法会将待处理借款请求的状态更新为处理中，并确认相关信息
     */
    public void updatePreLoanProcessingAndConfirm(PendingLendRequestBo pendingLendRequest, LendConfirmResp lendConfirmResp) {
        // 创建一个PendingLendRequest对象用于更新数据库记录
        PendingLendRequest record = new PendingLendRequest();
        record.setOrderNo(lendConfirmResp.getOrderNo());
        record.setActualPrincipal(pendingLendRequest.getActualPrincipal());
        record.setId(pendingLendRequest.getId());
        record.setBusinessType(pendingLendRequest.getBusinessType());
        record.setAssetBank(lendConfirmResp.getAssetBank());
        record.setAssetId(lendConfirmResp.getAssetProductId());
        pendingLendRequestMapper.updateByPrimaryKeySelective(record);
    }

    /**
     * 查询指定时间段内、特定类型的已过期预借款信息
     *
     * @param startDate 查询开始时间
     * @param endDate   查询结束时间
     * @param lendType  借款类型
     * @return 返回过期预借款信息列表
     */
    public List<PendingLendRequest> queryExpirePreLoanInfo(Date startDate, Date endDate, LendTypeCode lendType) {
        // 构建查询条件
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria().andStatusEqualTo(PreLoanStatus.INIT.name())
                .andCreatedAtBetween(startDate, endDate)
                .andLendTypeEqualTo(lendType.name());
        // 根据查询条件查询并返回过期预借款信息列表
        return pendingLendRequestMapper.selectByExample(example);
    }

    /**
     * 更新预借款请求的状态为取消，并记录失败原因。使用分布式锁保证并发安全。
     *
     * @param preLoan       待更新的预借款请求对象，包含请求ID和用户ID。
     * @param preLoanStatus 预借款请求的新状态。
     * @param failReason    预借款请求失败的原因。
     * @return 更新成功的记录数。若状态不是初始化状态，则不更新并返回0。
     * @throws Exception 如果操作过程中出现异常，则抛出。
     */
    public int updatePreLoan(PendingLendRequest preLoan, PreLoanStatus preLoanStatus, PreLoanFailReason failReason) {
        Integer id = preLoan.getId();
        String uid = preLoan.getUid();
        String lockKey = uid + id;
        try {
            distributedLock.lock(lockKey);
            log.info("[预借款取消]开始锁" + lockKey);
            if (PreLoanStatus.INIT.toString().equals(preLoan.getStatus())) {
                // 准备更新数据
                PendingLendRequest update = new PendingLendRequest();
                update.setId(id);
                update.setStatus(preLoanStatus.toString());
                update.setFailReason(failReason.toString());
                // 执行更新
                return pendingLendRequestMapper.updateByPrimaryKeySelective(update);
            } else {
                // 若状态不是初始化状态，则不进行更新
                log.error("预借款正在处理，已无法取消，uid=" + uid);
                return 0;
            }
        } catch (Exception e) {
            // 记录异常日志
            log.error("[预借款取消]异常,uid=" + uid, e);
            throw e;
        } finally {
            // 释放分布式锁
            distributedLock.unlock(lockKey);
            log.info("[预借款取消]释放锁" + lockKey);
        }
    }

    /**
     * 更新用户审核状态
     *
     * @param id
     * @param auditStatus
     */
    public void updateUserStatus(Integer id, AuditStatusEnum auditStatus) {
        if (id != null) {
            PendingLendRequest update = new PendingLendRequest();
            update.setId(id);
            update.setUserStatus(auditStatus.toString());
            pendingLendRequestMapper.updateByPrimaryKeySelective(update);
        }
    }

    /**
     * 根据放款结果更新预借款
     *
     * @param loanLifeToken 借贷生命周期的令牌，用于标识唯一的借贷请求。
     * @param preLoanStatus 更新后的借贷状态，例如：成功、失败等。
     * @param lendAmount    实际借贷的金额。
     */
    public void updateByLendResult(String loanLifeToken, PreLoanStatus preLoanStatus, Integer lendAmount) {
        // 创建查询条件，根据loanLifeToken查找待处理的借贷请求
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria().andLendTokenEqualTo(loanLifeToken);

        // 根据查询条件获取待处理的借贷信息列表
        List<PendingLendRequest> preLoanInfoList = pendingLendRequestMapper.selectByExample(example);

        // 如果查询结果为空，则直接返回，不做更新
        if (CollectionUtils.isEmpty(preLoanInfoList)) {
            return;
        }

        // 获取第一个待处理的借贷信息，用于更新
        PendingLendRequest preLoanInfo = preLoanInfoList.get(0);

        // 准备更新的数据记录
        PendingLendRequest record = new PendingLendRequest();
        record.setId(preLoanInfo.getId());
        record.setStatus(preLoanStatus.name());
        record.setActualPrincipal(lendAmount);

        // 如果借贷状态为失败，设置失败原因
        if (PreLoanStatus.LEND_FAILED.equals(preLoanStatus)) {
            record.setFailReason(PreLoanFailReason.LOAN_FAILED_BY_BANK.name());
        }

        // 根据主键更新记录，完成状态或失败原因的更新
        pendingLendRequestMapper.updateByPrimaryKeySelective(record);
    }


    /**
     * 根据用户ID删除预借款数据
     *
     * @param uid 用户的唯一标识符。这是删除操作的目标标识，用于准确匹配待删除的待借书请求。
     * @return 返回删除的记录数。这可以让调用者知道有多少条请求被成功删除。
     */
    public int deleteByUid(String uid) {
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria().andUidEqualTo(uid).andLendTypeEqualTo(LendTypeCode.PRELOAN.name());
        return pendingLendRequestMapper.deleteByExample(example);
    }


}
