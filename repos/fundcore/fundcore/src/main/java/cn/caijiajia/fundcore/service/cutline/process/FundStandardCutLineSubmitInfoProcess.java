package cn.caijiajia.fundcore.service.cutline.process;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.bo.cutline.pdfundcore.CutLineTransResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.cutline.CutLineTransService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.CustomerLevelServiceFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.cutline.CutLineConstant.*;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CUSTOMER_LEVEL;
import static cn.caijiajia.fundcore.enums.BizSupportEnum.LEND;

/**
 * Created by huangshimin on 2023-05-19.
 */
@Slf4j
@Service
public class FundStandardCutLineSubmitInfoProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CutLineTransService cutLineTransService;

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private CustomerLevelServiceFactory customerLevelServiceFactory;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private ObtainDataService obtainDataService;

    @Autowired
    private SequenceUtil sequenceUtil;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();

        BizSupportEnum bizSupportEnum = lendTransBo.getBizSupport();

        boolean submitInfoBeforeLendApply = Optional.ofNullable(configs.getCutLineRequestModel().get(CUT_LINE_LEND_SUBMIT_INFO))
                .orElse(Lists.newArrayList())
                .contains(lendForm.getBank());
        // 放款流程，cutLineLendSubmitInfo 必须要配置指定bank，才可提交
        if (Objects.equals(bizSupportEnum, LEND) && submitInfoBeforeLendApply) {
            return submit(lendTransBo, bizSupportEnum, lendForm);
        }

        // 检查是否需要走信息提交接口，通过配置决定
        // 目前的模式是
        // 第一种 走断直连的信息提交接口，再走数禾的申请，这是两步
        // 第二种，不走断直连信息提交接口，直接走断直连的申请接口。
        boolean submitInfoBeforeApply = Optional.ofNullable(configs.getCutLineRequestModel().get(CUT_LINE_SUBMIT_INFO))
                .orElse(Lists.newArrayList())
                .contains(lendForm.getBank());
        boolean notCutLineSubmitInfoAssetId = Optional.ofNullable(configs.getCutLineRequestModel().get(NOT_CUT_LINE_SUBMIT_INFO_ASSET_ID))
                .orElse(Lists.newArrayList())
                .contains(lendForm.getAssetId());
        // 不是放款流程，使用cutLineSubmitInfo 指定bank，不是不走朴道的资金包，才可提交

        if (!Objects.equals(bizSupportEnum, LEND) && submitInfoBeforeApply && !notCutLineSubmitInfoAssetId) {
            return submit(lendTransBo, bizSupportEnum, lendForm);
        }

        return createSuccessProcessResult();
    }

    private ProcessResult submit(LendTransBo lendTransBo, BizSupportEnum bizSupportEnum, LendForm lendForm) {
        // 针对授信申请号在申请节点生成的资方配置
        String transSerialNo = lendTransBo.getApplyNo();
        if (StringUtils.isBlank(transSerialNo) && bizSupportEnum.equals(BizSupportEnum.CREDIT)) {
            transSerialNo = sequenceUtil.getSeqNo(lendForm.getBank(), bizSupportEnum);
            lendTransBo.getLendProcess().setCreditApplyNo(transSerialNo);
        }

        // 提额的入口有两个，兼容下
        if (Lists.newArrayList("CREDIT_LIMIT_ADJUST", "PROMOTE_LIMIT").contains(lendTransBo.getBizSupport().name())) {
            bizSupportEnum = BizSupportEnum.INCREASE;
        }

        CutLineTransResp cutLineTransResp = cutLineTransService.cutLineSubmitInfo(lendForm, buildReqParam(lendTransBo, bizSupportEnum), bizSupportEnum, transSerialNo);

        if (cutLineTransResp == null || !Objects.equals(StatusEnum.SUCCESS.name(), cutLineTransResp.getStatus())) {
            return createPausedProcessResult("断直连信息提交未成功");
        }

        return createSuccessProcessResult();
    }

    private JSONObject buildReqParam(LendTransBo lendTransBo, BizSupportEnum bizSupportEnum) {


        LendForm lendForm = lendTransBo.getLendForm();

        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bank = lendForm.getBank();

        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
        dataJson.put(GwParamKeyConstant.ORDER_NO, orderNo);
        dataJson.put(GwParamKeyConstant.UID, uid);
        dataJson.put(GwParamKeyConstant.BANK, bank);
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        dataJson.put(GwParamKeyConstant.REQUEST_NO, lendTransBo.getApplyNo());
        dataJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getApplyNo());
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bank));
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage()));

        // 调额
        dataJson.put("adjustCreditLimit", lendForm.getLimit());

        // 获取客户等级
        CustomerLevelDto customerLevelDto = customerLevelServiceFactory.getCustomerLevelService(bank).getCustomerLevel(CustomerLevelBo.build().setUid(uid).setBank(bank));
        if (Objects.nonNull(customerLevelDto)) {
            dataJson.put(CUSTOMER_LEVEL, customerLevelDto.getCustomerLevel());
        }

        Optional.ofNullable(lendTransBo.getPromoteTransBo()).ifPresent(promoteTransBo -> dataJson.put(GwParamKeyConstant.PROMOTE_LIMIT_LOG, promoteTransBo));


        // 提额场景下，才获取用户信息
        if (Objects.equals(BizSupportEnum.INCREASE.name(), bizSupportEnum.name())) {
            UserApplyInfoResp userInfo = obtainDataService.getUserInfo(uid);
            dataJson.put(GwParamKeyConstant.USER_INFO, userInfo);

            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

            Optional.ofNullable(creditInfo).ifPresent(info -> {
                // 提额前额度，百信需要
                dataJson.put("befLimit", info.getCreditLimit());
                Optional.ofNullable(info.getCreditAt()).ifPresent(creditAt ->
                        dataJson.put("firstLoanTillNow", DateUtils.getMonth(new Date(new Date().getTime() - creditInfo.getCreditAt().getTime()))));
            });
        }

        return dataJson;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
