package cn.caijiajia.hbloandeal.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 展期还款页面配置
 *
 * @author chenyeting
 * @date 2023/11/23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotaryContractInfoPageBo {

    /**
     * 人脸弹窗标题
     */
    private String faceTitle;

    /**
     * 弹窗内容文案
     */
    private String faceContent;
    /**
     * 弹窗描述
     */
    private String faceDesc;
    /**
     * 弹窗提示
     */
    private String prompt;
    /**
     * 按钮文字
     */
    private String btnText;

    /**
     * 展期总期数
     */
    private String negotiateStageSum;

    /**
     * 每月应还
     */
    private String monthlyAmount;

    /**
     * 协商还款金额
     */
    private String negotiateAmountDesc;

    /**
     * 减免金额
     */
    private String deductAmountDesc;
}