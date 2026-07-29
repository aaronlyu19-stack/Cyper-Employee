package cn.caijiajia.lendengine.service.stage;

import lombok.*;

@Data
@Builder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class StageDom {

    private Integer stage;
    private String text;
    private Integer min;
    private Integer max;
    private boolean defaultStage = false;
    private boolean enable = false;
    private Integer groupId;

}
