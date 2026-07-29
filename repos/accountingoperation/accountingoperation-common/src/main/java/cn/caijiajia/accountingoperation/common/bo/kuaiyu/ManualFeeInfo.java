package cn.caijiajia.accountingoperation.common.bo.kuaiyu;

import cn.caijiajia.loanutil.bo.CardBo;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * date 2019/11/8
 * time 下午5:06
 *
 * @author lilongsheng
 */
@Getter
@Setter
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class ManualFeeInfo {

    private String uid;

    private String bizSerial;

    private String orderNo;

    private Integer stage;

    private String deductCard;

    private String status;

    private String statusDesc;

    private Integer amount;

    private String feeType;

    private String feeWay;

    private String extend;

    private String bank;

    /**
     * 扣款创建时间
     * yyyy-MM-dd
     */
    private Date loanFeeCreatedTime;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 姓名
     */
    private String name;

    /**
     * 身份证号
     */
    private String idNo;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 服务费扣款卡列表
     */
    private List<CardBo> loanFeePayCardList;

}
