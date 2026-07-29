package cn.caijiajia.fundcore.service.standard.credit.spd;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditAccessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.idcardchange.IdCardChangeResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 浦发客户基本信息新增节点
 *
 * @author huchen
 * @date 2024/10/18
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class FundStandardOutSpdAddCustInfoProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行
        String bank = lendForm.getBank();

        // 获取序列号并保存到数据库中
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder().uid(uid).orderNo(orderNo).bank(bank).applyNo(creditApplyNo).amount(lendForm.getAmount()).stageTerm(lendForm.getTotalStage())
                .prodCode(lendForm.getAssetId()).dataJson(lendTransBo.getDataJson())
                .linkedTransferReq(lendTransBo.getTransferSeq()).applyDt(new Date())
                .lendProcessParam(lendTransBo.getLendProcess())
                .lendForm(lendTransBo.getLendForm())
                .build();
        CreditAccessResult creditAccessResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.CUST_INFO_ADD, JSONObject.toJSONString(creditApplyInfo), CreditAccessResult.class);
        if (creditAccessResult == null && !BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport())) {
            processContext.addFact(DecisionInputConstant.CUST_SUPPLY_STATUS, StatusEnum.FAILED);
            return createSuccessProcessResult();
        }
        // 影像件变更类型
        if (BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport())) {
            IdCardChangeResult idCardChangeResult;
            if (creditAccessResult == null) {
                creditAccessResult = CreditAccessResult.builder()
                        .status(StatusEnum.PROCESS)
                        .build();
                idCardChangeResult = new IdCardChangeResult();
            } else {
                idCardChangeResult = IdCardChangeResult.builder()
                        .status(creditAccessResult.getStatus())
                        .retCode(creditAccessResult.getRetCode())
                        .retMsg(creditAccessResult.getRetMsg())
                        .build();
            }
            lendTransBo.setIdCardChangeResult(idCardChangeResult);
        }
        processContext.addFact(DecisionInputConstant.CUST_SUPPLY_STATUS, creditAccessResult.getStatus());
        return createSuccessProcessResult();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
