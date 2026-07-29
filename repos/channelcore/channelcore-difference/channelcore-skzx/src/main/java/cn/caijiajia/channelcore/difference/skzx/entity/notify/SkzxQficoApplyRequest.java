package cn.caijiajia.channelcore.difference.skzx.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 360数科智信信用分评估申请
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
public class SkzxQficoApplyRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1436846167582777202L;
    /**
     * 申请单号
     */
    private String qficoApplyNo;
    /**
     * 姓名
     */
    private String name;
    /**
     * 手机
     */
    private String mobile;
    /**
     * 身份证号
     */
    private String idCardNo;
    /**
     * 业务类型
     * credit-授信
     * loan-借款
     */
    private String type;
    /**
     * 业务流水号
     * 授信提交时的流水号
     */
    private String businessNo;
}
