package cn.caijiajia.channelcore.difference.yqg.service.contract;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.contract.ContractForceRead;
import cn.caijiajia.channelcore.difference.yqg.constants.contract.ContractType;
import cn.caijiajia.channelcore.difference.yqg.entity.contract.YqgSceneAgreeResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 * <pre>
 * 洋钱罐查询可用银行
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgSceneAgreeConvertServiceImpl implements IConvertService {

    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String scene() {
        return YqgMethods.SCENE_AGREE.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        SceneAgreeRequest sceneAgreeRequest = (SceneAgreeRequest) requestBody;
        // 合同类型
        final Object contractType = JSONPath.read(req.toString(), "$.data.contract_type");
        BigDecimal amount = JSONPath.read(req.toString(), "$.data.amount", BigDecimal.class);
        if (amount != null) {
            // 元转分
            amount = amount.multiply(new BigDecimal(100));
            sceneAgreeRequest.setLendAmount(amount.intValue());
        }
        PreconditionUtil.checkArgument(contractType != null, () -> new ParamCheckException("contractType Illegal"));
        final ContractType contractTypeEnum = ContractType.valueFrom((Integer) contractType);
        sceneAgreeRequest.setScenes(contractTypeEnum.getSceneCodes());

        // 授信编号
        final Object creditNo = JSONPath.read(req.toString(), "$.data.credit_no");
        if (creditNo != null) {
            UserApply ua = userApplyWrapMapper.getUserApplyBySerial(creditNo.toString(), channel);
            if (ua != null) {
                sceneAgreeRequest.setUserId(ua.getCuid());
                sceneAgreeRequest.setUid(ua.getUid());
            }
        }
        return sceneAgreeRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        SceneAgreeResponse sceneAgreeResponse = (SceneAgreeResponse) responseBody;

        List<YqgSceneAgreeResponse.Contract> contracts = new ArrayList<>();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos = sceneAgreeResponse.getSceneAgreementDtos();
        if (CollectionUtils.isNotEmpty(sceneAgreementDtos)) {
            for (SceneAgreeResponse.SceneAgreementDto sceneAgreementDto : sceneAgreementDtos) {
                if (sceneAgreementDto.getSceneAgreement() != null
                        && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())) {
                    for (SceneAgreeResponse.ContractDto contractDto : sceneAgreementDto.getSceneAgreement().getAgreementList()) {
                        contracts.add(YqgSceneAgreeResponse.Contract.builder()
                                .name(contractDto.getTitle())
                                .url(contractDto.getUrl())
                                .forceRead(contractDto.getForcePopup() == 1 ? ContractForceRead.FORCE.getCode() : ContractForceRead.NOT_FORCE.getCode())
                                .forceReadTime(Optional.ofNullable(contractDto.getPopupTime()).map(Math::toIntExact).orElse(null))
                                .build());
                    }
                }
            }
        }
        return YqgSceneAgreeResponse.builder()
                .contractList(Lists.newArrayList(contracts))
                .build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
