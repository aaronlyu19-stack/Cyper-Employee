package cn.caijiajia.payment.service.paychannel.allinpay.service;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransShareLog;
import cn.caijiajia.payment.repository.dto.TransShareLogExample;
import cn.caijiajia.payment.repository.master.TransShareLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-06-01
 */
@Service
public class AllinPayShareService {

    @Autowired
    private TransShareLogMapper transShareLogMapper;

    public void updateShareLogStatusIfShared(boolean share, String transSerial, TransResultStatus resultStatus) {
        if (share) {
            updateShareLogStatus(transSerial, resultStatus);
        }
    }

    public boolean isShare(TransLog transLog) {
        if (!TransType.USER_PAY.toString().equals(transLog.getTransType())) {
            return false;
        }
        TransShareLogExample example = new TransShareLogExample();
        example.createCriteria().andTransSerialEqualTo(transLog.getTransSerial());
        return transShareLogMapper.countByExample(example) > 0;
    }

    /**
     * 更新分账记录
     */
    private void updateShareLogStatus(String transSerial, TransResultStatus resultStatus) {
        TransShareLog transShareLog = new TransShareLog();
        transShareLog.setShareStatus(resultStatus.toString());
        TransShareLogExample example = new TransShareLogExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);
        transShareLogMapper.updateByExampleSelective(transShareLog, example);
    }
}
