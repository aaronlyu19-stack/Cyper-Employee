package cn.caijiajia.channelcore.difference.hello.conver.lend;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.lend.HelloLendSubmitRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.lend.HelloLendSubmitResponse;
import cn.caijiajia.channelcore.difference.hello.enums.LoanPurposeEnum;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lizhongbao
 * @description LendSubmitConvert
 * @date 2020/9/21 15:14
 */
@HttpHandlerConvertor(routeName = HelloSystemConstant.RouteName_Code, routeKey = "lendSubmit")
public class HelloLendSubmitConvert extends HelloGroovyHttpConvertor {

    @Resource
    private IUserService userService;
    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;

    @Override
    public Request convertorToRequest(Object obj) {
        HelloLendSubmitRequest helloLendSubmitRequest = JSON.parseObject(obj.toString(), HelloLendSubmitRequest.class);
        ValidateUtil.validate(helloLendSubmitRequest);

        LendSubmitRequest lendSubmitRequest = convertLendSubmitRequest(helloLendSubmitRequest);
        //给风控发送字段发生在借款提交前
        UserInfo userInfo = userService.queryByCuidAndChannel(helloLendSubmitRequest.getOpenId(), HttpReqContextLocal.getChannel());
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
        sceneSupplymentReq.setUid(userInfo.getUid());
        sceneSupplymentReq.setChannel(userInfo.getChannel());
        sceneSupplymentReq.setSupplymentScene("LOAN");
        sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
        Map<String, Object> userApplyInfo = new HashMap<>();
        userApplyInfo.put("email", helloLendSubmitRequest.getEmail());
        userApplyInfo.put("companyName", helloLendSubmitRequest.getCompanyName());
        sceneSupplymentReq.setPersonInfo(PersonInfo.builder().userApplyInfo(userApplyInfo).build());
        try {
            applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
        } catch (Exception e) {
            logger.warn("借款前推送额外授信信息失败：{}", JSON.toJSON(helloLendSubmitRequest));
        }

        return lendSubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof DefaultResponseBody)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        HelloLendSubmitResponse helloLendSubmitResponse = convertLendSubmitResponse((DefaultResponseBody) obj);
        return helloLendSubmitResponse;
    }

    private LendSubmitRequest convertLendSubmitRequest(HelloLendSubmitRequest request) {
        JSONObject extInfo = new JSONObject();
        extInfo.put("email", request.getEmail());
        extInfo.put("companyName", request.getCompanyName());
        extInfo.put("repayType", request.getRepayType());
        extInfo.put("bankMobile", request.getBankMobile());
        extInfo.put("idNo", request.getIdNo());
        extInfo.put("custName", request.getCustName());
        extInfo.put("creditApplyId", request.getCreditApplyId());
        LendSubmitRequest lendSubmitRequest = LendSubmitRequest.builder()
                .userId(request.getOpenId())
                .thirdOrderNo(request.getLoanApplyId())
                .productId(request.getProductId())
                .amount(request.getAmount())
                .stage(request.getPeriod())
                .loanPurpose(
                        apiLendPurposeDictService.apiLendPurpose(HelloSystemConstant.RouteName_Code,
                                request.getPurpose(),
                                LoanPurposeEnum.valueOf("PURPOSE" + request.getPurpose()).getDesc()))
                .bankCard(request.getCardNo())
                .extInfo(JSON.toJSONString(extInfo))
                .build();

        return lendSubmitRequest;
    }

    private HelloLendSubmitResponse convertLendSubmitResponse(DefaultResponseBody response) {
        String orderNo = (String) HttpReqContextLocal.get().getArguments().get("serviceData");

        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            return HelloLendSubmitResponse.builder()
                    .result(0)
                    .loanId(orderNo)
                    .build();

        } else {
            return HelloLendSubmitResponse.builder()
                    .result(1)
                    .errMsg(response.getReasonMsg())
                    .build();
        }

    }

}
