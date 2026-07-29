package cn.caijiajia.channelcore.difference.fql.service.credit;

import cn.caijiajia.channelcore.difference.fql.constants.FqlConstants;
import cn.caijiajia.channelcore.difference.fql.constants.credit.FqlCreditLimitState;
import cn.caijiajia.channelcore.difference.fql.constants.credit.FqlCreditQuotaStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.credit.FqlCreditStateEnum;
import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlQuotaChangeNotifyReq;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @description: 额度回调渠道
 * @author: xiajiyun
 * @createDate: 2023-04-03 10:29 上午
 */
@Service
@Slf4j
public class FqlQuotaCallBackService {

    @Resource
    private CommonService commonService;
    @Autowired
    private FqlQueryCreditService fqlQueryCreditService;

    /**
     * 查询授信额度
     *
     * @param openId
     * @param lawId
     * @return
     */
    public FqlQueryCreditResponse getCreditQuota(String openId, String lawId) {
        //查询授信信息
        FqlQueryCreditRequest qcr = new FqlQueryCreditRequest();
        qcr.setOpenId(openId);
        qcr.setCreditFlowId(lawId);
        FqlQueryCreditResponse queryCreditResponse = fqlQueryCreditService.handle(qcr);
        if (!FqlCreditStateEnum.SUCCESS.getValue().equals(queryCreditResponse.getCreditState())) {
            log.info("三方进件号lawId:{} 状态不是审核通过，非法!忽略", lawId);
            throw new BizException("非法的状态!");
        }
        return queryCreditResponse;
    }

    /**
     * 推送渠道
     *
     * @param queryCreditResponse
     * @param openId
     * @param reason 原因
     */
    public void push(FqlQueryCreditResponse queryCreditResponse, String openId, String reason) {
        // 是否可用
        boolean flag = FqlCreditLimitState.AVAILABLE.getValue().equals(queryCreditResponse.getCreditQuotaState());

        FqlQuotaChangeNotifyReq fqlQuotaChangeNotifyReq = new FqlQuotaChangeNotifyReq();
        fqlQuotaChangeNotifyReq.setOpenId(openId);
        fqlQuotaChangeNotifyReq.setCreditQuota(queryCreditResponse.getCreditQuota());
        fqlQuotaChangeNotifyReq.setAvailCreditQuota(queryCreditResponse.getAvailCreditQuota());
        fqlQuotaChangeNotifyReq.setQuotaChangeTime(DateUtil.formatDate(new Date(), DateUtil.STANDARD_DATE_TIME_FORMAT));
        fqlQuotaChangeNotifyReq.setCreditQuotaState(flag ? FqlCreditQuotaStateEnum.NORMAL.getValue() : FqlCreditQuotaStateEnum.NOT_NORMAL.getValue());
        fqlQuotaChangeNotifyReq.setReason(reason);
        HttpReqContextLocal.getArgs().put(FqlConstants.BIZ_REQUEST_METHOD, "callback.notify.quotaChange");
        commonService.egressPost(SystemChannel.FQL.getChannel(), "availableQuotaChangeNotify", fqlQuotaChangeNotifyReq, null, null);
    }

    /**
     * 查询额度并推送渠道
     *
     * @param openId
     * @param lawId
     */
    public void creditQuotaPush(String openId, String lawId, String reason) {
        FqlQueryCreditResponse creditQuota = getCreditQuota(openId, lawId);
        push(creditQuota, openId, reason);
    }


}
