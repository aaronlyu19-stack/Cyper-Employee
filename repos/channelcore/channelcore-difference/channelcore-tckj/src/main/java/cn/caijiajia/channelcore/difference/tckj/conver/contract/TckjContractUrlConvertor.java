package cn.caijiajia.channelcore.difference.tckj.conver.contract;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tckj.constants.contract.ContractForceRead;
import cn.caijiajia.channelcore.difference.tckj.constants.contract.ContractShow;
import cn.caijiajia.channelcore.difference.tckj.constants.contract.ContractType;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.contract.TckjContractUrlRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.contract.TckjContractUrlResponse;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;

import javax.annotation.Resource;


/**
 * <pre>
 * 撞库请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "contract_url")
public class TckjContractUrlConvertor extends TckjGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjContractUrlRequest contractUrlRequest = JSON.parseObject(requestBody, TckjContractUrlRequest.class);
        ValidateUtil.validate(contractUrlRequest);
        // 查询用户ID
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuidNoStatus(contractUrlRequest.getOpenId(), SystemConstant.TCKJ_ROUTENAME);
        PreconditionUtil.checkArgument(ua != null, () -> new ParamConvertException("uid Illegal"));
        String userId = ua.getCuid();
        // 映射协议类型
        ContractType contractType = ContractType.valueFrom(contractUrlRequest.getContractType());
        PreconditionUtil.checkArgument(contractType != null, () -> new ParamConvertException("contractType Illegal"));

        return ContractUrlRequest.builder()
                .userId(userId)
                .contractPage(contractType.getHbCode())
                .uid(ua.getUid())
                .build();

    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof ContractUrlResponse, () -> new ParamConvertException("ContractUrlResponse Illegal"));
        ContractUrlResponse defaultResponseBody = (ContractUrlResponse) obj;
        TckjContractUrlResponse.Contract contract = TckjContractUrlResponse.Contract.builder()
                .contractName(defaultResponseBody.getTitle())
                .contractUrl(defaultResponseBody.getContractUrl())
                .show(ContractShow.CHECK.getCode())
                .forceRead(ContractForceRead.FORCE.getCode())
                .build();
        return TckjContractUrlResponse.builder()
                .contractList(Lists.newArrayList(contract))
                .build();
    }
}
