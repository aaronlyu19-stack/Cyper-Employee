package cn.caijiajia.fundcore.service.focusloan;

import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditQueryReq;
import cn.caijiajia.bankgateway.common.resp.focusloan.CreditResp;
import cn.caijiajia.contract.common.resp.ContractSnapshotResponse;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.riskbizcore.RiskLoanAuditResp;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.creditportrait.CommonCreditPortraitService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.riskbizcore.RiskBizCoreSystemService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import org.apache.commons.lang3.BooleanUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum.FOCUS_LOAN_XD_MISS_CONTRACT;

/**
 * 小贷处理抽象类
 *
 * @author 黄士民
 * @date 2024/8/29 16:59
 */
@Component
@Slf4j
public abstract class AbstractFocusLoanService {


    @Autowired
    protected CreditPortraitService creditPortraitService;

    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    protected CreditInfoService creditInfoService;

    @Autowired
    protected BfFlowService bfFlowService;

    @Autowired
    protected StandardGrayChecker standardGrayChecker;

    @Autowired
    protected RiskBizCoreSystemService riskBizCoreSystemService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    protected SequenceUtil sequenceUtil;
    @Autowired
    protected TransLogService transLogService;

    @Autowired
    private ContractSystemService contractSystemService;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    /**
     * 授信场景
     *
     * @return 授信场景
     */
    public abstract CreditScene getCreditScene();

    /**
     * 异步处理授信
     *
     * @param creditForm 请求参数
     * @return 授信结果
     */
    public abstract CreditResp handlerCredit(CreditForm creditForm);

    /**
     * 同步处理授信
     *
     * @param creditForm 请求参数
     * @return 授信结果
     */
    public abstract CreditResp handlerSynCredit(CreditForm creditForm);

    /**
     * 查询提审结构
     *
     * @param creditQueryReq 请求参数
     * @return 授信结果
     */
    public abstract CreditResp queryCredit(CreditQueryReq creditQueryReq);

    /**
     * 查询提审记录表，返回记录信息
     *
     * @param bizSerial 流水号
     * @return 提神信息
     */
    protected CreditPortraitWithBLOBs queryCreditPortrait(String bizSerial) {
        return creditPortraitService.queryCreditPortraitByBizSerial(bizSerial);
    }

    /**
     * 查询提审记录表，返回记录信息
     *
     * @param uid 用户uid
     * @return 提审信息
     */
    protected CreditPortraitWithBLOBs queryCreditPortraitWithBlobsByUid(String uid) {
        return creditPortraitService.queryCreditPortraitWithBlobsByUid(uid);
    }

    /**
     * 创建提审记录
     *
     * @param lendTransBo
     */
    protected void createCreditPortrait(LendTransBo lendTransBo, String xdUid) {
        JSONObject json = new JSONObject();
        json.put("creditScene", lendTransBo.getDataJson().get("creditScene"));
        //  rsv1 = bizSerial  rsv2 = 小贷uid applyNo = 申请流水号
        creditPortraitService.saveCreditPortrait(lendTransBo, xdUid, json);
    }



    /**
     * 创建授信业务流
     *
     * @param lendTransBo 业务流上下文
     */
    protected void createBizFlow(LendTransBo lendTransBo, Map<String, Object> facts) {
        Map<String, String> creditBizKeyMap = configs.getUniteRiskControlBsKey();
        String bsKey = creditBizKeyMap.get(lendTransBo.getBank());

        // 创建并异步执行业务流
        bizFlowFactory.runBizFlow(lendTransBo.getBank(), bsKey, lendTransBo.getLendForm().getBizSerial(), facts, lendTransBo);
    }

    /**
     * 填充业务流输入项
     *
     * @param creditForm
     * @param needCreditApply
     * @return
     */
    protected Map<String, Object> buildFacts(CreditForm creditForm, boolean needCreditApply) {
        Map<String, Object> facts = new HashMap<>(2);
        // 如果提审数据为空，需要走授信流程
        facts.put(DecisionInputConstant.NEED_CREDIT_APPLY, needCreditApply ?
                YesNoEnum.YES.name() : YesNoEnum.NO.name());

        // 借款流程中判断是否需要上传征信协议，需要授信就无需上传协议，需要授信FBP借款就需要上传，保持协议有效性
        facts.put(DecisionInputConstant.FILE_TRANSFER_TO_DO, needCreditApply ?
                YesNoEnum.NO.name() : YesNoEnum.YES.name());

        // 授信场景，贷前、贷中(需要走FBP放款)
        facts.put("creditScene", creditForm.getCreditScene());


        return facts;
    }

