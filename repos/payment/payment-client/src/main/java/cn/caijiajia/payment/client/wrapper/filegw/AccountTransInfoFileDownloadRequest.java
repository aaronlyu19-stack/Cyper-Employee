package cn.caijiajia.payment.client.wrapper.filegw;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.ReflectionUtils;

import javax.validation.constraints.NotNull;
import java.lang.reflect.Field;

/**
 * 交易明细文件下载请求
 * @date: 2024-06-20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountTransInfoFileDownloadRequest extends BaseFileGwRequest {

    /**
     * 文件网关扩展表单字段
     */
    @NotNull(message = "extFormField不能为空")
    private AccountTransInfoFileDownloadRequest.ExtFormField extFormField;

    /**
     * 传给文件网关入参
     */
    @Data
    public static class ExtFormField{

        /**
         * 商户号
         */
        private String merchID;

        /**
         * 请求路径中参数
         */
        private String reqParamStr;

        /**
         * 对账日期
         */
        private String bizDateYMD;

        /**
         * 源文件请求参数拼接分隔符
         */
        public static final String REQ_PARAM_STR_SPLIT_KEY_CONSTANT = "-";

        /**
         * 构建下载文件源路径请求参数
         *
         * @param reqParam 请求参数
         * @return 固定分隔符拼接后请求参数列表
         */
        public static String buildReqParamStr(ReqParam reqParam) {
            Class<ReqParam> reqParamClass = ReqParam.class;
            Field[] declaredFields = reqParamClass.getDeclaredFields();
            StringBuilder stringBuilder = new StringBuilder();
            for (Field declaredField : declaredFields) {
                declaredField.setAccessible(true);
                stringBuilder.append(declaredField.getName() + ":");
                stringBuilder.append((String)ReflectionUtils.getField(declaredField, reqParam));

                stringBuilder.append(REQ_PARAM_STR_SPLIT_KEY_CONSTANT);
            }
            stringBuilder = stringBuilder.deleteCharAt(stringBuilder.lastIndexOf(REQ_PARAM_STR_SPLIT_KEY_CONSTANT));

            return stringBuilder.toString();
        }
    }

    /**
     * 源路径中请求参数
     */
    @Data
    public static class ReqParam {
        /**
         * 商户号
         */
        private String merchId;

        /**
         * 交易日期，yyyyMMdd
         */
        private String bizDateYMD;
    }
}
