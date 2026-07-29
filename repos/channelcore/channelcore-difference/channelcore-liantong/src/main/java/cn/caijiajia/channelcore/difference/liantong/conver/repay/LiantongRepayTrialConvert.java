package cn.caijiajia.channelcore.difference.liantong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay.LiantongRepayTrialRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay.LiantongRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.Date;

@Slf4j
@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "repayTrial")
public class LiantongRepayTrialConvert extends LiantongGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongRepayTrialRequest liantongRepayTrialRequest = JSON.parseObject(obj.toString(), LiantongRepayTrialRequest.class);
        ValidateUtil.validate(liantongRepayTrialRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(liantongRepayTrialRequest.getLoanNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        RepayTrialRequest repayTrialRequest = RepayTrialRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(liantongRepayTrialRequest.getLoanNo())
                .periodNos("0".equals(liantongRepayTrialRequest.getInstallmentNos()) ? "all" : liantongRepayTrialRequest.getInstallmentNos())
                .build();
        return repayTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        LiantongRepayTrialResponse liantongRepayTrialResponse = convertRepayTrialResponse((RepayTrialResponse) obj);
        return liantongRepayTrialResponse;
    }

    private LiantongRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        LiantongRepayTrialResponse liantongResponse = new LiantongRepayTrialResponse();
        liantongResponse.setRepayTrialDate(DateUtil.convert2Str(new Date(), DateUtil.STANDARD_DATE_FORMAT));
        liantongResponse.setRepayAmount(response.getAmount());
        liantongResponse.setPrincipal(response.getPrincipal());
        liantongResponse.setRepayInterest(response.getFee());
        liantongResponse.setGuFee(response.getWarrantyFee());
        liantongResponse.setBreachOverdue(response.getLateFee() + response.getInterest());
        liantongResponse.setBreachEarlySettle(response.getPrepaymentFee());
        liantongResponse.setSms("01");
        return liantongResponse;
    }

}
