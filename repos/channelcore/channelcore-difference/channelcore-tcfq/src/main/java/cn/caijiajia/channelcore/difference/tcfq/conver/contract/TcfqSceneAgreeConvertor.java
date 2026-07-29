package cn.caijiajia.channelcore.difference.tcfq.conver.contract;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.constants.contract.ContractType;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.contract.TcfqSceneAgreeRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.contract.TcfqSceneAgreeResponse;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.contract.TcfqSceneAgreeResponse.SceneAgreement;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


/**
 * <pre>
 * 协议列表查询参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "sceneAgree")
public class TcfqSceneAgreeConvertor extends TcfqGroovyHttpConvertor {

    private static final String CONTRACT_TYPE = "contractType";
    private static final Integer FORCE_POPUP = 1;

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TcfqSceneAgreeRequest tcfqSceneAgreeRequest = JSON.parseObject(requestBody, TcfqSceneAgreeRequest.class);
        ValidateUtil.validate(tcfqSceneAgreeRequest);
        // 映射协议类型
        ContractType contractType = ContractType.valueFrom(tcfqSceneAgreeRequest.getScene());
        PreconditionUtil.checkArgument(contractType != null, () -> new ParamConvertException("contractType Illegal"));
        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;
        UserInfo userInfo = userService.queryByCuidAndChannel(tcfqSceneAgreeRequest.getUserId(), SystemConstant.TCFQ_ROUTENAME);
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
            final String orderId = tcfqSceneAgreeRequest.getThirdOrderNo();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(orderId), () -> new ParamConvertException("orderId Illegal"));
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(orderId, SystemConstant.TCFQ_ROUTENAME);
            PreconditionUtil.checkArgument(lendOrder != null, () -> new ParamConvertException("orderId Illegal"));
            sceneAgreeRequest.setOrderNo(lendOrder.getOrderNo());
        }
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(CONTRACT_TYPE, contractType.name());
        return sceneAgreeRequest;

    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof SceneAgreeResponse, () -> new ParamConvertException("SceneAgreeResponse Illegal"));
        SceneAgreeResponse sceneAgreeResponse = (SceneAgreeResponse) obj;
        HttpReqContextLocal.creation();
        String contractType = null;
        if (HttpReqContextLocal.getArgs().containsKey(CONTRACT_TYPE)) {
            contractType = (String) HttpReqContextLocal.getArgs().get(CONTRACT_TYPE);
        }

        List<SceneAgreement> contracts = new ArrayList<>();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos = sceneAgreeResponse.getSceneAgreementDtos();
        if (CollectionUtils.isNotEmpty(sceneAgreementDtos)) {
            for (SceneAgreeResponse.SceneAgreementDto sceneAgreementDto : sceneAgreementDtos) {
                if (sceneAgreementDto.getSceneAgreement() != null
                        && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())) {
                    final Integer isDefaultSelect = sceneAgreementDto.getSceneAgreement().getIsDefaultSelect();
                    for (SceneAgreeResponse.ContractDto contractDto : sceneAgreementDto.getSceneAgreement().getAgreementList()) {
                        final Integer forcePopup = contractDto.getForcePopup();
                        // 只返回配置了强弹的协议
                        if (ContractType.LEND.name().equals(contractType) && !FORCE_POPUP.equals(forcePopup)) {
                            continue;
                        }
                        contracts.add(SceneAgreement.builder()
                                .title(contractDto.getTitle())
                                .contractUrl(contractDto.getUrl())
                                .defaultSelect(isDefaultSelect)
                                .forcePopup(forcePopup)
                                .popupTime(contractDto.getPopupTime())
                                .build());
                    }
                }
            }
        }
        return TcfqSceneAgreeResponse.tcfqSceneAgreeResponseBuilder()
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .sceneAgreements(contracts)
                .build();
    }
}
