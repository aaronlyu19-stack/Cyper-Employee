package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static cn.caijiajia.fundcore.constant.CommonConstant.CREDIT_LIMIT_REFRESH_BEFORE_LEND;

/**
 * 放款前授信额度更新
 *
 * @author liuchenglong
 * @date 2023/06/08/12:29
 */
@Slf4j
@Component
public class FundStandardOutLimitRefreshBeforeLendProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String bank = lendTransBo.getBank();
        String orderNo = lendForm.getStageOrderNo();
        boolean needRefresh = configs.getBankAssetidList().containsKey(CREDIT_LIMIT_REFRESH_BEFORE_LEND)
                && configs.getBankAssetidList().get(CREDIT_LIMIT_REFRESH_BEFORE_LEND).contains(bank);
        if (!needRefresh) {
            log.info("未配置放款前授信额度更新,uid={},orderNo={},bizSerial={}", uid, orderNo, lendForm.getBizSerial());
            return createSuccessProcessResult();
        }
        try {
            CreditApplyResult creditApplyResult = fundGatewayAdaptor.sendMsg(bank,
                    TransCodeEnum.CREDIT_LIMIT_QUERY,
                    JSONObject.toJSONString(lendTransBo),
                    CreditApplyResult.class);
            if (Objects.isNull(creditApplyResult) || !Objects.equals(StatusEnum.SUCCESS, creditApplyResult.getStatus())) {
                return createPausedProcessResult("放款前授信额度信息查询未成功，等待重试", true);
            }
            // 更新授信表状态
            creditApplyResult.setUid(uid);
            creditApplyResult.setBank(bank);
            creditInfoService.updateSpdbCreditLimitInfo(creditApplyResult, lendTransBo);
        } catch (Exception e) {
            String errorMsg = "放款前授信额度更新异常";
            log.warn("放款前授信额度更新异常,uid={},orderNo={},bizSerial={}", uid, orderNo, lendForm.getBizSerial(), e);
            return createPausedProcessResult(errorMsg, true);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
