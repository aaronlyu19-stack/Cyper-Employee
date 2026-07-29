package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.common.AccountChangeBo;
import cn.caijiajia.fundcore.domain.AccountChangeLog;
import cn.caijiajia.fundcore.domain.AccountChangeLogExample;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.mapper.AccountChangeLogMapper;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 账户表更记录表
 *
 * Created by huangshimin on 2020-12-23.
 */
@Service
public class AccountChangeService extends BaseDbService {

    @Autowired
    private AccountChangeLogMapper accountChangeLogMapper;


    /**
     * 记录用户变更记录
     * @param accountChangeBo
     * @param creditInfo
     */
    public void insertAccountChangeLog(AccountChangeBo accountChangeBo, CreditInfo creditInfo) {
        AccountChangeLog accountChangeLog = new AccountChangeLog();
        accountChangeLog.setUid(creditInfo.getUid());
        accountChangeLog.setChangeAfterRate(accountChangeBo.getChangeAfterRate());
        accountChangeLog.setChangeBeforeRate(accountChangeBo.getChangeBeforeRate());
        accountChangeLog.setChangeTime(accountChangeBo.getChangeTime());
        accountChangeLog.setValidityEndDate(accountChangeBo.getValidityEndDate());
        accountChangeLog.setValidityStartDate(accountChangeBo.getValidityStartDate());
        accountChangeLog.setChangeType(accountChangeBo.getChangeType());
        accountChangeLog.setOriginalLimit(accountChangeBo.getOriginalLimit());
        accountChangeLog.setCurrentLimit(accountChangeBo.getCurrentLimit());
        accountChangeLog.setCustomerNo(accountChangeBo.getCustomerNo());
        accountChangeLog.setSerialNumber(accountChangeBo.getSerialNumber());
        accountChangeLog.setResponseInfo(JSONObject.toJSONString(accountChangeBo.getResponseInfo()));
        accountChangeLog.setRsv1(accountChangeBo.getApplyNo());
        accountChangeLog.setFund(creditInfo.getChannel());
        accountChangeLogMapper.insertSelective(accountChangeLog);
    }

    /**
     * 根据uid，查询最近一条调价信息
     * @param uid
     * @param changeType
     * @return
     */
    public AccountChangeLog queryAccountChangeLogByUid(String uid, String changeType) {
        AccountChangeLogExample accountChangeLogExample = new AccountChangeLogExample();
        initAccountChangeLogExampleCriteria().apply(accountChangeLogExample).andUidEqualTo(uid).andChangeTypeEqualTo(changeType);
        accountChangeLogExample.setOrderByClause("id desc");
        List<AccountChangeLog> accountChangeLogs = accountChangeLogMapper.selectByExample(accountChangeLogExample);
        return CollectionUtils.isEmpty(accountChangeLogs) ? null : accountChangeLogs.get(0);
    }
}
