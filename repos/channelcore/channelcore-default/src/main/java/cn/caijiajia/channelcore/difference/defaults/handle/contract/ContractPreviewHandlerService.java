package cn.caijiajia.channelcore.difference.defaults.handle.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractPreviewRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractPreviewResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.contract.ContractListReq;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.contract.ApiWebUserInfoResp;
import cn.caijiajia.channelcore.service.common.contract.IContractService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.contract.common.resp.ContractTemplateResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * @author by xyq
 * @Classname SceneAgreeHandlerService
 * @Description by 环节获取协议接口 【贷前+贷后】
 * @Date 20220413
 */
@RestFulHandler(name = "contractPreview", describe = "【接口】协议预览服务")
public class ContractPreviewHandlerService extends AbsRestFulHandlerService<ContractPreviewRequest, ContractPreviewResponse> {

    @Autowired
    private IContractService contractService;

    @Autowired
    private ILendBasicService lendBasicService;

    @Resource
    private IUserService userService;

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public void verifyParameter(ContractPreviewRequest request) throws BizException {

    }

    @Override
    public ContractPreviewResponse handle(ContractPreviewRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        ContractPreviewResponse contractPreviewResponse = new ContractPreviewResponse();
        LendOrder lendOrder = StringUtils.isNotBlank(request.getThirdOrderNo()) ? lendBasicService.queryBySerialAndChannel(request.getThirdOrderNo(), channel) : null;
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getCuid(), channel);
        ContractTemplateResp contractTemplateResp;
        boolean contractV2 = configsUtil.commonInGray(CommonGraySwitch.CONTRACT_REFORM_V2, ParameterThreadLocal.getRequestChannel(),
                Objects.nonNull(userInfo) ? userInfo.getUid() : null);
        if (BooleanUtils.isTrue(contractV2) && request.getContractId().startsWith("v2_")) {
            ContractListReq contractListReq = new ContractListReq();
            String ids = request.getContractId().substring(3);
            if(ids.contains("-")){
                contractListReq.setId(StringUtils.substringBeforeLast(ids,"-"));
                contractListReq.setContractType(StringUtils.substringAfterLast(ids,"-"));
            }else{
                contractListReq.setId(ids);
            }
            contractListReq.setUid(Objects.nonNull(userInfo) ? userInfo.getUid() : null);
            contractListReq.setUserId(request.getCuid());
            contractListReq.setOrderNo(Objects.nonNull(lendOrder) ? lendOrder.getOrderNo() : null);
            contractTemplateResp = contractService.getStaticContractContentV2(channel, contractListReq);
            contractPreviewResponse.setContractContent(contractTemplateResp.getContent());
        } else {
            contractTemplateResp = contractService.getStaticContractContent(channel, request.getContractId());
            Map<String, String> contractItem = Maps.newHashMap();
            if (Objects.nonNull(userInfo)) {
                ApiWebUserInfoResp userInfoResp = contractService.getContractUserInfo(channel, request.getCuid(),
                        Objects.nonNull(lendOrder) ? lendOrder.getOrderNo() : null);
                contractItem = contractService.convertContractUserInfo(userInfoResp);
            }
            String contractContent = contractService.convertTemplate(contractTemplateResp.getContent(), contractItem);
            contractPreviewResponse.setContractContent(contractContent);
        }

        contractPreviewResponse.setTitle(contractTemplateResp.getName());
        return contractPreviewResponse;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
