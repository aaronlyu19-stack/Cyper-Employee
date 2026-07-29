package cn.caijiajia.accountingoperation.constant;

import lombok.*;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/7 13:47
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BizFlowConfig {
    private String bizKey;
    private String newBizKey;
}
