package cn.caijiajia.channelcore.difference.fql.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2023-03-29 11:46 上午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlCreditResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 7740111008731664657L;
    /**
     * 授信id
     */
    private String creditFlowId;

    /**
     * 发起授信是否成功
     */
    private Integer isApplySuccess;

    /**
     * 授信失败原因描述
     */
    private String applyFailedReason;

//    /**
//     * 合作方用户类型
//     */
//    private Integer partnerUserType;
}
