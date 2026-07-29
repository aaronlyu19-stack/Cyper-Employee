package cn.caijiajia.channelcore.difference.zhongan.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepaySubmitResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "repaySubmit")
public class ZhonganRepaySubmitConvert extends ZhonganGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private IRepayBasicService repayBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganRepaySubmitRequest zhonganRepaySubmitRequest = JSON.parseObject(obj.toString(), ZhonganRepaySubmitRequest.class);
        ValidateUtil.validate(zhonganRepaySubmitRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(zhonganRepaySubmitRequest.getLoanOuterNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        //幂等校验
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(zhonganRepaySubmitRequest.getOuterRepayNo(), channel);
        if (repayOrder != null) {
            String repayStatus = repayOrder.getStatus();
            ZhonganRepaySubmitResponse response = new ZhonganRepaySubmitResponse();
            do {
                String status = "";
                String resultMsg = "";
                if (repayStatus.equals("CREATED")) {
                    status = "1";
                    resultMsg = "还款处理中";
                } else if (repayStatus.equals("PROCESSING")) {
                    status = "1";
                    resultMsg = "还款处理中";
                } else if (repayStatus.equals("LEND_SUCCESS")) {
                    status = "3";
                    resultMsg = "还款成功";
                } else {
                    status = "2";
                    resultMsg = "还款失败";
                }
                ZhonganRepaySubmitResponse.ZhonganRepaySubmitResponseBuilder builder
                        = ZhonganRepaySubmitResponse.builder();
                builder.outerRepayNo(zhonganRepaySubmitRequest.getOuterRepayNo())
                        .status(status).resultMsg(resultMsg)
                        .resultCode(null);
                response = builder.build();
            } while (false);
            ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
            zhonganResponseBody.setResult(response);
            throw new TerminationException(zhonganResponseBody);
        }
        HttpReqContextLocal.get().getArguments().put("outerRepayNo", zhonganRepaySubmitRequest.getOuterRepayNo());
        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(zhonganRepaySubmitRequest.getLoanOuterNo())
                .repaymentId(zhonganRepaySubmitRequest.getOuterRepayNo())
                .cardNo(zhonganRepaySubmitRequest.getRepayBankInfo() != null ? zhonganRepaySubmitRequest.getRepayBankInfo().getCardNo() : null)
                .periodNos(CollectionUtils.isNotEmpty(zhonganRepaySubmitRequest.getInstallmentNos()) && zhonganRepaySubmitRequest.getInstallmentNos().size() > 1 ? "all" : String.valueOf(zhonganRepaySubmitRequest.getInstallmentNos().get(0)))
                .extInfo(JSON.toJSONString(zhonganRepaySubmitRequest))
                .build();

        return repaySubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof DefaultResponseBody)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(ZhonganRepaySubmitResponse.builder()
                .outerRepayNo((String) HttpReqContextLocal.getArgs().get("outerRepayNo"))
                .status("1")
                .resultMsg("还款处理中")
                .build());
        return zhonganResponseBody;
    }

}
