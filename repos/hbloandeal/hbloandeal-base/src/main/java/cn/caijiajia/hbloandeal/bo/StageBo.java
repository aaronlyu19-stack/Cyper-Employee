package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * @ClassName StageBo
 * @Author wangzhenbin
 * @Date 2019/3/18 11:31 AM
 * @Version 1.0
 **/
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class StageBo {

    private String key;
    private String text;
    private boolean enable = false;
    private boolean defaultFlag = false;
    private Integer groupId;
}
