package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 借款流程（tryLend） bizType 修正配置
 * 背景：体验金需求中存在前端兼容借款链接后bizType为空兜底传CASH（应为：TRAIL_FUND）的场景，
 * 为纠正该问题，通过配置规则中配置对应标签，如果命中对应标签则给对应的bizType
 *
 * @author: 黄昊
 * @date: 2025/4/14 1:41 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BizTypeFixBo {

    /**
     * 修正bizType为空/错误开关
     */
    private Boolean fixFlag = false;

    /**
     * 修正后的借款业务类型
     */
    private String bizType;

}
