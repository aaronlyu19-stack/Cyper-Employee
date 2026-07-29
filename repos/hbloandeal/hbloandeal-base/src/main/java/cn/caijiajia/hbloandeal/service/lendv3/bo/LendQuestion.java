package cn.caijiajia.hbloandeal.service.lendv3.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/4/13 8:54 PM
 */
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
