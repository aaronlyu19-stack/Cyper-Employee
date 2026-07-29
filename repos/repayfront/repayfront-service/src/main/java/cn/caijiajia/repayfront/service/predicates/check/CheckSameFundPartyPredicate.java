package cn.caijiajia.repayfront.service.predicates.check;


import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.Logger;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Created by zengxiaojie on 2019/07/07.
 */
@Slf4j
@Component
public class CheckSameFundPartyPredicate implements Predicate<List<RepayOrderBo>> {

    @Autowired
    private Configs configs;

    private static final String LIGHT_ASSET = "lightAsset";

    private static final Logger logger = Logger.of(log);


    @Override
    public boolean apply(@Nullable List<RepayOrderBo> repayOrderBos) {
        // 获取传入多订单中所有的银行
        Set<String> banks = repayOrderBos.stream().map(RepayOrderBo::getAssetBank).collect(Collectors.toSet());
        if (!(banks.size() > 1)) {
            return true;
        }

        Set<String> channelsSet = repayOrderBos.stream().map(repayOrderBo -> {
            if (isSeamless(repayOrderBo.getAssetBank(), repayOrderBo.getAssetId())) {
                return repayOrderBo.getAssetBank();
            }

            return BankEnum.SELF.name();
        }).collect(Collectors.toSet());

        if (channelsSet.size() > 1) {
            logger.info(JSON.toJSONString(repayOrderBos) + "，banks：" + JSON.toJSONString(banks) + "，channelsSet：" + JSON.toJSONString(channelsSet));
            throw new RepayFrontBizException(ErrorResponseConstants.MULTIPLE_LOAN_BANK);
        }

        return true;
    }

    /**
     * 是否是轻资产
     */
    private boolean isSeamless(String bank, String assetId) {
        String key = bank + "-" + assetId;
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(key)) {
            return LIGHT_ASSET.equals(configs.getFundsPartnerConfig().get(key).getAssetsAttribute());
        }

        return false;
    }

}
