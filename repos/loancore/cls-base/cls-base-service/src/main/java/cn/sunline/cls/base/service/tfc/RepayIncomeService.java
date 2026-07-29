package cn.sunline.cls.base.service.tfc;

import cn.sunline.cls.base.facility.query.arch.ClsTermQueryService;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomePlanTrial;
import cn.sunline.common.StringUtils;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.avro.data.Json;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author : wangzhicheng
 * @create 2023/5/16 5:28 PM
 */
@Component
public class RepayIncomeService {

    private Logger log = LoggerFactory.getLogger(RepayIncomeService.class);

    @Autowired
    private ClsTermQueryService clsTermQueryService;

    /**
     * 获取入账明细金额
     * @param list
     * @param type
     * @return
     */
    public Map<String, Map<String, BigDecimal>> convertTermAmount(List<List<IncomeOrderTrial>> list, String type){
        String termList = JSON.toJSONString(list);
        log.debug("convertTermAmount list:{}", termList);
        Map<String, Map<String, BigDecimal>> map = new HashMap<>();
        for (List<IncomeOrderTrial> incomeOrderTrials : list) {
            for (IncomeOrderTrial incomeOrderTrial : incomeOrderTrials) {
                Map<String, BigDecimal> map1 = new HashMap<>();
                if (CollectionUtils.isEmpty(incomeOrderTrial.getIncomePlanTrialList())){
                    RespCode.E_001.exception("入账分期明细不能为空");
                }
                for (IncomePlanTrial incomePlanTrial : incomeOrderTrial.getIncomePlanTrialList()) {
                    if (StringUtils.isBlank(incomePlanTrial.getTermId())){
                        RespCode.E_001.exception("期供流水号不能为空");
                    }
                    if (Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap())){
                        RespCode.E_001.exception("余额成分入账分期明细不能为空");
                    }
                    if (Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(type))){
                        continue;
                    }
                    if (Objects.nonNull(map1.get(incomePlanTrial.getTermId()))){
                        BigDecimal amount = incomePlanTrial.getAdjustAmountInfoMap().get(type).getPostValue().add(map1.get(incomePlanTrial.getTermId()));
                        map1.put(incomePlanTrial.getTermId(), amount);
                    }else {
                        map1.put(incomePlanTrial.getTermId(), incomePlanTrial.getAdjustAmountInfoMap().get(type).getPostValue());
                    }
                }
                if (MapUtils.isNotEmpty(map1)){
                    map.put(incomeOrderTrial.getBillNo(), map1);
                }
            }
        }
        String mapLog = JSON.toJSONString(map);
        log.info("convertTermAmount map:{}", mapLog);
        return map;
    }

    /**
     * 校验订单与分期应还本金是否一致
     * @param map
     * @param clsLoans
     */
    public void checkBillPrincipal(Map<String, Map<String, BigDecimal>> map, List<ClsLoan> clsLoans){
        //根据订单查询所有期供
        Map<String, List<ClsTerm>> termMapByBillNos = clsTermQueryService.queryTermMapByBillNos(clsLoans);

        String mapLog = JSON.toJSONString(map);
        String clsLoansLog = JSON.toJSONString(clsLoans);
        log.debug("checkBillPrincipal map:{}, termMapByBillNos:{}", mapLog, clsLoansLog);

        for (ClsLoan clsLoan : clsLoans) {
            if (Objects.isNull(map.get(clsLoan.getBillNo()))){
                continue;
            }
            //分期总应还本金
            BigDecimal termTotalPrincipal = new BigDecimal(0);
            Map<String, BigDecimal> termPrincipalMap = map.get(clsLoan.getBillNo());
            List<ClsTerm> clsTermList = termMapByBillNos.get(clsLoan.getBillNo());
            for (ClsTerm clsTerm : clsTermList) {
                if (Objects.isNull(termPrincipalMap.get(clsTerm.getTermId()))){
                    termTotalPrincipal = termTotalPrincipal.add(clsTerm.getSchdPrin());
                }else {
                    termTotalPrincipal = termTotalPrincipal.add(termPrincipalMap.get(clsTerm.getTermId()));
                }
            }
            log.debug("loanPrin:{}, termTotalPrin:{}", clsLoan.getLoanPrin(), termTotalPrincipal);
            //校验订单应还本金和分期应还本金
            if (clsLoan.getLoanPrin().compareTo(termTotalPrincipal) != 0){
                RespCode.E_052.exception(String.format("订单与分期应还本金不一致,订单应还本金:%s,分期应还本金:%s", clsLoan.getLoanPrin(), termTotalPrincipal));
            }
        }
    }

}
