package cn.caijiajia.paymentengine.common.configuration.entity;

import lombok.*;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/08 18:05
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HBCodeConfParams {
    private List<HBCodeConfig> hbCodeConfigList;
}
