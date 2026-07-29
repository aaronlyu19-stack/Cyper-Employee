package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * 银行卡查询响应
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MsxjMaterialQueryResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -1937120806862890041L;
    /**
     * 需要补传时必传
     */
    private List<MaterialStatus> materialStatus;

    /**
     * 1资料齐全,0需要补传
     */
    private Integer need;

    /**
     * 资料信息
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaterialStatus {

        /**
         * 资料类型
         * idCardOcr身份证OCR,
         * faceImg 人脸照片,
         * bankcard 银行卡,
         * contactor
         */
        private	String	materialType;

        /**
         * 补传原因编码：
         * 001 资料未传
         * 002 资料过期/失效
         * 003 资料不符合要求
         * 004 内审要求
         */
        private	String	reasonCode;

        /**
         * 补传原因信息：
         * OCR超过有效期、
         * 内部审核不通过，
         * 未通过审核标准
         */
        private	String	reasonMsg;
    }
}
