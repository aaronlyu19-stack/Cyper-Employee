package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Date:2018/12/5
 * Time:下午5:30
 *
 * @author:lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChargeUpDateBo {

    private Date dateStart;

    private Date dateEnd;

    private String  channel;
}
