package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan.handler;

import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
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

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.BIZ_SUPPORT;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CONTRACT_INFO;

/**
 * 凭证文件同步处理器
 * 处理fileScene为非CONTRACT的场景
 *
 * @author huchen
 * @date 2025/11/24
 */
@Service
@Slf4j
public class CertFileSyncHandler implements IFileSyncHandler {

    private static final String FILE_SCENE_CONTRACT = "contract";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private JointLoanService jointLoanService;

    @Override
    public boolean support(String fileScene) {
        // 支持除了CONTRACT以外的所有场景
        return StringUtils.isNotBlank(fileScene) && !FILE_SCENE_CONTRACT.equals(fileScene);
    }

    @Override
    public CommonResult handle(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        return queryCreditApplyResult(lendTransBo.getLendForm(), lendTransBo);
    }

    private CommonResult queryCreditApplyResult(LendForm lendForm, LendTransBo lendTransBo) {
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
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        // 协议照片名称信息
        dataJson.put(CONTRACT_INFO, lendTransBo.getContractNames());
        if (jointLoanService.isJointLoan(lendTransBo.getLendProcess(), lendForm)) {
            bank = lendTransBo.getLendProcess().getLeadBankBo().getSubFund();
        }
        // 通过网关进行授信申请
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.FILE_NOTICE, JSONObject.toJSONString(dataJson), CommonResult.class);
    }


}