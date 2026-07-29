package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialReq;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendTrialService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.defaults.ILendHandlerService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

/**
 * @author by LZB
 * @Classname LendTrialHandlerService
 * @Description 借款试算处理类
 * @Date 2020/7/14 14:22
 */
@RestFulHandler(name = "lendTrial", describe = "【接口】借款试算服务")
public class LendTrialHandlerService extends AbsRestFulHandlerService<LendTrialRequest, LendTrialResponse> {
	private static final String CONTEXT_UID = "lendTrialHandlerService_request_context_uid";
    @Resource
    private ILendTrialService lendTrialService;
    @Resource
    private IUserService userService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private UserFeignClient userFeignClient;
    @Resource
    private AccountServiceImpl accountServiceImpl;
    @Autowired
    private ILendHandlerService lendHandlerService;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Autowired
    private LendTrialWithoutUidHandlerService lendTrialWithoutUidHandlerService;
    @Autowired
    private UserInfoHelper userInfoHelper;

    @Override
    public void verifyParameter(LendTrialRequest request) {
        // 预借款模式
        if (Indicator.Y.equals(request.getLendTrialWithoutUid())) {
            lendTrialWithoutUidHandlerService.verifyParameter(request);
            return;
        }
    	UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), HttpReqContextLocal.getChannel());
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userInfo).map(UserInfo::getUid).orElse(""));
        HttpReqContextLocal.get().refreshArgument(CONTEXT_UID, userInfo.getUid());

        //借款试算埋点初始化
        String loanLifeToken = lendTrackingService.trackingInit(userInfo.getUid(), userInfo.getChannel(),
                LendBizActionCode.TRADE_APILEND_TRIAL);
        request.setLoanLifeToken(loanLifeToken);
        request.setLendTrialWithoutUid(Indicator.N);
    }

    private void verify(LendTrialRequest request) {
        String uid = (String) HttpReqContextLocal.getArgs().get(CONTEXT_UID);
        UserVo userVo = userFeignClient.getUserInfo(uid);
        if (userInfoHelper.isUserCancelled(userVo)) {
            logger.warn("此用户账户注销! uid:{} ",uid);
            //账户注销
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
    }

    @Override
    public LendTrialResponse handle(LendTrialRequest request) {
        if (Indicator.Y.equals(request.getLendTrialWithoutUid())) {
            return lendTrialWithoutUidHandlerService.handle(request);
        }
        String channel = HttpReqContextLocal.getChannel();
        String uid = (String)HttpReqContextLocal.getArgs().get(CONTEXT_UID);
        //试算执行并埋点
        return lendTrackingService.tracking(request,this::lendTrialHandle,
                LendBizActionCode.TRADE_APILEND_TRIAL,uid,channel,request.getLoanLifeToken());
    }


    private LendTrialResponse lendTrialHandle(LendTrialRequest request){
        String channel = HttpReqContextLocal.getChannel();
        String uid = (String)HttpReqContextLocal.getArgs().get(CONTEXT_UID);

        // 执行校验并埋点
        lendTrackingService.tracking(request, this::verify,
                LendBizActionCode.TRADE_APILEND_TRIAL_CHECK, uid,channel,request.getLoanLifeToken());

        if (SystemChannel.contain(channel)) {
            return lendHandlerService.lendTrial(request);
        }
        UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
                .uid(uid).channel(channel).build());
        //调用公共试算逻辑
        LendTrialResp lendTrialResp = null;
        try {
            LendTrialReq lendTrialReq = new LendTrialReq();
            lendTrialReq.setUid(uid);
            lendTrialReq.setCuid(request.getUserId());
            lendTrialReq.setSerial(request.getRequestNo());
            lendTrialReq.setAmount(request.getAmount());
            lendTrialReq.setPrePayType(userTradBusType.getBusineType());
            lendTrialReq.setStage(request.getStage());
            lendTrialReq.setChannel(channel);
            lendTrialReq.setExtInfo(request.getExtInfo());
            lendTrialReq.setCouponId(request.getCouponId());
            lendTrialReq.setLoanLifeToken(request.getLoanLifeToken());
            lendTrialReq.setChannelSupportEquityLend(request.getChannelSupportEquityLend());
            lendTrialResp = lendTrialService.lendTrial(lendTrialReq,userTradBusType);
            //将公共service响应放入threadLocal方便convert层取值
            HttpReqContextLocal.get().getArguments().put("serviceData",lendTrialResp);
        } catch (ServiceException e) {
            logger.warn("借款试算失败", e);
            throw e;
        } catch (Exception e) {
            logger.warn("借款试算失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getCode(), ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getMsg());
        }

        LendTrialResponse lendTrialResponse = new LendTrialResponse();
        lendTrialResponse.setUserId(request.getUserId());
        lendTrialResponse.setUid(uid);
        lendTrialResponse.setRequestNo(request.getRequestNo());
        lendTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        return convertResult(lendTrialResponse, lendTrialResp);
    }

    private LendTrialResponse convertResult(LendTrialResponse lendTrialResponse, LendTrialResp lendTrialResp) {
        List<LendTrialPlanResponse> repayPlans = getRepaymentPlans(lendTrialResp);
        lendTrialResponse.setRepayPlans(repayPlans);
        lendTrialResponse.setBank(lendTrialResp.getAssetBank());
        lendTrialResponse.setActualAmount(lendTrialResp.getTotalLendAmount());
        lendTrialResponse.setRepayAmount(lendTrialResp.getTotalRepayAmount());
        lendTrialResponse.setAssetBank(lendTrialResp.getAssetBank());
        lendTrialResponse.setCustomerIRR(lendTrialResp.getCustomerIRR());
        lendTrialResponse.setRemark("本金" + lendTrialResp.getTotalLendAmount() / 100.0 + "元，利息" + lendTrialResp.getFee() / 100.0 + "元");
        lendTrialResponse.setRateDesc("您的核批月利率为" + (float) Math.round(lendTrialResp.getFeeRate() * 10000) / 100 + "%，每月等额本息还款。");
        lendTrialResponse.setBankAreas(configsUtil.getBankAreas(HttpReqContextLocal.getChannel(),lendTrialResp.getAssetBank(),CommonConsts.HTBANK));
        return lendTrialResponse;
    }

    private static List<LendTrialPlanResponse> getRepaymentPlans(LendTrialResp lendTrialResp) {
        List<LendTrialResp.PlanResp> plans = lendTrialResp.getPlanResps();
        List<LendTrialPlanResponse> repaymentPlans = Lists.newArrayList();
        for (LendTrialResp.PlanResp plan : plans) {
            LendTrialPlanResponse repaymentPlan = new LendTrialPlanResponse();
            /// 期数
            repaymentPlan.setPeriodNo(plan.getPeriod());
            /// 还款日
            repaymentPlan.setDueTime(plan.getRepaymentDate());
            /// 当前还款总金额
            repaymentPlan.setAmount(plan.getAmount());
            /// 本金
            repaymentPlan.setPrincipal(plan.getPrincipal());
            /// 利息
            repaymentPlan.setFee(plan.getFee());
            /// 担保费
            repaymentPlan.setWarrantyFee(plan.getWarrantyFee());
            repaymentPlans.add(repaymentPlan);
        }
        return repaymentPlans;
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
