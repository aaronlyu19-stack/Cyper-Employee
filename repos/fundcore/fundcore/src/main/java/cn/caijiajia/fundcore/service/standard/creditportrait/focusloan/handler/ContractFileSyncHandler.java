package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan.handler;

import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CONTRACT_INFO;

/**
 * 协议文件同步处理器
 * 处理fileScene为CONTRACT的场景
 *
 * @author huchen
 * @date 2025/11/24
 */
@Service
@Slf4j
public class ContractFileSyncHandler implements IFileSyncHandler {

    private static final String FILE_SCENE_CONTRACT = "contract";
    private static final String BIZ_SUPPORT = "bizSupport";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private JointLoanService jointLoanService;

    @Override
    public boolean support(String fileScene) {
        return FILE_SCENE_CONTRACT.equals(fileScene);
    }

    @Override
    public CommonResult handle(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Map<String, Object> facts = processContext.getFacts();
        LendForm lendForm = lendTransBo.getLendForm();
        String creditScene = (String) facts.get(DecisionInputConstant.CREDIT_SCENE);
        CommonResult result = queryCreditApplyResult(lendForm, lendTransBo, facts);
        // 只有在成功的情况下,用于贷中场景第二次同步文件时使用放款流水号
        if (StatusEnum.SUCCESS.equals(result.getStatus())
                && CreditScene.LOAN_CENTRE.name().equals(creditScene)) {
            lendTransBo.getDataJson().remove("creditApplyNo");
        }
        return result;
    }

    /**
     * 同步小贷文件信息
     *
     * @param lendForm    lendForm
     * @param lendTransBo lendTransBo
     * @param facts       上下文facts
     * @return {@link CommonResult }
     */
    private CommonResult queryCreditApplyResult(LendForm lendForm, LendTransBo lendTransBo, Map<String, Object> facts) {
        String creditScene = (String) facts.get(DecisionInputConstant.CREDIT_SCENE);
        boolean isSecond = facts.containsKey(DecisionInputConstant.FACT_IS_FIRST_CREDIT)
                && YesNoEnum.NO.name().equals(facts.get(DecisionInputConstant.FACT_IS_FIRST_CREDIT));
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bank = lendForm.getBank();
        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
        dataJson.put(GwParamKeyConstant.UID, uid);
        dataJson.put(GwParamKeyConstant.BANK, bank);
        dataJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getDataJson().get("creditApplyNo"));
        dataJson.put(BIZ_SUPPORT, lendTransBo.getBizSupport());
        // 贷中且不走授信 用放款流水号 || 贷中第二次进来也用放款流水号
        if (CreditScene.LOAN_CENTRE.name().equals(creditScene)
                && (StringUtils.isBlank((String) dataJson.get(GwParamKeyConstant.APPLY_NO)) || isSecond)) {
            StageOrder order = stageOrderService.getStageOrderByOrderAndFund(lendForm.getStageOrderNo(), BankEnum.FOCUS_PETTY_LOAN.name());
            if (order != null) {
                dataJson.put(GwParamKeyConstant.APPLY_NO, order.getTransSerial());
            }
        }
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        // 协议照片名称信息
        dataJson.put(CONTRACT_INFO, lendTransBo.getContractNames());
        if (jointLoanService.isJointLoan(lendTransBo.getLendProcess(), lendForm)) {
            bank = lendTransBo.getLendProcess().getLeadBankBo().getSubFund();
        }
        // 通过网关进行授信申请
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.UPLOAD_FILE,
                JSONObject.toJSONString(dataJson), CommonResult.class);
    }
}