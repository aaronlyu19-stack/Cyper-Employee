package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.util.List;

/**
 * 借据列表信息查询
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MsxjOrderListQueryRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 8785291098629486115L;
    //页码
    private Integer pageNumber = 0;

    //传入的申请单号
    private String applyNo;

    //每页结果数
    private Integer pageSize = 50;

    //查询类型
    private String type;

    //用户标识
    private String uniqueId;

    //提现流水号列表
    private List<LonaNoInfo> lonaNoInfoList;

    /**
     * 提现流水号
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LonaNoInfo {
        //提现流水号列表
        private String loanNo;

        //提现流水号列表
        private String partnerLoanNo;
    }
}
