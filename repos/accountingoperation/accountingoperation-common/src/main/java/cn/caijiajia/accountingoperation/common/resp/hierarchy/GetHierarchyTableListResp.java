package cn.caijiajia.accountingoperation.common.resp.hierarchy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.http.util.Args;

import java.util.ArrayList;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-10-28
 * Time: 6:10 下午
 *
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class GetHierarchyTableListResp {

    private List<HierarchyTableListOption> hierarchyTableListOptions;

    public void addOption(String key, String value, String description, String entryOrders,String entryOrdersCaption) {
        Args.notNull(key, "key");
        Args.notNull(value, "value");

        if (hierarchyTableListOptions == null) {
            hierarchyTableListOptions = new ArrayList<>();
        }

        hierarchyTableListOptions.add(new HierarchyTableListOption(key, value, description, entryOrders,entryOrdersCaption));
    }


    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public class HierarchyTableListOption {
        private String key;
        private String value;
        private String description;
        private String entryOrders;
        private String entryOrdersCaption;
    }

}
