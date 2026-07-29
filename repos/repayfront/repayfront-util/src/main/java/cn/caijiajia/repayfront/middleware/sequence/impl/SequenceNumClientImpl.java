package cn.caijiajia.repayfront.middleware.sequence.impl;

import cn.caijiajia.repayfront.middleware.sequence.ISequenceNumClient;
import cn.caijiajia.repayfront.middleware.sequence.constants.SeqNumCode;
import cn.caijiajia.repayfront.middleware.sequence.constants.SeqNumPrefix;
import cn.caijiajia.repayfront.middleware.sequence.service.RepaySequenceNumService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Service
public class SequenceNumClientImpl implements ISequenceNumClient {

    @Autowired
    private RepaySequenceNumService repaySequenceNumService;

    @Override
    public String auditPolicy() {
        ImmutablePair<String, String> pair = repaySequenceNumService.batchSeqNum(SeqNumCode.AUDIT_POLICY);
        return SeqNumPrefix.AUDIT_POLICY + StringUtils.replace(pair.left, "-", "") + "-" + pair.right;
    }

    @Override
    public String auditRecord() {
        ImmutablePair<String, String> pair = repaySequenceNumService.batchSeqNum(SeqNumCode.AUDIT_RECORD);
        return SeqNumPrefix.AUDIT_RECORD + StringUtils.replace(pair.left, "-", "") + "-" + pair.right;
    }
}
