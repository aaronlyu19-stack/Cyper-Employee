package cn.caijiajia.paymentengine.domain.bizflow;

import lombok.*;

import java.time.LocalDateTime;

/**
 * @description:处理节点信息
 * @author: wuqingwu
 * @create: 2021/10/29 16:57
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessNode {

    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
}
