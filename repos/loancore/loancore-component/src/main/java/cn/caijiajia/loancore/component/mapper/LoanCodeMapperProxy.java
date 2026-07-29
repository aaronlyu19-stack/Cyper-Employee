package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * LoanCodeMapperProxy
 * @description: LoanCodeMapperProxy
 * @author: zfl
 * @create: 2025-08-29 18:27
 **/
@Component
public class LoanCodeMapperProxy {

    /**
     * 转换LoanChangeBO
     * @param loanBO loanBO
     * @param termChangeBOS termChangeBOS
     * @return LoanChangeBO
     */
    public LoanChangeBO transferLoanChangeBO(LoanBO loanBO, List<TermChangeBO> termChangeBOS) {
        return LoanChangeBO.builder()
                .billNo(loanBO.getBillNo())
                .mainBillNo(loanBO.getMainBillNo())
                .productCd(loanBO.getProductCd())
                .assetId(loanBO.getAssetId())
                .channel(loanBO.getChannel())
                .productCd(loanBO.getProductCd())
                .preCutDayExceedStatus(loanBO.getCutOverDueStage())
                .postCutDayExceedStatus(loanBO.getCutOverDueStage())
                .termChangeBOS(termChangeBOS).build();
    }
}
