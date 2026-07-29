package cn.caijiajia.hbloandeal.bo.h5;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5借款相关页面配置信息bo
 *
 * @author hh～～
 * @date 2022/3/2 下午5:38
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendPageInfoBo {

    /**
     * h5借款结果话术描述
     */
    private String lendResultDesc;

}
