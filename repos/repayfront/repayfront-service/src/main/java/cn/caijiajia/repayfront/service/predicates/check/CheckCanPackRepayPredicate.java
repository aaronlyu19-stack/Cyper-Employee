package cn.caijiajia.repayfront.service.predicates.check;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.NotPackageRepayConfig;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.Logger;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Created by zengxiaojie on 2019/07/07.
 */
@Slf4j
@Component
public class CheckCanPackRepayPredicate implements Predicate<List<RepayOrderBo>> {

    @Autowired
    private Configs configs;

    private static final Logger logger = Logger.of(log);

    @Override
    public boolean apply(@Nullable List<RepayOrderBo> repayOrderBos) {
        //标准随借随还订单不支持与其他订单（随借随还或者非随借随还）一起还款
        Map<String, List<RepayOrderBo>> repayOrderBoMap = repayOrderBos.stream()
                .filter(repayOrderBoItem -> StringUtils.isNotEmpty(repayOrderBoItem.getFreeRepay()))
                .collect(Collectors.groupingBy(RepayOrderBo::getFreeRepay));

        if (repayOrderBoMap.keySet().contains(Constants.STRING_Y) && (repayOrderBoMap.get(Constants.STRING_Y).size() > 1 || repayOrderBoMap.keySet().size() > 1)) {
            throw new RepayFrontBizException(ErrorResponseConstants.MULTIPLE_ORDERS_WITH_FREE_REPAY_NOT_SUPPORT);
        }

        Set<String> stageOrderNoSet = repayOrderBos.stream().map(RepayOrderBo::getOrderNo).collect(Collectors.toSet());
        //单个资方的情况，直接通过
        if (stageOrderNoSet.size() <= 1) {
            return true;
        }

        //多订单、多资方的情况：获取传入多订单中所有的银行，根据所属资方进行判断，支持打包还款的资方 List 中标记为 "SELF"，不支持的资标记为 ${assetBank}
        List<String> packRepaySupportedAssetBankList = repayOrderBos.stream().map(repayOrderBo -> {
            if (isPackageRepay(repayOrderBo.getAssetBank(), repayOrderBo.getAssetId())) {
                return "SELF";
            }
            return repayOrderBo.getAssetBank();
        }).collect(Collectors.toList());

        //存在不支持打包还款的资金方
        if (packRepaySupportedAssetBankList.stream().filter(bankItem -> !"SELF".equals(bankItem)).count() > 0) {
            //没有配置用默认话术
            String msg = ErrorResponseConstants.MULTIPLE_LOAN_BANK.getMsg();
            NotPackageRepayConfig notPackageRepayConfig = configs.getNotPackageRepayConfig();
            if (notPackageRepayConfig != null && notPackageRepayConfig.getNotPackageRepayMsg() != null) {
                msg = configs.getNotPackageRepayConfig().getNotPackageRepayMsg();
            }
            logger.info("orderInfo" + JSON.toJSONString(repayOrderBos) + "has multi stageOrderNos:" + stageOrderNoSet.toString());
            throw new RepayFrontBizException(ErrorResponseConstants.MULTIPLE_LOAN_BANK.getCode(), msg);
        }
        return true;
    }

    /**
     * 判断是否能打包还款
     *
     * @return if true 能打包还款
     */
    private boolean isPackageRepay(String assetBank, String assetId) {
        return isPackageRepayByAssetBank(assetBank) || isPackageRepayByAssetId(assetId);
    }

    /**
     * 判断资金方是否能打包还款，在配置列表的资金方理论上全部不支持打包还款
     *
     * @return if true 能打包还款
     */
    private boolean isPackageRepayByAssetBank(String assetBank) {
        if (configs.getNotPackageRepayConfig() != null && StringUtils.isNotEmpty(assetBank) &&
                !CollectionUtils.isEmpty(configs.getNotPackageRepayConfig().getNotPackageRepayBankList())) {
            return (!configs.getNotPackageRepayConfig().getNotPackageRepayBankList().contains(assetBank));
        }
        return true;
    }

    /**
     * 判断资金包是否能打包还款，在配置列表的资金包是支持打包还款的
     * 本校验规则是为处理非担保类的小贷资方分期制打包还款量身定制的
     *
     * @return if true 能打包还款
     */
    private boolean isPackageRepayByAssetId(String assetId) {
        return configs.getPackageRepaySupportedAssetIdList().contains(assetId);
    }

}
