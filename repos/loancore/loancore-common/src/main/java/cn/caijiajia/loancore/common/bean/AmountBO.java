package cn.caijiajia.loancore.common.bean;

import lombok.*;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/22 11:27 AM
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmountBO {

    private int preVal;

    private int postVal;

    public int getChangeVal(){
        return postVal - preVal;
    }
}
