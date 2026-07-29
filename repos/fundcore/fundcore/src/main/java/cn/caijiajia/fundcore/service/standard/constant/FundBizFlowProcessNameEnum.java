package cn.caijiajia.fundcore.service.standard.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created by huangshimin on 2023-04-12.
 */
@Getter
@AllArgsConstructor
public enum  FundBizFlowProcessNameEnum {

    // 长城授信标准流程
    FundStandardCreditEntranceProcess("fundStandardCreditEntranceProcess", "授信入口"),
    FundStandardCreditStrategyHandlerProcess("fundStandardCreditStrategyHandlerProcess", "sparkling策略值处理"),
    FundStandardCreditBeforeCheckProcess("fundStandardCreditBeforeCheckProcess", "授信检查项处理"),
    FundStandardCreditFetchDataProcess("fundStandardCreditFetchDataProcess", "授信取数"),
    LendAndCreditLimitRateProcess("lendAndCreditLimitRateProcess", "授信限流"),
    FundDarkPeriodProcess("fundDarkPeriodProcess", "黑暗期检查"),
    FundStandardOutCreditApplyProcess("fundStandardOutCreditApplyProcess", "授信申请"),
    FundStandardOutCreditApplyQueryProcess("fundStandardOutCreditApplyQueryProcess", "授信查询"),
    FundStandardCreditFailureProcess("fundStandardCreditFailureProcess", "授信失败"),
    FundStandardCreditSuccessProcess("fundStandardCreditSuccessProcess", "授信成功"),
    FundStandardCreditDoneProcess("fundStandardCreditDoneProcess", "授信完成"),
    FundStandardSyncUploadProcess("fundStandardSyncUploadProcess", "异步上传资料"),


    // 长城放款标准流程
    FundStandardLendEntranceProcess("fundStandardLendEntranceProcess", "放款入口"),
    //fundStandardCreditStrategyHandlerProcess("fundStandardCreditStrategyHandlerProcess", "sparkling策略值处理"),
    FundStandardLendFetchDataProcess("fundStandardLendFetchDataProcess", "放款取数"),
    FundStandardOutSyncLendContractNoProcess("fundStandardOutSyncLendContractNoProcess", "放款前同步协议号"),
    FundStandardLendBeforeCheckProcess("fundStandardLendBeforeCheckProcess", "放款前个性化公共节点"),
    FundStandardSupplementEntranceProcess("fundStandardSupplementEntranceProcess", "是否需要补件"),
    //lendAndCreditLimitRateProcess("lendAndCreditLimitRateProcess", "放款限流"),
    FundStandardOutLendApplyProcess("fundStandardOutLendApplyProcess", "放款申请"),
    FundStandardOutLendQueryProcess("fundStandardOutLendQueryProcess", "放款查询"),
    FundStandardLendSuccessProcess("fundStandardLendSuccessProcess", "放款成功"),
    FundStandardLendFailureProcess("fundStandardLendFailureProcess", "放款失败"),
    FundStandardSendRepayPlanToFund("fundStandardSendRepayPlanToFund", "还呗异步上送资方还款计划"),
    FundStandardOutPullFundRepayPlanToHB("fundStandardOutPullFundRepayPlanToHB", "同步拉取资方还款计划"),
    FundStandardUpdateStagePlanProcess("fundStandardUpdateStagePlanProcess", "更新分期计划表"),
    RepayPlanPushMqProcess("repayPlanPushMqProcess", "推送放款成功消息"),
    //fundStandardSyncUploadProcess("fundStandardSyncUploadProcess", "放款完成后异步上传资料"),


