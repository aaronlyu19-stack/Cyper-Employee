package cn.caijiajia.accountingoperation.bo.abs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/27 19:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoadDataBo {
    private Long lastId;

    private List<ABSProcessDataBo> absProcessDataBoList;

}
