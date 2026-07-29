package cn.caijiajia.channelcore.difference.defaults.handle.contract;

import cn.caijiajia.bankgateway.common.req.ListContractUrlReq;
import cn.caijiajia.bankgateway.common.resp.ListContractUrlResp;
import cn.caijiajia.bankgateway.common.resp.ListContractUrlResp.Contract;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.ContractConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author by LZB
 * @Classname ContractHandlerService
 * @Description 合同地址处理类
 * @Date 2020/7/27 10:32
 */
@RestFulHandler(name = "contractUrl", describe = "【接口】合同地址服务")
public class ContractUrlHandlerService extends AbsRestFulHandlerService<ContractUrlRequest, ContractUrlResponse> {

    private static final String CONTRACT_LIST_SUFFIX = "/contract/%s/list?r_c=%s&userId=%s&contractPage=%s";

    private static final String CONTRACT_LIST_SUFFIX_V2 = "/contract/%s/page?r_c=%s&userId=%s&contractPage=%s&&uid=%s";

    private static final String SIGN_LIST_SUFFIX = "/contract/%s/list?r_c=%s&orderNo=%s&contractPage=%s";

    private static final String CONTRACT_LIST_PREFIX = "https://c.sit.lattebank.com/apiweb";
    @Resource
    private AccountServiceImpl accountServiceImpl;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    
    @Override
    public void verifyParameter(ContractUrlRequest request) throws BizException {

    }

    @Override
    public ContractUrlResponse handle(ContractUrlRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);

        ContractConfig contractConfig = channelConfig.getContractConfig();
        CreditConfig creditConfig = channelConfig.getCreditConfig();

        String contractUrlListUrl = contractConfig.getContractUrl();

        if (StringUtils.isEmpty(contractUrlListUrl)) {
            contractUrlListUrl = CONTRACT_LIST_PREFIX;
        }
        //2021-5-24新增，兼容hello渠道
        Boolean isNewContractPro=creditConfig.isNewContract();
        boolean isNewContract=null != isNewContractPro && isNewContractPro;
        //2021-12-23新增，处理DDJR渠道, 借款环节返回 借款+绑卡 协议
        if("DDJR".equals(channel) && 2==request.getContractPage()){
            List<ContractUrlResponse> contractUrlResponseList=new ArrayList<>();
            // contractPage=2 借款
            contractUrlResponseList.add(this.getContractUrlResponse(contractUrlListUrl,channel,
                    isNewContract,2,request.getUserId(),request.getUid()));
            // contractPage=3 绑卡
            contractUrlResponseList.add(this.getContractUrlResponse(contractUrlListUrl,channel,
                    isNewContract,3,request.getUserId(),request.getUid()));
            HttpReqContextLocal.getArgs().put("contractUrlResponseList",contractUrlResponseList);
        }
        ContractUrlResponse contractUrlQueryResponse = null ;
        do {
            ////判断是否关闭借款协议展现轻资产
        	if (configsUtil.getChannelcoreOnoffMap().get("contractLendLightShowOff") != null
     				&& configsUtil.getChannelcoreOnoffMap().get("contractLendLightShowOff").equals("true")) 
        		break ;
        	//// 不等于借款的协议拦截
        	if ( StringUtils.isBlank(request.getUid()) || ContractTypeEnum.LEND != 
        			ContractTypeEnum.getContractType(String.valueOf(request.getContractPage()))) break ;
        	///////判断当前用户是否是轻资产
        	UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
            		.uid(request.getUid()).channel(channel).build());
        	if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name()
        			.equals(userTradBusType.getBusineType())) {
        		LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(request.getUserId()
        				, HttpReqContextLocal.getChannel());
        		if ( lendTrailLog == null ) break ;
        		ListContractUrlReq urlReq = new ListContractUrlReq();
        		urlReq.setUid(request.getUid());urlReq.setStage(lendTrailLog.getStage());
        		urlReq.setContractType("LOAN_PROTOCOL");urlReq.setBankEnum(userTradBusType.getLightAssetChannel());
        		ListContractUrlResp urlResp = bankGatewayProxyService.buildMultiContractUrl(urlReq);
        		List<Contract> contracts = (urlResp == null) ? new ArrayList<>() : urlResp.getContractList();
        		if (contracts.isEmpty()) break ;
        		Contract contract = contracts.get(0);
        		contractUrlQueryResponse = ContractUrlResponse.builder()
                        .result(RespChannelCoreCode.STATUS_S.getCode())
                        .title(contract.getContractName())
                        .contractUrl(contract.getUrl())
                        .contractPage(request.getContractPage())
                        .build();
        	}
		} while (false);

        if (contractUrlQueryResponse == null) {
            // 新增贷后签章协议页面
            if (4 == request.getContractPage()) {
                contractUrlQueryResponse = this.getSignUrlResponse(contractUrlListUrl, channel, isNewContract, request.getOrderNo(), request.getContractPage());
            } else {
                contractUrlQueryResponse = this.getContractUrlResponse(contractUrlListUrl, channel, isNewContract, request.getContractPage(), request.getUserId(),request.getUid());
            }
        }
        //将公共service响应放入threadLocal方便convert层取值
        HttpReqContextLocal.get().getArguments().put("serviceData", request.getContractPage());
        return contractUrlQueryResponse;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }


    private ContractUrlResponse getContractUrlResponse(String contractUrlListUrl,String channel,
                                                       boolean isNewContract,Integer contractPage,
                                                       String userId,String uid){
        String title = "相关协议";
        String url;
        boolean contractV2 = configsUtil.commonInGray(CommonGraySwitch.CONTRACT_REFORM_V2, ParameterThreadLocal.getRequestChannel(), uid);

        if(BooleanUtils.isTrue(contractV2)){
            url = contractUrlListUrl + String.format(CONTRACT_LIST_SUFFIX_V2, channel, isNewContract?"api":channel, userId,
                    contractPage,uid);
        }else{
            url = contractUrlListUrl + String.format(CONTRACT_LIST_SUFFIX, channel, isNewContract?"api":channel, userId,
                    contractPage);
        }

        return ContractUrlResponse.builder()
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .title(title)
                .contractUrl(url)
                .contractPage(contractPage)
                .build();
    }

    /**
     * 贷后相关协议
     *
     * @param contractUrlListUrl
     * @param channel
     * @param isNewContract
     * @param orderNo
     * @param contractPage
     * @return
     */
    private ContractUrlResponse getSignUrlResponse(String contractUrlListUrl, String channel, boolean isNewContract, String orderNo, Integer contractPage) {
        String title = "贷后相关协议";
        String url = contractUrlListUrl + String.format(SIGN_LIST_SUFFIX, channel, isNewContract ? "api" : channel, orderNo, contractPage);
        return ContractUrlResponse.builder()
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .title(title)
                .contractUrl(url)
                .contractPage(contractPage)
                .build();
    }
}
