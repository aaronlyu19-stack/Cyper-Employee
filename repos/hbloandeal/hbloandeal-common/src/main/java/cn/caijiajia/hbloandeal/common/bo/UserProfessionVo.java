package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfessionVo {
    private Map<String,String> key;
    private String label;
    private String occupationCode;
    private boolean selected;
}
