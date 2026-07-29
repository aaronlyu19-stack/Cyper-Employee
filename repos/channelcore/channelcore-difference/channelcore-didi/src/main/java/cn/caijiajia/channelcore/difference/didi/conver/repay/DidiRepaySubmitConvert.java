package cn.caijiajia.channelcore.difference.didi.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepaySubmitResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;

@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "repaySubmit")
public class DidiRepaySubmitConvert extends DidiGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiRepaySubmitRequest didiRepaySubmitRequest = JSON.parseObject(obj.toString(), DidiRepaySubmitRequest.class);
        ValidateUtil.validate(didiRepaySubmitRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(didiRepaySubmitRequest.getLoanOrderId(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.getArgs().put("repayOrderId", didiRepaySubmitRequest.getRepayOrderId());
        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(didiRepaySubmitRequest.getLoanOrderId())
                .repaymentId(didiRepaySubmitRequest.getRepayOrderId())
                .cardNo(didiRepaySubmitRequest.getBankCardNo())
                .periodNos(didiRepaySubmitRequest.getRepayType() == 2 ? "all" : didiRepaySubmitRequest.getLoanNumbers().split(",")[0])
                .extInfo(JSON.toJSONString(didiRepaySubmitRequest))
                .build();

        return repaySubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof DefaultResponseBody)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        DefaultResponseBody responseBody = (DefaultResponseBody) obj;
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return DidiRepaySubmitResponse.builder()
                    .repayOrderId((String) HttpReqContextLocal.getArgs().get("repayOrderId"))
                    .status(2)
                    .build();
        } else {
            return DidiRepaySubmitResponse.builder()
                    .repayOrderId((String) HttpReqContextLocal.getArgs().get("repayOrderId"))
                    .status(0)
                    .build();
        }
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("滴滴还款提交异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            //幂等校验
            if (se.getErrorCode().equals((ChannelBusinessErrorEnum.REPEAT_REPAY.getCode()))) {
                return DidiRepaySubmitResponse.builder()
                        .repayOrderId((String) HttpReqContextLocal.getArgs().get("repayOrderId"))
                        .status(2)
                        .build();
            } else {
                return DidiRepaySubmitResponse.builder()
                        .repayOrderId((String) HttpReqContextLocal.getArgs().get("repayOrderId"))
                        .status(0)
                        .message(se.getErrorMessage())
                        .build();
            }

        }
        return super.exceptionConvert(throwable);
    }

}