    // 长城扣款/入账标准流程
    FundStandardRepayEntranceProcess("fundStandardRepayEntranceProcess","还款入口"),
    FundStandardRepayStrategyHandlerProcess("fundStandardRepayStrategyHandlerProcess","还款策略处理"),
    FundStandardRepayCheckProcess("fundStandardRepayCheckProcess","还款前置校验"),
    FundStandardOutSyncRepayContractNoProcess("fundStandardOutSyncRepayContractNoProcess","还款同步资方协议号"),
    FundStandardChangeRepayCardInfoProcess("fundStandardChangeRepayCardInfoProcess","变更还款卡"),
    FundStandardRepayObtainDataProcess("fundStandardRepayObtainDataProcess","还款取数"),
    FundStandardRepayStrideDayProcess("fundStandardRepayStrideDayProcess","跨天还款校验"),
    FundStandardLimitRateProcess("fundStandardLimitRateProcess","还款限流"),
    FundStandardRepayApplyNoGenerateProcess("fundStandardRepayApplyNoGenerateProcess","还款流水号生成"),
    FundStandardOutRepayTrialProcess("fundStandardOutRepayTrialProcess","还款试算"),
    FundStandardOutRepayApplyProcess("fundStandardOutRepayApplyProcess","还款申请"),
    FundStandardOutRepayQueryProcess("fundStandardOutRepayQueryProcess","还款查询"),
    FfundStandardOutRepayConfirmProcess("fundStandardOutRepayConfirmProcess","还款确认"),
    FundStandardRepayFailProcess("fundStandardRepayFailProcess","还款失败"),
    FundStandardRepaySuccessProcess("fundStandardRepaySuccessProcess","还款成功"),
    FundStandardPreviousStageRepayCheckProcess("fundStandardPreviousStageRepayCheckProcess","还款检查"),



    // 文件传输
    FundStandardContractEntranceProcess("fundStandardContractEntranceProcess", "文件传输入口类"),
    ContractEsignGenerateProcess("contractEsignGenerateProcess", "协议生成申请"),
    ContractEsignGenerateQueryProcess("contractEsignGenerateQueryProcess", "协议生成结果查询"),
    FundStandardSendCustomerInfoProcess("fundStandardSendCustomerInfoProcess", "发送客户信息"),
    FundStandardFileTransferProcess("fundStandardFileTransferProcess", "sftp文件上传"),
    FundStandardHttpFileTransferProcess("fundStandardHttpFileTransferProcess", "Http文件传输"),
    FundStandardFileUrlProcess("fundStandardFileUrlProcess", "上传文件url生成"),
    FileTransferNotifyProcess("fileTransferNotifyProcess", "协议通知资方"),



    // 浦发个性化流程
    FundStandardOutSpdCreditAccessProcess("fundStandardOutSpdCreditAccessProcess","浦发银行准入校验"),
    FundStandardSpdBuildResultProcess("fundStandardSpdBuildResultProcess","浦发银行校验结果封装"),
    FundStandardOutSpdSendCustomerInfoProcess("fundStandardOutSpdSendCustomerInfoProcess","浦发银行上传客户信息"),
    FundStandardOutSpdCustInfoVerifyProcess("fundStandardOutSpdCustInfoVerifyProcess","浦发银行网贷信息查询"),
    FundStandardOutSpdSendCustInfoImageProcess("fundStandardOutSpdSendCustInfoImageProcess","浦发银行上传客户信息影像"),
    FundStandardOutSpdSupplyCustInfoProcess("fundStandardOutSpdSupplyCustInfoProcess","浦发银行客户信息补录"),
    FundStandardOutSpdAddCustInfoProcess("fundStandardOutSpdAddCustInfoProcess","浦发银行客户基本信息新增"),
    FundStandardOutSpdCreditContractApplyProcess("fundStandardOutSpdCreditContractApplyProcess","浦发银行网贷合同生成"),
    FundStandardOutSpdCreditContractSignProcess("fundStandardOutSpdCreditContractSignProcess","浦发银行网贷合同签订"),
    FundStandardOutSpdCreditLimitQueryProcess("fundStandardOutSpdCreditLimitQueryProcess","浦发银行授信额度信息查询"),
    FundStandardOutSpdLimitActiveProcess("fundStandardOutSpdLimitActiveProcess","浦发银行额度激活"),
    FundStandardOutSpdWarrantApplyContractProcess("fundStandardOutSpdWarrantApplyContractProcess","浦发银行进出口担保合同申请"),
    FundStandardOutSpdCustFaceImageProcess("fundStandardOutSpdCustFaceImageProcess","浦发银行活体信息提交"),
    FundStandardOutSpdPreLendQueryProcess("fundStandardOutSpdPreLendQueryProcess","浦发银行放款支用查询"),
    FundStandardOutSpdPreLendApplyProcess("fundStandardOutSpdPreLendApplyProcess","浦发银行放款支用申请"),
    FundStandardOutSpdContractInfoQueryProcess("fundStandardOutSpdContractInfoQueryProcess","浦发银行合同信息查询"),
    FundStandardOutSpdLendContractSignProcess("fundStandardOutSpdLendContractSignProcess","浦发银行借款合同合成签名"),
    FundStandardOutSpdContractSignResultQueryProcess("fundStandardOutSpdContractSignResultQueryProcess","浦发银行借款合同签名结果查询"),
    FundStandardOutSpdLendCancelApplyProcess("fundStandardOutSpdLendCancelApplyProcess","浦发银行网贷审批作废"),
    //FundStandardSpdBuildResultProcess("fundStandardSpdBuildResultProcess","浦发银行校验结果封装"),
    FundStandardOutSpdLendFailReturnApplyProcess("fundStandardOutSpdLendFailReturnApplyProcess","浦发银行放款失败回退申请"),
    FundStandardOutSpdLendContractDoSyncProcess("fundStandardOutSpdLendContractDoSyncProcess","浦发银行放款成功拉取借款协议"),
    FundStandardOutSpdLendResultNotifyProcess("fundStandardOutSpdLendResultNotifyProcess","浦发银行通知融担公司放款结果"),



