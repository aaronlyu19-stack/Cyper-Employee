package cn.caijiajia.repayengineapi.bo;

import lombok.*;

/**
 * 分期
 * @description: 分期
 * @author: wuqingwu
 * @create: 2024/10/15 16:59
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanItemBo {

    private String planNo;

    private String repayScene;
}
