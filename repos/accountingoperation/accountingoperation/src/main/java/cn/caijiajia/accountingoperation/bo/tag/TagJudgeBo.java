package cn.caijiajia.accountingoperation.bo.tag;

import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/18 10:03
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TagJudgeBo {

    private Integer stagePlan;

    private String bank;

    private String assetId;

    /**
     * 诉讼机构
     */
    private String litigationCompany;

    private String errorMsg;

    private String lendFundCode;

    private Integer buyBackAmount;

    //回购/受让金额
    private String transAmountObj;

    private Integer considerationRatio;

    //对价比例
    private String considerationRate;

    private String tagExtend;

    private List<LoanTermNewItemFeignV2> stagePlanList;

}
