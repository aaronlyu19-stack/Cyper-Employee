package cn.caijiajia.payment.domain.bo.account;

import cn.caijiajia.payment.common.enums.TaskStatusEnum;
import com.github.pagehelper.PageInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryAccountDataOutput<T> {

    /**
     * 账户信息
     */
    private AccountInfoBo accountInfoBo;
    /**
     * 数据
     */
    private PageInfo<T> dataPageInfo;
    /**
     * 任务状态
     */
    private TaskStatusEnum taskStatusEnum;
    /**
     * 错误信息
     */
    private String message;

}
