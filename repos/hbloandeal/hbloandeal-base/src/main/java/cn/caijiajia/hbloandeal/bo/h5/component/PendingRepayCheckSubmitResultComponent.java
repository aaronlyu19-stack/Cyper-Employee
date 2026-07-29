package cn.caijiajia.hbloandeal.bo.h5.component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款提交check页面组件
 *
 * @author hh～～
 * @date 2022/3/4 下午6:21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PendingRepayCheckSubmitResultComponent extends ComponentBaseInfo {

    /**
     * 还款总额
     */
    private TabBaseInfo componentData;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TabBaseInfo {

        private String keyName;

        private String value;


    }

}
