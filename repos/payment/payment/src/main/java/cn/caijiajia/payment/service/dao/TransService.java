package cn.caijiajia.payment.service.dao;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.DataIsolationUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Created by Panyuanyuan on 2017/9/22.
 */
@Service
public class TransService {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    /**
     * 根据交易信息查询用户信息
     *
     * @param channel
     * @param date
     * @param transSerial
     * @return
     */
    public List<Object> selectUserInfoByTransV2(String channel, Date date, String transSerial, List<String> enterprises) {
        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andThirdPartyMerchDayEqualTo(date)
                .andThirdPartyChannelEqualTo(channel)
                .andThirdPartyMerchSerialEqualTo(transSerial)
                .andTransTypeEqualTo(TransType.USER_PAY.toString());

        Boolean needDataIsolation = DataIsolationUtil.isNeedDataIsolation(enterprises);

        if(BooleanUtils.isTrue(needDataIsolation)){
            criteria.andUidLike(DataIsolationUtil.UID_PREFIX);
        }else if(BooleanUtils.isFalse(needDataIsolation)){
            criteria.andUidNotLike(DataIsolationUtil.UID_PREFIX);
        }

        List<PaymentTrans> transLogs = paymentTransMapper.selectByExample(example);

        List<Object> resultList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(transLogs)) {
            for (PaymentTrans transLog : transLogs) {
                Optional<PaymentTransInfo> validationLog = paymentTransRepository.getValidationLog(transLog.getUid(), transLog.getCardNo(), null, TransResultStatus.SUCCESS);

                String mobile = "";
                if (validationLog.isPresent()) {
                    if (!StringUtils.isBlank(validationLog.get().getMobile())) {
                        mobile = validationLog.get().getMobile();
                    }
                }
                Map<String, String> resultMap = Maps.newHashMap();
                resultMap.put("name", transLog.getName());
                resultMap.put("mobile", mobile);
                resultMap.put("uid", transLog.getUid());
                resultList.add(resultMap);
            }
        }

        return resultList;
    }

}
