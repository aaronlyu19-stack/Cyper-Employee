package cn.caijiajia.channelcore.difference.skzx.entity.notify;

import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxCreditInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxProductInfo;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 额度&产品变更通知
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
public class SkzxChangeCreditProductNotifyReq extends RestFulRequestBody {

    private static final long serialVersionUID = 8182804819173749823L;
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
     * 变更时间
     * yyyyMMddHHmmss
     */
    private String changeTime;
    /**
     * 授信信息
     */
    private SkzxCreditInfo creditInfo;
    /**
     * 产品信息列表
     */
    private List<SkzxProductInfo> productInfoList;
}
