package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.util.TransLogUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * trans log service impl
 *
 * @date 2021-09-17 19:26
 */
@Service
public class TransServiceImpl implements ITransService {

    @Autowired
    private ITransLogRepository transLogRepository;

    @Autowired
    private ITransShareLogService transShareLogService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public TransLogInfo getByBizSerialChannelTransType(String bizSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {

        TransLog transLog = transLogRepository.getByBizSerialChannelTransType(bizSerial, thirdPartyChannel.name(), transType.name());

        if (transLog == null) {
            return null;
        }
        TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
        JSONObject extend = TransLogUtils.fetchTransLogExtend(transLog);
        transLogInfo.setExtend(extend);
        return transLogInfo;
    }

    @Override
    public List<TransLogInfo> listBizSerialTransTypeDesc(String bizSerial, TransType transType) {

        List<TransLog> transLogList = transLogRepository.listBizSerialTransTypeDesc(bizSerial, transType.name());

        if (CollectionUtils.isEmpty(transLogList)) {
            return null;
        }

        List<TransLogInfo> transLogInfoList = transLogList.stream()
                .map(transLog -> {
                    TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
                    JSONObject extend = TransLogUtils.fetchTransLogExtend(transLog);
                    transLogInfo.setExtend(extend);
                    return transLogInfo;
                })
                .collect(Collectors.toList());

        return transLogInfoList;
    }

    @Override
    public List<TransLogInfo> listOrderNoTransTypeDesc(String orderNo, TransType transType) {
        List<TransLog> transLogList = transLogRepository.listOrderNoTransTypeDesc(orderNo, transType.name());

        if (CollectionUtils.isEmpty(transLogList)) {
            return null;
        }

        List<TransLogInfo> transLogInfoList = transLogList.stream()
                .map(transLog -> {
                    TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
                    return transLogInfo;
                })
                .collect(Collectors.toList());

        return transLogInfoList;
    }

    @Override
    public TransLogInfo getByBizSerialRealChannelTransType(String bizSerial, ThirdPartyChannel realChannel, TransType transType) {

        TransLog transLog = transLogRepository.getByBizSerialRealChannelTransType(bizSerial, realChannel.name(), transType.name());

        if (transLog == null) {
            return null;
        }

        TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
        JSONObject extend = TransLogUtils.fetchTransLogExtend(transLog);
        transLogInfo.setExtend(extend);
        return transLogInfo;
    }

    @Override
    public TransLogInfo getMerchSerialChannelTransType(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {
        TransLog transLog = transLogRepository.getMerchSerialChannelTransType(merchSerial, thirdPartyChannel, transType);

        if (transLog == null) {
            return null;
        }

        TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
        JSONObject extend = TransLogUtils.fetchTransLogExtend(transLog);
        transLogInfo.setExtend(extend);
        return transLogInfo;
    }

    @Override
    public TransLogInfo getUnknownTransByBizSerialTransType(String bizSerial, TransType transType) {
        TransLog transLog = transLogRepository.getUnknownTransByBizSerialTransType(bizSerial, transType);
        if (transLog == null) {
            return null;
        }

        TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
        JSONObject extend = TransLogUtils.fetchTransLogExtend(transLog);
        transLogInfo.setExtend(extend);
        return transLogInfo;
    }

    @Override
    public TransLogInfo getTransSerial(String transSerial) {
        TransLog transLog = transLogRepository.getTransSerial(transSerial);
        if (transLog == null) {
            return null;
        }

        TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
        JSONObject extend = TransLogUtils.fetchTransLogExtend(transLog);
        transLogInfo.setExtend(extend);
        return transLogInfo;
    }

    /**
     * updateFinalResultByPrimaryKey
     * @param transLogInfo  transLogInfo
     * @param syncUpdateShareLog     syncUpdateShareLog
     * @return  int
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public int updateFinalResultByPrimaryKey(TransLogInfo transLogInfo, boolean syncUpdateShareLog) {
        Args.notBlank(transLogInfo.getTransSerial(), "transSerial");

        // 更新 trans_log 状态
        int updateRecordNum = transLogRepository.updateByPrimaryKeySelective(transLogInfo);

        if (!syncUpdateShareLog) {
            // 不需要同步更新trans_share_log
            return updateRecordNum;
        }

        List<TransShareLogInfo> transShareLogInfoList = transShareLogService.listByTransLogTransSerial(transLogInfo.getTransSerial());
        if (!CollectionUtils.isEmpty(transShareLogInfoList)) {
            // 同步更新 trans_share_log
            transShareLogService.updateShareLogStatusByTransSerial(transLogInfo.getResult(), transLogInfo.getTransSerial());
        }

        return updateRecordNum;
    }


    /**
     *  updateFinalResultByPrimaryKey
     * @param entityTypeEnum entityTypeEnum
     * @param transLogInfo transLogInfo信息
     * @param syncUpdateShareLog syncUpdateShareLog
     * @return 数量
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public int updateFinalResultByPrimaryKey(EntityTypeEnum entityTypeEnum ,TransLogInfo transLogInfo, boolean syncUpdateShareLog) {
        Args.notBlank(transLogInfo.getTransSerial(), "transSerial");
        String transSerial = transLogInfo.getTransSerial();
        // 更新 trans_log 状态
        int updateRecordNum = mulEntityDataShardingTableService.updateFinalResultByPrimaryKey(entityTypeEnum, transLogInfo, TransType.USER_PAY);

        if (!syncUpdateShareLog) {
            // 不需要同步更新trans_share_log
            return updateRecordNum;
        }
        List<TransShareLogInfo> transShareLogInfoList = mulEntityDataShardingTableService.listByTransLogTransSerial(entityTypeEnum, transSerial);
        if (!CollectionUtils.isEmpty(transShareLogInfoList)) {
            // 同步更新 trans_share_log
            mulEntityDataShardingTableService.updateShareLogStatusByTransSerial(entityTypeEnum,transLogInfo.getResult(), transSerial);
        }

        return updateRecordNum;
    }

    @Override
    public int updateResultPrimaryKey(TransResultStatus transResultStatus, String transSerial, TransLogInfo transLogInfo) {
        Args.notNull(transResultStatus, "transResultStatus");
        Args.notBlank(transSerial, "transSerial");
        Args.notNull(transLogInfo, "transLogInfo");

        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andTransSerialEqualTo(transSerial)
                .andResultEqualTo(transResultStatus.name());

        int updateRecordNum = transLogRepository.updateByExampleSelective(transLogInfo, transLogExample);

        return updateRecordNum;
    }

}
