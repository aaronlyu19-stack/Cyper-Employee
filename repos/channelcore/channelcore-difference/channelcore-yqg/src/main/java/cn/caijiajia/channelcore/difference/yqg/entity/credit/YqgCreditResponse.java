package cn.caijiajia.channelcore.difference.yqg.entity.credit;

import cn.caijiajia.channelcore.difference.yqg.constants.access.AccessRejectReason;
import cn.caijiajia.channelcore.difference.yqg.constants.access.AccessStatus;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * <pre>
 * 洋钱罐进件响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YqgCreditResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -403230941677851161L;
    /**
     * 机构授信编号
     */
    @JSONField(name = "agency_credit_no")
    private String agencyCreditNo;
}
