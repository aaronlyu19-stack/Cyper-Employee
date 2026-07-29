package cn.caijiajia.lendengine.service.lightasset;

import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Name: cn.caijiajia.lendengine.service.lightasset<br>
 * Date: 2020-07-15<br>
 * Time: 15:30<br>
 *
 * @author zhangzhiwei
 */
@Slf4j
@Service
public class LightAssetCommonServiceImpl implements LightAssetCommonService {

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;


    private List<GetLimitResp> listLimits(String uid) {
        return creditAccountFeignClient.listLimits(uid, null, null);
    }

    /**
     * 计算轻资产账户类型，迁移到riskaccountengine获取，
     * 减少去docking查询，缩短第一请求时长
     *
     * @param uid
     * @param assetId
     * @return
     */
    @Override
    public String calcLightAssetActualAccTypeV2(String uid, String assetId) {
        //排除jxd用户
        if (uid.startsWith("jxd")) {
            return null;
        }
        List<GetLimitResp> limitReps = listLimits(uid);
        if (CollectionUtils.isEmpty(limitReps)) {
            return null;
        }
        if (StringUtils.isNotEmpty(getLimitRespByType(limitReps, PayBusinessTypeEnum.TT_CASH.name(), assetId))) {
            return PayBusinessTypeEnum.TT_CASH.name();
        } else if (StringUtils.isNotEmpty(getLimitRespByType(limitReps, PayBusinessTypeEnum.TRAFFIC_TRANSFER.name(), assetId))) {
            return PayBusinessTypeEnum.TRAFFIC_TRANSFER.name();
        }

        return null;
    }

    @Override
    public List<String> getUserAvailableAssetIdListV2(String uid, BizTypeCode bizType) {
        if (!uid.startsWith("jxd")) {
            List<GetLimitResp> limitReps = listLimits(uid);
            if (CollectionUtils.isEmpty(limitReps)) {
                return null;
            }
            List<String> rtnList = Lists.newArrayList();
            for (GetLimitResp getLimitResp : limitReps) {
                /**
                 *
                 * 拆解规则见拼接时的规则{@link BusinessTypeBindUtil#bindLightBusinessType(String, String)}
                 */
                if (bizType == BizTypeCode.BALANCE_TRANSFER && PayBusinessTypeEnum.TRAFFIC_TRANSFER.name().equals(getLimitResp.getParentBusinessType())
                        && getLimitResp.getRiskAvailableAcl() > 0 && StringUtils.isNotEmpty(getLimitResp.getBusinessType())) {
                    rtnList.add(getLimitResp.getBusinessType().split("$")[0]);
                }
                if (bizType == BizTypeCode.CASH && PayBusinessTypeEnum.TT_CASH.name().equals(getLimitResp.getParentBusinessType())
                        && getLimitResp.getRiskAvailableAcl() > 0 && StringUtils.isNotEmpty(getLimitResp.getBusinessType())) {
                    rtnList.add(getLimitResp.getBusinessType().split("$")[0]);
                }
                if (bizType == BizTypeCode.API_LIGHT && BizTypeCode.API_LIGHT.name().equals(getLimitResp.getParentBusinessType())
                        && getLimitResp.getRiskAvailableAcl() > 0 && StringUtils.isNotEmpty(getLimitResp.getBusinessType())) {
                    rtnList.add(getLimitResp.getBusinessType().split("_")[0]);
                }
            }
            return rtnList;
        }

        return null;
    }

    private String getLimitRespByType(List<GetLimitResp> limitResps, String businessType, String assetId) {
        Optional<GetLimitResp> optional = limitResps.stream()
                .filter(limitResp -> businessType.concat("&" + assetId).equals(limitResp.getBusinessType()))
                .findFirst();

        GetLimitResp getLimitResp = optional.orElse(null);
        if (getLimitResp != null && getLimitResp.getRiskAvailableAcl() > 0) {
            return businessType;
        }
        return null;
    }
}
