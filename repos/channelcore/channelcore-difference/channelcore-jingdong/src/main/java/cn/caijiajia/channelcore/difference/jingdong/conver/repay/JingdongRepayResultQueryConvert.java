package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayResultQueryRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayResultQueryResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant.DATE_TIME_FORMAT;


@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "jingdongRepayResultQuery")
public class JingdongRepayResultQueryConvert extends JingdongGroovyHttpConvertor {

    @Resource
    private IRepayBasicService repayBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongRepayResultQueryRequest jingdongRepayQueryRequest = JSON.parseObject(obj.toString(), JingdongRepayResultQueryRequest.class);
        ValidateUtil.validate(jingdongRepayQueryRequest);
        String channel = HttpReqContextLocal.getChannel();
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(jingdongRepayQueryRequest.getRepaymentNo(), channel);
        if (repayOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.getArgs().put("repayOrder",repayOrder);
        return RepayQueryRequest.builder()
                .userId(repayOrder.getCuid())
                .repaymentId(repayOrder.getSerial())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        RepayOrder repayOrder = (RepayOrder) HttpReqContextLocal.getArgs().get("repayOrder");
        Integer tradeAmt = StringUtils.isEmpty(repayOrder.getResultInfo())?0:JsonPathBuildUtils.read(repayOrder.getResultInfo(), "repayAmount", 0);

        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) obj;
        JingdongRepayResultQueryResponse data = JingdongRepayResultQueryResponse.builder().build();
        data.setRepaymentNo(repayQueryResponse.getRepaymentId());
        data.setTradeNo(repayQueryResponse.getInnerSerial());
        data.setTradeType("PAY");
        data.setTradeStatus(this.getTradeStatus(repayOrder.getStatus()));
        data.setBizCode("FAILURE".equals(data.getTradeStatus()) ? RespJingdongSysCode.INV40011.getCode() : RespJingdongSysCode.SUCCESS.getCode());
        data.setBizMsg("FAILURE".equals(data.getTradeStatus())  ? repayQueryResponse.getReasonMsg()      :  RespJingdongSysCode.SUCCESS.getMsg());
        data.setTradeAmt(tradeAmt);
        data.setTradeFinishTime(DateUtil.convert2Str(repayOrder.getUpdatedAt(), DATE_TIME_FORMAT));

        return data;
    }

    private String getTradeStatus(String repayStatus){
        RepayOrderStatusEnum orderStatusEnum=RepayOrderStatusEnum.valueOf(repayStatus);
        switch (orderStatusEnum){
            case REPAY_SUCCESS:
                return "SUCCESS";
            case SUBMIT_FAIL:
                return "FAILURE";
            case REPAY_FAIL:
                return "FAILURE";
            default:
                return "PROCESSING";
        }
    }




}
