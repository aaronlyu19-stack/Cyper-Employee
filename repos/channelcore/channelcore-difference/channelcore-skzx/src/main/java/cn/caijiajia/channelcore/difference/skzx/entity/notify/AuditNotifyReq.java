package cn.caijiajia.channelcore.difference.skzx.entity.notify;

import cn.caijiajia.channelcore.difference.skzx.constants.credit.CreditReasonCode;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.CreditResult;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxCreditInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxProductInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 授信结果通知
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuditNotifyReq extends RestFulRequestBody {

    private static final long serialVersionUID = 6330457119513209433L;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 申请单号
     */
    private String creditApplyNo;
    /**
     * 合作方申请单号
     */
    private String partnerCreditNo;
    /**
     * 审核状态
     * @see CreditResult
     */
    private String status;
    /**
     * 审核状态时间
     * yyyyMMddHHmmss
     */
    private String statusTime;
    /**
     * 结果码
     * @see CreditReasonCode
     */
    private String resultCode;
    /**
     * 结果描述
     */
    private String resultMsg;
    /**
     * 拒绝时效
     */
    private String rejectPeriod;
    /**
     * 授信信息
     */
    private SkzxCreditInfo creditInfo;
    /**
     * 产品信息列表
     */
    private List<SkzxProductInfo> productInfoList;
}
