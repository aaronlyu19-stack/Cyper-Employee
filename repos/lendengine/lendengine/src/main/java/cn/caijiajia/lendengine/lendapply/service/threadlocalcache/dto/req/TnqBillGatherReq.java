package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TnqBillGatherReq {

    private String uid;

    private String stageOrderNo;

    private List<String> statusList;
}
