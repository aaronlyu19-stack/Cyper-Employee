package cn.caijiajia.channelcore.openapi.handle.msxj;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepaySubmitHandlerService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjRepayConfirmRequest;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjRepayConfirmResponse;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 还款确认
 *
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "msxjRepayConfirm", describe = "【接口】还款确认")
public class MsxjRepayConfirmHandler extends AbsRestFulHandlerService<MsxjRepayConfirmRequest, MsxjRepayConfirmResponse> {

    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private RepaySubmitHandlerService repaySubmitHandlerService;

    /**
     * 校验
     *
     * @param msxjRepayConfirmRequest 请求
     * @throws BizException 异常
     */
    @Override
    public void verifyParameter(MsxjRepayConfirmRequest msxjRepayConfirmRequest) throws BizException {

    }

    @Override
    public MsxjRepayConfirmResponse handle(MsxjRepayConfirmRequest msxjRepayConfirmRequest) throws ServiceException {
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(msxjRepayConfirmRequest.getRepayNo(), SystemConstant.MSXJ_ROUTENAME);
        if (Objects.isNull(repayOrder)) {
            // 还款订单不存在
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        JSONObject jsonObject = JSON.parseObject(repayOrder.getExtInfo());
        if (!jsonObject.containsKey("repaySubmitRequest")) {
            // 还款订单不存在
            throw new ServiceException(ChannelBusinessErrorEnum.REPEAT_REPAY.getCode(), ChannelBusinessErrorEnum.REPEAT_REPAY.getMsg());
        }
        RepaySubmitRequest repaySubmitRequest = JSON.parseObject(jsonObject.getString("repaySubmitRequest"), RepaySubmitRequest.class);
        repaySubmitRequest.setVerifyCode(msxjRepayConfirmRequest.getSmsCode());
        DefaultResponseBody responseBody = repaySubmitHandlerService.handle(repaySubmitRequest);

        MsxjRepayConfirmResponse msxjRepayConfirmResponse = new MsxjRepayConfirmResponse();

        Integer result;
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult()) || RespChannelCoreCode.STATUS_P.getCode().equals(responseBody.getResult())) {
            result = 0;
        } else {
            result = 2;
        }

        msxjRepayConfirmResponse.setResult(String.valueOf(result));
        msxjRepayConfirmResponse.setPartnerRepayNo(msxjRepayConfirmRequest.getRepayNo());
        msxjRepayConfirmResponse.setRejectCode(2 == result ? responseBody.getReasonCode() : null);
        msxjRepayConfirmResponse.setRejectReason(responseBody.getReasonMsg());

        return msxjRepayConfirmResponse;

    }

    /**
     * 请求转换
     *
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     *
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}