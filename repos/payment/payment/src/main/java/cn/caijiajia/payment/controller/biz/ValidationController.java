/**
 *
 */
package cn.caijiajia.payment.controller.biz;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizLogMonitorConstant;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.*;
import cn.caijiajia.payment.common.resp.*;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationLogForm;
import cn.caijiajia.payment.form.SuperNetCardBinRequestForm;
import cn.caijiajia.payment.service.common.card.BindCardFacadeService;
import cn.caijiajia.payment.service.common.oss.RefreshSignContractInfoService;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.service.validation.ValidationService;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * @author gogogo
 */
@RestController
@Slf4j
@Api(value = "签约|验卡业务")
public class ValidationController {

    @Autowired
    private ValidationService validationService;

    @Autowired
    private BindCardFacadeService bindCardFacadeService;

    @Autowired
    private ISignContractService signContractService;
    @Autowired
    private PaymentPayConfigFunctions paymentPayConfigFunctions;

    @Autowired
    private RefreshSignContractInfoService refreshSignContractInfoService;


    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/cardValidation", method = RequestMethod.POST)
    public void cardValidation(@Valid @RequestBody CardValidationRequestForm form) {
        validationService.validate(form);
    }

    /**
     * 验卡接口,不抛出异常.
     *
     * @param req
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/cardValidationNotException", method = RequestMethod.POST)
    public ValidationResultResp cardValidationNotException(@Valid @RequestBody ValidationReq req) {

         return validationService.validateNotExceptionV2(req);
    }

    /**
     * 查询是否需要进行协议验卡
     * cardengine 会调此接口询问是否需要进行签约，需要过滤调资方共享协议号过来情况
     *
     * @param needValidationCardReqs
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/queryIsValidationCard/{uid}", method = RequestMethod.POST)
    public List<NeedValidationCardResp> needContractValidCard(@PathVariable("uid") String uid,
                                                              @Valid @RequestBody List<NeedValidationCardReq> needValidationCardReqs) {
        ParameterThreadLocal.setUid(uid);
        return validationService.checkNeedContractValidCard(uid, needValidationCardReqs);
    }

    /**
     * 预绑卡接口v2
     *
     * @param preValidationReq
     * @return
     * @throws Exception
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/v2/preValidationCard", method = RequestMethod.POST)
    public ContractValidationResp preValidationCardV2(@Valid @RequestBody PreValidationCardReq preValidationReq) {
        if(StringUtils.isNotBlank(preValidationReq.getUid())){
            ParameterThreadLocal.setUid(preValidationReq.getUid());
        }
        return validationService.preValidationCardV2(preValidationReq);
    }

    /**
     * 确认绑卡接口
     *
     * @param doValidationReq
     * @return
     * @throws Exception
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/doValidationCard", method = RequestMethod.POST)
    public ContractValidationResp doValidationCard(@Valid @RequestBody DoValidationCardReq doValidationReq) {
        if(StringUtils.isNotBlank(doValidationReq.getUid())){
            ParameterThreadLocal.setUid(doValidationReq.getUid());
        }
        return validationService.doValidationCard(doValidationReq);
    }

    /**
     *  更新绑卡信息
     * @param refreshValidationReq 请求对象
     * @return 响应
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/refreshValidationTrans", method = RequestMethod.POST)
    public RefreshValidationResp refreshValidationTrans(@Valid @RequestBody RefreshValidationReq refreshValidationReq) {
        ParameterThreadLocal.setUid(refreshValidationReq.getUid());
        return validationService.refreshValidationTrans(refreshValidationReq);
    }


    /**
     * 超级网银卡bin验证 看是否支持
     *
     * @param form
     */
    @RequestMapping(value = "/superNetCardBinValidation", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    public void superNetCardBinValidation(@Valid @RequestBody SuperNetCardBinRequestForm form) {
        validationService.validateSuperNetCardBin(form.getCardNo(), CardTypeEnum.CREDIT);
    }

    /**
     * 获得银行预留手机号
     *
     * @param validationLogForm
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/getReservedMobile", method = RequestMethod.POST)
    public Object getReservedMobile(@Valid @RequestBody ValidationLogForm validationLogForm) {
        return validationService.getMobile(validationLogForm);
    }

    /**
     * 查询用户签约记录
     * @param queryChannelContractStatusReq
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/querySignContractInfo", method = RequestMethod.POST)
    public ChannelContractInfoResp querySignContractInfo(@RequestBody QueryChannelContractStatusReq queryChannelContractStatusReq) {
        Args.notBlank(queryChannelContractStatusReq.getUid(), "uid");

        QuerySignContractInfoInput querySignContractInfoInput = QuerySignContractInfoInput.builder()
                .uid(queryChannelContractStatusReq.getUid())
                .cardId(queryChannelContractStatusReq.getCardId())
                .cardNo(queryChannelContractStatusReq.getCardNo())
                .transResultStatusEnum(TransResultStatus.SUCCESS)
                .build();
        List<SignContractInfoOutput> signContractInfoOutputList = signContractService.list(querySignContractInfoInput);
        ChannelContractInfoResp channelContractInfoResp = new ChannelContractInfoResp();
        if (CollectionUtils.isEmpty(signContractInfoOutputList)) {
            return channelContractInfoResp;
        }
        channelContractInfoResp.setUid(signContractInfoOutputList.get(0).getUid());
        List<ChannelContractInfoResp.ContractInfo> contractInfoList = signContractInfoOutputList.stream()
                .map(signContractInfoOutput -> {
                    ChannelContractInfoResp.ContractInfo contractInfo = new ChannelContractInfoResp.ContractInfo();
                    contractInfo.setThirdPartyChannel(signContractInfoOutput.getThirdPartyChannelEnum().name());
                    contractInfo.setThirdPartyContractChannel(this.mapContractChannel(signContractInfoOutput.getThirdPartyChannelEnum()));
                    contractInfo.setCardNo(signContractInfoOutput.getCardNo());
                    contractInfo.setContractNo(signContractInfoOutput.getContractNo());
                    contractInfo.setSignAt(signContractInfoOutput.getFinishAt());
                    return contractInfo;
                })
                .collect(Collectors.toList());
        channelContractInfoResp.setContractInfoList(contractInfoList);
        return channelContractInfoResp;
    }

    private String mapContractChannel(ThirdPartyChannel thirdPartyChannel) {
        return Optional.ofNullable(EnumUtils.getEnum(PayChannelEnum.class, thirdPartyChannel.name()))
                .flatMap(e -> paymentPayConfigFunctions.parseChannelForUserPayWithDefault(e, BizTypeEnum.CONTRACT_WITHHOLD)
                        .map(ThirdPartyChannel::name)
                )
                .orElse(null);
    }

    /**
     * 查询cardNo在所有支付公司下的签约状态
     *  !!! 此接口只返回和hb的签约状态
     * @param queryChannelContractStatusReq
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/queryChannelContractStatus", method = RequestMethod.POST)
    public QueryChannelContractStatusResp queryChannelContractStatus(@Valid @RequestBody QueryChannelContractStatusReq queryChannelContractStatusReq) {
        ParameterThreadLocal.setUid(queryChannelContractStatusReq.getUid());
        return validationService.queryChannelContractStatus(queryChannelContractStatusReq);
    }

    /**
     * 批量保存从其他资方共享过来的协议签约记录
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/batchSaveShareSignContract", method = RequestMethod.POST)
    public ShareSignContractResponse batchSaveShareSignContract(@Valid @RequestBody ShareSignContractReq shareSignContractReq) {
        return validationService.batchSaveShareSignContract(shareSignContractReq);
    }


    /**
     * 特别注意：
     * 绑卡查银行卡列表业务通用当前接口，不建议再新增接口
     * @param bindCardSupportBankListReq 查询银行卡列表的申请参数
     * @return 支持的银行卡列表
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @ApiOperation(value = "查询绑卡支持的银行列表")
    @PostMapping("/card/bind/getSupportBankList")
    public BindCardSupportBankListResp getBindCardBankList(@Valid @RequestBody BindCardSupportBankListReq bindCardSupportBankListReq){
        return bindCardFacadeService.getBindCardBankList(bindCardSupportBankListReq);
    }

    /**
     * 特别注意：
     * 绑卡获取渠道方交易参数通用当前接口，不建议再新增接口
     * @param bindCardParamsReq 绑卡交易参数获取请求
     * @return 绑卡交易参数返回
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @ApiOperation(value = "获取绑卡申请参数")
    @PostMapping("/card/bind/getAppSignParams")
    public BindCardParamsResp getAppSignParams(@Valid @RequestBody BindCardParamsReq bindCardParamsReq){
        return bindCardFacadeService.getAppSignParams(bindCardParamsReq);
    }

    /**
     * 刷新协议签约信息
     *
     * @param refreshSignContractInfoReq 刷新协议签约信息请求
     */
    @ApiOperation(value = "刷新协议签约信息")
    @PostMapping(value = "/refreshSignContractInfo")
    public void refreshSignContractInfo(@Valid @RequestBody RefreshSignContractInfoReq refreshSignContractInfoReq) {
        try {
            AliyunVaultContext.setAccount("bigdata");
            refreshSignContractInfoService.handleFileData(refreshSignContractInfoReq.getBucketName(), refreshSignContractInfoReq.getFilePath());
        } catch (Exception e) {
            log.info("刷新协议签约信息异常", e);
        } finally {
            AliyunVaultContext.removeAccount();
        }

    }

}