    /**
     * 构建业务流上下文
     *
     * @param creditForm
     * @return
     */
    protected LendTransBo buildlendTransBo(CreditForm creditForm) {
        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = buildLendForm(creditForm);
        lendTransBo.setBank(lendForm.getBank());
        lendTransBo.setLendForm(lendForm);
        JSONObject dataJson = new JSONObject();
        dataJson.put("creditScene", creditForm.getCreditScene());
        lendTransBo.setDataJson(dataJson);
        lendTransBo.setLendProcess(new LendProcessParam());
        return lendTransBo;
    }

    /**
     * 构造放款请求参数
     *
     * @param creditForm
     * @return
     */
    private LendForm buildLendForm(CreditForm creditForm) {
        LendForm lendForm = new LendForm();
        lendForm.setBank(creditForm.getChannel());
        lendForm.setUid(creditForm.getUid());
        lendForm.setBizSerial(creditForm.getBizSerial());
        return lendForm;
    }


    /**
     * 构建处理中的返回
     *
     * @return
     */
    protected CreditResp buildProcessResp() {
        CreditResp creditResp = new CreditResp();
        creditResp.setCreditStatus(CreditPortraitStatusEnum.UNKNOWN.name());
        creditResp.setMessage("审核处理中");
        return creditResp;
    }

    /**
     * 构建失败的返回
     *
     * @return
     */
    protected CreditResp buildFailedResp(String message) {
        CreditResp creditResp = new CreditResp();
        creditResp.setCreditStatus(CreditPortraitStatusEnum.FAIL.name());
        creditResp.setMessage(message);
        return creditResp;
    }

    /**
     * 处理返回数据
     * 提审记录不存在，返回未授信
     * 记录存在，直接返回数据
     */
    protected CreditResp buildResultResp(CreditPortraitWithBLOBs creditPortrait) {
        CreditResp creditResp = new CreditResp();
        if (creditPortrait == null) {
            creditResp.setCreditStatus(CreditPortraitStatusEnum.UNCREATED.name());
            creditResp.setMessage("提审记录不存在");
        } else {

            String creditStatus = CreditPortraitStatusEnum.UNKNOWN.name();
            if (StringUtils.isNotBlank(creditPortrait.getRsv2())) {
                creditStatus = CreditPortraitStatusEnum.SUCCESS.name();
                // 小贷客户编号
                creditResp.setFundCreditNo(creditPortrait.getRsv2());
            }
            creditResp.setCreditStatus(creditStatus);
            creditResp.setMessage(creditPortrait.getMessage());
        }


        return creditResp;
    }

    /**
     * 处理返回数据
     * 提审记录不存在，返回未授信
     * 记录存在，直接返回数据
     */
    protected CreditResp buildSuccessResp(String focusLoanXdUid) {
        CreditResp creditResp = new CreditResp();
        creditResp.setCreditStatus(CreditPortraitStatusEnum.SUCCESS.name());
        creditResp.setFundCreditNo(focusLoanXdUid);
        return creditResp;
    }


    /**
     * 获取本次提交订单的信息，从riskbizcore获取/riskbizocre/loan/query
     * 请求字段：订单号
     *
     * @param orderNo
     * @return
     */
    public RiskLoanAuditResp queryLoanAuditBo(String orderNo) {
        return riskBizCoreSystemService.getLoanAuditResult(orderNo);
    }

