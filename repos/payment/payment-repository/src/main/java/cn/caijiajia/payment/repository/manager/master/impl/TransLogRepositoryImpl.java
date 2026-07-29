package cn.caijiajia.payment.repository.manager.master.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;

/**
 * @author liMingLiang
 * @date 2019-03-27
 */
@Slf4j
@Service
public class TransLogRepositoryImpl implements ITransLogRepository {

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private ModelMapper modelMapper;

    private static final String ID_DESC_LIMIT = "id desc limit %s";

    @Override
    public int updateByPrimaryKeySelective(TransLogInfo transLogInfo) {
        TransLog transLog = modelMapper.map(transLogInfo, TransLog.class);
        transLog.setExtend(getExtendStrOrNull(transLogInfo));
        transLog.setThirdPartyResult(StringUtils.left(transLog.getThirdPartyResult(), 490));
        transLog.setMessage(StringUtils.left(transLog.getMessage(), 180));
        Args.notBlank(transLog.getTransSerial(), "transSerial");
        return transLogMapper.updateByPrimaryKeySelective(transLog);
    }

    @Override
    public int updateByExampleSelective(TransLogInfo transLogInfo, TransLogExample example) {
        TransLog transLog = modelMapper.map(transLogInfo, TransLog.class);
        transLog.setExtend(getExtendStrOrNull(transLogInfo));
        transLog.setThirdPartyResult(StringUtils.left(transLog.getThirdPartyResult(), 490));
        transLog.setMessage(StringUtils.left(transLog.getMessage(), 180));

        return transLogMapper.updateByExampleSelective(transLog, example);
    }

    private String getExtendStrOrNull(TransLogInfo transLogInfo) {
        JSONObject extend = transLogInfo.getExtend();
        if (extend == null) {
            return null;
        }
        return JSON.toJSONString(extend);
    }

