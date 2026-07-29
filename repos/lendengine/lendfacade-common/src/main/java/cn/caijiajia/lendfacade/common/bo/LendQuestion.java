package cn.caijiajia.lendfacade.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendQuestion {
    private String title;
    private String name;
    private String answers;
    private String length;
    private String prompt;
    private String type;
    private String key;
    private String column;
}
