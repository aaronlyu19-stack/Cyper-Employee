package cn.caijiajia.customercenter.operation.bo.close;

import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：内部校验领域校验结果
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SystemCheckResult {

    /**
     * 校验系统类型
     */
    private InternalCheckSystemEnum systemType;
    
    /**
     * 是否允许注销
     */
    private boolean passed;

    /**
     * 异常信息
     */
    private Throwable error;
    
    /**
     * 该系统返回的校验详情（部分字段）
     */
    private CloseCheckDetail detail;

    /**
     * 标记校验通过
     */
    public void markAsPassed() {
        this.passed = true;
    }

    /**
     * 校验执行成功时，标记校验不通过并设置详情
     * @param detail 校验详情
     */
    public void markAsNotPassed(CloseCheckDetail detail) {
        this.passed = false;
        this.detail = detail;
    }

    /**
     * 标记校验失败状态
     * @param error 异常信息
     */
    public void markAsFailed(Exception error) {
        this.passed = false;
        this.error = error;
    }


}