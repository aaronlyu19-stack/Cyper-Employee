package cn.caijiajia.channelcore.difference.yzf.conver.repay;

import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfRepayQueryRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfRepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.BeanUtils;


@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "repayQuery")
public class YzfRepayQueryConvert extends YzfGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        YzfRepayQueryRequest yzfRepayQueryRequest = JSON.parseObject(obj.toString(), YzfRepayQueryRequest.class);
        ValidateUtil.validate(yzfRepayQueryRequest);

        RepayQueryRequest repayQueryRequest = convertRepayQueryRequest(yzfRepayQueryRequest);
        return repayQueryRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        YzfRepayQueryResponse yzfRepayQueryResponse = convertRepayQueryResponse((RepayQueryResponse) obj);
        return yzfRepayQueryResponse;
    }

    private RepayQueryRequest convertRepayQueryRequest(YzfRepayQueryRequest request) {
        RepayQueryRequest repayQueryRequest = RepayQueryRequest.builder()
                .userId(request.getUserId())
                .repaymentId(request.getRepaymentId())
                .build();

        return repayQueryRequest;
    }

    private YzfRepayQueryResponse convertRepayQueryResponse(RepayQueryResponse response) {

        YzfRepayQueryResponse yzfResponse = new YzfRepayQueryResponse();
        BeanUtils.copyProperties(response, yzfResponse);
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            yzfResponse.setFee(response.getFee() + response.getPrepaymentFee());
            yzfResponse.setInterest(response.getInterest() + response.getLateFee());
        }
        return yzfResponse;
    }
}
