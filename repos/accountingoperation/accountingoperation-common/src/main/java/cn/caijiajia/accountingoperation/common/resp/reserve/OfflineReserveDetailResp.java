package cn.caijiajia.accountingoperation.common.resp.reserve;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:41
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReserveDetailResp implements Serializable {
    private static final long serialVersionUID = -2018069882167617787L;

    private String respCode;
    private String respDesc;


}
