package cn.caijiajia.payment.service.ossDataSync.process;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.payment.common.enums.SyncDataProcessorEnum;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentContractInfo;
import cn.caijiajia.payment.repository.master.PaymentContractInfoMapper;
import cn.caijiajia.payment.util.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统自动开户处理器
 */
@Slf4j
@Component
public class ContractInfoSyncDataProcessor extends SyncDataProcessor<PaymentContractInfo> {

    @Autowired
    private PaymentContractInfoMapper paymentContractInfoMapper;

    private static final String SPLITER = "\\^";


    /**
     * oss 文件中数据解析为bo
     *
     * @param line oss 文件中数据
     * @return 解析后bo
     */
    @Override
    public PaymentContractInfo convert(String line) {
        if (StringUtils.isBlank(line)) {
            return null;
        }
        List<String> fields = Arrays.stream(line.split(SPLITER)).map(this::filedWrapper).collect(Collectors.toList());
        String extend = fields.get(12);
        if (StringUtils.isBlank(extend)) {
            return null;
        }
        PaymentTransInfo.Extend transExtend = JSON.parseObject(extend, PaymentTransInfo.Extend.class);
        PaymentTransInfo.SignContractNoLog signContractNoLog = transExtend.getSignContractNoLog();
        if (ObjectUtil.isEmpty(signContractNoLog)) {
            log.debug("ContractInfoSyncDataProcessor,源数据拓展信息缺失,orderNo:{}",fields.get(0));
            return null;
        }

        PaymentContractInfo.Extend contractExtend = getExtend(fields, signContractNoLog);

        return new PaymentContractInfo()
                .setUid(fields.get(1))
                .setName(fields.get(2))
                .setCardNo(fields.get(3))
                .setCardType(fields.get(4))
                .setMobile(fields.get(5))
                .setCertificateType(fields.get(6))
                .setCertificateNo(fields.get(7))
                .setChannel(fields.get(8))
                .setMerchId(fields.get(9))
                .setContractNo(signContractNoLog.getContractNo())
                .setSource(signContractNoLog.getShareFund())
                .setNeedResignFlag(signContractNoLog.getNeedReSignFlag() == null ? Boolean.FALSE.toString() : signContractNoLog.getNeedReSignFlag().toString())
                .setSilentSignFlag(signContractNoLog.getSilentSignFlag() == null ? Boolean.FALSE.toString() : signContractNoLog.getSilentSignFlag().toString())
                .setExtend(JSON.toJSONString(contractExtend))
                .setFinishAt(DateUtil.stringToDate(fields.get(13), DateUtil.ALL))
                .setCreatedAt(DateUtil.stringToDate(fields.get(14), DateUtil.ALL))
                .setUpdatedAt(DateUtil.stringToDate(fields.get(15), DateUtil.ALL));
    }

    /**
    * 获取扩展信息
     * @param fields 字段
     * @param signContractNoLog 扩展信息
     * @return PaymentContractInfo.Extend 扩展信息
     */
    private PaymentContractInfo.Extend getExtend(List<String> fields, PaymentTransInfo.SignContractNoLog signContractNoLog) {
        PaymentContractInfo.Extend contractExtend = new PaymentContractInfo.Extend();
        contractExtend.setOrderNo(fields.get(0));
        contractExtend.setExtend(signContractNoLog.getExtend());
        contractExtend.setChannelUserId(signContractNoLog.getChannelUserId());
        contractExtend.setSingContractProtocolInfoList(signContractNoLog.getSingContractProtocolInfoList());
        contractExtend.setThirdPartySerial(fields.get(10));
        contractExtend.setThirdPartyMerchSerial(fields.get(11));
        return contractExtend;
    }

    /**
     * 处理器逻辑，执行开户操作
     *
     * @param dataList 待处理数据
     */
    @Override
    public void batchSave(List<PaymentContractInfo> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        for (PaymentContractInfo data : dataList) {
            try {
                Condition<PaymentContractInfo> condition = new Condition<>(PaymentContractInfo.class);
                condition.and().andEqual(PaymentContractInfo::getUid, data.getUid())
                        .andEqual(PaymentContractInfo::getChannel, data.getChannel());

                // 部分渠道下没有卡号，比如微信或者支付宝
                if (StrUtil.isNotEmpty(data.getCardNo())) {
                    condition.and().andEqual(PaymentContractInfo::getCardNo, data.getCardNo());
                }
                List<PaymentContractInfo> paymentContractInfos = paymentContractInfoMapper.findAllByCondition(condition);
                if (CollectionUtils.isEmpty(paymentContractInfos)) {
                    paymentContractInfoMapper.save(data);
                }
            } catch (Exception e) {
                log.warn("数据处理异常", e);
            }
        }

    }



    /**
     * 获取处理器
     *
     * @return 处理器
     */
    @Override
    public SyncDataProcessorEnum dataType() {
        return SyncDataProcessorEnum.CONTRACT_INFO;
    }

    /**
     * 字段处理
     *
     * @param filed 字段
     * @return 处理后字段
     */
    public String filedWrapper(String filed) {
        if ("\\N".equals(filed)) {
            return null;
        }
        return filed;
    }


}

