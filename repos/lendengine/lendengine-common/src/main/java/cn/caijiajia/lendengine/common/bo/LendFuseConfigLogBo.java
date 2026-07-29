package cn.caijiajia.lendengine.common.bo;

import lombok.*;

import java.util.Date;

/**
 * Name: cn.caijiajia.lendengine.common.bo<br>
 * Date: 2020-07-17<br>
 * Time: 16:26<br>
 *
 * @author zhangzhiwei
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LendFuseConfigLogBo {

    private String message;

    private Date recordTime;

    private String operateSource;
}
