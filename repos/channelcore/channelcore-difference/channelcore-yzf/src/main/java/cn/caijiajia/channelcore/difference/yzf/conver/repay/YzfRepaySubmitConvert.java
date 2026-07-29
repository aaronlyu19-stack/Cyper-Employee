package cn.caijiajia.channelcore.difference.yzf.conver.repay;

import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.StringUtils;

@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "repaySubmit")
public class YzfRepaySubmitConvert extends YzfGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        YzfRepaySubmitRequest yzfRepaySubmitRequest = JSON.parseObject(obj.toString(), YzfRepaySubmitRequest.class);
        ValidateUtil.validate(yzfRepaySubmitRequest);

        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(yzfRepaySubmitRequest.getUserId())
                .thirdOrderNo(yzfRepaySubmitRequest.getThirdOrderNo())
                .repaymentId(yzfRepaySubmitRequest.getRepaymentId())
                .repayFrom(RepayWay.valueOf(yzfRepaySubmitRequest.getRepayFrom()))
                .periodNos(yzfRepaySubmitRequest.getPeriodNos())
                .cardNo(yzfRepaySubmitRequest.getCardNo())
                .authCode(yzfRepaySubmitRequest.getAuthCode())
                .build();
        if(repaySubmitRequest.getRepayFrom()==RepayWay.MANUAL_DEDUCT) {
            if (StringUtils.isBlank(yzfRepaySubmitRequest.getDeductSeqNo())) {
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getCode(), "催收代扣时代扣申请流水号不能为空");
            } else {
                repaySubmitRequest.setExtInfo(JSON.toJSONString(ImmutableMap.of("deductSeqNo", yzfRepaySubmitRequest.getDeductSeqNo())));
            }
        }

        return repaySubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (DefaultResponseBody) obj;
    }

}
