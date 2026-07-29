package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.constants.enums.TrackingStatus;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.TrackingBo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendCheckOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.ILendCheckService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.hutool.core.text.CharSequenceUtil;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

@RestFulHandler(name = "lendCheck", describe = "【接口】借款前校验服务")
public class LendCheckHandlerService extends AbsRestFulHandlerService<LendCheckRequest, LendCheckResponse> {
    @Resource
    private ILendCheckService lendCheckService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private AccountServiceImpl accountServiceImpl;
    @Autowired
    private LendTrackingService lendTrackingService;

    @Override
    public void verifyParameter(LendCheckRequest request) {
        //动前查询埋点初始化
        String loanLifeToken = lendTrackingService.trackingInit(request.getUid(), request.getChannel(), LendBizActionCode.TRADE_APILEND_FRONT_CHECK);
        request.setLoanLifeToken(loanLifeToken);
    }

    private void verify(LendCheckRequest request) {
        //查询是否有授信通过记录
        UserApply userApply = userApplyWrapMapper.getUserApplyPass(request.getUid(), request.getChannel());
        if (userApply == null) {
            String errorStr = CharSequenceUtil.format("当前用户不存在! uid:{} , channel:{}", request.getUid()
                    , request.getChannel());
            logger.error(errorStr);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        request.setCuid(userApply.getCuid());
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
    }

    @Override
    public LendCheckResponse handle(LendCheckRequest request) throws ServiceException {
        // 执行动前校验并埋点
        return lendTrackingService.tracking(
                request, this::lendCheck, LendBizActionCode.TRADE_APILEND_FRONT_CHECK,
                request.getUid(), request.getChannel(),
				this::judgeResult,request.getLoanLifeToken());
    }

    private TrackingBo judgeResult(LendCheckResponse result) {
        String reason = Objects.nonNull(result.getReason()) ? result.getReason().getDescribe() : result.getReasonMsg();
        return BooleanUtils.isFalse(result.getCanLoan()) ? new TrackingBo().setDesc(reason).setStatus(TrackingStatus.FAIL) : null;
    }

    private LendCheckResponse lendCheck(LendCheckRequest request) {
        //请求校验
        verify(request);

        LendCheckResponse reponse = new LendCheckResponse();
        String leafNodeChannel = null;
        UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
                .uid(request.getUid()).channel(request.getChannel()).build());
        if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
            leafNodeChannel = userTradBusType.getLightAssetChannel();
        } else
            leafNodeChannel = request.getChannel();
        if (userTradBusType == null) {
            logger.warn("警告,用户不能路由业务类型");
            reponse.setCanLoan(false);
            reponse.setReason(RejectReasonEnum.OTHER);
            reponse.setReasonMsg("交易路由失败");
            return reponse;
        }
        LendCheckOutBo lendCheckOut = null;
        try {
            lendCheckOut = lendCheckService.lendCheckV2(request.getUid(), request.getChannel(), userTradBusType.getBusineType(), leafNodeChannel);
        } catch (Exception e) {
            logger.warn("警告,用户不能路由业务类型");
            reponse.setCanLoan(false);
            reponse.setReason(RejectReasonEnum.OTHER);
            reponse.setReasonMsg("请稍后再试");
            return reponse;
        }
        return convertToDto(lendCheckOut);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public LendCheckResponse convertToDto(Object value) {
        LendCheckResponse reponse = new LendCheckResponse();
        LendCheckOutBo out = (LendCheckOutBo) value;
        if (out.isCanLoan()) {
            reponse.setCanLendLimit(out.getMaxAmount());
            reponse.setCanLoan(out.isCanLoan());
            reponse.setAvailableAmount(out.getAvailableLimit());
            reponse.setTotalAmount(out.getLimit());
            reponse.setMaxAmount(out.getMaxAmount());
            reponse.setMinAmount(out.getMinAmount());
            reponse.setPeriods(out.getPeriods());
        } else {
            reponse.setCanLoan(out.isCanLoan());
            reponse.setReason(out.getReason());
            reponse.setReasonMsg(out.getRejectDes());
            reponse.setBlockDays(out.getBlockDays());
            reponse.setBlockExpireTime(out.getBlockExpireTime());
        }
        reponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        reponse.setReasonCode(RespChannelCoreCode.SUCCESS.getCode());
        reponse.setReasonMsg(RespChannelCoreCode.SUCCESS.getMsg());
        return reponse;
    }
}
