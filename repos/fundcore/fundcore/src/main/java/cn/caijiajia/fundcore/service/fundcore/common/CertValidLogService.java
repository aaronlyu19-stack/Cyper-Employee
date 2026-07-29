package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.domain.CertValidLog;
import cn.caijiajia.fundcore.domain.CertValidLogExample;
import cn.caijiajia.fundcore.mapper.CertValidLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CertValidLogService extends BaseDbService {
    @Autowired
    private CertValidLogMapper certValidLogMapper;

    public CertValidLog selectCertValidLogByUid(String uid) {
        CertValidLogExample example = new CertValidLogExample();
        initCertValidLogExampleCriteria().apply(example).andUidEqualTo(uid);
        List<CertValidLog> certValidLogList = certValidLogMapper.selectByExample(example);
        return CollectionUtils.isNotEmpty(certValidLogList) ? certValidLogList.get(0) : null;
    }

    public void insertCertValidLog(CertValidLog certValidLog) {
        certValidLogMapper.insertSelective(certValidLog);
    }

    public void updateCertValidLog(String uid, CertValidLog certValidLog) {
        CertValidLogExample example = new CertValidLogExample();
        initCertValidLogExampleCriteria().apply(example).andUidEqualTo(uid);
        certValidLogMapper.updateByExampleSelective(certValidLog, example);
    }

    public void insertOrUpdateCertValidLog(String uid, CertValidLog certValidLog) {
        if (selectCertValidLogByUid(uid) != null) {
            updateCertValidLog(uid, certValidLog);
        } else {
            certValidLog.setUid(uid);
            insertCertValidLog(certValidLog);
        }
    }
}
