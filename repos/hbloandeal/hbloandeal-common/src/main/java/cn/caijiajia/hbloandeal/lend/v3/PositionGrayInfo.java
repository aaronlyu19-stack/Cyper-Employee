package cn.caijiajia.hbloandeal.lend.v3;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PositionGrayInfo {

    private List<String> tagId;

    private String execute;

    private String defaultExecute;
}
