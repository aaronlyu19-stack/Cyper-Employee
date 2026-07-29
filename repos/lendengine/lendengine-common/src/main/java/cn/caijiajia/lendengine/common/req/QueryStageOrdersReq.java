package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author zengxiaojie
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryStageOrdersReq {

    private List<String> businessTypes;

    @NotEmpty
    private String uid;

    private String orderNo;

    private String creationSerial;

    private Boolean includePlan;

    private String accountNo;

    private String statuses;

    private List<String> statusList;

    private Boolean includeCardNo;

    private String channel;

    private Boolean queryArchivedData;

}
