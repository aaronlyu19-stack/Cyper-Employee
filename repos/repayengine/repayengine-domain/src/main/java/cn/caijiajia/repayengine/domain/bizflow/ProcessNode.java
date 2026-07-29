package cn.caijiajia.repayengine.domain.bizflow;

import lombok.*;

import java.time.LocalDateTime;

/**
 * @desc：BizFlow 处理节点信息
 * @date：2019-08-02 15:07
 * @author：lujie
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessNode {

    private String pId;
    private String pDesc;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

}
