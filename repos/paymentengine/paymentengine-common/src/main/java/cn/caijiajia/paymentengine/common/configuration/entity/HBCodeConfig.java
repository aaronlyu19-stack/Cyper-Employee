package cn.caijiajia.paymentengine.common.configuration.entity;

import lombok.*;

import java.util.Set;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021-11-06 11:22:08
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HBCodeConfig {
    /**
     * 标准code
     */
    private Integer hbCode;
    /**
     * 渠道方返回错误信息
     * 如果有多个code则为共同含义信息
     */
    private String message;
    /**
     * 可转为标准hbCode的下游code列表，
     */
    private Set<Integer> codeList;
}