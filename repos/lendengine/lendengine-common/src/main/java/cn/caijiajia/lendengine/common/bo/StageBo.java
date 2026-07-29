package cn.caijiajia.lendengine.common.bo;


import lombok.*;

@Data
@Builder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class StageBo {

    private Integer stage;
    private String text;
    private Integer min;
    private Integer max;
    private boolean defaultStage=false;
    private boolean enable = false;
    private Integer groupId;


}
