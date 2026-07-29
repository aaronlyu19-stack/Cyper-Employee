package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditLimitFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.xykd.AccountStatus;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.utils.MapUtils;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * <pre>
 * 小赢快贷额度结果查询字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service("xykdCreditLimitFieldHandleServiceImpl")
public class CreditLimitFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private RiskAccountService riskAccountService;
    @Resource
    private LoanDelegator loanDelegator;
    @Autowired
    private UserFeignClient userFeignClient;
    @Resource
    private AccountServiceImpl accountServiceImpl;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private UserInfoHelper userInfoHelper;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_LIMIT.name();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    /**
     * 额度状态映射
     *
     * @param handleVo
     * @return
     */
    public String statusConvert(CreditLimitFieldHandleVo handleVo) {
        final String applyNo = handleVo.getApplyNo();
        final String requestChannel = ParameterThreadLocal.getRequestChannel();
        if (StringUtils.isNoneBlank(applyNo, requestChannel)) {
            UserApply ua = userApplyWrapMapper.getUserApplyBySerial(applyNo, requestChannel);
            // 额度失效
            if (ua != null
                    && ua.getAssetAccountExpireDate() != null
                    && ua.getAssetAccountExpireDate().before(new Date())) {
                return AccountStatus.EXPIRED.name();
            }
            // 正常
            if (ua != null && CreditStatusEnum.ACCEPTED.name().equals(ua.getStatus())) {
                return AccountStatus.ACTIVE.name();
            }
            // 审核中
            if (ua != null && CreditStatusEnum.AUDITING.name().equals(ua.getStatus())) {
                return AccountStatus.AUDITING.name();
            }
            if (ua == null) {
                UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, requestChannel);
                if (SubmitStatusEnum.INIT.name().equals(userApplyLog.getStatus())
                        || SubmitStatusEnum.SUBMITING.name().equals(userApplyLog.getStatus())) {
                    return AccountStatus.AUDITING.name();
                }
            }
        }
        return AccountStatus.REFUSE.name();
    }


    /**
     * 额度不可用状态	映射
     *
     * @param handleVo
     * @return
     */
    public String limitUseErrStatusConvert(CreditLimitFieldHandleVo handleVo) {
        // 可用额度判断
        final BigDecimal availableAmount = handleVo.getAvailableAmount();
        final BigDecimal startLoanAmount = handleVo.getStartLoanAmount();
        if (availableAmount.compareTo(startLoanAmount) < 0) {
            return AccountStatus.UNAVAILABLE_ERR.name();
        }
        // 管制
        final String applyNo = handleVo.getApplyNo();
        final String requestChannel = ParameterThreadLocal.getRequestChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(applyNo, requestChannel);
        if (ua == null) {
            return AccountStatus.OTHER_ERR.name();
        }
        List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(ua.getUid());
        if (CollectionUtils.isNotEmpty(blockCodeBOList)) {
            return AccountStatus.OTHER_ERR.name();
        }
        // 账户状态异常
        final String accountStatus = handleVo.getAccountStatus();
        if (StringUtils.isNotBlank(accountStatus)) {
            if (AccountStatusEnum.CANCELLATION.name().equals(accountStatus)
                    || AccountStatusEnum.BLOCKED.name().equals(accountStatus)
                    || AccountStatusEnum.FROZEN.name().equals(accountStatus)) {
                return AccountStatus.OTHER_ERR.name();
            }
        }
        // 用户注销
        UserVo userVo = userFeignClient.getUserInfo(ua.getUid());
        if (userInfoHelper.isUserCancelled(userVo)) {
            return AccountStatus.OTHER_ERR.name();
        }
        final List<LendOrder> lendOrders = lendBasicService.queryLendingOrdersByUid(ua.getUid());
        if (CollectionUtils.isNotEmpty(lendOrders)) {
            // 放款审核中
            final boolean lendAuditing = lendOrders.stream().anyMatch(lendOrder -> LendAuditStatusEnum.AUDITING.name().equals(lendOrder.getAuditStatus()));
            if (lendAuditing) {
                return AccountStatus.APPLYING_ERR.name();
            }
            // 放款中
            final boolean lending = lendOrders.stream().anyMatch(lendOrder -> LendOrderStatusEnum.isLendProcessing(lendOrder.getLoanStatus()));
            if (lending) {
                return AccountStatus.LENDING_ERR.name();
            }
        }
        // 无路由
        UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder().uid(ua.getUid()).channel(requestChannel).build());
        String leafNodeChannel;
        String businessType = Optional.ofNullable(userTradBusType).map(UserTradBusineTypeOutBo::getBusineType).orElse(ApiBusinessTypeEnum.API_ASSET.name());
        if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
            leafNodeChannel = userTradBusType.getLightAssetChannel();
        } else {
            leafNodeChannel = requestChannel;
        }
        LendRouteOutBo lendRouteOut = lendBasicService.getLendRoute(ua.getUid(), requestChannel, null, null, businessType, leafNodeChannel, null, null);
        if (lendRouteOut == null || CollectionUtils.isEmpty(lendRouteOut.getStageList())) {
            return AccountStatus.OTHER_ERR.name();
        }
        // 逾期
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(ua.getUid(), null, null, false);
        if (stageOrderInfoResp != null && CollectionUtils.isNotEmpty(stageOrderInfoResp.getOrdersInfoList())) {
            final boolean overdue = stageOrderInfoResp.getOrdersInfoList().stream()
                    .anyMatch(ordersInfo -> StageOrderStatus.EXCEED.name().equalsIgnoreCase(ordersInfo.getLendStatus()));
            if (overdue) {
                return AccountStatus.OVERDUE_ERR.name();
            }
        }
        return null;
    }

    public Float yearRateConvert(CreditLimitFieldHandleVo handleVo) {
        final List<CreditLimitResponse.FeeRateResp> feeRateInfoList = handleVo.getFeeRateInfoList();
        if (CollectionUtils.isNotEmpty(feeRateInfoList)) {
            return feeRateInfoList.stream()
                    .filter(feeRateResp -> feeRateResp.getAnnualFeeRate() > 0)
                    .max(Comparator.comparing(CreditLimitResponse.FeeRateResp::getAnnualFeeRate))
                    .map(CreditLimitResponse.FeeRateResp::getAnnualFeeRate).orElse(null);
        }
        HttpReqContextLocal.creation();
        return MapUtils.executeIfAbsent(HttpReqContextLocal.getArgs(), "account", (account) -> {
            UserApiAccountOutBo apiAccountOutBo = (UserApiAccountOutBo) account;
            final List<FeeRateOutBo> aclFeeRates = apiAccountOutBo.getAclFeeRates();
            if (CollectionUtils.isNotEmpty(aclFeeRates)) {
                return aclFeeRates.get(0).getAnnualFeeRate();
            }
            return null;
        });
    }
}
