package cn.caijiajia.channelcore.difference.yqg.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgQueryLimitResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.notify.credit.YqgCreditLimitNotify;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.difference.yqg.service.credit.YqgCreditService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.YqgQuotaChangeNotifySwitchConfig;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * 洋钱罐调额通知
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.YQG_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】洋钱罐调额通知")
public class YqgQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private YqgCreditService yqgCreditService;
    @Autowired
    private YqgNotifyService yqgNotifyService;
    @Resource
    private Configs configs;

    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request)
            throws BizException {
    }


    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request)
            throws ServiceException {
        logger.info("洋钱罐调额消息:{}", JSONObject.toJSON(request));
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
                , request.getChannel());
        final String applyNo = queryCreditResponse.getApplyNo();
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", applyNo);
            throw new BizException("非法的状态!");
        }
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        UserApply userApply = new UserApply();
        userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
        if (queryCreditResponse.getLimit().intValue() !=
                applyLocalData.getCreditLimit().intValue()) {
            userApply.setCreditLimit(queryCreditResponse.getLimit());
            userApply.setAssetLimit(queryCreditResponse.getLimit());
            if(Objects.nonNull(queryCreditResponse.getExpiryTime())){
                userApply.setAssetAccountExpireDate(queryCreditResponse.getExpiryTime());
            }
        }
        userApply.setAssetAccountExpireDate(queryCreditResponse.getExpiryTime());
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply);

        final YqgQueryLimitResponse yqgQueryLimitResponse = yqgCreditService.queryLimit(applyLocalData.getSerial(), null);

        // 额度通知切换
        sendMessageSwitch(yqgQueryLimitResponse,request,queryCreditResponse,applyLocalData);

        return RabbitMqProcessResponse.builder().build();
    }


    /**
     * 根据配置决定是否发送额度变更消息
     *
     * @param yqgQueryLimitResponse 额度查询响应对象
     * @param request 消息请求对象
     * @param queryCreditResponse 授信查询响应对象
     * @param applyLocalData 用户申请对象，包含本地数据
     */
    private void sendMessageSwitch(YqgQueryLimitResponse yqgQueryLimitResponse, AvailableQuotaChangeRabbitMqRequest request,
                                  QueryCreditResponse queryCreditResponse, UserApply applyLocalData) {

        // 获取并解析渠道配置
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(applyLocalData.getChannel());
        final String appId = channelConfig.getChannelBaseConfig().getAppId();
        final String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 判断是否开启额度变更开关
        YqgQuotaChangeNotifySwitchConfig yqgQuotaChangeNotifySwitchConfig = configs.getYqgQuotaChangeNotifySwitchConfig();

        // 如果开关开启，则构建并发送额度变更通知
        if (BooleanUtils.isTrue(yqgQuotaChangeNotifySwitchConfig.getOpenSwitch())) {
            YqgCreditLimitNotify yqgCreditLimitNotify = YqgCreditLimitNotify.builder()
                    .creditNo(yqgQueryLimitResponse.getCreditNo()) // 设置信贷编号
                    .changeType(100) // 设置变更类型
                    .changeTime(new Date().getTime()) // 设置变更时间
                    .terms(convertAmountTerm(queryCreditResponse)) // 设置期数
                    .reason(100) // 设置变更原因
                    .build();

            // 额度调整信息，则更新通知中的额度信息
            yqgCreditLimitNotify.setCreditLimitNow(queryCreditResponse.getLimit());
            yqgCreditLimitNotify.setCreditLimitBefore(applyLocalData.getCreditLimit());
            yqgCreditLimitNotify.setAvailableCreditLimitNow(queryCreditResponse.getMaxAmount());
            yqgCreditLimitNotify.setAvailableCreditLimitBefore(queryCreditResponse.getMaxAmount());
            yqgCreditLimitNotify.setExpireTimeNow(Objects.nonNull(queryCreditResponse.getExpiryTime())?queryCreditResponse.getExpiryTime().getTime():null);
            yqgCreditLimitNotify.setExpireTimeBefore(Objects.nonNull(applyLocalData.getAssetAccountExpireDate())?applyLocalData.getAssetAccountExpireDate().getTime():null);

            // 如果请求中包含利率调整信息，则更新通知中的利率信息
            if (Objects.nonNull(request.getAdjustPriceList())) {
                yqgCreditLimitNotify.setRatePerYearNow(request.getAdjustPriceList().getPreFeeValue());
                yqgCreditLimitNotify.setRatePerYearBefore(request.getAdjustPriceList().getPostFeeValue());
            }else{
                if(CollectionUtils.isNotEmpty(queryCreditResponse.getLoanRate())){
                    Float min = queryCreditResponse.getLoanRate().stream()
                            .min(Comparator.comparing(Function.identity()))
                            .orElse(null);
                    if(Objects.nonNull(min)){
                        yqgCreditLimitNotify.setRatePerYearNow(Double.parseDouble(String.format("%.4f", min)));
                        yqgCreditLimitNotify.setRatePerYearBefore(Double.parseDouble(String.format("%.4f", min)));
                    }
                }
            }

            // 发送构建好的额度变更通知
            yqgNotifyService.notify(egressAlias, yqgQuotaChangeNotifySwitchConfig.getNotifyUrl(), appId, JSON.toJSONString(yqgCreditLimitNotify));
        } else {
            final String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
            // 如果开关未开启，则直接发送原始的额度查询响应
            yqgNotifyService.notify(egressAlias, availableQuotaChangeNotify, appId, JSON.toJSONString(yqgQueryLimitResponse));
        }
    }

    /**
     * 转换金额期限匹配
     * @param queryCreditResponse 贷款期限和最大金额信息
     * @return 期限信息
     */
    private List<YqgQueryLimitResponse.Term> convertAmountTerm(QueryCreditResponse queryCreditResponse){
        List<Integer> loanTerm = queryCreditResponse.getLoanTerm();
        AccountsResp accountResp = (AccountsResp) HttpReqContextLocal.getArgs().get("account");
        String businessType = accountResp.getBusinessType();
        String lastNodeBusinessType = accountResp.getLastNodeBusinessType();
        return yqgCreditService.convertAmountTerm(loanTerm, businessType, lastNodeBusinessType, queryCreditResponse.getMaxAmount());
    }


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
