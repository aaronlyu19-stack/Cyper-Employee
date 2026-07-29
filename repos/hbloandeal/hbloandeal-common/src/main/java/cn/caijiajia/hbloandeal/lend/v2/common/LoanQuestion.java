package cn.caijiajia.hbloandeal.lend.v2.common;

import lombok.*;

/**
 * @author shehong
 * @date 2019/12/4
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanQuestion {

    private String answers;

    private String key;

    private String length;

    private String name;

    private String prompt;

    private String title;

    private String type;

    private String column;
}
