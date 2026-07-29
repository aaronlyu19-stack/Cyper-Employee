package cn.caijiajia.repayfront.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/07/03.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefuseRepayInfoBo {

    private int code;

    private String msg;
}
