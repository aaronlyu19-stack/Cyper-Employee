package cn.caijiajia.accountingoperation.bo.tag;

import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/18 10:44
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TagDataBo {

    private TagDataRecord tagDataRecord;

    private String lendFundCode;

    private boolean validateTrue;
}
