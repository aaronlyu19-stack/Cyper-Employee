package cn.caijiajia.hbloandeal.lend.v3;

import lombok.*;

import java.util.Map;

/**
 * 基本信息
 *
 * @author gyk
 * @date 2021/05/19
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalItemKey {

    private Map<String,String> key;

    private String label;

    private boolean selected;

}
