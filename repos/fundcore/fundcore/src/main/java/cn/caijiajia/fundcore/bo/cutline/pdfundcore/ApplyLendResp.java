package cn.caijiajia.fundcore.bo.cutline.pdfundcore;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.Map;

/**
 * 断直连放款申请结果
 *
 * @author chenyeting
 * @date 2022-11-21
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplyLendResp {

    /**
     * 放款状态	放款失败：FAILED 放款中：UNKNOWN 放款成功： SUCCESS
     */
    private String orderStatus;
    /**
     * 审核状态	审核通过：PASS 未通过：UNPASS
     */
    private String auditStatus;
    /**
     * 放款成功日期
     */
    private Date bizDate;
    /**
     * 放款成功金额
     */
    private int amount;
    /**
     * 放款卡
     */
    private String lendCardNo;
    /**
     * 描述	放款失败必填
     */
    private String message;

    /**
     * 三审策略结果
     **/
    private Map<String, Object> auditParam;
}
