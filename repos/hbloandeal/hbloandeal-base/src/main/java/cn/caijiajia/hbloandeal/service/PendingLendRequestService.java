package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.constant.preloan.AuditStatusEnum;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanFailReason;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanStatus;
import cn.caijiajia.hbloandeal.bo.loan.LendParams;
import cn.caijiajia.hbloandeal.bo.preloan.constant.PreLoanConstant;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.domain.PendingLendRequest;
import cn.caijiajia.hbloandeal.domain.PendingLendRequestExample;
import cn.caijiajia.hbloandeal.domain.PendingLendRequestExtend;
import cn.caijiajia.hbloandeal.domain.PendingLendRequestExtendExample;
import cn.caijiajia.hbloandeal.mapper.PendingLendRequestExtendMapper;
import cn.caijiajia.hbloandeal.mapper.PendingLendRequestMapper;
import cn.caijiajia.hbloandeal.service.lendv4.PreLendOperationRecordService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @author shehong
 * @date 2019/6/17
 */
@Slf4j
@Service
public class PendingLendRequestService {

    @Resource
    private PendingLendRequestMapper pendingLendRequestMapper;

    @Resource
    private PendingLendRequestExtendMapper pendingLendRequestExtendMapper;

    @Autowired
    private PreLendOperationRecordService preLendOperationRecordService;

    public List<PendingLendRequest> getPreLoanRequestListByUid(String uid) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria().andUidEqualTo(uid).andLendTypeEqualTo(LendTypeEnum.PRELOAN.name());
        example.setOrderByClause("created_at asc");
        return pendingLendRequestMapper.selectByExample(example);
    }

    public void savePendingLendRequest(PendingLendRequest pendingLendRequest) {
        if (pendingLendRequest == null) {
            return;
        }
        pendingLendRequestMapper.insertSelective(pendingLendRequest);
    }

    public void savePendingLendRequestExtend(PendingLendRequestExtend pendingLendRequestExtend) {
        if (pendingLendRequestExtend == null) {
            return;
        }
        pendingLendRequestExtendMapper.insertSelective(pendingLendRequestExtend);
    }

    public LendParams getLendParams(String lendToken) {
        PendingLendRequestExtendExample example = new PendingLendRequestExtendExample();
        example.createCriteria().andLendTokenEqualTo(lendToken);
        List<PendingLendRequestExtend> pendingLendRequestExtends = pendingLendRequestExtendMapper.selectByExampleWithBLOBs(example);
        PendingLendRequestExtend currentExtend = pendingLendRequestExtends.get(0);
        return JSON.parseObject(currentExtend.getRequestParams(), LendParams.class);
    }

    public boolean preLoanIsNotInit(PendingLendRequest pendingLendRequest) {
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria()
                .andUidEqualTo(pendingLendRequest.getUid())
                .andLendTypeEqualTo(pendingLendRequest.getLendType())
                .andStatusEqualTo(PreLoanStatus.INIT.name());
        int count = pendingLendRequestMapper.countByExample(example);
        return count <= 0;
    }


    public boolean hasWaitLightPreLoan(String uid) {
        int count = pendingLendRequestMapper.countWaitLightPreLoan(uid, LendTypeEnum.LIGHT_PRELOAN.name());
        return count > 0;
    }

    public void updateByPrimaryKeySelective(PendingLendRequest update) {
        pendingLendRequestMapper.updateByPrimaryKeySelective(update);
    }

    /**
     * 更新预借款状态
     *
     * @param id
     * @param failReason
     * @param preLoanStatus
     */
    public void updatePreLoanResultById(Integer id, PreLoanFailReason failReason, PreLoanStatus preLoanStatus) {
        PendingLendRequest PendingLendRequest = new PendingLendRequest();
        PendingLendRequest.setId(id);
        PendingLendRequest.setFailReason(failReason.name());
        PendingLendRequest.setStatus(preLoanStatus.name());
        pendingLendRequestMapper.updateByPrimaryKeySelective(PendingLendRequest);
    }

    public PendingLendRequest queryInitPreLoanInfo(String uid, String lendType) {
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andStatusEqualTo(PreLoanStatus.INIT.name())
                .andLendTypeEqualTo(lendType);
        List<PendingLendRequest> preLoanInfoList = pendingLendRequestMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(preLoanInfoList)) {
            return preLoanInfoList.get(0);
        }
        return null;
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
     * 通过loanLifeToken更新预借款状态
     */
    public void updatePreLoanResultByLifeToken(String loanLifeToken, PreLoanStatus preLoanStatus, Integer successAmount) {
        if (StringUtils.isEmpty(loanLifeToken)) {
            return;
        }
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria().andLendTokenEqualTo(loanLifeToken);
        List<PendingLendRequest> preLoanInfoList = pendingLendRequestMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(preLoanInfoList)) {
            throw new CjjClientException(ErrorResponseConstants.PRE_LOAN_ORDER_NO_EMPTY_CODE, ErrorResponseConstants.PRE_LOAN_ORDER_NO_EMPTY_MSG);
        }
        PendingLendRequest preLoanInfo = preLoanInfoList.get(0);
        PendingLendRequest record = new PendingLendRequest();
        record.setId(preLoanInfo.getId());
        record.setStatus(preLoanStatus.name());
        record.setActualPrincipal(successAmount);
        if (PreLoanStatus.LEND_FAILED.equals(preLoanStatus)) {
            record.setFailReason(PreLoanFailReason.LOAN_FAILED_BY_BANK.name());
        }
        pendingLendRequestMapper.updateByPrimaryKeySelective(record);

        // 记录预借款操作流水表
        recordConsumerPreLoanOperation(loanLifeToken, preLoanStatus);
    }

    /**
     * 记录预贷款操作状态信息。
     *
     * @param loanLifeToken 表示贷款生命周期的令牌，用于标识特定的贷款流程。
     * @param preLoanStatus 预贷款状态，表明预贷款操作是成功还是失败。
     *                      该方法根据预贷款状态更新贷款生命周期记录中的消息和代码。
     */
    public void recordConsumerPreLoanOperation(String loanLifeToken, PreLoanStatus preLoanStatus) {
        // 初始化消息和代码变量
        String msg = null;
        String code = null;
        // 根据预贷款状态设置相应的消息和代码
        if (PreLoanStatus.LEND_FAILED.equals(preLoanStatus)) {
            msg = PreLoanConstant.PRE_LOAN_LEND_FAIL_MESSAGE;
            code = PreLoanConstant.PRE_LOAN_LEND_FAIL_CODE;
        } else if (PreLoanStatus.LEND_SUCCESS.equals(preLoanStatus)) {
            msg = PreLoanConstant.PRE_LOAN_LEND_SUCCESS_MESSAGE;
            code = PreLoanConstant.PRE_LOAN_LEND_SUCCESS_CODE;
        }
        // 更新贷款生命周期记录中的消息和代码
        preLendOperationRecordService.updateMessageAndCode(loanLifeToken, msg, code);
    }


}
