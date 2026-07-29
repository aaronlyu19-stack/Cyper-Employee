package cn.caijiajia.repayfront.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/07/10.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StackTraceBo {

    private String className;

    private String method;

    private int lineNumber;

    private String msg;

    private String detail;
}
