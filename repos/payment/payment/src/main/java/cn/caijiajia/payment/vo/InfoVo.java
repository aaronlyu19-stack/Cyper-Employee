package cn.caijiajia.payment.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InfoVo {
    /*
     * 函数名
     */
    private String FUNNAM;
    /*
     * 数据格式 2：xml格式三
     */
    private int DATTYP;
    /*
     * 登陆用户名
     */
    private String LGNNAM;
}
