package cn.caijiajia.accountingoperation.common.bo.hierarchy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-02
 * Time: 11:02 上午
 *
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BpmNewAndOldBo {

    private String groupName;
    private List<BpmChildrenBO> children;

}