    @Override
    public String insert(TransLogInfo transLogBo) {
        Args.notNull(transLogBo, "transLogInfo");

        TransLog transLog = new TransLog();
        modelMapper.map(transLogBo, transLog);
        transLog.setExtend(JSON.toJSONString(transLogBo.fetchExtend()));
        try {
            transLogMapper.insertSelective(transLog);
        } catch (DuplicateKeyException e) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.ILLEGAL_DUPLICATE_KEY, "transLogInfo:" + transLog.getTransSerial() + "," + e.getMessage());
        }
        return transLog.getTransSerial();
    }

    @Override
    public int insertSelective(TransLogInfo transLogInfo) {
        Args.notNull(transLogInfo, "transLogInfo");
        Args.notBlank(transLogInfo.getBizSerial(), "bizSerial");
        Args.notNull(transLogInfo.getTransType(), "transType");

        TransLog transLog = new TransLog();
        modelMapper.map(transLogInfo, transLog);
        transLog.setExtend(JSON.toJSONString(transLogInfo.fetchExtend()));

        return transLogMapper.insertSelective(transLog);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public int batchUpdateOrderNoResultSelective(List<String> orderNoList, String result, TransLogInfo transLogInfo) {
        if (CollectionUtils.isEmpty(orderNoList)
                || StringUtils.isBlank(result)
                || Objects.isNull(transLogInfo)) {
            return 0;
        }

        TransLog record = new TransLog();
        modelMapper.map(transLogInfo, record);

        AtomicInteger count = new AtomicInteger(0);
        orderNoList.forEach(orderNo -> {
            TransLogExample example = new TransLogExample();
            example.createCriteria()
                    .andOrderNoEqualTo(orderNo)
                    .andResultEqualTo(result);
            count.addAndGet(transLogMapper.updateByExampleSelective(record, example));
        });

        return count.get();
    }

    @Override
    public void batchUpdateFeeByMerchSerial(List<TransLogInfo> transLogInfoList) {
        if (CollectionUtils.isEmpty(transLogInfoList)) {
            return;
        }
        transLogMapper.batchUpdateFeeByMerchSerial(ConvertUtils.convert(transLogInfoList, transLogInfo -> {
            TransLog transLog = new TransLog();
            transLog.setFee(transLogInfo.getFee());
            transLog.setMerchSerial(transLogInfo.getMerchSerial());
            return transLog;
        }));
    }

    @Override
    public TransLog getByBizSerialChannelTransType(String bizSerial, String thirdPartyChannel, String transType) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notBlank(thirdPartyChannel, "thirdPartyChannel");
        Args.notBlank(transType, "transType");

        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andThirdPartyChannelEqualTo(thirdPartyChannel)
                .andTransTypeEqualTo(transType);
        List<TransLog> transLogs = transLogMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else if (transLogs.size() > 1) {
            log.error("trans_log has multiple record, bizSerial={}, thirdPartyChannel={}, transType={}", bizSerial, thirdPartyChannel, transType);
            throw new CjjServerException(ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getCode(), ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getMsg());
        }
        return transLogs.get(0);
    }

    @Override
    public List<TransLog> listBizSerialTransTypeDesc(String bizSerial, String transType) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");

        TransLogExample example = new TransLogExample();
        example.setOrderByClause("id desc");
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType);
        List<TransLog> transLogs = transLogMapper.selectByExample(example);

        return transLogs;
    }

    @Override
    public List<TransLog> listOrderNoTransTypeDesc(String orderNo, String transType) {
        Args.notBlank(orderNo, "orderNo");
        Args.notNull(transType, "transType");

        TransLogExample example = new TransLogExample();
        example.setOrderByClause("id desc");
        example.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andTransTypeEqualTo(transType);
        List<TransLog> transLogList = transLogMapper.selectByExample(example);

        return transLogList;
    }

    @Override
    public List<TransLog> listOrderNoTransTypeDescLimit(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType, List<TransResultStatus> transResultStatusList, int limitNum) {
        Args.notBlank(merchSerial, "merchSerial");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(transType, "transType");
        Args.notEmpty(transResultStatusList, "transResultStatusList");
        if (limitNum <= 0) {
            limitNum = 10;
        }

        List<String> transResultStatusStrList = transResultStatusList.stream()
                .map(TransResultStatus::name)
                .collect(Collectors.toList());
        TransLogExample example = new TransLogExample();
        example.setOrderByClause(String.format(ID_DESC_LIMIT, limitNum));
        example.createCriteria()
                .andMerchSerialEqualTo(merchSerial)
                .andThirdPartyChannelEqualTo(thirdPartyChannel.getChannelCode().name())
                .andTransTypeEqualTo(transType.name())
                .andResultIn(transResultStatusStrList);

        List<TransLog> transLogList = transLogMapper.selectByExample(example);
        return transLogList;
    }

    @Override
    public TransLog getByBizSerialRealChannelTransType(String bizSerial, String realChannel, String transType) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notBlank(realChannel, "realChannel");
        Args.notBlank(transType, "transType");

        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType)
                .andRealChannelEqualTo(realChannel);
        List<TransLog> transLogs = transLogMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else if (transLogs.size() > 1) {
            log.error("trans_log has multiple record, bizSerial={}, realChannel={}, transType={}", bizSerial, realChannel, transType);
            throw new CjjServerException(ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getCode(), ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getMsg());
        }
        return transLogs.get(0);
    }

    @Override
    public TransLog getMerchSerialChannelTransType(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {
        Args.notBlank(merchSerial, "merchSerial");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(transType, "transType");

        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andMerchSerialEqualTo(merchSerial)
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name())
                .andTransTypeEqualTo(transType.name());
        List<TransLog> transLogs = transLogMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else if (transLogs.size() > 1) {
            log.error("trans_log has multiple record, bizSerial={}, realChannel={}, transType={}", merchSerial, thirdPartyChannel.name(), transType.name());
            throw new CjjServerException(ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getCode(), ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getMsg());
        }
        return transLogs.get(0);
    }

    @Override
    public TransLog getUnknownTransByBizSerialTransType(String bizSerial, TransType transType) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");

        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andResultIn(PayUtils.getUnknownStatusList())
                .andTransTypeEqualTo(transType.name());

        List<TransLog> transLogs = transLogMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else if (transLogs.size() > 1) {
            log.error("trans_log has multiple record, bizSerial={}, transType={}", bizSerial, transType.name());
            throw new CjjServerException(ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getCode(), ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getMsg());
        }
        return transLogs.get(0);
    }

    @Override
    public TransLog getTransSerial(String transSerial) {
        Args.notBlank(transSerial, "transSerial");

        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andTransSerialEqualTo(transSerial);

        List<TransLog> transLogList = transLogMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(transLogList)) {
            return null;
        }
        return transLogList.get(0);
    }

    @Override
    public int countTransLog(String payChannel, String result, String cardNo, Date merchDate) {
        TransLogExample countExample = new TransLogExample();
        countExample.createCriteria().andThirdPartyChannelEqualTo(payChannel)
                .andCardNoEqualTo(cardNo)
                .andResultEqualTo(TransResultStatus.FAILED.toString())
                .andMerchDateEqualTo(merchDate);
        return transLogMapper.countByExample(countExample);
    }

}
