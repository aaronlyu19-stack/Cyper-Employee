package cn.caijiajia.channelcore.difference.aqy.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.AqyRepayTrialRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.AqyRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

@Slf4j
@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "repayTrial")
public class AqyRepayTrialConvert extends AqyGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        AqyRepayTrialRequest repayTrialRequest = JSON.parseObject(obj.toString(), AqyRepayTrialRequest.class);
        ValidateUtil.validate(repayTrialRequest);

        return RepayTrialRequest.builder()
                .userId(repayTrialRequest.getUserId())
                .thirdOrderNo(repayTrialRequest.getThirdOrderNo())
                .periodNos(repayTrialRequest.getPeriodNos())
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

    private AqyRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        AqyRepayTrialResponse repayTrialResponse = new AqyRepayTrialResponse();
        BeanUtils.copyProperties(response, repayTrialResponse);
        return repayTrialResponse;
    }

}
