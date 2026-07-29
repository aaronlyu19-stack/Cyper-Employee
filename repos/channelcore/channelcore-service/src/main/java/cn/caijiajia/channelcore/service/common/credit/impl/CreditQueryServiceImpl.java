package cn.caijiajia.channelcore.service.common.credit.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.*;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.service.pricing.PricingService;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @author xun.wang
 * @description CreditQueryServiceImpl
 * @date 2020/7/17 3:17 下午
 */
@Slf4j
@Service
public class CreditQueryServiceImpl implements ICreditQueryService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IAccountService accountService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private RiskBizCoreDelegator riskBizCoreDelegator;
    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;
    @Autowired
    private IUserService userService;
    @Autowired
    private PricingService pricingService;

    @Override
    public UserApply getUserApply(String uid, String channel) {
        return userApplyWrapMapper.getUserApply(uid, channel);
    }

    @Override
    public UserApply getUserApplyPass(String uid, String channel) {
        return userApplyWrapMapper.getUserApplyPass(uid, channel);
    }

    @Override
    public List<UserApply> queryUserApplyByCuid(String channel, String cuid) {
        return userApplyWrapMapper.getUserApplyByCuid(cuid, channel);
    }


    /**
     * 根据businessType(轻重资产)查询授信账户
     */
    @Override
    public QueryCreditResponse creditQuery(String uid, String channel) {
        return creditQuery(uid,channel,null);
    }

    /**
     * 重写信用查询方法
     *
     * @param uid 用户ID，用于查询信用信息
     * @param channel 渠道标识，用于区分不同的业务渠道
     * @param serial 申请序列号，用于精确查询信用申请记录
     * @return 返回信用查询响应对象，包含用户的信用相关信息
     * @throws ServiceException 当用户不存在时抛出服务异常
     */
    @Override
    public QueryCreditResponse creditQuery(String uid, String channel, String serial) {
        UserApply ua;
        // 根据序列号或用户ID查询用户申请记录
        if(StringUtils.isNotBlank(serial)){
            ua = userApplyWrapMapper.getUserApplyBySerial(serial, channel);
        }else{
            ua = userApplyWrapMapper.getUserApply(uid, channel);
        }

        if (null == ua) {
            log.info("用户id:{} channel:{} serial:{} 不存在授信记录..",uid,channel,serial);
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
        }

        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);

        QueryCreditResponse creditResponse = new QueryCreditResponse();
        creditResponse.setUserId(ua.getCuid());
        creditResponse.setApplyNo(ua.getSerial());
        creditResponse.setLawId(ua.getLawid());
        creditResponse.setUserApplyPrimaryId(ua.getId());
        creditResponse.setLoanUnit(2);
        creditResponse.setMinAmount(50000);
        creditResponse.setRangeAmount(100);
        creditResponse.setMessage(ua.getMessage());
        creditResponse.setApplyTime(ua.getCreatedAt().getTime());
        creditResponse.setUid(ua.getUid());
        if (StringUtils.equals(CreditStatusEnum.ACCEPTED.name(), ua.getStatus())) {
            creditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
            creditResponse.setApprovalTime(ua.getUpdatedAt().getTime());
        } else if (StringUtils.equals(CreditStatusEnum.AUDITING.name(), ua.getStatus())) {
            creditResponse.setResult(RespChannelCoreCode.STATUS_P.getCode());
        } else if (StringUtils.equals(CreditStatusEnum.DENIED.name(), ua.getStatus())) {
            creditResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
            creditResponse.setApprovalTime(ua.getUpdatedAt().getTime());
            creditResponse.setRejectEndTime(DateUtil.getDateAddN(ua.getUpdatedAt(),30).getTime());
        }
        AccountsResp accountResp = AccountsResp.builder()
                .uid(uid)
                .channel(channel)
                .build();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("account", accountResp);
        UserTradBusineTypeInBo routeUser = UserTradBusineTypeInBo.builder()
                .channel(channel)
                .uid(uid)
                .serial(serial)
                .build();
        UserTradBusineTypeOutBo userTradBusineTypeOutBo = accountService.routeTradBusType(routeUser);
        if (null == userTradBusineTypeOutBo) {
            return creditResponse;
        }
        UserApiAccountOutBo userApiAccountOutBo = accountService.getAccount(uid, channel, userTradBusineTypeOutBo.getBusineType(), null);
        if (null == userApiAccountOutBo) {
            return creditResponse;
        }
        HttpReqContextLocal.getArgs().put("userApiAccountOutBo", userApiAccountOutBo);
        accountResp.setAccountStatus(userApiAccountOutBo.getAccountStatus());
        accountResp.setAvailableLimit(userApiAccountOutBo.getAclAvailableLimit());
        accountResp.setLimit(userApiAccountOutBo.getAclLimit());
        accountResp.setUsedLimit(userApiAccountOutBo.getUsedLimit());
        accountResp.setBusinessType(userApiAccountOutBo.getBusinessType());
        accountResp.setIdentificationNo(getIdNo(channel,userApiAccountOutBo.getUid()));

        creditResponse.setAccountStatus(userApiAccountOutBo.getAccountStatus());
        creditResponse.setMaxAmount(userApiAccountOutBo.getAclAvailableLimit());
        creditResponse.setLimit(userApiAccountOutBo.getAclLimit());
        creditResponse.setExpiryTime(userApiAccountOutBo.getAccoExpireDate());
        creditResponse.setIdentificationNo(userApiAccountOutBo.getIdentificationNo());
        //支持的期数
        final List<Integer> stageList = channelConfig.getLendConfig().getStageList();
        if (CollectionUtils.isEmpty(stageList)) {
            return creditResponse;
        }
        //账户的和对应的费率
        List<FeeRateOutBo> feeRateInfoList = userApiAccountOutBo.getAclFeeRates();
        if (CollectionUtils.isEmpty(feeRateInfoList)) {
            return creditResponse;
        }
        List<Float> loanRate = Lists.newArrayList();
        List<Float> loanDayRate = Lists.newArrayList();
        List<Integer> loanTerm = Lists.newArrayList();
        List<QueryCreditResponse.FeeRateInfo> feeRateList = Lists.newArrayList();
        for (FeeRateOutBo feeRate : feeRateInfoList) {
            if (stageList.contains(feeRate.getStage())) {
                loanRate.add(feeRate.getAnnualFeeRate());
                loanDayRate.add(feeRate.getDayFeeRate());
                loanTerm.add(feeRate.getStage());
            }
            feeRateList.add(QueryCreditResponse.FeeRateInfo.builder()
                    .stage(feeRate.getStage())
                    .annualFeeRate(feeRate.getAnnualFeeRate())
                    .dayFeeRate(feeRate.getDayFeeRate())
                    .feeRate(feeRate.getFeeRate())
                    .build());
        }
        // 兼容渠道定价上限
        pricingService.mergeQueryCreditChannelPricing(channel, feeRateList);
        creditResponse.setLoanRate(loanRate);
        creditResponse.setLoanDayRate(loanDayRate);
        creditResponse.setFeeRateInfoList(feeRateList);
        if (configsUtil.filterRiskPeriodChannels(channel)) {
            // 过滤风险期数
            final List<Integer> riskAvailablePeriod = riskBizCoreDelegator.riskAvailablePeriod(uid, ua.getLawid(), channel);
            creditResponse.setLoanTerm(loanTerm.stream().filter(stage -> CollectionUtils.isEmpty(riskAvailablePeriod) || riskAvailablePeriod.contains(stage)).collect(Collectors.toList()));
        } else {
            creditResponse.setLoanTerm(loanTerm);
        }

        return creditResponse;
    }

    @Override
    public boolean isCreditPass(String cuid, String channel) {
        // 用户映射判断
        UserInfo userInfo = userService.queryByCuidAndChannel(cuid, channel);
        if (userInfo == null) {
            log.info("cuid {} and channel {} isCreditPass false by userInfo null", cuid, channel);
            return false;
        }
        final String uid = userInfo.getUid();
        // 注销判断
        final boolean closed = userService.isClosed(uid);
        if (closed) {
            log.info("cuid {} and channel {} isCreditPass false by User closed", cuid, channel);
            return false;
        }
        // 业务类型判断
        UserTradBusineTypeInBo routeUser = UserTradBusineTypeInBo.builder()
                .channel(channel)
                .uid(uid)
                .build();
        UserTradBusineTypeOutBo userTradBusineTypeOutBo = accountService.routeTradBusType(routeUser);
        if (userTradBusineTypeOutBo == null) {
            log.info("cuid {} and channel {} isCreditPass false by userTradBusineTypeOutBo null", cuid, channel);
            return false;
        }
        // 额度账户判断
        UserApiAccountOutBo userApiAccountOutBo = accountService.getAccount(uid, channel, userTradBusineTypeOutBo.getBusineType(), null);
        if (userApiAccountOutBo == null) {
            log.info("cuid {} and channel {} isCreditPass false by userApiAccountOutBo null", cuid, channel);
            return false;
        }
        // 额度账户有效期判断
        final Date accountExpireDate = userApiAccountOutBo.getAccoExpireDate();
        return accountExpireDate == null || accountExpireDate.after(new Date());
    }

    @Override
    public boolean isCredit(String cuid, String channel) {
        // 用户映射判断
        UserInfo userInfo = userService.queryByCuidAndChannel(cuid, channel);
        if (userInfo == null) {
            log.info("cuid {} and channel {} isCredit false by userInfo null", cuid, channel);
            return false;
        }
        final String uid = userInfo.getUid();
        // 注销判断
        final boolean closed = userService.isClosed(uid);
        if (closed) {
            log.info("cuid {} and channel {} isCredit false by User closed", cuid, channel);
            return false;
        }
        return true;
    }

    /**
     * 根据用户ID获取用户身份证号
     *
     * @param channel channel
     * @param uid 用户ID
     * @return 用户身份证号，如果找不到，则返回null
     */
    private String getIdNo(String channel,String uid) {
        List<UserApplyInfoResp> userApplyInfo = customerCenterGrayService.getUserApplyInfo(channel,uid);
        if(CollectionUtils.isNotEmpty(userApplyInfo)){
            return userApplyInfo.get(0).getIdentificationNo();
        }
        return null;
    }

}
