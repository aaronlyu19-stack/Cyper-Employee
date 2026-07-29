package cn.caijiajia.repayfront.audit.service.middlewareproxy.repository;

import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.dto.AuditPolicyUpdateBpmLockDto;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.dto.AuditPolicyUpdateBpmLockInnerData;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.repository.bizmap.IBizMapRepository;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import cn.caijiajia.repayfront.repository.bizmap.po.BizMapPo;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.function.Function;

/**
 * @author liMingLiang
 * @date 2020/2/28
 */
@Slf4j
@Repository
public class AuditPolicyUpdateBpmLockService {

    private static final Logger LOGGER = Logger.of(log);

    private static final int EXPIRED_TIME = 60;

    @Autowired
    private IBizMapRepository bizMapRepository;

    private Function<BizMapPo, AuditPolicyUpdateBpmLockDto> poToLockInfo = po -> {
        AuditPolicyUpdateBpmLockDto dto = new AuditPolicyUpdateBpmLockDto();
        AuditPolicyUpdateBpmLockInnerData innerData = JSON.parseObject(po.getValue(), AuditPolicyUpdateBpmLockInnerData.class);
        dto.setBizSerial(innerData.getSerial());
        dto.setStatus(innerData.getStatus());
        dto.setUpdatedAt(po.getUpdatedAt());
        dto.setExpired(po.getUpdatedAt().toInstant().plus(EXPIRED_TIME, ChronoUnit.HOURS).isBefore(Instant.now()));
        return dto;
    };

    public boolean isLocked(String bizSerial) {
        return isLocked(lockInfo(), bizSerial);
    }

    /**
     * 锁信息
     */
    public Optional<AuditPolicyUpdateBpmLockDto> lockInfo() {
        return auditPolicyUpdateLockInfo().map(poToLockInfo);
    }

    /**
     * BPM工单审批状态更新
     */
    public boolean updateForBpmStatus(String bizSerial, AuditStatus status) {
        Optional<AuditPolicyUpdateBpmLockDto> optional = lockInfo();
        if (isLocked(optional, bizSerial)) {
            LOGGER.warn(null, "审批规则更新锁已被锁定，无法变更，bizSerial：" + bizSerial + "，status：" + status);
            return false;
        }
        AuditPolicyUpdateBpmLockInnerData dto = new AuditPolicyUpdateBpmLockInnerData();
        dto.setSerial(bizSerial);
        dto.setStatus(status);
        bizMapRepository.updateOrInsertValueByKey(BizMapCode.AUDIT_POLICY_UPDATE, JSON.toJSONString(dto), null);
        return true;
    }

    /**
     * 重新提交一笔新的BPM工单
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void lock(String bizSerial) {
        Optional<BizMapPo> mapPo = auditPolicyUpdateLockInfo();
        Optional<AuditPolicyUpdateBpmLockDto> optional = mapPo.map(poToLockInfo);
        if (isLocked(optional, bizSerial)) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_UPDATE_BPM_SUBMIT_REDUNDANCY, bizSerial);
        }
        mapPo.ifPresent(bizMapPo -> bizMapRepository.deleteOneByKeyAndValue(BizMapCode.AUDIT_POLICY_UPDATE, bizMapPo.getValue()));

        AuditPolicyUpdateBpmLockInnerData dto = new AuditPolicyUpdateBpmLockInnerData();
        dto.setSerial(bizSerial);
        dto.setStatus(AuditStatus.AUDITING);
        bizMapRepository.insertOne(BizMapPo.builder().keyCode(BizMapCode.AUDIT_POLICY_UPDATE).value(JSON.toJSONString(dto)).build());
    }

    private boolean isLocked(Optional<AuditPolicyUpdateBpmLockDto> optional, String bizSerial) {
        if (!optional.isPresent()) {
            return false;
        }
        if (StringUtils.equals(optional.get().getBizSerial(), bizSerial)) {
            return false;
        }
        if (optional.get().getStatus() != AuditStatus.AUDITING) {
            return false;
        }
        return true;
    }

    private Optional<BizMapPo> auditPolicyUpdateLockInfo() {
        return bizMapRepository.selectOneByKey(BizMapCode.AUDIT_POLICY_UPDATE);
    }

}
