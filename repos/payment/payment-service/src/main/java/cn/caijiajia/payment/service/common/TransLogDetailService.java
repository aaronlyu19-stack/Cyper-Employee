package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.domain.bo.common.TransDetailBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogDetail;
import cn.caijiajia.payment.repository.dto.TransLogDetailExample;
import cn.caijiajia.payment.repository.master.TransLogDetailMapper;
import cn.caijiajia.payment.util.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author LiLinZhi
 * @date 2018-03-02 下午3:44
 */
@Slf4j
@Service
public class TransLogDetailService {

    @Autowired
    private TransLogDetailMapper transLogDetailMapper;

    public void saveTransLogDetail(final TransLog transLog, String transDetails, String requestChannel) {
        List<TransDetailBo> transDetailBoList;
        if (StringUtils.isBlank(transDetails)) {
            transDetailBoList = Lists.newArrayList(TransDetailBo.builder()
                    .amount(transLog.getAmount())
                    .bizCode(transLog.getBizCode())
                    .packed(false)
                    .stagePlanNo("null")
                    .build());
        } else {
            transDetailBoList = JSON.parseArray(transDetails, TransDetailBo.class);
        }
        List<TransLogDetail> transLogDetailList = buildTransLogDetailList(transLog, transDetailBoList, requestChannel);
        transLogDetailMapper.batchSaveTransDetails(transLogDetailList);
    }

    public void saveTransLogDetail(final TransLogInfo transLogInfo, String transDetails, String requestChannel) {
        List<TransDetailBo> transDetailBoList;
        if (StringUtils.isBlank(transDetails)) {
            transDetailBoList = Lists.newArrayList(TransDetailBo.builder()
                    .amount(transLogInfo.getAmount())
                    .bizCode(transLogInfo.getBizCode())
                    .packed(false)
                    .stagePlanNo("null")
                    .build());
        } else {
            transDetailBoList = JSON.parseArray(transDetails, TransDetailBo.class);
        }
        List<TransLogDetail> transLogDetailList = buildTransLogDetailList(transLogInfo, transDetailBoList, requestChannel);
        transLogDetailMapper.batchSaveTransDetails(transLogDetailList);
    }

    private List<TransLogDetail> buildTransLogDetailList(TransLog transLog, List<TransDetailBo> transDetails,
                                                         String requestChannel) {
        List<TransLogDetail> transLogDetailList = Lists.newArrayList();
        String merchId = transLog.getMerchId();
        String transType = transLog.getTransType();
        String bizSerial = transLog.getBizSerial();
        String transLogId = transLog.getTransSerial();
        String channel = transLog.getThirdPartyChannel();

        for (TransDetailBo transBo : transDetails) {
            TransLogDetail transLogDetail = new TransLogDetail();
            transLogDetail.setMerchId(merchId);
            transLogDetail.setChannel(channel);
            transLogDetail.setTransType(transType);
            transLogDetail.setBizSerial(bizSerial);
            transLogDetail.setTransLogId(transLogId);
            transLogDetail.setRequestChannel(requestChannel);

            transLogDetail.setStagePlanNo(transBo.getStagePlanNo());
            transLogDetail.setAmount(transBo.getAmount());
            transLogDetail.setPacked(transBo.getPacked());
            transLogDetail.setBizCode(transBo.getBizCode());

            transLogDetailList.add(transLogDetail);
        }
        return transLogDetailList;
    }

    private List<TransLogDetail> buildTransLogDetailList(TransLogInfo transLogInfo, List<TransDetailBo> transDetails,
                                                         String requestChannel) {
        List<TransLogDetail> transLogDetailList = Lists.newArrayList();
        String merchId = transLogInfo.getMerchId();
        String transType = transLogInfo.getTransType().name();
        String bizSerial = transLogInfo.getBizSerial();
        String transLogId = transLogInfo.getTransSerial();
        String channel = transLogInfo.getThirdPartyChannel();

        for (TransDetailBo transBo : transDetails) {
            TransLogDetail transLogDetail = new TransLogDetail();
            transLogDetail.setMerchId(merchId);
            transLogDetail.setChannel(channel);
            transLogDetail.setTransType(transType);
            transLogDetail.setBizSerial(bizSerial);
            transLogDetail.setTransLogId(transLogId);
            transLogDetail.setRequestChannel(requestChannel);

            transLogDetail.setStagePlanNo(transBo.getStagePlanNo());
            transLogDetail.setAmount(transBo.getAmount());
            transLogDetail.setPacked(transBo.getPacked());
            transLogDetail.setBizCode(transBo.getBizCode());

            transLogDetailList.add(transLogDetail);
        }
        return transLogDetailList;
    }

    public TransLogDetail getTransLogDetail(String bizSerial, String channel) {
        Preconditions.checkNotNull(bizSerial, "bizSerial不能为空");
        Preconditions.checkNotNull(channel, "channel不能为空");
        TransLogDetailExample example = new TransLogDetailExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial)
                .andChannelEqualTo(channel);

        List<TransLogDetail> transLogDetailList = transLogDetailMapper.selectByExample(example);
        if (CollectionUtil.isNotEmpty(transLogDetailList)) {
            return transLogDetailList.get(0);
        }

        return null;
    }

}
