package cn.caijiajia.channelcore.service.bo.credit;

import lombok.*;
import lombok.experimental.Tolerate;

import java.util.List;

/**
 * @author xun.wang
 * @description CreditResultParamFunction
 * @date 2020/9/21 11:37 上午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
public class DefaultCreditResultNotifyBo extends CreditResultNotifyBo{
	private static final long serialVersionUID = 324856575763954208L;

	private String userId;//合作方用户ID

    private String applyNo;//申请请求流水号

    private Integer maxAmount;//最大申请金额

    private Integer minAmount;//最小申请金额

    private Integer rangeAmount;//   颗粒度

    private Integer loanUnit;//借款期限单位

    private List<Integer> loanTerm;//借款期限单位 1：日、2：月

    private List<Float> loanRate;//费率(%)

    private Long approvalTime;//授信通过时间戳

    @Tolerate
    public DefaultCreditResultNotifyBo(){

    }
}
