package cn.caijiajia.channelcore.difference.tckj.conver.contract;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tckj.constants.contract.ContractForceRead;
import cn.caijiajia.channelcore.difference.tckj.constants.contract.ContractShow;
import cn.caijiajia.channelcore.difference.tckj.constants.contract.ContractType;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.contract.TckjContractUrlResponse;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.contract.TckjSceneAgreeRequest;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


/**
 * <pre>
 * 撞库请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "sceneAgree")
public class TckjSceneAgreeConvertor extends TckjGroovyHttpConvertor {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjSceneAgreeRequest tckjSceneAgreeRequest = JSON.parseObject(requestBody, TckjSceneAgreeRequest.class);
        ValidateUtil.validate(tckjSceneAgreeRequest);
        // 映射协议类型
        ContractType contractType = ContractType.valueFrom(tckjSceneAgreeRequest.getContractType());
        PreconditionUtil.checkArgument(contractType != null, () -> new ParamConvertException("contractType Illegal"));
        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;
        UserInfo userInfo = userService.queryByCuidAndChannel(tckjSceneAgreeRequest.getOpenId(), SystemConstant.TCKJ_ROUTENAME);
        if (null != userInfo) {
            userId = userInfo.getCuid();
            uid = userInfo.getUid();
        }
        // 构建协议请求
        SceneAgreeRequest sceneAgreeRequest = new SceneAgreeRequest();
        sceneAgreeRequest.setUserId(userId);
        sceneAgreeRequest.setUid(uid);
        sceneAgreeRequest.setScenes(contractType.getSceneCodes());
        if (ContractType.REPAY.equals(contractType)) {
            final Long orderId = tckjSceneAgreeRequest.getOrderId();
            PreconditionUtil.checkArgument(orderId != null, () -> new ParamConvertException("orderId Illegal"));
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(String.valueOf(orderId), SystemConstant.TCKJ_ROUTENAME);
            PreconditionUtil.checkArgument(lendOrder != null, () -> new ParamConvertException("orderId Illegal"));
            sceneAgreeRequest.setOrderNo(lendOrder.getOrderNo());
        }
        return sceneAgreeRequest;

    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof SceneAgreeResponse, () -> new ParamConvertException("ContractUrlResponse Illegal"));
        SceneAgreeResponse sceneAgreeResponse = (SceneAgreeResponse) obj;

        List<TckjContractUrlResponse.Contract> contracts = new ArrayList<>();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos = sceneAgreeResponse.getSceneAgreementDtos();
        if (CollectionUtils.isNotEmpty(sceneAgreementDtos)) {
            for (SceneAgreeResponse.SceneAgreementDto sceneAgreementDto : sceneAgreementDtos) {
                if (sceneAgreementDto.getSceneAgreement() != null
                        && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())) {
                    final Integer isDefaultSelect = sceneAgreementDto.getSceneAgreement().getIsDefaultSelect();
                    for (SceneAgreeResponse.ContractDto contractDto : sceneAgreementDto.getSceneAgreement().getAgreementList()) {
                        contracts.add(TckjContractUrlResponse.Contract.builder()
                                .contractName(contractDto.getTitle())
                                .contractUrl(contractDto.getUrl())
                                .show(isDefaultSelect == 1 ? ContractShow.CHECK.getCode() : ContractShow.UNCHECK.getCode())
                                .forceRead(contractDto.getForcePopup() == 1 ? ContractForceRead.FORCE.getCode() : ContractForceRead.NOT_FORCE.getCode())
                                .build());
                    }
                }
            }
        }
        return TckjContractUrlResponse.builder()
                .contractList(Lists.newArrayList(contracts))
                .build();
    }
}
