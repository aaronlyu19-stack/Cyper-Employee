package cn.caijiajia.lendengine.service.impl.route;

import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.bo.AssetBankBo;
import cn.caijiajia.lendengine.constant.DecisionRouteKey;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.route.ISeamlessRouteService;
import cn.caijiajia.lendengine.service.route.bo.SeamlessRouteInput;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Map;

/**
 * @author jiangweifeng
 * @date
 * @description 无缝借款路由实现类
 */
@Slf4j
@Service
public class SeamlessRouteServiceImpl extends AbstractRoute implements ISeamlessRouteService {

    @Autowired
    private DecisionClientService decisionClientService;

    @Override
    public AssetBankBo doRoute(SeamlessRouteInput input) {
        Map<String, Object> routeFacts = input.getRouteFacts();
        if (routeFacts == null) {
            routeFacts = getRouteFacts(input);
        }
        return doSeamlessRoute(routeFacts);
    }

    @Override
    public Map<String, Object> getRouteFacts(SeamlessRouteInput input) {

        long getRouteFactsStart = System.currentTimeMillis();
        //优化并行获取输入项
        // 获取路由facts
        Map<String, Object> routeFacts = super.getRouteFacts(input.getUid());

        log.info("并行获取输入项时间, {}, {}", System.currentTimeMillis() - getRouteFactsStart, ParameterThreadLocal.getRequestId());

        String bizType = null;
        if (input.getBizType() != null) {
            bizType = input.getBizType().name();
        }

        if (!Strings.isNullOrEmpty(input.getProduct())) {
            routeFacts.put("product", input.getProduct());
        }

        //随借随还资格输入项
        routeFacts.put("hasRepayAnyQualification", isCanRepaymentAny(input.getUid(), bizType));

        // 一键贷二期借款的时候，需要借款金额和期数作为数据项，进行放款银行选择
        if (null != input.getLendAmount()) {
            routeFacts.put("lendAmount", input.getLendAmount());
        }
        if (null != input.getStage()) {
            routeFacts.put("lendStage", input.getStage());
        }

        if (BooleanUtils.isTrue(input.getTtNoCredit())) {
            routeFacts.put("ttNoCredit", input.getTtNoCredit() + "");
        }

        routeFacts.put("preLoan", String.valueOf(LEUtils.nvl(input.getPreLoan(), Boolean.FALSE)));

        routeFacts.put("lendRootRouteKey", "SEAMLESS_LEND_ROUTE");

        routeFacts.put("bankUnavailable", "false");

        routeFacts.put("exludedLendBanks", "");

        addCustomizedParams(routeFacts, input.getUid(), bizType, LendSourceService.transferToAlias(input.getLendSource()), input.getFirstLend());

        // 前端路由参数透传到后端
        addExtFieldParams(routeFacts, input.getExtField());
        routeFacts.put(LendengineConstants.DECISIONFLOW_BIZSERIAL, input.getBizSerial());
        return routeFacts;
    }

    /**
     * 前端路由参数过滤后透传到后端,过滤后的key在routeFacts，以routeFacts为主,以防止前端乱透传参数
     *
     * @param routeFacts
     * @param extField
     */
    private void addExtFieldParams(Map<String, Object> routeFacts, Map<String, Object> extField) {
        getFunctions().extFieldParamsToRoute(routeFacts, extField);
    }

    /**
     * 执行无缝路由
     *
     * @param routeFacts
     * @return
     */
    @Override
    public AssetBankBo doSeamlessRoute(Map<String, Object> routeFacts) {
        try {
            String result = null;

            DecisionRouteResp decisionRouteResp = decisionClientService.doRouteWithPathInfo(DecisionRouteReq.builder()
                    .routeKey(DecisionRouteKey.SEAMLESS_LEND_ROUTER_KEY)
                    .facts(routeFacts)
                    .notMatchList(new ArrayList<>())
                    .build());

            log.info("SEAMLESS_LEND_ROUTE facts is {}", JSON.toJSONString(routeFacts));

            if (decisionRouteResp != null) {
                result = decisionRouteResp.getRouteResult();
            }

            if ("BLOCKED".equals(result)) {
                return AssetBankBo.builder().assetBank(null).assetProductId(null).blocked(true).build();
            }
            if (StringUtils.isNotEmpty(result) && !"END".equals(result)) {
                // 无缝路由有结果
                BankEnum bank = lendengineFunctions.mappingBank(result);
                if (null == bank) {
                    LELogger.getInstance().logWarn("无法根据路由的结果匹配到资方, routeResult: %s", result);
                    return null;
                }
                return AssetBankBo.builder().assetBank(bank.name()).assetProductId(result).blocked(false).build();
            }
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "执行无缝路由异常");
        }
        return null;
    }


}
