package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ReconResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.repository.dto.TransShareLog;
import cn.caijiajia.payment.repository.dto.TransShareLogExample;
import cn.caijiajia.payment.repository.manager.master.ITransShareLogRepository;
import cn.caijiajia.payment.repository.master.TransShareLogMapper;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author liMingLiang
 * @date 2019/10/14
 */
@Slf4j
@Repository
public class TransShareLogRepositoryImpl implements ITransShareLogRepository {

    @Autowired
    private TransShareLogMapper transShareLogMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public List<TransShareLog> listByTransLogTransSerial(String transSerial) {
        Args.notBlank(transSerial, "transSerial");

        TransShareLogExample example = new TransShareLogExample();
        example.createCriteria()
                .andTransSerialEqualTo(transSerial);

        return transShareLogMapper.selectByExample(example);
    }

    @Override
    public List<TransShareLog> listTransSerial(String transSerial, String merchSerial, TransResultStatus transResultStatus) {
        Args.notBlank(transSerial, "transSerial");

        TransShareLogExample example = new TransShareLogExample();
        TransShareLogExample.Criteria criteria = example.createCriteria()
                .andTransSerialEqualTo(transSerial);
        if (!StringUtils.isBlank(merchSerial)) {
            criteria.andMerchSerialEqualTo(merchSerial);
        }
        if (!Objects.isNull(transResultStatus)) {
            criteria.andShareStatusEqualTo(transResultStatus.name());
        }

        return transShareLogMapper.selectByExample(example);
    }

    @Override
    public void updateShareLogFailed(String transSerial) {
        TransShareLog updateShareLog = new TransShareLog();
        updateShareLog.setShareStatus(TransResultStatus.FAILED.toString());
        TransShareLogExample example = new TransShareLogExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);
        transShareLogMapper.updateByExampleSelective(updateShareLog, example);
    }

    @Override
    public void updateShareLogStatusByTransSerial(TransResultStatus transResultStatus, String transSerial) {
        TransShareLog updateShareLog = new TransShareLog();
        updateShareLog.setShareStatus(transResultStatus.toString());
        TransShareLogExample example = new TransShareLogExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);
        transShareLogMapper.updateByExampleSelective(updateShareLog, example);
    }

    @Override
    public int updateTransSerialMerchSerial(TransShareLogInfo transShareLogInfo, String transSerial, String merchSerial) {
        Args.notNull(transShareLogInfo, "transShareLogInfo");
        Args.notBlank(transSerial, "transSerial");

        TransShareLog record = modelMapper.map(transShareLogInfo, TransShareLog.class);
        if (!Objects.isNull(transShareLogInfo.getThirdPartyResultJson())) {
            record.setThirdPartyResult(JSONObject.toJSONString(transShareLogInfo.getThirdPartyResultJson()));
        }

        TransShareLogExample example = new TransShareLogExample();
        TransShareLogExample.Criteria criteria = example.createCriteria()
                .andTransSerialEqualTo(transSerial);
        if (!StringUtils.isBlank(merchSerial)) {
            criteria.andMerchSerialEqualTo(merchSerial);
        }
        return transShareLogMapper.updateByExampleSelective(record, example);
    }

    /**
     * 记录分账信息
     */
    @Override
    public void batchCreatedTransShareLog(TransShareLog transShareLog, Map<String, Integer> memberIdAmount, PayChannelEnum payChannel, ThirdPartyChannel realChannel) {
        List<TransShareLog> transShareLogs = Lists.newArrayList();

        memberIdAmount.entrySet().forEach(memberAmount -> {
            TransShareLog record = new TransShareLog();
            record.setMemberId(transShareLog.getMemberId());
            record.setMerchDate(transShareLog.getMerchDate());
            record.setMerchSerial(transShareLog.getMerchSerial());
            record.setShareAmount(memberAmount.getValue());
            record.setShareMemberId(memberAmount.getKey());
            record.setShareStatus(TransResultStatus.UNKNOWN.toString());
            record.setShareReconStatus(ReconResultStatus.UNRECON.toString());
            record.setThirdPartyChannel(payChannel.name());
            record.setRealChannel(realChannel.name());
            record.setTransSerial(transShareLog.getTransSerial());
            record.setUid(transShareLog.getUid());
            record.setBizCode(transShareLog.getBizCode());
            transShareLogs.add(record);
        });

        if (!CollectionUtils.isEmpty(transShareLogs)) {
            transShareLogMapper.batchInsert(transShareLogs);
        }
    }

    @Override
    public int batchInsert(List<TransShareLog> transShareLogList) {
        return transShareLogMapper.batchInsert(transShareLogList);
    }
}
