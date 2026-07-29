package cn.caijiajia.channelcore.difference.tcfq.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


/**
 * <pre>
 * 其他扩展信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqExtendInfo extends RestFulRequestBody {
    private static final long serialVersionUID = 2696594270850100385L;

    /**
     * 申请人lbs是否与商户lbs一致
     */
    private String lbsIsAccord;
    /**
     * 是否内部负面名单客户
     */
    private String isNegative;
    /**
     * 客户历史申请次数
     */
    private Integer historyApplyNum;
    /**
     * 当前用户申请时，对应商户id在近7日/近3日/当日/近3小时/近1小时关联申请用户数个数
     */
    private Integer relevanceMerIdNum;
    /**
     * 当前用户申请时，对应营业员id在近7日/近3日/当日/近3小时/近1小时关联申请用户数个数
     */
    private Integer relevanceSalesManNum;
}