    /**
     * 根据bank + assetId，查询是否有授信记录
     *
     * @param lendTransBo
     * @return
     */
    public CreditInfo queryCreditInfo(LendTransBo lendTransBo, String bizType) {
        // 查询对应的assetId
        String shareGroup = standardGrayChecker.queryShareGroup(lendTransBo.getBank(), bizType);
        lendTransBo.setShareGroup(shareGroup);


        return creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .bank(lendTransBo.getBank())
                .assetId(lendTransBo.getAssetId())
                .uid(lendTransBo.getUid())
                .shareGroup(lendTransBo.getShareGroup())
                .build());
    }

    /**
     * 1.需要先判断这个用户的人行协议和资信协议是否存在，会存在新老版本的四分协议。四个场景匹配都不存在，则直接返回失败。调额不判断协议
     * <p>
     * 2.优先取本地授信数据，再取人行审批记录，最后才调用小贷走授信申请获取小贷uid
     *
     * @param creditForm
     * @return
     */
    public CreditResp queryFocusLoanXdUid(CreditForm creditForm, CreditInfo creditInfo) {

        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(creditForm.getChannel());
        List<String> templateCodes = Splitter.on(",").splitToList(bankInfoConfig.getNeedUploadCreditContractList());

        String[] split = bankInfoConfig.getXdrhzxContractList().split("#");
        List<String> rhContractCodes = Splitter.on(",").splitToList(split[0]);
        List<String> zxContractCodes = Splitter.on(",").splitToList(split[1]);

        // 1.根据协议模版获取协议地址
        List<ContractSnapshotResponse> contractSnapshotResponses = contractSystemService.queryNeedUploadContractInfo(creditForm.getUid(), creditForm.getBizSerial(),
                templateCodes, rhContractCodes, zxContractCodes);

        // 这便是协议校验临时逻辑
        String resultValue = covertTempCheckResult(contractSnapshotResponses, rhContractCodes, zxContractCodes);
        String[] result = resultValue.split("#");

        if (BooleanUtils.isFalse(Boolean.parseBoolean(result[0]))) {
            return CreditResp.builder()
                    .creditStatus(result[1])
                    .message(result[2])
                    .build();
        }

        if (creditInfo != null) {
            return CreditResp.builder()
                    .creditStatus(CreditPortraitStatusEnum.SUCCESS.name())
                    .fundCreditNo(creditInfo.getCreditNo())
                    .build();
        }

        CreditPortraitWithBLOBs creditPortrait = queryCreditPortraitWithBlobsByUid(creditForm.getUid());
        if (creditPortrait != null && StringUtils.isNotBlank(creditPortrait.getRsv2())) {
            return CreditResp.builder()
                    .creditStatus(CreditPortraitStatusEnum.SUCCESS.name())
                    .fundCreditNo(creditPortrait.getRsv2())
                    .message(creditPortrait.getMessage())
                    .build();
        }

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(creditForm.getUid());
        // 通过网关进行授信申请
        CreditPortraitResult creditPortraitResult = fundGatewayAdaptor.sendMsg(creditForm.getChannel(), TransCodeEnum.CUSTOMER_INFO_MAINTAIN,
                JSONObject.toJSONString(userInfo), CreditPortraitResult.class);
        if (creditPortraitResult != null) {
            return CreditResp.builder()
                    .creditStatus(creditPortraitResult.getStatus().name())
                    .fundCreditNo(creditPortraitResult.getOpenId())
                    .message(creditPortraitResult.getRetMsg())
                    .build();
        }

        return CreditResp.builder()
                .creditStatus(CreditPortraitStatusEnum.FAIL.name())
                .message("获取小贷uid异常")
                .build();

    }

    /**
     * 资金临时校验协议开关配置，后续按需上传协议功能上线后，可删除
     *
     * @param contractSnapshotResponses
     * @param rhContractCodes
     * @param zxContractCodes
     * @return
     */
    private String covertTempCheckResult(List<ContractSnapshotResponse> contractSnapshotResponses,
                                         List<String> rhContractCodes, List<String> zxContractCodes) {
        Map<String, String> focusloanxdGrayTempConf = configs.getFocusloanxdGrayTempConf();

        StringBuilder resultStr = new StringBuilder();
        resultStr.append(contractSnapshotResponses.stream().anyMatch(resp -> rhContractCodes.contains(resp.getTemplateCode())) ? "1" : "0");
        resultStr.append(contractSnapshotResponses.stream().anyMatch(resp -> zxContractCodes.contains(resp.getTemplateCode())) ? "1" : "0");
        return focusloanxdGrayTempConf.get(resultStr.toString());
    }
}
