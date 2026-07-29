package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.SettleCertExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.SettleCertMapper;
import com.alibaba.csp.sentinel.util.StringUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2021-06-04.
 */
@Slf4j
@Service
public class SettleCertService extends BaseDbService {

    @Autowired
    private SettleCertMapper settleCertMapper;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;


    /**
     * 批量插入
     * @param orderNos
     * @param bank
     */
    public void batchInsertSettleCert(List<String> orderNos, String bank) {
        List<SettleCert> settleCertList = buildSettleCertList(orderNos, bank);
        log.info("结清订单号明细:{}, 记录明细:{}", JSONObject.toJSONString(orderNos), JSONObject.toJSONString(settleCertList));
        if (CollectionUtils.isEmpty(settleCertList)) return;
        settleCertMapper.batchInsertSettleCert(settleCertList);
    }

    private List<SettleCert> buildSettleCertList(List<String> orderNos, String bank) {
        Date now = new Date();
        List<SettleCert> settleCertList = new ArrayList<>(orderNos.size());
        orderNos.forEach(orderNo -> {
            SettleCert settleCert = new SettleCert();
            settleCert.setStageOrderNo(orderNo);
            settleCert.setFund(bank);
            settleCert.setS3Bucket(bucketName);
            settleCert.setApplyTime(now);
            settleCert.setCreatedAt(now);
            settleCert.setResult(StatusEnum.PROCESS.name());
            settleCertList.add(settleCert);
        });
        return settleCertList;
    }

    public List<SettleCert> querySettleCertByOrderNOsAndResults(List<String> orderNos, List<String> results) {
        SettleCertExample example = new SettleCertExample();
        initSettleCertExampleCriteria().apply(example).andStageOrderNoIn(orderNos).andResultIn(results);
        return settleCertMapper.selectByExample(example);
    }

    public SettleCert querySettleCertByOrderNo(String orderNo) {
        if (StringUtil.isBlank(orderNo)) return null;
        SettleCertExample example = new SettleCertExample();
        initSettleCertExampleCriteria().apply(example).andStageOrderNoEqualTo(orderNo);
        List<SettleCert> settleCertList = settleCertMapper.selectByExample(example);
        return CollectionUtils.isEmpty(settleCertList) ? null : settleCertList.get(0);
    }

    public void updateSettleCertByFilegw(Long id, FileTransferResultBo fileTransferResultBo) {
        SettleCert settleCert = new SettleCert();
        settleCert.setId(id);
        settleCert.setResult(fileTransferResultBo.getStatus().name());
        settleCert.setS3Path(fileTransferResultBo.getDstPath());
        settleCert.setExtraParam(JSONObject.toJSONString(fileTransferResultBo));
        settleCertMapper.updateByPrimaryKeySelective(settleCert);
    }

    public void updateSettleCertByOrderNo(SettleCert settleCert, String orderNo) {
        SettleCertExample example = new SettleCertExample();
        initSettleCertExampleCriteria().apply(example).andStageOrderNoEqualTo(orderNo);
        settleCertMapper.updateByExampleSelective(settleCert, example);

    }

    public void insertSelective(SettleCert settleCert) {
        settleCertMapper.insertSelective(settleCert);
    }

    public List<SettleCert> queryCertByResultAndApplyTimeBetween(Date beginDate, Date endDate, String result) {
        SettleCertExample settleCertExample = new SettleCertExample();
        initSettleCertExampleCriteria().apply(settleCertExample).andResultEqualTo(result)
                .andApplyTimeBetween(beginDate,
                        endDate);
        return settleCertMapper.selectByExample(settleCertExample);
    }

    public List<SettleCert> queryAllCertByApplyTime(Date execDt) {
        SettleCertExample settleCertExample = new SettleCertExample();
        initSettleCertExampleCriteria().apply(settleCertExample).andApplyTimeEqualTo(execDt);
        return settleCertMapper.selectByExample(settleCertExample);
    }

    public List<SettleCert> querySettleCertByApplyTimeAndResult(Date applyTime, String result) {
        SettleCertExample example = new SettleCertExample();
        initSettleCertExampleCriteria().apply(example).andApplyTimeEqualTo(applyTime).andResultEqualTo(result);
        return settleCertMapper.selectByExample(example);
    }

    public void updateByPrimaryKey(SettleCert settleCert) {
        settleCertMapper.updateByPrimaryKey(settleCert);
    }

}
