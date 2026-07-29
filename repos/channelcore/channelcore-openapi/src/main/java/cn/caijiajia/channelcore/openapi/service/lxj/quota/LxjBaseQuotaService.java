package cn.caijiajia.channelcore.openapi.service.lxj.quota;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.openapi.entity.lxj.LxjAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

/**
 * 乐享借用户额度
 */
@Service
public class LxjBaseQuotaService {

    @Resource
    private ConfigNotifyService configNotifyService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ICreditQueryService creditQueryService;

    protected void quotaNotify(UserApply userApply,Integer limitStatus,BigDecimal creditLimit) {
        // 查询用户的授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), userApply.getChannel());

        // 授信额度
        BigDecimal creditAmt = Optional.ofNullable(queryCreditResponse.getLimit()).map(BigDecimal::new).orElse(BigDecimal.ZERO);
        // 构建可用额度变更通知对象
        LxjAvailableQuotaChangeNotify notify = LxjAvailableQuotaChangeNotify.builder()
                .userNo(queryCreditResponse.getUserId())
                .creditReqNo(queryCreditResponse.getApplyNo())
                .status(limitStatus)
                .creditAmt(creditAmt)
                .availableAmt(NumberUtil.fen2Yuan(queryCreditResponse.getMaxAmount(),2))
                .maxAvailableAmt(new BigDecimal(queryCreditResponse.getMaxAmount()))
                .minAvailableAmt(new BigDecimal(queryCreditResponse.getMinAmount()))
                .creditValidTime(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .creditExpireTime(DateUtil.convert2Str(queryCreditResponse.getExpiryTime(), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .repayMethod("2")
                .rateType("IRR")
                .rateUnit("YEAR")
                .rate(String.valueOf(queryCreditResponse.getFeeRateInfoList().get(0).getAnnualFeeRate()))
                .availableTerms(queryCreditResponse.getLoanTerm())
                .build();
        if(creditLimit != null){
            notify.setCreditAmt(creditLimit);
            notify.setAvailableAmt(creditLimit);
            notify.setMaxAvailableAmt(creditLimit);
            notify.setMinAvailableAmt(creditLimit);
        }


        // 根据用户申请的渠道，获取相应的通道配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(userApply.getChannel());
        // 从通道配置中获取可用额度变更通知的配置信息
        String availableQuotaChangeNotifyUrl = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        // 获取通道的基础配置中的别名
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 构建并发送通知消息
        configNotifyService.egressPost(SystemConstant.LXJ_ROUTENAME, egressAlias, "availableQuotaChangeNotify", availableQuotaChangeNotifyUrl,
                JSON.toJSONString(notify), Maps.newHashMap(), null, true);
    }
}
