package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganApplyResponse  {
    private static final long serialVersionUID = 38501538437814289L;

    /**授信申请号 */
    private String outerCreditApplyNo;

    /**授信协议号 */
    private String creditContractNo;

    /**授信状态
     * 0	初始化
     * 1	处理中
     * 2	失败
     * 3	成功
     * 4	支用中
     * 5	已支用
     * 6	已撤销
     * 7	失效
     * 8	待验证
     *
     * */
    private String status;

    /**结果码 失败时必填 */
    private String resultCode;

    /**结果描述 失败时必填*/
    private String resultMsg;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefusalReason {
        private String code;

        private String message;
    }


}
