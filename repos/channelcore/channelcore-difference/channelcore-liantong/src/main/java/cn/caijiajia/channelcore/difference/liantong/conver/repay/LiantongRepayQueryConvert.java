package cn.caijiajia.channelcore.difference.liantong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay.LiantongRepayQueryRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay.LiantongRepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;
import java.util.Date;


@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "repayQuery")
public class LiantongRepayQueryConvert extends LiantongGroovyHttpConvertor {

    @Resource
    private IRepayBasicService repayBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongRepayQueryRequest liantongRepayQueryRequest = JSON.parseObject(obj.toString(), LiantongRepayQueryRequest.class);
        ValidateUtil.validate(liantongRepayQueryRequest);
        String channel = HttpReqContextLocal.getChannel();
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(liantongRepayQueryRequest.getRepayNo(), channel);
        if (repayOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        RepayQueryRequest repayQueryRequest = RepayQueryRequest.builder().userId(repayOrder.getCuid()).repaymentId(repayOrder.getSerial()).build();
        return repayQueryRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) obj;
        LiantongRepayQueryResponse liantongRepayQueryResponse = LiantongRepayQueryResponse.builder().build();
        liantongRepayQueryResponse.setLoanNo(repayQueryResponse.getThirdOrderNo());
        liantongRepayQueryResponse.setRepayNo(repayQueryResponse.getRepaymentId());
        liantongRepayQueryResponse.setHzfRepayNo(MD5Util.md5Hex(repayQueryResponse.getInnerSerial()));
        liantongRepayQueryResponse.setRepayMode("1");
        if (RespChannelCoreCode.STATUS_P.getCode().equals(repayQueryResponse.getResult())) {
            liantongRepayQueryResponse.setStatus("M");
        } else if (RespChannelCoreCode.STATUS_S.getCode().equals(repayQueryResponse.getResult())) {
            liantongRepayQueryResponse.setStatus("S");
            liantongRepayQueryResponse.setRepayTime(DateUtil.convert2Str(new Date(repayQueryResponse.getResultTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
        } else {
            liantongRepayQueryResponse.setStatus("F");
            liantongRepayQueryResponse.setRepayTime(DateUtil.convert2Str(new Date(repayQueryResponse.getResultTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
            liantongRepayQueryResponse.setResultMsg(repayQueryResponse.getReasonMsg());
        }
        return liantongRepayQueryResponse;
    }

}
