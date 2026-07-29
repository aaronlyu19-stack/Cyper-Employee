package cn.caijiajia.loancore.springbatch.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @author zfl
 * @date 2024/10/18 17:57
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class QueryKeyResult<KEY,T> {

    private T offset;

    private List<KEY> keys;
}
