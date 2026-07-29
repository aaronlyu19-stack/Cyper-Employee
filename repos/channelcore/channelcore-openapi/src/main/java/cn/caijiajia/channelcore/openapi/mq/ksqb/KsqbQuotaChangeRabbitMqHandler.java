package cn.caijiajia.channelcore.openapi.mq.ksqb;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbQuotaNotify;
import cn.caijiajia.channelcore.openapi.service.ksqb.quota.KsqbBaseQuotaService;
import cn.caijiajia.channelcore.service.common.credit.ICreditLimitService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import static cn.caijiajia.channelcore.config.constants.RouteKey.AVAILABLE_QUOTA_CHANGE_NOTIFY;

/**
 * 快手钱包调额
 */
@RabbitMqHandler(routeName = SystemConstant.KSQB_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】快手钱包调额通知")
public class KsqbQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ConfigNotifyService configNotifyService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ICreditLimitService creditLimitService;
    @Resource
    private KsqbBaseQuotaService ksqbBaseQuotaService;
    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest availableQuotaChangeRabbitMqRequest) throws BizException {

    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request) throws ServiceException {
        // 记录调额消息日志
        logger.info("{} 调额消息:{}", request.getChannel(), JSONObject.toJSON(request));

        // 查询用户的授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid(), request.getChannel());
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", queryCreditResponse.getApplyNo());
            throw new BizException("非法的状态!");
        }

        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        UserApply userApply = new UserApply();
        userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
        if (queryCreditResponse.getLimit().intValue() !=
                applyLocalData.getCreditLimit().intValue()) {
            userApply.setCreditLimit(queryCreditResponse.getLimit());
            userApply.setAssetLimit(queryCreditResponse.getLimit());
        }
        userApply.setAssetAccountExpireDate(queryCreditResponse.getExpiryTime());
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply);

        CreditLimitResponse creditLimitResponse = creditLimitService.creditLimitQuery(request.getUid(),request.getChannel());
        KsqbQuotaNotify ksqbQuotaNotify = buildNotify(creditLimitResponse);


        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(request.getChannel());
        // 解析渠道配置中的调额通知和渠道别名
        String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 发送调价通知
        configNotifyService.egressPost(request.getChannel(), egressAlias, AVAILABLE_QUOTA_CHANGE_NOTIFY, availableQuotaChangeNotify,
                JSON.toJSONString(ksqbQuotaNotify), Maps.newHashMap(), null, true);

        // 返回处理结果响应
        return RabbitMqProcessResponse.builder().build();
    }

    private KsqbQuotaNotify buildNotify(CreditLimitResponse creditLimitResponse){
        // 从费用率信息列表中提取最小的年费率
        Float annualFeeRate = creditLimitResponse.getFeeRateInfoList().stream()
                .map(CreditLimitResponse.FeeRateResp::getAnnualFeeRate)
                .min(Comparator.comparing(Function.identity())).orElse(null);
        List<KsqbQuotaNotify.RateInfo> rateInfoList = Lists.newArrayList();
        KsqbQuotaNotify.RateInfo rateInfo = KsqbQuotaNotify.RateInfo.builder()
                .loanRate(String.valueOf(annualFeeRate)).build();
        rateInfoList.add(rateInfo);
        List<KsqbQuotaNotify.LoanApplyLimitInfo> loanApplyLimitInfoList = Lists.newArrayList();
        KsqbQuotaNotify.LoanApplyLimitInfo limitInfo = KsqbQuotaNotify.LoanApplyLimitInfo.builder()
                .maxLoanApplyFen(NumberUtil.yuan2Fen(creditLimitResponse.getAvailableAmount().doubleValue()))
                .minLoanApplyFen(NumberUtil.yuan2Fen(creditLimitResponse.getStartLoanAmount().doubleValue()))
                .loanPeriodLimit(creditLimitResponse.getSupportPeriods()).build();
        loanApplyLimitInfoList.add(limitInfo);
        KsqbQuotaNotify notify = KsqbQuotaNotify.builder()
                .institutionCreditApplyNo(creditLimitResponse.getLawId())
                .creditApplyNo(creditLimitResponse.getApplyNo())
                .creditContractState(ksqbBaseQuotaService.getAccountStatus(creditLimitResponse.getUid(),creditLimitResponse.getAccountStatus()))
                .creditLimitFen(NumberUtil.yuan2Fen(creditLimitResponse.getCreditAmount().doubleValue()))
                .remainLimitFen(NumberUtil.yuan2Fen(creditLimitResponse.getAvailableAmount().doubleValue()))
                .expireTime(creditLimitResponse.getExpireDate())
                .unfrozenTime(ksqbBaseQuotaService.getUnfrozenTime(creditLimitResponse.getUid()))
                .rateList(rateInfoList)
                .loanApplyLimit(loanApplyLimitInfoList)
                .build();
        return notify;
    }

    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Response convertToDto(Object o) {
        return RabbitMqProcessResponse.builder().build();
    }
}
