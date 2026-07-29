package cn.caijiajia.channelcore.difference.zhongan.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend.ZhonganLendSubmitRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend.ZhonganLendSubmitResponse;
import cn.caijiajia.channelcore.difference.zhongan.enums.ZhonganLoanPurposeEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.Optional;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_NOT_EXIST;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "lendSubmit")
public class ZhonganLendSubmitConvert extends ZhonganGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;

    private static final String CONTEXT_LOANNO = "LendSubmitConvert-loanNo";

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganLendSubmitRequest zhonganLendSumit = JSON
                .parseObject(obj.toString(), ZhonganLendSubmitRequest.class);
        ValidateUtil.validate(validator, zhonganLendSumit);
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        //查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(zhonganLendSumit.getThirdUserNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        /////渠道方要求幂等
        LendOrder lendOrder = lendBasicService
                .queryBySerialAndChannel(zhonganLendSumit.getLoanOuterNo(), channel);
        if (lendOrder != null) {
            String loanStatus = lendOrder.getLoanStatus();
            ZhonganLendSubmitResponse response = new ZhonganLendSubmitResponse();
            do {
                if (!(loanStatus.equals("CREATED") || (loanStatus.equals("PROCESSING") || loanStatus.equals("LEND_SUCCESS") ||
                        loanStatus.equals("LEND_FAIL") || loanStatus.equals("SUBMIT_FAIL"))))
                    break;
                String status = "";
                String resultMsg = "";
                if (loanStatus.equals("CREATED")) {
                    status = "1";
                    resultMsg = "借款处理中";
                } else if (loanStatus.equals("PROCESSING")) {
                    status = "1";
                    resultMsg = "借款处理中";
                } else if (loanStatus.equals("LEND_SUCCESS")) {
                    status = "3";
                    resultMsg = "借款成功";
                } else {
                    status = "2";
                    resultMsg = "借款失败";
                }
                ZhonganLendSubmitResponse.ZhonganLendSubmitResponseBuilder builder
                        = ZhonganLendSubmitResponse.builder();
                builder.loanOuterNo(zhonganLendSumit.getLoanOuterNo())
                        .fundCode(null).status(status).resultMsg(resultMsg)
                        .resultCode(null);
                response = builder.build();
            } while (false);
            ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
            zhonganResponseBody.setResult(response);
            throw new TerminationException(zhonganResponseBody);
        }
        JSONObject extInfoObj = new JSONObject();
        extInfoObj.put("mobile", zhonganLendSumit.getMobile());
        HttpReqContextLocal.get().getArguments().put(CONTEXT_LOANNO, zhonganLendSumit.getLoanOuterNo());
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(userApply.getCuid());
        lendSubmitRequest.setThirdOrderNo(zhonganLendSumit.getLoanOuterNo());
        lendSubmitRequest.setProductId(channelParam.getString("productId"));
        lendSubmitRequest.setAmount(zhonganLendSumit.getLoanAmount());
        lendSubmitRequest.setStage(zhonganLendSumit.getTotalInstallmentNo());
        lendSubmitRequest.setTermUnit(2);
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(ZhonganSystemConstant.RouteName_Code,
                        zhonganLendSumit.getLoanPurpose(),
                        ZhonganLoanPurposeEnum.valueOf("CODE_" + zhonganLendSumit.getLoanPurpose()).getDesc()));
        lendSubmitRequest.setBankCard(zhonganLendSumit.getDebitCardInfo().getCardNo());
        lendSubmitRequest.setExtInfo(extInfoObj.toJSONString());
        return lendSubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        String orderNo = (String) HttpReqContextLocal.getArgs().get("serviceData");
        String loanNo = (String) HttpReqContextLocal.getArgs().get(CONTEXT_LOANNO);
        ZhonganLendSubmitResponse.ZhonganLendSubmitResponseBuilder builder
                = ZhonganLendSubmitResponse.builder();
        builder.loanOuterNo(loanNo)
                .fundCode(null).status("1").resultMsg("借款处理中")
                .resultCode(null);
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(builder.build());
        return zhonganResponseBody;
    }

}
