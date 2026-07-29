package cn.caijiajia.repayengine.service.repaymentbill.dto;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/12/9
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentBillDefinition {

    private String baseRepaymentBillNo;

    private Integer seq;

    private BankEnum assetBank;

    private String assetId;

    private String loanSubject;
    private String amcCode;

    private Map<String, List<StagePlanItem>> stagePlanByOrderMap;

    /**
     * 线下还款扣款明细
     */
    private List<DeductDetailInfo> deductDetailInfos;
}
