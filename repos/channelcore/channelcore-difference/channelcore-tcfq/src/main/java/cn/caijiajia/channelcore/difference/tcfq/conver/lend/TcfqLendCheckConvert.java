package cn.caijiajia.channelcore.difference.tcfq.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend.TcfqLendCheckRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend.TcfqLendSumitResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 借款校验-请求参数转换
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "lendCheck")
public class TcfqLendCheckConvert extends TcfqGroovyHttpConvertor {
    @Autowired
    private IUserService userServiceImpl;

    @Override
    public Request convertorToRequest(Object obj) {
        TcfqLendCheckRequest lendCheckRequest = JSON.parseObject(obj.toString(), TcfqLendCheckRequest.class);
        ValidateUtil.validate(lendCheckRequest);
        UserInfo userInfo = userServiceImpl
                .queryByCuidAndChannel(lendCheckRequest.getUserId(), HttpReqContextLocal.getChannel());
        if (null == userInfo) {
            logger.warn("合作方userID非法:{}", lendCheckRequest.getUserId());
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), "userId参数非法");
        }
        return LendCheckRequest.builder().uid(userInfo.getUid()).channel(userInfo.getChannel()).build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
                return DefaultResponseBody.builder()
                        .result(RespChannelCoreCode.STATUS_F.getCode())
                        .reasonCode(se.getErrorCode())
                        .reasonMsg(se.getErrorMessage())
                        .build();
        }
        return TcfqLendSumitResponse.tcfqLendSumitResponseBuilder()
                .result(RespChannelCoreCode.STATUS_F.getCode())
                .reasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                .reasonMsg(throwable.getMessage())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof LendCheckResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return (LendCheckResponse) obj;
    }


}
