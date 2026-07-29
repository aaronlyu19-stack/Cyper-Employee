package cn.caijiajia.hbloandeal.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program: hbloandeal
 * @description: 待还链接
 * @author: chenxinxin
 * @create: 2020-08-11 14:19
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingUrl {

    private String url;
}
