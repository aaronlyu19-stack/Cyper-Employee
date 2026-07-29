package cn.caijiajia.loancore.component.gateway;

import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.loanlog.LoanLogBO;
import cn.caijiajia.loancore.component.bo.loanlog.SubLoanLogBo;
import cn.caijiajia.loancore.component.config.AppBizProperties;
import cn.caijiajia.loancore.component.gateway.standingbook.StandingBookGateway;
import cn.caijiajia.loancore.component.mapper.StandingBookMapper;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;
import cn.caijiajia.standingbook.common.req.PushSelfStageOrderReq;
import cn.caijiajia.standingbook.common.req.SelfStageOrder;
import cn.caijiajia.standingbook.common.req.tradecode.TradeCodeReqWrap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class StandingBookGatewayProxy {
    private static final String TRADE_TYPE = "CREDIT";
    @Autowired
    private StandingBookGateway standingBookGateway;
    @Autowired
    private AppBizProperties appBizProperties;
    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private StandingBookMapper standingBookMapper;

    public boolean sendLoanCode(List<LoanCodeDO> loanCodeDOS) {
        if (CollectionUtils.isEmpty(loanCodeDOS)) {
            return true;
        }
        Map<String, SubLoanDO> subLoanMap = getSubLoanMap(loanCodeDOS);

        Map<String, LoanDO> loanMap = getLoanMap(loanCodeDOS,subLoanMap);
        TradeCodeReqWrap tradeCodeReqWrap = new TradeCodeReqWrap();
        tradeCodeReqWrap.setPlatform(appBizProperties.getStandingBookPlatform());
        tradeCodeReqWrap.setTradeType(TRADE_TYPE);
        List<TradeCodeReqWrap.TradeCodeReq> codeReqs = loanCodeDOS.stream().map(it -> {
            SubLoanDO  subLoanDO = null;
            LoanDO loan = null;
            if (StringUtils.isNotEmpty(it.getBillNo())) {
                if (LoanTypeEnum.JOINT_LOAN_SUB.name().equals(it.getLoanType())) {
                    subLoanDO = subLoanMap.get(it.getBillNo());
                    loan = loanMap.get(subLoanDO.getMainBillNo());
                }else {
                    loan = loanMap.get(it.getBillNo());
                }
            }
            return standingBookMapper.convertTradeCodeReq(it, loan,subLoanDO);
        }).collect(Collectors.toList());
        tradeCodeReqWrap.setTradeCodes(codeReqs);
        standingBookGateway.sendLoanCode(tradeCodeReqWrap);
        return true;
    }

    /**
     * 获取LoanMap
     *
     * @param loanCodeDOS 交易码
     * @return
     */
    private Map<String, LoanDO> getLoanMap(List<LoanCodeDO> loanCodeDOS,Map<String, SubLoanDO> subLoanMap) {
        Map<String, List<LoanCodeDO>> loanCodeMap = loanCodeDOS.stream()
                .filter(loanCodeDO -> StringUtils.isNotEmpty(loanCodeDO.getBillNo()))
                .collect(Collectors.groupingBy(LoanCodeDO::getUid));
        if (MapUtils.isNotEmpty(loanCodeMap)) {
            List<LoanDO> loanDos = loanCodeMap.entrySet().stream()
                    .flatMap(entry -> {
                        Set<String> loanCodeSet = entry.getValue().stream()
                                .map(loanCodeDO -> {
                                    if (LoanTypeEnum.JOINT_LOAN_SUB.name().equals(loanCodeDO.getLoanType())) {
                                       return subLoanMap.get(loanCodeDO.getBillNo()).getMainBillNo();
                                    }
                                    return loanCodeDO.getBillNo();
                                }).collect(Collectors.toSet());
                        return loanQueryService.findLoan(entry.getKey(), Lists.newArrayList(loanCodeSet)).stream();
                    })
                    .collect(Collectors.toList());
            return loanDos.stream().collect(Collectors.toMap(LoanDO::getBillNo, Function.identity()));
        }
        return Maps.newHashMap();

    }

    /**
     * 获取LoanMap
     *
     * @param loanCodeDOS 交易码
     * @return 子订单
     */
    private Map<String,SubLoanDO> getSubLoanMap(List<LoanCodeDO> loanCodeDOS) {
        Map<String, List<LoanCodeDO>> loanCodeMap = loanCodeDOS.stream()
                .filter(loanCodeDO -> LoanTypeEnum.JOINT_LOAN_SUB.name().equals(loanCodeDO.getLoanType()))
                .collect(Collectors.groupingBy(LoanCodeDO::getUid));
        List<SubLoanDO> subLoanDOS = loanCodeMap.entrySet().stream()
                .flatMap(entry -> {
                    Set<String> subBillNos = entry.getValue().stream().map(LoanCodeDO::getBillNo).collect(Collectors.toSet());
                    List<SubLoanDO> subLoanList = loanQueryService.findSubLoanList(entry.getKey(), Lists.newArrayList(subBillNos));
                    if (CollectionUtils.isEmpty(subLoanList)) {
                        return null;
                    }

                    return subLoanList.stream();
                }).filter(Objects::nonNull).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(subLoanDOS)){
            return subLoanDOS.stream().collect(Collectors.toMap(SubLoanDO::getSubBillNo, Function.identity()));
        }
        return Maps.newHashMap();
    }

    /**
     * 批量推送台账
     *
     * @param loanLogBO 借据日志对象
     * @return 推送结果
     */
    public boolean sendLoanEvent(LoanLogBO loanLogBO) {
        List<SelfStageOrder> selfStageOrders = standingBookMapper.convertSelfStageOrderList(loanLogBO.getLoanLogs(), loanLogBO.getTermLogMap(),loanLogBO.getLoanDOMap());
        return standingBookGateway.sendLoanEvent(buildOrderReq(selfStageOrders));
    }

    /**
     * 子借据日志批量推送台账
     *
     * @param subLoanLogBo 子借据对象
     * @return 推送结果
     */
    public boolean sendLoanEvent(SubLoanLogBo subLoanLogBo) {
        List<SelfStageOrder> selfStageOrders = standingBookMapper.convertSelfStageOrderList(subLoanLogBo.getSubLoanLogs(), subLoanLogBo.getSubTermLogDoMap(),
                subLoanLogBo.getLoanLogDoMap(),subLoanLogBo.getSubLoanMap(),subLoanLogBo.getMainTermLogMa());
        return standingBookGateway.sendLoanEvent(buildOrderReq(selfStageOrders));
    }


    private PushSelfStageOrderReq buildOrderReq(List<SelfStageOrder> selfStageOrders) {
        PushSelfStageOrderReq req = new PushSelfStageOrderReq();
        req.setPlatform(appBizProperties.getStandingBookPlatform());
        req.setTradeType(TRADE_TYPE);
        req.setRequestSerial(SimpleUUIDUtils.generator());
        req.setSelfStageOrders(selfStageOrders);
        return req;
    }

}
