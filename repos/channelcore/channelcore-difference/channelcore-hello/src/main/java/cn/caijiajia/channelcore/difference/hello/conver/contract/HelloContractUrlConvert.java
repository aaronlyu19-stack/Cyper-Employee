package cn.caijiajia.channelcore.difference.hello.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;

import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.contract.HelloContractResponse;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.contract.HelloContractUrlRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.contract.HelloContractUrlResponse;
import cn.caijiajia.channelcore.difference.hello.enums.ContractTypeEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * @author lizhongbao
 * @description ContractUrlConvert
 * @date 2020/9/21 11:00
 */
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey =  "contractUrl")
public class HelloContractUrlConvert extends HelloGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        HelloContractUrlRequest helloContractUrlRequest = JSON.parseObject(obj.toString(), HelloContractUrlRequest.class);
        ValidateUtil.validate(helloContractUrlRequest);

        ContractUrlRequest contractUrlRequest = convertContractUrlRequest(helloContractUrlRequest);
        return contractUrlRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof ContractUrlResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        HelloContractResponse helloContractUrlResponse = convertContractUrlResponse((ContractUrlResponse) obj);
        return helloContractUrlResponse;
    }

    private ContractUrlRequest convertContractUrlRequest(HelloContractUrlRequest request) {
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(request.getOpenId(), HelloSystemConstant.RouteName_Code);

        return ContractUrlRequest.builder()
                .userId(request.getOpenId())
                .contractPage(Integer.parseInt(request.getBizType()))
                .amount(request.getAmount())
                .term(request.getPeriod())
                .uid(Objects.nonNull(ua)?ua.getUid():null)
                .build();
    }

    private HelloContractResponse convertContractUrlResponse(ContractUrlResponse response) {
        HelloContractResponse helloContractResponse = new HelloContractResponse();
        String serviceData=HttpReqContextLocal.get().getArguments().get("serviceData").toString();
        HelloContractUrlResponse helloContractUrlResponse = HelloContractUrlResponse.builder()
                .name(ContractTypeEnum.valueOf("CONTRACT" + serviceData).getDesc())
                .type(serviceData)
                .url(response.getContractUrl())
                .build();
        helloContractResponse.setResult(Lists.newArrayList(helloContractUrlResponse));
        return helloContractResponse;
    }
}
