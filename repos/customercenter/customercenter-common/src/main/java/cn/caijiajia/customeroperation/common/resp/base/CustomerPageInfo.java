package cn.caijiajia.customeroperation.common.resp.base;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 功能描述：分页信息
 *
 * @author 刘豪
 * @date 2024/5/1 14:43
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerPageInfo<T> {
    private List<? extends T> dataList;
    private Extend extend;
    private long total;

    /**
     * 扩展信息
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Extend {

        /**
         * 模版类型总数
         */
        private long totalTemplateType;
    }
    public static <T> CustomerPageInfo<T> build(List<? extends T> dataList, long total) {
        return CustomerPageInfo.<T>builder().dataList(dataList).total(total).build();
    }
}
