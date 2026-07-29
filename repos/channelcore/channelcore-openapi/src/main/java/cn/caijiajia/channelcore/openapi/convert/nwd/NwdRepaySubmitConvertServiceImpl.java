package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdRepayType;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 你我贷还款提交
 * </pre>
 */
@Service
public class NwdRepaySubmitConvertServiceImpl implements IConvertService {

    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Override
    public String scene() {
        return RouteKey.REPAY_SUBMIT;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) requestBody;
        Integer repayType = JSONPath.read(req.toString(),"$.data.repayType",Integer.class);
        PreconditionUtil.checkArgument(repayType != null, () -> new ParamCheckException("还款类型不能为空"));

        if(NwdRepayType.PAYOFF.getCode() == repayType){
            repaySubmitRequest.setPeriodNos(CommonConsts.REPAY_PERIOD_ALL);
        } else {
            PreconditionUtil.checkArgument(StringUtils.isNotEmpty(repaySubmitRequest.getPeriodNos()), () -> new ParamCheckException("还款期数不能为空"));
        }

        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(repaySubmitRequest.getApplyNo(),channel);
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));

        repaySubmitRequest.setUserId(userApply.getCuid());
        String cardId = JSONPath.read(req.toString(),"$.data.cardId",String.class);
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardId(userApply.getCuid(), channel, cardId);
        PreconditionUtil.checkArgument(bindCard != null, () -> new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND));
        repaySubmitRequest.setCardNo(bindCard.getBankCardNo());
        repaySubmitRequest.setCertificateNo(bindCard.getIdNo());

        return repaySubmitRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}
