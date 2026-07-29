package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.filegw.BaseFileGwRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * 账户文件
 *
 * @author: wuqingwu
 * @create: 2025/05/13 15:31
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountFileRequest extends BaseFileGwRequest {

    /**
     * 文件网关扩展表单字段
     */
    @NotNull(message = "extFormField不能为空")
    private AccountFileRequest.ExtFormField extFormField;

    /**
     * 文件网关扩展信息
     */
    @Setter
    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ExtFormField {

        /**
         * 文件名称
         */
        private String fileName;

    }
}
