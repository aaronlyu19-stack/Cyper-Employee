package cn.caijiajia.payment.domain.bo.common.task;

import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserPayAsyncTaskInput {

    /**
     * 待执行业务流key
     */
    private List<String> bizFlowKeyList = Lists.newArrayList();

    /**
     * 代收异步流程上下文参数
     */
    private UserPayAsyncTaskContext userPayAsyncTaskContext;

}
