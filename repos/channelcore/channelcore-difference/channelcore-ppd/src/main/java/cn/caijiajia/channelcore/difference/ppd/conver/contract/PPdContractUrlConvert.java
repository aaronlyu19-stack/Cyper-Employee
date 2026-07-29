package cn.caijiajia.channelcore.difference.ppd.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.contract.PPdContractUrlRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.contract.PPdContractUrlResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * @author xun.wang
 * @description
 * @date 2021/5/6
 */
@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code,routeKey =  "contractUrl")
public class PPdContractUrlConvert extends PPdGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdContractUrlRequest ppdContractUrlRequest = JSON.parseObject(obj.toString(), PPdContractUrlRequest.class);
        ValidateUtil.validate(ppdContractUrlRequest);
        String channel = HttpReqContextLocal.getChannel();
        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;
        if(StringUtils.isNotBlank(ppdContractUrlRequest.getOrderNo())){
            UserApply ua=userApplyWrapMapper.getUserApplyBySerial(ppdContractUrlRequest.getOrderNo(),channel);
            userId=ua.getCuid();
            uid = ua.getUid();
        }
        final String loanNo = ppdContractUrlRequest.getLoanNo();
        if (ppdContractUrlRequest.getContractPage() == 6 && StringUtils.isBlank(loanNo)) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "loan_no不能为空");
        }
        String orderNo = null;
        if (StringUtils.isNotBlank(loanNo)) {
            final LendOrder lendOrder = lendOrderWrapMapper.queryBySerialAndChannel(loanNo, PPdSystemConstant.RouteName_Code);
            PreconditionUtil.checkArgument(lendOrder != null, () -> new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "loan_no非法"));
            orderNo = lendOrder.getOrderNo();
        }
        return ContractUrlRequest.builder()
                .userId(userId)
                .uid(uid)
                .contractPage(convertContractPage(ppdContractUrlRequest.getContractPage()))
                .orderNo(orderNo)
                .build();
    }
    private int convertContractPage(int contractPage){
        if(contractPage == 1 || contractPage ==2){
            return 5;
        } else if(contractPage == 4){
            return 3;
        } else if (contractPage == 6) {
            return 4;
        }
        return 2;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof ContractUrlResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        ContractUrlResponse contractUrlResponse=(ContractUrlResponse) obj;

        Integer serviceData=(Integer)HttpReqContextLocal.getArgs().get("serviceData");
        PPdContractUrlResponse response =PPdContractUrlResponse.builder()
                .contractName(contractUrlResponse.getTitle())
                .contractType(serviceData)
                .contractUrl(contractUrlResponse.getContractUrl())
                .build();
        return PPdOutDTO.success(response);
    }

}
