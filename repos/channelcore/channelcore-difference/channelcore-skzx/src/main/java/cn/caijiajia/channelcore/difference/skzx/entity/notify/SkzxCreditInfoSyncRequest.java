package cn.caijiajia.channelcore.difference.skzx.entity.notify;

import cn.caijiajia.channelcore.difference.skzx.entity.vo.CompanyInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.UserInfoSync;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 360数科智信审核信息同步请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/23
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxCreditInfoSyncRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -3284105415554129657L;
    /**
     * 用户 ID
     */
    private String userId;
    /**
     * 申请单号
     */
    private String creditApplyNo;
    /**
     * 用户信息
     */
    private UserInfoSync userInfo;
    /**
     * 单位信息
     */
    private CompanyInfoSync companyInfo;
}
