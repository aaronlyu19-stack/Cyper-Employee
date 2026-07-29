package cn.caijiajia.hbloandeal.common.bo;


import lombok.*;

import java.util.Date;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnjoyPayInfoResp {
    //是否过审
    private boolean auditAccepted;

    //是否有还享花账户
    private boolean hasEnjoyPayAccount;

    //还享花额度
    private Integer availableEnjoyPayLimit;

    //用户是否在还享花灰度内
    private boolean showEnjoyPay;

    //是否有默认还款卡
    private boolean hasDefaultRepayCard;

    //在用户未审完的情况下，是否可以进入申请流程
    private boolean canInitiateApply;

    //用户当前申请审核状态
    private String auditStatus;

    //提示话术
    private String tips;

    //出账日
    private Date outAccountDate;

    //还款日
    private Date repayDate;

    // 判断是否需要身份证ocr认证
    private boolean needDsIdCardOcr = false;

    // 需要身份证ocr认证跳转的链接
    private String dsIdCardOcrUrl;
}
