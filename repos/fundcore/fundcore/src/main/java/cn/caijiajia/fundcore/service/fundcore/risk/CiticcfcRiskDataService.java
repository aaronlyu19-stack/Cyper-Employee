package cn.caijiajia.fundcore.service.fundcore.risk;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.CITICCFC_APICHANNEL;

/**
 * 中信-信期待获取风控参数
 */
@Slf4j
@Service
public class CiticcfcRiskDataService extends RiskDataService {

    // 获取人脸分
    public JSONObject getFaceScore(LendForm lendForm) {
        return isCiticcfcDL(lendForm) ? obtainData(lendForm.getUid(), FeatureKeyConstant.FACE_SCORE_KEY) : null;
    }

    // 获取费率
    public JSONObject getAccountFeeRate(LendForm lendForm) {
        return isCiticcfcDL(lendForm) ? obtainData(lendForm.getUid(), FeatureKeyConstant.ACCOUNT_FEE_RATE_KEY) : null;
    }

    // 获取前端传送的中信风控信息
    public JSONObject getAdditionalInfo(LendForm lendForm) {
        return isCiticcfcDL(lendForm) ? obtainData(lendForm.getUid(), FeatureKeyConstant.CITICCFC_ADDITIONAL_INFO) : null;
    }

    /**
     * 获取重资产过审完成时间
     * @param lendForm 放款对象
     * @return 过审完成时间
     */
    public Object getAcceptAuditCompleteAt(LendForm lendForm) {
        if (isCiticcfcDL(lendForm)) {
            String acceptAuditCompleteAt = FeatureKeyConstant.ACCEPT_AUDIT_COMPLETE_AT;
            try {
                JSONObject json = (JSONObject) obtainDataAdaptor.obtainData(acceptAuditCompleteAt, getParams(lendForm.getUid()));
                if (json != null) {
                    return json.get(FeatureKeyConstant.ACCEPT_AUDIT_COMPLETE_AT);
                }
            } catch (Exception e) {
                log.warn("uid={},用户获取风控参数：{}异常：", lendForm.getUid(), acceptAuditCompleteAt, e);
            }
        }
        return null;
    }

    // 判断是否为中信-信期贷
    public boolean isCiticcfcDL(LendForm lendForm) {
        return CITICCFC_APICHANNEL.equals(lendForm.getAssetId());
    }


}
