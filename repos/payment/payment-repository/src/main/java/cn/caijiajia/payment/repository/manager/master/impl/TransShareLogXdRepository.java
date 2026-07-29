package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.repository.dto.TransLogXdPo;
import cn.caijiajia.payment.repository.dto.TransShareLog;
import cn.caijiajia.payment.repository.dto.TransShareLogExample;
import cn.caijiajia.payment.repository.dto.TransShareLogXdPo;
import cn.caijiajia.payment.repository.master.TransShareLogXdMapper;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * trans_share_log_xd 持久层操作服务
 */
@Slf4j
@Service
public class TransShareLogXdRepository {

    @Autowired
    private TransShareLogXdMapper transShareLogXdMapper;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * 根据 transSerial 查询 trans_share_log_xd
     *
     * @param transSerial 交易流水号
     * @return trans_share_log_xd 列表
     */
    public List<TransShareLogInfo> listByTransLogTransSerial(String transSerial, String merchSerial, TransResultStatus transResultStatus) {
        Args.notBlank(transSerial, "transSerial");

        Condition<TransShareLogXdPo> condition = new Condition<>(TransShareLogXdPo.class);
        QueryCondition<TransShareLogXdPo> and = condition.and();
        and.andEqual(TransShareLogXdPo::getTransSerial, transSerial);
        if (StringUtils.isNoneBlank(merchSerial)) {
            and.andEqual(TransShareLogXdPo::getMerchSerial, merchSerial);
        }

        if (transResultStatus != null) {
            and.andEqual(TransShareLogXdPo::getShareStatus, transResultStatus.name());
        }

        List<TransShareLogXdPo> transShareLogXdPoList = transShareLogXdMapper.findAllByCondition(condition);

        if (CollectionUtils.isEmpty(transShareLogXdPoList)) {
            return null;
        }

        return transShareLogXdPoList.stream()
                .map(transShareLog -> modelMapper.map(transShareLog, TransShareLogInfo.class))
                .collect(Collectors.toList());
    }

    /**
     * 批量插入 trans_share_log_xd
     *
     * @param transShareLogList trans_share_log_xd 列表
     * @return 插入条数
     */
    public int batchInsert(List<TransShareLogXdPo> transShareLogList) {
        Args.notEmpty(transShareLogList, "transShareLogList");

        Hints<TransShareLogXdPo> hints = new Hints<>();
        // null 值不插入数据库
        hints.ignoreNullValue(true);

        return transShareLogXdMapper.saveAllByHints(transShareLogList, hints);
    }

    /**
     * 更新 trans_share_log_xd
     *
     * @param transShareLogInfo trans_share_log_xd
     * @param transSerial       交易流水号
     * @param merchSerial       商户流水号
     * @return 更新条数
     */
    public int updateTransSerialMerchSerial(TransShareLogInfo transShareLogInfo, String transSerial, String merchSerial) {
        Args.notNull(transShareLogInfo, "transShareLogInfo");
        Args.notBlank(transSerial, "transSerial");

        TransShareLogXdPo record = modelMapper.map(transShareLogInfo, TransShareLogXdPo.class);
        if (!Objects.isNull(transShareLogInfo.getThirdPartyResultJson())) {
            record.setThirdPartyResult(JSONObject.toJSONString(transShareLogInfo.getThirdPartyResultJson()));
        }

        Condition<TransShareLogXdPo> condition = new Condition<>(TransShareLogXdPo.class);
        QueryCondition<TransShareLogXdPo> and = condition.and();
        and.andEqual(TransShareLogXdPo::getTransSerial, transSerial);
        if (!StringUtils.isBlank(merchSerial)) {
            and.andEqual(TransShareLogXdPo::getMerchSerial, merchSerial);
        }

        Hints<TransShareLogXdPo> transShareLogXdPoHints = new Hints<>();
        return transShareLogXdMapper.updateByHints(record, condition, transShareLogXdPoHints);
    }


    /**
     * 更新 trans_share_log_xd
     *
     * @param transSerial 交易流水号
     * @param transResultStatus 交易结果
     */
    public void updateShareLogStatusByTransSerial(TransResultStatus transResultStatus, String transSerial) {
        TransShareLogXdPo updateShareLog = new TransShareLogXdPo();
        updateShareLog.setShareStatus(transResultStatus.toString());
        Condition<TransShareLogXdPo> condition = new Condition<>(TransShareLogXdPo.class);
        condition.and().andEqual(TransShareLogXdPo::getTransSerial, transSerial);
        transShareLogXdMapper.update(updateShareLog, condition);
    }
}
