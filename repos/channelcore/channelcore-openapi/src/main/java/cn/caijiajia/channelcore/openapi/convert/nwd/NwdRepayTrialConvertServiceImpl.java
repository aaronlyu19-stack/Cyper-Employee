package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.CardTypeEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdRepayType;
import cn.caijiajia.channelcore.openapi.entity.nwd.*;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 你我贷还款试算
 * </pre>
 */
@Service
public class NwdRepayTrialConvertServiceImpl extends NwdBaseConvertService<NwdRepayCheckResponse> implements IConvertService {

    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private ParamHandleService paramHandleService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Override
    public String scene() {
        return RouteKey.REPAY_TRIAL;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepayTrialRequest repayTrialRequest = (RepayTrialRequest) requestBody;
        Integer repayType = JSONPath.read(req.toString(),"$.data.repayType",Integer.class);
        PreconditionUtil.checkArgument(repayType != null, () -> new ParamCheckException("还款类型不能为空"));

        if(NwdRepayType.PAYOFF.getCode() == repayType) {
            repayTrialRequest.setPeriodNos(CommonConsts.REPAY_PERIOD_ALL);
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel());
            Integer canPrepay = channelConfig.getRepayConfig().getCanPrepay();
            PreconditionUtil.checkArgument(canPrepay == 0, () -> new BizException(ChannelBusinessErrorEnum.REPAY_NOT_NOT_SUPPORT_SETTLE_ADVANCE));
        }else {
            PreconditionUtil.checkArgument(StringUtils.isNotEmpty(repayTrialRequest.getPeriodNos()), () -> new ParamCheckException("还款期数不能为空"));
        }
        return repayTrialRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepayTrialResponse repayTrialResponse = (RepayTrialResponse) responseBody;
        RepayTrialRequest repayTrialRequest = (RepayTrialRequest) request;
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);

        NwdRepayTrialResponse nwdRepayTrialResponse = new NwdRepayTrialResponse();
        BeanUtils.copyProperties(repayTrialResponse,nwdRepayTrialResponse);
        List<BindCard> userCards = bindCardWrapMapper.getUserCards(repayTrialRequest.getUserId(), channel, CardTypeEnum.DEBIT.name(), CardSignStatusEnum.Y.name());
        nwdRepayTrialResponse.setRepayCard(convertCards(userCards));

        if(CollectionUtils.isNotEmpty(nwdRepayTrialResponse.getPlanRepayTrialList())){
            nwdRepayTrialResponse.setPeriod(nwdRepayTrialResponse.getPlanRepayTrialList().get(0).getStageNo());
        }
        // 配置化参数转换
        resp = paramHandleService.responseConvert(nwdRepayTrialResponse);
        return resp;
    }

    private List<NwdRepayCard> convertCards(List<BindCard> userCards) {
        if(CollectionUtils.isNotEmpty(userCards)){
           return userCards.stream().filter(e -> Constants.BIND_CARD_DEFAULT_BANK.equals(e.getAssetBank()))
                   .map(e -> NwdRepayCard.builder()
                    .cardId(e.getCardId())
                    .cardNo(e.getBankCardNo())
                    .bankName(e.getBankName())
                    .bankCode(e.getBankCode())
                    .build()
            ).collect(Collectors.toList());

        }
        return Lists.newArrayList();
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            // 授信处理中
            if (ChannelBusinessErrorEnum.REPAY_FRONT_CHECK_ERROR.getCode().equals(se.getErrorCode())) {
                NwdRepayCheckResponse nwdRepayCheckResponse = new NwdRepayCheckResponse();
                nwdRepayCheckResponse.setBlackTime(1);
                nwdRepayCheckResponse.setDesc(se.getErrorMessage());
                return super.success(nwdRepayCheckResponse);
            }
        }
        return IConvertService.super.exceptionConvert(throwable, request);
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}
