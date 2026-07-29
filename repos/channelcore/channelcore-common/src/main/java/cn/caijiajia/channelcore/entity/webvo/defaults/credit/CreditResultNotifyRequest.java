package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import java.util.List;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * @author xun.wang
 * @description CreditResultNotifyRequest
 * @date 2020/7/21 10:46 上午
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditResultNotifyRequest  extends RestFulRequestBody {
	private static final long serialVersionUID = -1391022832185560028L;

	private String userId;//合作方用户ID

    private String applyNo;//申请请求流水号

    private String result;//授信结果-S:授信成功 F:授信拒绝 P:授信中 U:未知

    private String reasonCode;////结果码

    private String reasonMsg;//

    private String maxAmount;//最大申请金额

    private Integer minAmount;//        Integer

    private Integer rangeAmount;//颗粒度-单位：分，颗粒度是10000

    private Integer loanUnit;//借款期限单位-1：日、2：月

    private List<Integer> loanTerm;//借款可选期限

    private List<Long> loanRate;//费率(%)-    费率，同期数返回，每期对应[20.99,20.99,20.99]

    private Long approvalTime;//授信通过时间戳

}
