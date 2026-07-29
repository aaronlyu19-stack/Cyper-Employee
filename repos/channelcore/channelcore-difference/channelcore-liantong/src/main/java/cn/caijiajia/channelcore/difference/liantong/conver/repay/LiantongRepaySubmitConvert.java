package cn.caijiajia.channelcore.difference.liantong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay.LiantongRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay.LiantongRepaySubmitResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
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

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "repaySubmit")
public class LiantongRepaySubmitConvert extends LiantongGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongRepaySubmitRequest liantongRepaySubmitRequest = JSON.parseObject(obj.toString(), LiantongRepaySubmitRequest.class);
        ValidateUtil.validate(liantongRepaySubmitRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(liantongRepaySubmitRequest.getLoanNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(liantongRepaySubmitRequest.getLoanNo())
                .repaymentId(liantongRepaySubmitRequest.getRepayNo())
                .cardNo(liantongRepaySubmitRequest.getRepayBankInfo() != null ? liantongRepaySubmitRequest.getRepayBankInfo().getBankCard() : null)
                .periodNos("0".equals(liantongRepaySubmitRequest.getInstallmentNos()) ? "all" : liantongRepaySubmitRequest.getInstallmentNos())
                .extInfo(JSON.toJSONString(liantongRepaySubmitRequest))
                .build();

        return repaySubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof DefaultResponseBody)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        String innerSerial = (String) HttpReqContextLocal.get().getArguments().get("serviceData");
        return LiantongRepaySubmitResponse.builder()
                .hzfRepayNo(innerSerial)
                .status("M")
                .build();
    }

}
