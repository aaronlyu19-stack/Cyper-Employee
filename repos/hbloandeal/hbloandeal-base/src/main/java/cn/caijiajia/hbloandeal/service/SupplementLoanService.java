package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.constants.SupplementLoanConstants;
import cn.caijiajia.hbloandeal.domain.SupplementLoanLog;
import cn.caijiajia.hbloandeal.domain.SupplementLoanLogExample;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.mapper.SupplementLoanLogMapper;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @ClassName SupplementLoanService
 * @Description 贷中补件服务
 * @Author wangzhenbin
 * @Date 2020-04-15 20:49
 * @Version 1.0
 **/
@Service
@Slf4j
public class SupplementLoanService {

    @Autowired
    private SupplementLoanLogMapper supplementLoanLogMapper;

    @Autowired
    private DistributedLock distributedLock;

    public void recordSupplementLoanInfo(SupplementLoanLogBo loanLogBo) {
        SupplementLoanLog newRecord = new SupplementLoanLog();

        BeanUtils.copyProperties(loanLogBo, newRecord);

        newRecord.setCreatedAt(new Date());
        log.info("recordSupplementLoanInfo:{}", JSON.toJSONString(newRecord));
        supplementLoanLogMapper.insertSelective(newRecord);
    }

    public void buildSupplementLoanLogBo(SupplementLoanLogBo bo) {
        bo.setUid(ParameterThreadLocal.getUid());
        bo.setCjjId(ParameterThreadLocal.getCjjId());
        bo.setOsTyp(ParameterThreadLocal.getOs());
        bo.setInnVer(ParameterThreadLocal.getIv().toString());
        bo.setSuppScene(SupplementLoanConstants.SUPPLEMENT_IN_LOAN_SCENE);
    }

    public void recieveSupplementLoanInfo(Map<String, String> supplementInfo) {
        String uid = supplementInfo.get("uid");
        String supplementInfoStr = supplementInfo.get("supplementInfo");
        if (StringUtils.isEmpty(supplementInfoStr)) {
            log.info("{}_未获取到补件完成相关信息", JSON.toJSONString(supplementInfo));
            return;
        }
        SupplementLoanLogBo completeInfo = JSON.parseObject(supplementInfoStr, SupplementLoanLogBo.class);
        if (null == completeInfo || StringUtils.isEmpty(completeInfo.getLoanSupplementUniqueId())) {
            return;
        }

        String lockKey = "supplement_lock_" + uid;
        try {
            distributedLock.lock(lockKey);
            SupplementLoanLogExample example = new SupplementLoanLogExample();
            example.createCriteria()
                    .andUidEqualTo(uid);

            List<SupplementLoanLog> currentLists = supplementLoanLogMapper.selectByExample(example);
            if (CollectionUtils.isEmpty(currentLists)) {
                return;
            }

            for (SupplementLoanLog loanLog : currentLists) {
                if (StringUtils.equals(completeInfo.getLoanSupplementUniqueId(), loanLog.getLoanSupplementUniqueId())) {
                    // 处理补件完成信息更新
                    dealSupplementLog(completeInfo, loanLog);
                }
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 处理补件完成信息更新
     *
     * @param completeInfo 补件消息信息
     * @param loanLog      表中存储的补件记录
     */
    private void dealSupplementLog(SupplementLoanLogBo completeInfo, SupplementLoanLog loanLog) {
        // 通讯录 补件完成时间记录
        if (!StringUtils.equals(SupplementLoanConstants.NOT_SUPPLEMENT_IN_LOAN, loanLog.getPhonelistSupp())
                && (null == loanLog.getPhonelistSuppTime())
                && (null != completeInfo.getPhoneListSuppTime())) {
            loanLog.setPhonelistSuppTime(completeInfo.getPhoneListSuppTime());
        }
        // 人脸 补件完成时间记录
        if (!StringUtils.equals(SupplementLoanConstants.NOT_SUPPLEMENT_IN_LOAN, loanLog.getPhoSupp())
                && (null == loanLog.getPhoSuppTime())
                && (null != completeInfo.getPhoSuppTime())) {
            loanLog.setPhoSuppTime(completeInfo.getPhoSuppTime());
        }
        // 身份证 补件完成时间记录
        if (!StringUtils.equals(SupplementLoanConstants.NOT_SUPPLEMENT_IN_LOAN, loanLog.getIdtSupp())
                && (null == loanLog.getIdtSuppTime())
                && (null != completeInfo.getIdtSuppTime())) {
            loanLog.setIdtSuppTime(completeInfo.getIdtSuppTime());
        }
        // 个人信息 补件完成时间记录
        if (!StringUtils.equals(SupplementLoanConstants.NOT_SUPPLEMENT_IN_LOAN, loanLog.getInfoSupp())
                && (null == loanLog.getInfSuppTime())
                && (null != completeInfo.getInfoSuppTime())) {
            loanLog.setInfSuppTime(completeInfo.getInfoSuppTime());
            if (StringUtils.isNotEmpty(completeInfo.getInfSubmit())) {
                loanLog.setInfSubmit(completeInfo.getInfSubmit());
            }
        }
        // 联系人 补件完成时间记录
        if (!StringUtils.equals(SupplementLoanConstants.NOT_SUPPLEMENT_IN_LOAN, loanLog.getContactSupp())
                && (null == loanLog.getContactSuppTime())
                && (null != completeInfo.getContactSuppTime())) {
            loanLog.setContactSuppTime(completeInfo.getContactSuppTime());

            loanLog.setContactSubmitNo(completeInfo.getContactSubmitNo());
        }

        // 总的补件完成时间
        if ((null == loanLog.getSuppTime()) && (null != completeInfo.getSuppTime())) {
            loanLog.setSuppTime(completeInfo.getSuppTime());
        }
        supplementLoanLogMapper.updateByPrimaryKey(loanLog);
    }

    public SupplementLoanLog getRecentLoanLog(String uid) {
        SupplementLoanLogExample example = new SupplementLoanLogExample();
        example.createCriteria()
                .andUidEqualTo(uid);
        example.setOrderByClause("created_at desc");
        List<SupplementLoanLog> supplementLoanLogList = supplementLoanLogMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(supplementLoanLogList)) {
            return supplementLoanLogList.get(0);
        }
        return null;
    }

    public int updateLoanLog(SupplementLoanLog log) {
        return supplementLoanLogMapper.updateByPrimaryKey(log);
    }
}
