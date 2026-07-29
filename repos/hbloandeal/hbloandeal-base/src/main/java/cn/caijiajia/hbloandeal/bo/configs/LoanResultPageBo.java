package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

/**
 * @author 郭永康
 * @date 2021-07-01
 * @Description: 放款结果页-特殊资方-展示信息
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanResultPageBo {

    private String defaultAssetId;

    private String loanAssetId;

    private String institutionName;
}