    // 新网个性化流程
    XwbankUserRegisterCheckProcess("xwbankUserRegisterCheckProcess","新网银行用户是否注册检查"),
    XwbankOutOcrUploadProcess("xwbankOutOcrUploadProcess","新网银行OCR文件上传"),
    XwbankOutUserRegisterProcess("xwbankOutUserRegisterProcess","新网银行用户注册"),
    XwbankOutUserRegisterQueryProcess("xwbankOutUserRegisterQueryProcess","新网银行用户注册查询"),

    // 中融个性化流程
    FundStandardZrtrustCreditContractApplyProcess("fundStandardZrtrustCreditContractApplyProcess","中融授信合同与授权书请求"),
    FundStandardZrtrustCreditContractQueryProcess("fundStandardZrtrustCreditContractQueryProcess","中融授信合同与授权书查询"),
    FundStandardZrtrustLendRiskApplyProcess("fundStandardZrtrustLendRiskApplyProcess","用信风控请求"),
    FundStandardZrtrustLendRiskQueryProcess("fundStandardZrtrustLendRiskQueryProcess","用信风控查询"),


    // 日照个性化流程
    FundStandardOutzRizhaoBankCreditAccessProcess("fundStandardOutzRizhaoBankCreditAccessProcess","日照银行个性化节点"),


    // 苏宁银行个性化流程
    FundStandardOutSnContractQueryProcess("fundStandardOutSnContractQueryProcess","牵头行协议查询"),
    FundStandardOutSnLendApproveApplyProcess("fundStandardOutSnLendApproveApplyProcess","放款审批申请"),
    FundStandardOutSnLendApproveQueryProcess("fundStandardOutSnLendApproveQueryProcess","放款审批查询"),


    // 蓝海个性化流程
    FundStandardOutLanhaiCreditInfoProcess("fundStandardOutLanhaiCreditInfoProcess","蓝海银行-调用资方授信查证接口"),



    // 极融个性化流程
    JrfundLendBeforeCheckProcess("jrfundLendBeforeCheckProcess","极融-放款前个性化校验"),



    // 爱建个性化流程
    FundStandardOutAjtrustContractApplyProcess("fundStandardOutAjtrustContractApplyProcess","爱建信托合同申请"),
    FundStandardOutAjtrustContractQueryProcess("fundStandardOutAjtrustContractQueryProcess","爱建信托合同查询"),
    FundStandardOutAjTrustContractUploadProcess("fundStandardOutAjTrustContractUploadProcess","爱建信托合同特殊处理"),

    ;

    private String beanName;

    private String desc;


    public static FundBizFlowProcessNameEnum fundBizFlowProcessNameEnum(String beanName) {
        for (FundBizFlowProcessNameEnum fundBizFlowProcessNameEnum : FundBizFlowProcessNameEnum.values()) {
            if (fundBizFlowProcessNameEnum.getBeanName().equals(beanName)) {
                return fundBizFlowProcessNameEnum;
            }
        }
        return null;
    }


}
