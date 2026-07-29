package cn.caijiajia.accountingoperation.common.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-17
 * Time: 7:31 下午
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BpmUpdateHierarchyRepaymentMsg {
    private String startUid;
    private String orderNo;
    private String issue;
    private String diy;
    private String dataMap;
    private String type;
    private String operator;
    private String startName;
    private String status;

}
