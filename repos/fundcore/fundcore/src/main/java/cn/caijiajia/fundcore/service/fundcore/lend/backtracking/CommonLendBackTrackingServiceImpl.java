package cn.caijiajia.fundcore.service.fundcore.lend.backtracking;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.BackTrackingApplyBo;
import cn.caijiajia.fundcore.bo.common.BackTrackingQueryBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.BackTrackingConstant.*;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.*;

/**
 * @author liuchenglong
 * @date 2021/09/26 下午6:00
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommonLendBackTrackingServiceImpl implements LendBackTrackingService {

    private final FundGatewayAdaptor fundGatewayAdaptor;
    private final CreditInfoService creditInfoService;

    @Override
    public QuotaHandleResult query(BackTrackingQueryBo bo) {
        Map<String, Object> params = new HashMap<>(16);
        params.put(APPLY_NO, bo.getLoanNo());
        params.put(MEMBER_ID, getCertNo(bo.getUid(), bo.getBank(), null));
        params.put(INPUT_TYPE, bo.getInputType());
        return fundGatewayAdaptor.sendMsg(bo.getBank(), TransCodeEnum.BACK_TRACKING_QUERY, JSON.toJSONString(params), QuotaHandleResult.class);
    }

    @Override
    public QuotaHandleResult apply(LendForm lendForm, QuotaHandleInfoBo quotaHandleInfoBo, BackTrackingApplyBo bo) {

        JSONObject quotaInfos = quotaHandleInfoBo.getDataJson();
        String bank = quotaHandleInfoBo.getBank();
        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(BIZ_SERIAL, lendForm.getBizSerial());
        dataJson.put(ORDER_NO, lendForm.getStageOrderNo());
        dataJson.put(APPLY_NO, quotaHandleInfoBo.getApplyNo());
        dataJson.put(CREDIT_CONTRACT_NO, quotaHandleInfoBo.getCreditContractNo());
        dataJson.put(LINKED_TRANSFER_SEQ, quotaHandleInfoBo.getTransferReq());
        dataJson.put(ENTRUST_DT, quotaHandleInfoBo.getEntrustDt());
        dataJson.put(UID, lendForm.getUid());
        dataJson.put(BANK, bank);
        dataJson.put(TIMESTAMP,
                quotaHandleInfoBo.getApplyDt() != null ?
                        String.valueOf(quotaHandleInfoBo.getApplyDt().getTime())
                        : String.valueOf(DateUtils.getCurrentTimestamp()));
        dataJson.put(DOC_TIME, quotaHandleInfoBo.getDocTime());
        dataJson.put(LEND_FORM, JSON.toJSON(lendForm));
        dataJson.put(DATA, quotaInfos);
        dataJson.put(CREDIT_NO, quotaHandleInfoBo.getCreditApplyNo());
        dataJson.put(TOKEN, quotaInfos.getString(TOKEN));
        dataJson.put(LEND_PROCESS_PARAM, quotaHandleInfoBo.getLendProcessParam());
        dataJson.put(FUND_ORDER_NO, quotaHandleInfoBo.getFundOrderNo());
        dataJson.put(IMAGE_INFO, bo.getUploadFaceImageInfoBo());
        dataJson.put(INPUT_TYPE, bo.getInputType());
        dataJson.put(REDISTRIBUTE_FLAG, bo.getRedistributeFlag());
        dataJson.put(MEMBER_ID, getCertNo(lendForm.getUid(), lendForm.getBank(), lendForm.getAssetId()));
        dataJson.put(ISK_INPUT, bo.getIskInput());
        dataJson.put(AGREEMENT, bo.getAgreement());
        dataJson.put(AGREEMENT_COMMON, bo.getAgreementCommon());
        dataJson.put(AGREEMENT_LOAN, bo.getAgreementLoan());
        return fundGatewayAdaptor.sendMsg(bo.getBank(), TransCodeEnum.BACK_TRACKING_APPLY, JSON.toJSONString(dataJson), QuotaHandleResult.class);
    }

    private String getCertNo(String uid, String bank, String assetId) {
        return creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build()).getCertNo();
    }
}
