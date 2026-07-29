package cn.caijiajia.loancore.component.service.deduct;


import cn.caijiajia.loancore.common.req.DeductInfo;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO;
import cn.caijiajia.loancore.component.bo.repay.DeductBO;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@Service
public class DeductService {
    public static final String DEDUCT_CODE = "9020";
    public static final String SHARE_CODE = "9022";
    public static final String COMPENSATE_DEDUCT_CODE = "9030";
    public static final String BUYBACK_DEDUCT_CODE = "9032";

    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;

    /**
     * 扣款入账
     * @param deductBO 扣款业务对象
     * @return 生成的流水记录列表
     */
    public List<LoanCodeDO> deductIncome(DeductBO deductBO) {
        // 获取系统日期
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        LocalDateTime bizDate = LocalDateUtil.nowWithTargetDate(systemStatusDO.getBusinessDate());
        List<LoanCodeDO> loanCodeDOS = Lists.newArrayList();

        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = ObjectUtils.defaultIfNull(deductBO.getLoanCodeConfigMap(), loanCodeRepositoryProxy.queryLoanCodeConfigMap());
        deductBO.getDeductInfoList().forEach(it -> loanCodeDOS.addAll(buildLoanCodeDO(deductBO, it, bizDate,loanCodeConfigMap)));
        loanCodeRepositoryProxy.saveLoanCode(loanCodeDOS);
        return loanCodeDOS;
    }


    private List<LoanCodeDO> buildLoanCodeDO(DeductBO deductBO, DeductInfo deductInfo, LocalDateTime bizDate, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap) {
        LocalDateTime deductTime = deductInfo.getDeductSuccessTime()
                .toInstant().atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        LoanCodeExtraInfoBO deductExtBo = new LoanCodeExtraInfoBO();
        deductExtBo.setDeductWayEnum(deductInfo.getDeductWayEnum().name());
        deductExtBo.setDeductChannel(deductInfo.getDeductChannel());
        deductExtBo.setDeductMerchantNo(deductInfo.getDeductMerchantNo());
        deductExtBo.setDeductBizSerialNo(deductInfo.getDeductBizSerialNo());
        deductExtBo.setDeductShareSubject(deductInfo.getDeductShareSubject());

        List<LoanCodeDO> deductLoan = Lists.newArrayList();
        LoanEventEnum eventEnum = Indicator.isTrue(deductBO.getCompensateDeduct()) ? LoanEventEnum.REPAY_COMPENSATE : LoanEventEnum.DEDUCT;
        String deductLoanCode = getDeductLoanCode(deductBO);
        deductLoan.add(buildDeductCode(deductBO, deductInfo, deductExtBo, deductTime, bizDate, loanCodeConfigMap.get(deductLoanCode), eventEnum));
        if (deductInfo.getDeductShareAmount() != null && deductInfo.getDeductShareAmount() > 0) {
            deductLoan.add(buildDeductShareCode(deductBO.getUid(), deductInfo, deductExtBo, deductTime, bizDate,loanCodeConfigMap.get(SHARE_CODE).get(0)));
        }
        return deductLoan;
    }

    private static String getDeductLoanCode(DeductBO deductBO) {
        if (Indicator.isTrue(deductBO.getBuybackDeduct())) {
            return BUYBACK_DEDUCT_CODE;
        }
        if (Indicator.isTrue(deductBO.getCompensateDeduct())) {
            return COMPENSATE_DEDUCT_CODE;
        }
        return DEDUCT_CODE;
    }

    private LoanCodeDO buildDeductCode(DeductBO deductBO,
                                       DeductInfo deductInfo,
                                       LoanCodeExtraInfoBO deductExtBo,
                                       LocalDateTime deductTime, LocalDateTime bizDate, List<LoanCodeConfigDO> loanCodeConfigDOs, LoanEventEnum eventEnum) {
        LoanCodeConfigDO loanCodeConfigDO = loanCodeConfigDOs.get(0);
        LoanCodeDO loanCodeDO = LoanCodeDO.builder()
                .loanCodeId(SimpleUUIDUtils.generator())
                .bizSerial(deductInfo.getDeductBizSerialNo())
                .uid(deductBO.getUid())
                .amount(deductInfo.getDeductAmount())
                .loanCode(loanCodeConfigDO.getLoanCode())
                .loanCodeName(loanCodeConfigDO.getLoanCodeName())
                .sendAccounting(Indicator.N)
                .event(eventEnum.name())
                .balanceComponent(LoanCodeGenerateService.VIRTUAL_COMPONENT_AMOUNT)
                .tradeDate(deductTime)
                .incomeDate(bizDate)
                .productCd("")
                .extraInfo(JSON.toJSONString(deductExtBo))
                .build();
        if (deductBO.getLoanDO() !=null){
            LoanCodeUtils.buildCodeWithLoan(loanCodeDO,deductBO.getLoanDO());
        }
        if (deductBO.getTermDO() != null) {
            LoanCodeUtils.buildCodeWithTerm(loanCodeDO, deductBO.getTermDO());
        }
        return loanCodeDO;
    }

    private LoanCodeDO buildDeductShareCode(String uid,
                                            DeductInfo deductInfo,
                                            LoanCodeExtraInfoBO deductExtBo,
                                            LocalDateTime deductTime, LocalDateTime bizDate, LoanCodeConfigDO loanCodeConfigDO) {
        return LoanCodeDO.builder()
                .loanCodeId(SimpleUUIDUtils.generator())
                .bizSerial(deductInfo.getDeductBizSerialNo())
                .uid(uid)
                .amount(deductInfo.getDeductShareAmount())
                .loanCode(loanCodeConfigDO.getLoanCode())
                .loanCodeName(loanCodeConfigDO.getLoanCodeName())
                .event(LoanEventEnum.DEDUCT.name())
                .sendAccounting(Indicator.N)
                .balanceComponent(LoanCodeGenerateService.VIRTUAL_COMPONENT_AMOUNT)
                .tradeDate(deductTime)
                .incomeDate(bizDate)
                .productCd("")
                .extraInfo(JSON.toJSONString(deductExtBo))
                .build();
    }
}
