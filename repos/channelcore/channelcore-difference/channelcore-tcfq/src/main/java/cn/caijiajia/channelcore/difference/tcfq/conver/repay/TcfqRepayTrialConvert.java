package cn.caijiajia.channelcore.difference.tcfq.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay.TcfqRepayTrialRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay.TcfqRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

@Slf4j
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "repayTrial")
public class TcfqRepayTrialConvert extends TcfqGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        TcfqRepayTrialRequest yzfRepayTrialRequest = JSON.parseObject(obj.toString(), TcfqRepayTrialRequest.class);
        ValidateUtil.validate(yzfRepayTrialRequest);

        return RepayTrialRequest.builder()
                .userId(yzfRepayTrialRequest.getUserId())
                .thirdOrderNo(yzfRepayTrialRequest.getThirdOrderNo())
                .periodNos(yzfRepayTrialRequest.getPeriodNos())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return convertRepayTrialResponse((RepayTrialResponse) obj);
    }

    private TcfqRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        TcfqRepayTrialResponse yzfResponse = new TcfqRepayTrialResponse();
        BeanUtils.copyProperties(response, yzfResponse);
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            yzfResponse.setFee(response.getFee() + response.getPrepaymentFee());
            yzfResponse.setInterest(response.getInterest() + response.getLateFee());
        }
        return yzfResponse;
    }

}
