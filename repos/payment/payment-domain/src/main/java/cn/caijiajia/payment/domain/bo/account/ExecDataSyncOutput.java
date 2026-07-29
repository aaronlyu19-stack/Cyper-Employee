package cn.caijiajia.payment.domain.bo.account;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExecDataSyncOutput {
    /**
     * 交易结果
     */
    private TransResultStatus transResultStatusEnum;
    /**
     * 渠道返回的code , 数字类型
     */
    private String code;
    /**
     * 渠道返回的描述
     */
    private String msg;
    /**
     * 当前页码
     */
    private int currentPage;
    /**
     * 是否有下一页
     */
    private boolean hasNextPage;
}
