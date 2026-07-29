package cn.caijiajia.fundcore.service.standard.credit.spd;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;

@Slf4j
@Service
public class FundStandardSpdBuildResultProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
            String retMsg = null;

            if (YesNoEnum.NO.name().equals(MapUtils.getString(processContext.getFacts(), IS_ACCESS_FLAG))) {
                retMsg = "撞库不通过";
            }
            if (StatusEnum.FAILED.name().equals(MapUtils.getString(processContext.getFacts(), CUST_SUPPLY_STATUS))) {
                retMsg = "客户基本信息录入失败";
            }
            if (StatusEnum.FAILED.name().equals(MapUtils.getString(processContext.getFacts(), CUST_IMAGE_UPLOAD_STATUS))) {
                retMsg = "客户基本信息新增失败";
            }
            if (StringUtils.isNotBlank(retMsg)) {
                processContext.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.FAIL);
                processContext.addFact(CREDIT_AFTER_UPLOAD_INFO_FLAG,YesNoEnum.NO.name());
                // 设置授信结果
                lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                        .uid(lendTransBo.getUid())
                        .bank(lendTransBo.getBank())
                        .applyNo(lendTransBo.getCreditApplyNo())
                        .status(StatusEnum.FAIL)
                        .retMsg(retMsg)
                        .reason(retMsg)
                        .build());
                lendTransBo.setInsideReject(true);

                creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                        .fund(lendTransBo.getBank()).uid(lendTransBo.getUid()).assetId(lendTransBo.getAssetId()).lendTransBo(lendTransBo).build());

            } else {
                processContext.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
                JSONObject contractName = new JSONObject();
                contractName.put("grzxsqs",lendTransBo.getApplyNo().substring(6)+"g");
                contractName.put("dkytsms",lendTransBo.getApplyNo().substring(6)+"d");
                lendTransBo.getLendProcess().setExtParam(contractName);
            }
        }

        if (BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
            if (StatusEnum.SUCCESS.name().equals(MapUtils.getString(processContext.getFacts(), LEND_CONTRACT_SIGN_STATUS))) {
                processContext.addFact(FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
            } else {
                String retMsg = "放款失败";
                if (AccountStatusEnum.PERMANENT_FREEZE.name().equals(MapUtils.getString(processContext.getFacts(), ACCOUNT_ACTIVE_STATUS))) {
                    retMsg = "用户额度永久冻结";
                }
                if (StatusEnum.FAILED.name().equals(MapUtils.getString(processContext.getFacts(), LEND_GARENTEE_APPLY_STATUS))) {
                    retMsg = "进出口担保合同申请失败";
                }
                if (StatusEnum.FAILED.name().equals(MapUtils.getString(processContext.getFacts(), CUST_IMAGE_UPLOAD_STATUS))) {
                    retMsg = "活体信息提交失败";
                }
                if (StatusEnum.FAILED.name().equals(MapUtils.getString(processContext.getFacts(), LEND_CONTRACT_SIGN_STATUS))) {
                    retMsg = "借款合同签名失败";
                }
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder().applyNo(lendTransBo.getLendApplyNo()).status(StatusEnum.FAIL).retMsg(retMsg).build());
                processContext.addFact(FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
            }
            if(lendTransBo.getLendProcess().getLoanNo() != null){
                StageOrder updateStageOrder = new StageOrder();
                updateStageOrder.setLoanReceiptNo(lendTransBo.getLendProcess().getLoanNo());
                updateStageOrder.setLoanOrg(lendTransBo.getLendProcess().getLoanBizNo());
                stageOrderService.updateOrderByOrderNo(updateStageOrder,lendTransBo.getStageOrderNo());
            }
        }

        return createSuccessProcessResult();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
