package cn.caijiajia.customercenter.customer.datafix.check;

import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.common.bizflow.IExceptionContext;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户中心数据校验上下文
 *
 * @author 付晓飞
 * @date 2025/4/1 15:34
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDataCheckContext implements IExceptionContext {

    /**
     * 最小id
     */
    private long minId;

    /**
     * 最大id
     */
    private long maxId;

    /**
     * 处理类型
     */
    private String checkType;

    /**
     * 创建客户的场景，主营进件、主营重申、渠道进件等
     */
    protected SceneEnum scene;

    /**
     * 流水号
     */
    protected String bizSerial;

    /**
     * 请求原因
     */
    protected String reason;

    /**
     * 客户信息(流程中可变)
     */
    private CustomerMainInfo customerMainInfo;

    /**
     * 异常
     */
    private Exception exception;

    @Override
    public Exception getException() {
        return exception;
    }

    @Override
    public void setException(Exception exception) {
        this.exception = exception;
    }

}
