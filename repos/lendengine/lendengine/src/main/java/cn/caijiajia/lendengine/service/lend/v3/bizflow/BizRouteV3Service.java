package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendV3AdGrayTransSwitch;
import cn.caijiajia.lendengine.common.constant.LendNodeName;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;

@Service
public class BizRouteV3Service extends BizFlowLendService {

    Logger logger = LoggerFactory.getLogger(BizRouteV3Service.class);


    @Autowired
    LendRouteV3FunctionService functionService;

    @Override
    public String getBizNodeName() {
        return "路由驱动节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        setLendRouteBizSerial(processContext, context);
        routeProcess(processContext, context);
        return createSuccessProcessResult();
    }


    public void routeProcess(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, Object> facts = processContext.getFacts();
        initProcessPara(processContext, context);
        switch (context.getLendRouteBoV3().getLendRouteWay()) {
            case OUT_ST:
                routeSt(processContext, context, facts);
                break;
            case OUT_AD:
                facts.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_AD);
                break;
            case POLL:
                facts.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_FULL);
                break;
            case TEST:
                facts.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_TEST);
                break;
            case OUT_PL:
                facts.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_PL);
                break;
            default:

        }
        context.setProcess(String.valueOf(facts.get(LendRouteV3Constants.PROCESS_KEY)));
        processContext.getFacts().put(LendRouteV3Constants.PROCESS_ROUTE_WAY_KEY, context.getLendRouteBoV3().getLendRouteWay().name());
    }

    private void initProcessPara(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        initTestCasePara(context);
        initAdGrayPara(processContext, context);
    }

    private void initAdGrayPara(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        try {
            processContext.getFacts().put(LendRouteV3Constants.AD_ROUTE_WAY, LendRouteV3Constants.ROUTER_GRAY_YD);
            LendV3AdGrayTransSwitch lendV3AdGrayTransSwitch = configs.getLendEngineConfig().getLendV3AdGrayTransSwitch();
            if (!ObjectUtils.isEmpty(lendV3AdGrayTransSwitch)) {
                Map<String, LendV3AdGrayTransSwitch.RouteWay> routeWayMap = lendV3AdGrayTransSwitch.getSwitchConfig();
                // sparkling策略 和 rooter准入的控制
                LendV3AdGrayTransSwitch.RouteWay spWay = routeWayMap.get(LendRouteV3Constants.ROUTER_GRAY_SP);
                LendV3AdGrayTransSwitch.RouteWay decisionWay = routeWayMap.get(LendRouteV3Constants.ROUTER_GRAY_DECISION);
                String firstLetterUid = context.getLendRouteBoV3().getUid().substring(0, 1);
                if (!ObjectUtils.isEmpty(spWay) && spWay.isFlag()) {
                    if (StringUtils.isEmpty(spWay.getUidStartWith()) || spWay.getUidStartWith().contains(firstLetterUid)) {
                        processContext.getFacts().put(LendRouteV3Constants.AD_ROUTE_WAY, LendRouteV3Constants.ROUTER_GRAY_SP);
                    }
                } else if (!ObjectUtils.isEmpty(decisionWay) && decisionWay.isFlag()) {
                    if (StringUtils.isEmpty(decisionWay.getUidStartWith()) || decisionWay.getUidStartWith().contains(firstLetterUid)) {
                        processContext.getFacts().put(LendRouteV3Constants.AD_ROUTE_WAY, LendRouteV3Constants.ROUTER_GRAY_DECISION);
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("initAdGrayPara account exception");
            processContext.getFacts().put(LendRouteV3Constants.AD_ROUTE_WAY, LendRouteV3Constants.ROUTER_GRAY_YD);
        }
    }

    private void initTestCasePara(LendRouteContextV3 context) {
        KafkaTrackUtil.startNode(context.getLendRouteBoV3().getCostTrackBizId(), LendNodeName.DO_WHITE_LIST_NODE);
        Map<String, String> map = functionService.testCaseMagic(context);
        if (MapUtils.isNotEmpty(map)) {
            context.getLendRouteV3Resp().setAssetProductId(MapUtils.getString(map, LendRouteV3Constants.TEST_ASSET_BANK));
            context.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.TEST);
        }
        KafkaTrackUtil.sendCostTimeNode(context.getLendRouteBoV3().getCostTrackBizId(),
                LendNodeName.DO_WHITE_LIST_NODE, context.getLendRouteBoV3());
    }

    private void routeSt(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context, Map<String, Object> facts) {
        try {
            String cacheValue = functionService.getAdmissionBankCache(context);
            if (StringUtils.isEmpty(cacheValue)) {
                facts.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_FULL);
            }
            List<String> bankList = JSON.parseObject(cacheValue, new TypeReference<List<String>>() {
            });
            if (CollectionUtils.isNotEmpty(bankList)) {
                context.getFundInfoV3().setProcessAfterAdmission(bankList);
                facts.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_ST);
                facts.put(LendRouteV3Constants.ST_HIT_CACHE_KEY, true);
            } else {
                facts.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_FULL);
                facts.put(LendRouteV3Constants.ST_HIT_CACHE_KEY, false);
            }
            context.getFundInfoV3().setStFlag(true);
        } catch (Exception e) {
            facts.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_FULL);
            facts.put(LendRouteV3Constants.ST_HIT_CACHE_KEY, false);
            logger.warn("BizRouteV3Service.routeProcess is error! ", e);
        }
    }

    /**
     * 设置借贷路由业务序列号
     * <p>
     * 本方法旨在从流程上下文中提取借贷路由业务键，并将其设置到借贷路由上下文中
     * 此操作的前提是流程上下文中的事实信息不为空，并且包含'lendRouteBizKey'键
     *
     * @param processContext 流程上下文，包含借贷路由的各种信息和状态
     * @param context        借贷路由上下文，用于本次流程的具体业务逻辑
     */
    private void setLendRouteBizSerial(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        // 检查流程上下文中的事实信息是否为空，如果为空则不进行后续操作
        if (MapUtils.isEmpty(processContext.getFacts())) {
            return;
        }
        context.setLendRouteBizSerial(String.valueOf(processContext.getFacts().get("lendRouteBizKey")));
    }


}
