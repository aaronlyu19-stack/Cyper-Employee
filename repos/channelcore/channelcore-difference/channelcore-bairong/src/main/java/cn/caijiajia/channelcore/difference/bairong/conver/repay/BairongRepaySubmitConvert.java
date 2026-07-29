package cn.caijiajia.channelcore.difference.bairong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepaySubmitResponse;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepayTrialResponse;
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
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "repaySubmit")
public class BairongRepaySubmitConvert extends BairongGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        BairongRepaySubmitRequest bairongRepaySubmitRequest = JSON.parseObject(obj.toString(), BairongRepaySubmitRequest.class);
        ValidateUtil.validate(bairongRepaySubmitRequest);
        String periodNos = bairongRepaySubmitRequest.getPeriods();
        JSONObject extInfo = new JSONObject();
        extInfo.put("phone", bairongRepaySubmitRequest.getPhone());
        extInfo.put("cid", bairongRepaySubmitRequest.getCid());
        extInfo.put("name", bairongRepaySubmitRequest.getName());
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(String.valueOf(bairongRepaySubmitRequest.getLoanId()), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(String.valueOf(bairongRepaySubmitRequest.getLoanId()))
                .repaymentId(UuidUtil.uuid())
                .cardNo(bairongRepaySubmitRequest.getBankCardNum())
                .periodNos(bairongRepaySubmitRequest.getRepayType() == 5 ? "all" : bairongRepaySubmitRequest.getPeriods())
                .extInfo(JSON.toJSONString(extInfo))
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
            return BairongRepaySubmitResponse.builder()
                    .status(5001)
                    .remark("还款提交成功")
                    //还款内部流水号
                    .swiftNumber((String) HttpReqContextLocal.get().getArguments().get("serviceData"))
                    .build();
        } else {
            return BairongRepaySubmitResponse.builder()
                    .status(5002)
                    .remark(responseBody.getReasonMsg())
                    .build();
        }
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("百融还款提交异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            return BairongRepayTrialResponse.builder()
                    .status(5002)
                    .remark(se.getErrorMessage())
                    .build();
        } else {
            return BairongRepayTrialResponse.builder()
                    .status(5002)
                    .remark(throwable.toString())
                    .build();
        }
    }

}
