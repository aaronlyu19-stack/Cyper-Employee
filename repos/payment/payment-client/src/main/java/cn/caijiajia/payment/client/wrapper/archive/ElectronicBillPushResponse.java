package cn.caijiajia.payment.client.wrapper.archive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 电子回单推送档案系统响应
 *
 * @author Chongming Zhou
 */
@Data
@NoArgsConstructor
@AllArgsConstructor

public class ElectronicBillPushResponse {

    /**
     * 结果，"true" 表示成功
     */
    private String result;

    /**
     * 消息
     */
    private String message;

    /**
     * 判断是否推送成功
     *
     * @return true 推送成功，false 推送失败
     */
    public boolean isSuccess() {
        return "true".equalsIgnoreCase(result);
    }

}
