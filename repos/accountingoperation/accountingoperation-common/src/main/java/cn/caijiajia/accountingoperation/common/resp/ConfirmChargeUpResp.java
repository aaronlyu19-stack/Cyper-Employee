package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Date:2018/11/23
 * Time:下午1:06
 *
 * @author:lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ConfirmChargeUpResp {
    /*
    *
    * 成功挂账条数
    * */
    Map<String, Integer> stringIntegerMap;

}
