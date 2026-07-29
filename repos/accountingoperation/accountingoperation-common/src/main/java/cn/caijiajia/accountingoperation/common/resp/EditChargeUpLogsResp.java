package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.EditChargeUpInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Date 2019/2/14
 * @Time 下午3:10
 * @Author LiLongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EditChargeUpLogsResp {

    List<EditChargeUpInfoBo> editChargeUpInfoList;

}
