package cn.caijiajia.channelcore.difference.defaults.handle.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.localized.UserApplyLocalService;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@RestFulHandler(name = "queryUserInfo", describe = "【接口】查询用户信息")
public class QueryUserInfoHandlerService extends AbsRestFulHandlerService<QueryUserInfoRequest, QueryUserInfoResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private IAccountService accountService;
    @Resource
    private UserApplyLocalService userApplyLocalService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private LoanDelegator loanDelegator;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private UserFeignClient userFeignClient;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private UserInfoHelper userInfoHelper;

    @Override
    public void verifyParameter(QueryUserInfoRequest request) throws BizException {

    }

    @Override
    public QueryUserInfoResponse handle(QueryUserInfoRequest queryUserInfoRequest) throws ServiceException {
        String cuid = queryUserInfoRequest.getUserId(),
                channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = userService.queryByCuidAndChannel(cuid, channel);
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userInfo).map(UserInfo::getUid).orElse(""));
        UserApply ua = userApplyLocalService.getUserApply(cuid, channel, queryUserInfoRequest.getApplyNo());
        if (null == ua) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }

        // 判断是否按渠道流水查询授信
        boolean creditQueryBySerial = configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, ua.getChannel(), ua.getUid());
        QueryCreditResponse queryCreditResponse;
        if(BooleanUtils.isTrue(creditQueryBySerial)){
            queryCreditResponse = creditQueryService.creditQuery(ua.getUid(),channel,ua.getSerial());
        }else{
            queryCreditResponse = creditQueryService.creditQuery(ua.getUid(),channel);
        }

        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getCode(),
                    ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getMsg());
        }

        QueryUserInfoResponse response = new QueryUserInfoResponse();
        response.setUserId(cuid);
        response.setChannel(channel);
        response.setCreditResponse(queryCreditResponse);

        //用户状态判定
        AccountStatusEnum accountStatus = AccountStatusEnum.NORMAL;
        //查询该用户是否存在未还清订单
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(userInfo.getUid(), null, null, false);
        if (stageOrderInfoResp != null && !CollectionUtils.isEmpty(stageOrderInfoResp.getOrdersInfoList())) {
            stageOrderInfoResp.getOrdersInfoList().sort((o1, o2) -> o1.getCreatedAt().before(o2.getCreatedAt()) ? -1 : 1);
            for (OrdersInfo orderInfoResp : stageOrderInfoResp.getOrdersInfoList()) {
                String status = orderInfoResp.getLendStatus();
                if (status.equalsIgnoreCase(StageOrderStatus.EXCEED.name())) {
                    //有逾期的订单
                    accountStatus = AccountStatusEnum.EXCEED;
                }
            }
        }
        // 判断是否有管制码
        try {
            List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(userInfo.getUid());
            if (!CollectionUtils.isEmpty(blockCodeBOList)) {
                //被管制
                accountStatus = AccountStatusEnum.BLOCKED;
            }
        } catch (Exception e) {
            accountStatus = AccountStatusEnum.BLOCKED;
        }
        if (queryCreditResponse.getAccountStatus().equals(cn.caijiajia.accountbalance.common.constant.AccountStatusEnum.FROZEN.name())) {
            accountStatus = AccountStatusEnum.FROZEN;
        }

        try {
            UserVo userVo = userFeignClient.getUserInfo(userInfo.getUid());
            if (userInfoHelper.isUserCancelled(userVo)) {
                accountStatus = AccountStatusEnum.CANCELLATION;
            }
        } catch (Exception e) {
            logger.warn("调用用户系统异常! uid:{} ", userInfo.getUid());
        }
        response.setAccountStatus(accountStatus);
        return response;
    }


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
