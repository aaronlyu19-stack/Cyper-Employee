//package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.sdictktrust
//
//import cn.caijiajia.awsservice.S3Service
//import cn.caijiajia.bankgateway.common.form.LendForm
//import cn.caijiajia.fundcore.bo.common.EsignMsg
//import cn.caijiajia.fundcore.bo.common.LprQueryResult
//import cn.caijiajia.fundcore.bo.config.EsignConfig
//import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo
//import cn.caijiajia.fundcore.domain.StageOrder
//import cn.caijiajia.fundcore.domain.StagePlan
//import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp
//import cn.caijiajia.fundcore.service.fundcore.FundCoreService
//import cn.caijiajia.fundcore.service.fundcore.common.StageService
//import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService
//import cn.caijiajia.fundcore.service.fundcore.lpr.impl.sdictktrust.SdictktrustLprInfoResolveService
//import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService
//import cn.caijiajia.loanutil.enums.BankEnum
//import com.alibaba.fastjson.JSONObject
//import spock.lang.Specification
//
//import java.text.DecimalFormat
//
//import static cn.caijiajia.fundcore.constant.ContractConstant.*
//
//class SdictktrustDkhtContractEsignServiceTest extends Specification {
//
//    private SdictktrustDkhtContractEsignService sdictktrustDkhtContractEsignService = new SdictktrustDkhtContractEsignService()
//
//    private void initMock() {
//        sdictktrustDkhtContractEsignService.quotaHandleService = Mock(IQuotaHandleService)
//        sdictktrustDkhtContractEsignService.obtainUserInfoService = Mock(ObtainUserInfoService)
//        sdictktrustDkhtContractEsignService.fundCoreService = Mock(FundCoreService)
//        sdictktrustDkhtContractEsignService.stageService = Mock(StageService)
//        sdictktrustDkhtContractEsignService.sdictktrustLprInfoResolveService = Mock(SdictktrustLprInfoResolveService)
//        sdictktrustDkhtContractEsignService.s3Service = Mock(S3Service)
//
//    }
//
//    def "生成贷款合同信息"() {
//        LendForm lendForm = new LendForm()
//        lendForm.with {
//            annualFeeRate = new BigDecimal("35.99")
//            totalStage = 0
//            bizType = "ENJOY_PAY"
//            uid = "1"
//        }
//        LendTransBo lendTransBo = new LendTransBo()
//        lendTransBo.setLendForm(lendForm)
//
//        EsignConfig.BankEsignInfo bankEsignInfo = new EsignConfig.BankEsignInfo()
//        bankEsignInfo.with {
//            templateCode = "00000"
//        }
//        DecimalFormat df = new DecimalFormat("00.00");
//        given:
//            initMock()
//            UserApplyInfoResp userInfo = new UserApplyInfoResp()
//            userInfo.with {
//                name = "test"
//            }
//            sdictktrustDkhtContractEsignService.obtainUserInfoService.getUserInfo("1") >> userInfo
//            StageOrder stageOrder = new StageOrder()
//            stageOrder.with {
//                assetId = "SDICTKTRUST_1"
//            }
//            sdictktrustDkhtContractEsignService.stageService.queryStageOrderByStageOrderNo(_) >> stageOrder
//            sdictktrustDkhtContractEsignService.s3Service.doesObjectExist(_,_) >> true
//            JSONObject dataJson = new JSONObject()
//            JSONObject cardJson = new JSONObject()
//            cardJson.put("bankName", BankEnum.SDICTKTRUST.name())
//            dataJson.put("card",cardJson)
//
//            sdictktrustDkhtContractEsignService.quotaHandleService.obtainData(_) >> dataJson
//            LprQueryResult lprResult = new LprQueryResult()
//            lprResult.with {
//                publishDate = "2020-07-08"
//                baseRate = "0.0415"
//            }
//            sdictktrustDkhtContractEsignService.sdictktrustLprInfoResolveService.getLprInfo() >> lprResult
//            List<StagePlan> stagePlanList = new ArrayList<>()
//            StagePlan stagePlan = new StagePlan()
//            stagePlan.with {
//                repayDate = new Date()
//            }
//            stagePlanList.add(stagePlan)
//            sdictktrustDkhtContractEsignService.stageService.queryStagePlansByStageOrderNo(_) >> stagePlanList
//
//        when:
//            EsignMsg esignMsg = sdictktrustDkhtContractEsignService.encapsulateMsg(bankEsignInfo,lendTransBo)
//        then: "验证结果"
//            esignMsg.getParam().get(PUBLISH_DATE) == "2020年7月8日"
//            esignMsg.getParam().get(FEE_RATE) == "35.99"
//            esignMsg.getParam().get(QUOTATION_RATE) == "4.15"
//            esignMsg.getParam().get(INTEREST_RATE) == "31.84"
//
//
//    }
//}
