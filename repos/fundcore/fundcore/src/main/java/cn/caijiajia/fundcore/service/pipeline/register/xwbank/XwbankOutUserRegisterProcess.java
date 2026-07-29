package cn.caijiajia.fundcore.service.pipeline.register.xwbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 新网银行用户注册
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class XwbankOutUserRegisterProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private SequenceUtil sequenceUtil;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();
        UserRegisterResult result;
        // 注册流水号生成，每次都重新生成
        String seqNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.REGISTER);
        lendTransBo.getLendProcess().setRegisterNo(seqNo);

        try {
            // 附带增强参数，以区分具体业务
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
            dataJson.put(GwParamKeyConstant.ORDER_NO, orderNo);
            dataJson.put(GwParamKeyConstant.UID, uid);
            dataJson.put(GwParamKeyConstant.BANK, bankSupport);
            dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
            dataJson.put(GwParamKeyConstant.REQUEST_NO, creditApplyNo);
            dataJson.put(GwParamKeyConstant.APPLY_NO, creditApplyNo);
            dataJson.put(GwParamKeyConstant.LINKED_TRANSFER_SEQ, lendTransBo.getTransferSeq());
            dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
            dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
            dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
            dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
            dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage()));
            dataJson.put(GwParamKeyConstant.IMAGE_INFO, null);

            result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.USER_REGISTER,
                    JSONObject.toJSONString(dataJson), UserRegisterResult.class);
            lendTransBo.getLendProcess().setUserRegisterResult(result);

            if (result == null) {
                log.info("新网银行用户注册返回为空, biz_serial:{}", lendTransBo.getBizSerial());
                return createPausedProcessResult("新网银行用户注册返回为空");
            }
            if (result.getStatus() != StatusEnum.SUCCESS) {
                log.info("新网银行用户注册未成功返回, biz_serial:{}", lendTransBo.getBizSerial());
                return createPausedProcessResult("新网银行用户注册未成功返回");
            }
        } catch (Exception e) {
            log.warn("新网银行用户注册异常, uid:{} order_no:{}", uid, orderNo, e);
            return createPausedProcessResult("新网银行用户注册异常");
        }
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
